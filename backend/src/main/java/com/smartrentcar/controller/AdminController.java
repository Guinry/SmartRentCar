package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.domain.entity.Car;
import com.smartrentcar.domain.entity.ContentArticle;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.Faq;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.ServiceProduct;
import com.smartrentcar.domain.entity.ServiceRequest;
import com.smartrentcar.domain.entity.User;
import com.smartrentcar.dto.admin.AdminStatistics;
import com.smartrentcar.dto.admin.UserStatusRequest;
import com.smartrentcar.dto.content.ArticleCreateRequest;
import com.smartrentcar.dto.content.FaqCreateRequest;
import com.smartrentcar.dto.coupon.CouponCreateRequest;
import com.smartrentcar.dto.order.OrderView;
import com.smartrentcar.service.AdminService;
import com.smartrentcar.service.ContentService;
import com.smartrentcar.service.CouponService;
import com.smartrentcar.service.OrderService;
import com.smartrentcar.service.ServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;
    private final OrderService orderService;
    private final CouponService couponService;
    private final ContentService contentService;
    private final ServiceRequestService serviceRequestService;

    @GetMapping("/statistics")
    public ApiResponse<AdminStatistics> statistics() {
        return ApiResponse.ok(adminService.statistics());
    }

    @GetMapping("/users")
    public ApiResponse<List<User>> users() {
        return ApiResponse.ok(adminService.users());
    }

    @PatchMapping("/users/{id}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateUserStatus(id, request.getStatus());
        return ApiResponse.ok();
    }

    @GetMapping("/merchants")
    public ApiResponse<List<Merchant>> merchants() {
        return ApiResponse.ok(adminService.merchants());
    }

    @PatchMapping("/merchants/{id}/status")
    public ApiResponse<Void> updateMerchantStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateMerchantStatus(id, request.getStatus());
        return ApiResponse.ok();
    }

    @GetMapping("/cars")
    public ApiResponse<List<Car>> cars() {
        return ApiResponse.ok(adminService.cars());
    }

    @PatchMapping("/cars/{id}/audit-status")
    public ApiResponse<Void> updateCarAuditStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateCarAuditStatus(id, request.getStatus());
        return ApiResponse.ok();
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderView>> orders() {
        return ApiResponse.ok(orderService.allOrders());
    }

    @GetMapping("/service-products")
    public ApiResponse<List<ServiceProduct>> serviceProducts() {
        return ApiResponse.ok(contentService.serviceProducts());
    }

    @PatchMapping("/service-products/{id}/status")
    public ApiResponse<Void> updateServiceProductStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateServiceProductStatus(id, request.getStatus());
        return ApiResponse.ok();
    }

    @GetMapping("/service-requests")
    public ApiResponse<List<ServiceRequest>> serviceRequests() {
        return ApiResponse.ok(serviceRequestService.allRequests());
    }

    @PatchMapping("/service-requests/{id}/status")
    public ApiResponse<ServiceRequest> updateServiceRequest(@PathVariable Long id, @RequestBody com.smartrentcar.dto.service.ServiceRequestStatusRequest request) {
        return ApiResponse.ok(serviceRequestService.updateStatus(id, request));
    }

    @GetMapping("/coupons")
    public ApiResponse<List<Coupon>> coupons() {
        return ApiResponse.ok(couponService.listActive());
    }

    @PostMapping("/coupons")
    public ApiResponse<Coupon> createCoupon(@Valid @RequestBody CouponCreateRequest request) {
        return ApiResponse.ok(couponService.create(request));
    }

    @PatchMapping("/coupons/{id}/status")
    public ApiResponse<Void> updateCouponStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateCouponStatus(id, request.getStatus());
        return ApiResponse.ok();
    }

    @GetMapping("/articles")
    public ApiResponse<List<ContentArticle>> articles() {
        return ApiResponse.ok(contentService.articles());
    }

    @PostMapping("/articles")
    public ApiResponse<ContentArticle> createArticle(@Valid @RequestBody ArticleCreateRequest request) {
        return ApiResponse.ok(contentService.createArticle(request));
    }

    @PatchMapping("/articles/{id}/status")
    public ApiResponse<Void> updateArticleStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateArticleStatus(id, request.getStatus());
        return ApiResponse.ok();
    }

    @GetMapping("/faqs")
    public ApiResponse<List<Faq>> faqs() {
        return ApiResponse.ok(contentService.faqs());
    }

    @PostMapping("/faqs")
    public ApiResponse<Faq> createFaq(@Valid @RequestBody FaqCreateRequest request) {
        return ApiResponse.ok(contentService.createFaq(request));
    }

    @PatchMapping("/faqs/{id}/status")
    public ApiResponse<Void> updateFaqStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        adminService.updateFaqStatus(id, request.getStatus());
        return ApiResponse.ok();
    }
}
