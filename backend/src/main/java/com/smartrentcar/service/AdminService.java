package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Car;
import com.smartrentcar.domain.entity.ContentArticle;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.Faq;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.RentOrder;
import com.smartrentcar.domain.entity.ServiceProduct;
import com.smartrentcar.domain.entity.User;
import com.smartrentcar.dto.admin.AdminStatistics;
import com.smartrentcar.mapper.CarMapper;
import com.smartrentcar.mapper.ContentArticleMapper;
import com.smartrentcar.mapper.CouponMapper;
import com.smartrentcar.mapper.FaqMapper;
import com.smartrentcar.mapper.MerchantMapper;
import com.smartrentcar.mapper.RentOrderMapper;
import com.smartrentcar.mapper.ServiceProductMapper;
import com.smartrentcar.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final CarMapper carMapper;
    private final RentOrderMapper orderMapper;
    private final CouponMapper couponMapper;
    private final ContentArticleMapper articleMapper;
    private final FaqMapper faqMapper;
    private final ServiceProductMapper serviceProductMapper;

    public AdminStatistics statistics() {
        List<RentOrder> paidOrders = orderMapper.selectList(new LambdaQueryWrapper<RentOrder>()
                .in(RentOrder::getStatus, Statuses.PAID, Statuses.CONFIRMED, Statuses.IN_USE, Statuses.COMPLETED));
        BigDecimal paidAmount = paidOrders.stream()
                .map(RentOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AdminStatistics(
                userMapper.selectCount(null),
                merchantMapper.selectCount(null),
                carMapper.selectCount(null),
                orderMapper.selectCount(null),
                paidAmount
        );
    }

    public List<User> users() {
        List<User> users = Sorts.desc(userMapper.selectList(null), User::getId);
        users.forEach(user -> user.setPassword(null));
        return users;
    }

    public void updateUserStatus(Long id, String status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return;
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    public List<Merchant> merchants() {
        return Sorts.desc(merchantMapper.selectList(null), Merchant::getId);
    }

    public void updateMerchantStatus(Long id, String status) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            return;
        }
        merchant.setStatus(status);
        merchantMapper.updateById(merchant);
    }

    public List<Car> cars() {
        return Sorts.desc(carMapper.selectList(null), Car::getId);
    }

    public void updateCarAuditStatus(Long id, String auditStatus) {
        Car car = carMapper.selectById(id);
        if (car == null) {
            return;
        }
        car.setAuditStatus(auditStatus);
        carMapper.updateById(car);
    }

    public void updateCouponStatus(Long id, String status) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            return;
        }
        coupon.setStatus(status);
        couponMapper.updateById(coupon);
    }

    public void updateArticleStatus(Long id, String status) {
        ContentArticle article = articleMapper.selectById(id);
        if (article == null) {
            return;
        }
        article.setStatus(status);
        articleMapper.updateById(article);
    }

    public void updateFaqStatus(Long id, String status) {
        Faq faq = faqMapper.selectById(id);
        if (faq == null) {
            return;
        }
        faq.setStatus(status);
        faqMapper.updateById(faq);
    }

    public void updateServiceProductStatus(Long id, String status) {
        ServiceProduct product = serviceProductMapper.selectById(id);
        if (product == null) {
            return;
        }
        product.setStatus(status);
        serviceProductMapper.updateById(product);
    }
}
