package com.smartrentcar.dto.home;

import com.smartrentcar.domain.entity.ContentArticle;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.Faq;
import com.smartrentcar.domain.entity.ServiceProduct;
import com.smartrentcar.dto.car.CarView;
import com.smartrentcar.dto.store.StoreView;

import java.util.List;

public record HomeSummaryResponse(
        List<ServiceProduct> serviceProducts,
        List<CarView> popularCars,
        List<StoreView> stores,
        List<Coupon> coupons,
        List<ContentArticle> articles,
        List<Faq> faqs
) {
}

