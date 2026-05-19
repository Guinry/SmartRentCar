package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Car;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.Payment;
import com.smartrentcar.domain.entity.Refund;
import com.smartrentcar.domain.entity.RentOrder;
import com.smartrentcar.domain.entity.UserCoupon;
import com.smartrentcar.dto.order.OrderCreateRequest;
import com.smartrentcar.dto.order.OrderView;
import com.smartrentcar.dto.order.RefundRequest;
import com.smartrentcar.mapper.CarMapper;
import com.smartrentcar.mapper.CouponMapper;
import com.smartrentcar.mapper.PaymentMapper;
import com.smartrentcar.mapper.RefundMapper;
import com.smartrentcar.mapper.RentOrderMapper;
import com.smartrentcar.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final RentOrderMapper orderMapper;
    private final CarMapper carMapper;
    private final PaymentMapper paymentMapper;
    private final RefundMapper refundMapper;
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final RedisStockService stockService;
    private final MerchantService merchantService;

    @Transactional
    public OrderView create(Long userId, OrderCreateRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException("还车时间必须晚于取车时间");
        }
        Car car = carMapper.selectById(request.getCarId());
        if (car == null || !Statuses.ON_SHELF.equals(car.getStatus()) || !Statuses.APPROVED.equals(car.getAuditStatus())) {
            throw new BusinessException("车辆不可租用");
        }
        stockService.deduct(car.getId());
        int days = Math.max(1, (int) Math.ceil(Duration.between(request.getStartTime(), request.getEndTime()).toHours() / 24.0));
        RentOrder order = new RentOrder();
        order.setOrderNo("RC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        order.setUserId(userId);
        order.setMerchantId(car.getMerchantId());
        order.setCarId(car.getId());
        order.setStartTime(request.getStartTime());
        order.setEndTime(request.getEndTime());
        order.setDays(days);
        BigDecimal rentalAmount = car.getDailyPrice().multiply(BigDecimal.valueOf(days));
        BigDecimal discountAmount = resolveDiscount(userId, request.getCouponId(), rentalAmount);
        order.setTotalAmount(rentalAmount.subtract(discountAmount).add(car.getDeposit()).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        order.setDeposit(car.getDeposit());
        order.setServiceType("SHORT_RENT");
        order.setCouponId(request.getCouponId());
        order.setDiscountAmount(discountAmount);
        order.setPickupStoreId(request.getPickupStoreId());
        order.setReturnStoreId(request.getReturnStoreId());
        order.setProtectionPlan(request.getProtectionPlan());
        order.setStatus(Statuses.PENDING_PAYMENT);
        order.setPickupCity(request.getPickupCity());
        order.setPickupAddress(request.getPickupAddress());
        order.setReturnAddress(request.getReturnAddress());
        orderMapper.insert(order);
        return OrderView.from(order, car);
    }

    @Transactional
    public OrderView pay(Long userId, Long orderId) {
        RentOrder order = ownOrder(userId, orderId);
        if (!Statuses.PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException("当前订单不可支付");
        }
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setPaymentNo("PAY" + System.currentTimeMillis());
        payment.setAmount(order.getTotalAmount());
        payment.setChannel("MOCK");
        payment.setStatus(Statuses.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        paymentMapper.insert(payment);
        order.setStatus(Statuses.PAID);
        orderMapper.updateById(order);
        markCouponUsed(userId, order.getCouponId());
        return OrderView.from(order, carMapper.selectById(order.getCarId()));
    }

    @Transactional
    public OrderView cancel(Long userId, Long orderId) {
        RentOrder order = ownOrder(userId, orderId);
        if (!Statuses.PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException("只有待支付订单可以取消");
        }
        order.setStatus(Statuses.CANCELLED);
        orderMapper.updateById(order);
        stockService.release(order.getCarId());
        return OrderView.from(order, carMapper.selectById(order.getCarId()));
    }

    @Transactional
    public OrderView refund(Long userId, Long orderId, RefundRequest request) {
        RentOrder order = ownOrder(userId, orderId);
        if (!Statuses.PAID.equals(order.getStatus()) && !Statuses.CONFIRMED.equals(order.getStatus())) {
            throw new BusinessException("当前订单不可退款");
        }
        Refund refund = new Refund();
        refund.setOrderId(order.getId());
        refund.setRefundNo("REF" + System.currentTimeMillis());
        refund.setAmount(order.getTotalAmount());
        refund.setReason(request.getReason());
        refund.setStatus(Statuses.SUCCESS);
        refund.setHandledAt(LocalDateTime.now());
        refundMapper.insert(refund);
        order.setStatus(Statuses.REFUNDED);
        orderMapper.updateById(order);
        stockService.release(order.getCarId());
        return OrderView.from(order, carMapper.selectById(order.getCarId()));
    }

    @Transactional
    public OrderView merchantUpdateStatus(Long userId, Long orderId, String status) {
        Merchant merchant = merchantService.merchantByUserId(userId);
        RentOrder order = orderMapper.selectById(orderId);
        if (order == null || !merchant.getId().equals(order.getMerchantId())) {
            throw new BusinessException("订单不存在");
        }
        if (!List.of(Statuses.CONFIRMED, Statuses.IN_USE, Statuses.COMPLETED).contains(status)) {
            throw new BusinessException("订单状态不合法");
        }
        order.setStatus(status);
        orderMapper.updateById(order);
        if (Statuses.COMPLETED.equals(status)) {
            stockService.release(order.getCarId());
        }
        return OrderView.from(order, carMapper.selectById(order.getCarId()));
    }

    public List<OrderView> userOrders(Long userId) {
        return Sorts.desc(orderMapper.selectList(new LambdaQueryWrapper<RentOrder>().eq(RentOrder::getUserId, userId)), RentOrder::getId)
                .stream()
                .map(order -> OrderView.from(order, carMapper.selectById(order.getCarId())))
                .toList();
    }

    public List<OrderView> merchantOrders(Long userId) {
        Merchant merchant = merchantService.merchantByUserId(userId);
        return Sorts.desc(orderMapper.selectList(new LambdaQueryWrapper<RentOrder>().eq(RentOrder::getMerchantId, merchant.getId())), RentOrder::getId)
                .stream()
                .map(order -> OrderView.from(order, carMapper.selectById(order.getCarId())))
                .toList();
    }

    public List<OrderView> allOrders() {
        return Sorts.desc(orderMapper.selectList(null), RentOrder::getId)
                .stream()
                .map(order -> OrderView.from(order, carMapper.selectById(order.getCarId())))
                .toList();
    }

    public void forceStatus(Long orderId, String status) {
        orderMapper.update(new LambdaUpdateWrapper<RentOrder>().eq(RentOrder::getId, orderId).set(RentOrder::getStatus, status));
    }

    private RentOrder ownOrder(Long userId, Long orderId) {
        RentOrder order = orderMapper.selectById(orderId);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private BigDecimal resolveDiscount(Long userId, Long couponId, BigDecimal rentalAmount) {
        if (couponId == null) {
            return BigDecimal.ZERO;
        }
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || !Statuses.ACTIVE.equals(coupon.getStatus())) {
            throw new BusinessException("优惠券不可用");
        }
        UserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, Statuses.UNUSED));
        if (userCoupon == null) {
            throw new BusinessException("请先领取优惠券");
        }
        if (rentalAmount.compareTo(coupon.getThresholdAmount()) < 0) {
            throw new BusinessException("订单金额未达到优惠券使用门槛");
        }
        return coupon.getDiscountAmount().min(rentalAmount);
    }

    private void markCouponUsed(Long userId, Long couponId) {
        if (couponId == null) {
            return;
        }
        UserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, Statuses.UNUSED));
        if (userCoupon != null) {
            userCoupon.setStatus(Statuses.USED);
            userCoupon.setUsedAt(LocalDateTime.now());
            userCouponMapper.updateById(userCoupon);
        }
    }
}
