package com.smartrentcar.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.domain.constant.Roles;
import com.smartrentcar.domain.constant.ServiceTypes;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Car;
import com.smartrentcar.domain.entity.CarStock;
import com.smartrentcar.domain.entity.ContentArticle;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.Faq;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.ServiceProduct;
import com.smartrentcar.domain.entity.Store;
import com.smartrentcar.domain.entity.StoreService;
import com.smartrentcar.domain.entity.User;
import com.smartrentcar.mapper.CarMapper;
import com.smartrentcar.mapper.CarStockMapper;
import com.smartrentcar.mapper.ContentArticleMapper;
import com.smartrentcar.mapper.CouponMapper;
import com.smartrentcar.mapper.FaqMapper;
import com.smartrentcar.mapper.MerchantMapper;
import com.smartrentcar.mapper.ServiceProductMapper;
import com.smartrentcar.mapper.StoreMapper;
import com.smartrentcar.mapper.StoreServiceMapper;
import com.smartrentcar.mapper.UserMapper;
import com.smartrentcar.service.RedisStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final StoreMapper storeMapper;
    private final StoreServiceMapper storeServiceMapper;
    private final CarMapper carMapper;
    private final CarStockMapper stockMapper;
    private final ServiceProductMapper serviceProductMapper;
    private final CouponMapper couponMapper;
    private final ContentArticleMapper articleMapper;
    private final FaqMapper faqMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisStockService stockService;

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        User user = createUser("user", "demo123456", "演示用户", Roles.USER);
        User merchantUser = createUser("merchant", "demo123456", "星河租车商家", Roles.MERCHANT);
        createUser("admin", "admin123456", "平台管理员", Roles.ADMIN);

        Merchant merchant = new Merchant();
        merchant.setUserId(merchantUser.getId());
        merchant.setCompanyName("星河智行汽车租赁有限公司");
        merchant.setContactName("王经理");
        merchant.setPhone("13800000001");
        merchant.setLicenseNo("SH-ZH-2026-001");
        merchant.setStatus(Statuses.APPROVED);
        merchantMapper.insert(merchant);

        Store shStore = createStore(merchant.getId(), "星河智行浦东旗舰店", "上海", "上海市浦东新区世纪大道 100 号", "021-88886666");
        Store bjStore = createStore(merchant.getId(), "星河智行国贸服务点", "北京", "北京市朝阳区建国门外大街 1 号", "010-66668888");
        Store hzStore = createStore(merchant.getId(), "星河智行西湖自助点", "杭州", "杭州市西湖区文三路 90 号", "0571-88990000");

        createServiceProducts();
        createStoreServices(shStore);
        createStoreServices(bjStore);
        createStoreServices(hzStore);
        createCoupons();
        createArticles();
        createFaqs();

        List<CarSeed> seeds = List.of(
                new CarSeed("特斯拉", "Model 3", "沪A·E3001", "轿车", "新能源", 5, "399.00", "2000.00", "新能源,智能驾驶,省油,年轻", "https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=1200&q=80", "适合城市通勤与短途旅行的智能电动轿车。", 6),
                new CarSeed("比亚迪", "宋 PLUS DM-i", "沪A·D2108", "SUV", "新能源", 5, "299.00", "1500.00", "家庭,省油,SUV,长续航", "https://images.unsplash.com/photo-1617788138017-80ad40651399?auto=format&fit=crop&w=1200&q=80", "空间宽敞，适合家庭出游与周末自驾。", 8),
                new CarSeed("别克", "GL8 陆上公务舱", "沪B·M8806", "MPV", "燃油", 7, "589.00", "3000.00", "商务,七座,接待,舒适", "https://images.unsplash.com/photo-1590362891991-f776e747a588?auto=format&fit=crop&w=1200&q=80", "商务接待与多人同行的稳妥选择。", 4),
                new CarSeed("宝马", "5系", "沪C·B5200", "轿车", "燃油", 5, "699.00", "4000.00", "豪华,商务,舒适,长途", "https://images.unsplash.com/photo-1556189250-72ba954cfc2b?auto=format&fit=crop&w=1200&q=80", "兼顾商务形象与长途舒适性的豪华轿车。", 3),
                new CarSeed("丰田", "卡罗拉", "沪D·K1608", "轿车", "混动", 5, "189.00", "1000.00", "经济,省油,通勤,稳定", "https://images.unsplash.com/photo-1623869675781-80aa31012a5a?auto=format&fit=crop&w=1200&q=80", "价格友好，适合日常代步与学生短租。", 10),
                new CarSeed("坦克", "300", "沪E·T0300", "SUV", "燃油", 5, "499.00", "2500.00", "越野,SUV,露营,自驾", "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=1200&q=80", "适合郊野露营与自驾旅行的硬派 SUV。", 2)
        );
        for (CarSeed seed : seeds) {
            createCar(merchant, shStore, seed);
        }
        user.setPhone("13900000000");
        userMapper.updateById(user);
    }

    private Store createStore(Long merchantId, String name, String city, String address, String phone) {
        Store store = new Store();
        store.setMerchantId(merchantId);
        store.setName(name);
        store.setCity(city);
        store.setAddress(address);
        store.setPhone(phone);
        storeMapper.insert(store);
        return store;
    }

    private void createServiceProducts() {
        createServiceProduct(ServiceTypes.SHORT_RENT, "短租自驾", "按天租车，门店取还", "适合城市通勤、周末旅行、临时商务出行。", "Calendar", 1);
        createServiceProduct(ServiceTypes.LONG_RENT, "月租长租", "企业和个人长期用车", "支持月租、季租、年租，专属顾问跟进。", "Clock", 2);
        createServiceProduct(ServiceTypes.AIRPORT_TRANSFER, "接送机预约", "航班出行接驳", "提交航班、人数和路线，门店安排车辆接送。", "Position", 3);
        createServiceProduct(ServiceTypes.CORPORATE_RENT, "企业租车", "合同、发票、对账统一管理", "面向企业客户的集中用车和费用管理服务。", "OfficeBuilding", 4);
    }

    private void createServiceProduct(String type, String name, String subtitle, String description, String icon, int sortOrder) {
        ServiceProduct product = new ServiceProduct();
        product.setType(type);
        product.setName(name);
        product.setSubtitle(subtitle);
        product.setDescription(description);
        product.setIcon(icon);
        product.setStatus(Statuses.ACTIVE);
        product.setSortOrder(sortOrder);
        serviceProductMapper.insert(product);
    }

    private void createStoreServices(Store store) {
        for (String type : List.of(ServiceTypes.SHORT_RENT, ServiceTypes.LONG_RENT, ServiceTypes.AIRPORT_TRANSFER, ServiceTypes.CORPORATE_RENT)) {
            StoreService service = new StoreService();
            service.setStoreId(store.getId());
            service.setServiceType(type);
            service.setBusinessHours("08:00-22:00");
            service.setSelfService(ServiceTypes.SHORT_RENT.equals(type));
            service.setDescription(ServiceTypes.SHORT_RENT.equals(type) ? "支持自助取还车" : "顾问将在 30 分钟内联系");
            storeServiceMapper.insert(service);
        }
    }

    private void createCoupons() {
        createCoupon("新用户立减 80 元", "短租订单满 300 元可用", "80.00", "300.00", 200);
        createCoupon("周末自驾券 120 元", "周五至周日取车满 600 元可用", "120.00", "600.00", 120);
        createCoupon("新能源专享 60 元", "新能源车型订单满 260 元可用", "60.00", "260.00", 160);
    }

    private void createCoupon(String title, String description, String discountAmount, String thresholdAmount, int quantity) {
        Coupon coupon = new Coupon();
        coupon.setTitle(title);
        coupon.setDescription(description);
        coupon.setType("ORDER_DISCOUNT");
        coupon.setDiscountAmount(new BigDecimal(discountAmount));
        coupon.setThresholdAmount(new BigDecimal(thresholdAmount));
        coupon.setTotalQuantity(quantity);
        coupon.setClaimedQuantity(0);
        coupon.setStartAt(LocalDateTime.now().minusDays(1));
        coupon.setEndAt(LocalDateTime.now().plusMonths(3));
        coupon.setStatus(Statuses.ACTIVE);
        couponMapper.insert(coupon);
    }

    private void createArticles() {
        createArticle("周末自驾热门路线：上海到安吉", "ACTIVITY", "两天一晚轻越野路线，SUV 与新能源车型均可覆盖。", "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80");
        createArticle("企业月租用车方案上线", "NEWS", "支持合同、账单、发票与固定车型池管理。", "https://images.unsplash.com/photo-1549924231-f129b911e442?auto=format&fit=crop&w=1200&q=80");
        createArticle("新能源车型免押活动", "PROMOTION", "芝麻信用达标用户有机会享受免押或低押金。", "https://images.unsplash.com/photo-1619767886558-efdc259cde1a?auto=format&fit=crop&w=1200&q=80");
    }

    private void createArticle(String title, String category, String summary, String coverUrl) {
        ContentArticle article = new ContentArticle();
        article.setTitle(title);
        article.setCategory(category);
        article.setSummary(summary);
        article.setCoverUrl(coverUrl);
        article.setStatus(Statuses.ACTIVE);
        article.setPublishedAt(LocalDateTime.now());
        articleMapper.insert(article);
    }

    private void createFaqs() {
        createFaq("租车需要哪些证件？", "大陆用户需准备本人身份证与有效驾驶证，取车时证件需在有效期内。", "RENT", 1);
        createFaq("可以异地还车吗？", "演示系统支持选择不同取还门店，实际费用会在订单明细中展示。", "RENT", 2);
        createFaq("优惠券什么时候使用？", "领取后可在车辆详情页下单时选择，系统会校验订单金额门槛。", "COUPON", 3);
        createFaq("长租和企业租车怎么处理？", "提交申请后进入咨询单，商家或平台管理员可在后台跟进处理。", "SERVICE", 4);
    }

    private void createFaq(String question, String answer, String category, int sortOrder) {
        Faq faq = new Faq();
        faq.setQuestion(question);
        faq.setAnswer(answer);
        faq.setCategory(category);
        faq.setSortOrder(sortOrder);
        faq.setStatus(Statuses.ACTIVE);
        faqMapper.insert(faq);
    }

    private User createUser(String username, String password, String nickname, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setRole(role);
        user.setStatus(Statuses.ACTIVE);
        userMapper.insert(user);
        return user;
    }

    private void createCar(Merchant merchant, Store store, CarSeed seed) {
        Car car = new Car();
        car.setMerchantId(merchant.getId());
        car.setStoreId(store.getId());
        car.setCity(store.getCity());
        car.setBrand(seed.brand());
        car.setModel(seed.model());
        car.setPlateNo(seed.plateNo());
        car.setCarType(seed.carType());
        car.setEnergyType(seed.energyType());
        car.setSeats(seed.seats());
        car.setDailyPrice(new BigDecimal(seed.dailyPrice()));
        car.setDeposit(new BigDecimal(seed.deposit()));
        car.setTags(seed.tags());
        car.setImageUrl(seed.imageUrl());
        car.setDescription(seed.description());
        car.setStatus(Statuses.ON_SHELF);
        car.setAuditStatus(Statuses.APPROVED);
        carMapper.insert(car);

        CarStock stock = new CarStock();
        stock.setCarId(car.getId());
        stock.setTotalStock(seed.stock());
        stock.setAvailableStock(seed.stock());
        stock.setLockedStock(0);
        stockMapper.insert(stock);
        if (stockMapper.selectOne(new LambdaQueryWrapper<CarStock>().eq(CarStock::getCarId, car.getId())) != null) {
            stockService.sync(car.getId(), seed.stock());
        }
    }

    private record CarSeed(
            String brand,
            String model,
            String plateNo,
            String carType,
            String energyType,
            int seats,
            String dailyPrice,
            String deposit,
            String tags,
            String imageUrl,
            String description,
            int stock
    ) {
    }
}
