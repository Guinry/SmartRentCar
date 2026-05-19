package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.ContentArticle;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.Faq;
import com.smartrentcar.domain.entity.ServiceProduct;
import com.smartrentcar.dto.car.CarQuery;
import com.smartrentcar.dto.home.HomeSummaryResponse;
import com.smartrentcar.dto.store.StoreView;
import com.smartrentcar.mapper.ContentArticleMapper;
import com.smartrentcar.mapper.CouponMapper;
import com.smartrentcar.mapper.FaqMapper;
import com.smartrentcar.mapper.ServiceProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HomeService {
    private final ServiceProductMapper serviceProductMapper;
    private final CouponMapper couponMapper;
    private final ContentArticleMapper articleMapper;
    private final FaqMapper faqMapper;
    private final StoreQueryService storeQueryService;
    private final CarService carService;

    public HomeSummaryResponse summary() {
        return new HomeSummaryResponse(
                Sorts.asc(serviceProductMapper.selectList(new LambdaQueryWrapper<ServiceProduct>().eq(ServiceProduct::getStatus, Statuses.ACTIVE)), ServiceProduct::getSortOrder),
                carService.list(new CarQuery()).stream().limit(8).toList(),
                storeQueryService.list(null).stream().limit(6).toList(),
                Sorts.desc(couponMapper.selectList(new LambdaQueryWrapper<Coupon>().eq(Coupon::getStatus, Statuses.ACTIVE)), Coupon::getId).stream().limit(4).toList(),
                Sorts.desc(articleMapper.selectList(new LambdaQueryWrapper<ContentArticle>().eq(ContentArticle::getStatus, Statuses.ACTIVE)), ContentArticle::getPublishedAt).stream().limit(4).toList(),
                Sorts.asc(faqMapper.selectList(new LambdaQueryWrapper<Faq>().eq(Faq::getStatus, Statuses.ACTIVE)), Faq::getSortOrder).stream().limit(6).toList()
        );
    }
}
