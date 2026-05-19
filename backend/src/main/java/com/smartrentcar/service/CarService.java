package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Car;
import com.smartrentcar.domain.entity.CarStock;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.Store;
import com.smartrentcar.dto.car.CarCreateRequest;
import com.smartrentcar.dto.car.CarQuery;
import com.smartrentcar.dto.car.CarView;
import com.smartrentcar.mapper.CarMapper;
import com.smartrentcar.mapper.CarStockMapper;
import com.smartrentcar.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CarService {
    private final CarMapper carMapper;
    private final CarStockMapper stockMapper;
    private final ReviewMapper reviewMapper;
    private final RedisStockService stockService;
    private final MerchantService merchantService;

    public List<CarView> list(CarQuery query) {
        LambdaQueryWrapper<Car> wrapper = new LambdaQueryWrapper<Car>()
                .eq(Car::getStatus, Statuses.ON_SHELF)
                .eq(Car::getAuditStatus, Statuses.APPROVED);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Car::getBrand, query.getKeyword()).or().like(Car::getModel, query.getKeyword()).or().like(Car::getTags, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getCity())) {
            wrapper.eq(Car::getCity, query.getCity());
        }
        if (StringUtils.hasText(query.getCarType())) {
            wrapper.eq(Car::getCarType, query.getCarType());
        }
        if (StringUtils.hasText(query.getEnergyType())) {
            wrapper.eq(Car::getEnergyType, query.getEnergyType());
        }
        if (query.getMinPrice() != null) {
            wrapper.ge(Car::getDailyPrice, query.getMinPrice());
        }
        if (query.getMaxPrice() != null) {
            wrapper.le(Car::getDailyPrice, query.getMaxPrice());
        }
        return carMapper.selectList(wrapper).stream()
                .map(this::toView)
                .filter(view -> view.getAvailableStock() != null && view.getAvailableStock() > 0)
                .sorted(Comparator.comparing(CarView::getDailyPrice))
                .toList();
    }

    public List<CarView> allCars() {
        return carMapper.selectList(null).stream().map(this::toView).toList();
    }

    public CarView detail(Long id) {
        Car car = carMapper.selectById(id);
        if (car == null) {
            throw new BusinessException("车辆不存在");
        }
        return toView(car);
    }

    @Transactional
    public CarView create(Long userId, CarCreateRequest request) {
        Merchant merchant = merchantService.merchantByUserId(userId);
        Store store = request.getStoreId() == null ? merchantService.defaultStore(merchant.getId()) : null;
        Car car = new Car();
        car.setMerchantId(merchant.getId());
        car.setStoreId(request.getStoreId() == null ? store.getId() : request.getStoreId());
        car.setCity(request.getCity());
        car.setBrand(request.getBrand());
        car.setModel(request.getModel());
        car.setPlateNo(request.getPlateNo());
        car.setCarType(request.getCarType());
        car.setEnergyType(request.getEnergyType());
        car.setSeats(request.getSeats());
        car.setDailyPrice(request.getDailyPrice());
        car.setDeposit(request.getDeposit());
        car.setTags(request.getTags());
        car.setImageUrl(request.getImageUrl());
        car.setDescription(request.getDescription());
        car.setStatus(Statuses.ON_SHELF);
        car.setAuditStatus(Statuses.APPROVED);
        carMapper.insert(car);

        CarStock stock = new CarStock();
        stock.setCarId(car.getId());
        stock.setTotalStock(request.getTotalStock());
        stock.setAvailableStock(request.getTotalStock());
        stock.setLockedStock(0);
        stockMapper.insert(stock);
        stockService.sync(car.getId(), request.getTotalStock());
        return toView(car);
    }

    public List<CarView> merchantCars(Long userId) {
        Merchant merchant = merchantService.merchantByUserId(userId);
        return carMapper.selectList(new LambdaQueryWrapper<Car>().eq(Car::getMerchantId, merchant.getId()))
                .stream()
                .map(this::toView)
                .toList();
    }

    public void updateStatus(Long carId, String status) {
        if (!Statuses.ON_SHELF.equals(status) && !Statuses.OFF_SHELF.equals(status)) {
            throw new BusinessException("车辆状态不合法");
        }
        carMapper.update(new LambdaUpdateWrapper<Car>().eq(Car::getId, carId).set(Car::getStatus, status));
    }

    private CarView toView(Car car) {
        CarView view = CarView.from(car);
        try {
            view.setAvailableStock(stockService.availableStock(car.getId()));
        } catch (BusinessException ignored) {
            view.setAvailableStock(0);
        }
        List<Integer> ratings = reviewMapper.selectList(new LambdaQueryWrapper<com.smartrentcar.domain.entity.Review>().eq(com.smartrentcar.domain.entity.Review::getCarId, car.getId()))
                .stream()
                .map(com.smartrentcar.domain.entity.Review::getRating)
                .filter(Objects::nonNull)
                .toList();
        if (!ratings.isEmpty()) {
            view.setRating(ratings.stream().mapToInt(Integer::intValue).average().orElse(0));
        }
        return view;
    }
}

