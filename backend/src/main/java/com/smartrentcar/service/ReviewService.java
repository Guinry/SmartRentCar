package com.smartrentcar.service;

import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.RentOrder;
import com.smartrentcar.domain.entity.Review;
import com.smartrentcar.dto.review.ReviewRequest;
import com.smartrentcar.mapper.RentOrderMapper;
import com.smartrentcar.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewMapper reviewMapper;
    private final RentOrderMapper orderMapper;

    @Transactional
    public Review create(Long userId, ReviewRequest request) {
        RentOrder order = orderMapper.selectById(request.getOrderId());
        if (order == null || !userId.equals(order.getUserId())) {
            throw new BusinessException("订单不存在");
        }
        if (!Statuses.COMPLETED.equals(order.getStatus())) {
            throw new BusinessException("订单完成后才可以评价");
        }
        Review review = new Review();
        review.setOrderId(order.getId());
        review.setUserId(userId);
        review.setCarId(order.getCarId());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        reviewMapper.insert(review);
        return review;
    }
}

