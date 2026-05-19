package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.entity.CarStock;
import com.smartrentcar.mapper.CarStockMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisStockService {
    private static final String STOCK_KEY_PREFIX = "car:stock:";

    private final StringRedisTemplate redisTemplate;
    private final CarStockMapper stockMapper;

    public int availableStock(Long carId) {
        String key = key(carId);
        try {
            String value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                return Integer.parseInt(value);
            }
            CarStock stock = dbStock(carId);
            redisTemplate.opsForValue().set(key, String.valueOf(stock.getAvailableStock()));
            return stock.getAvailableStock();
        } catch (RedisConnectionFailureException exception) {
            return dbStock(carId).getAvailableStock();
        }
    }

    public void sync(Long carId, int availableStock) {
        try {
            redisTemplate.opsForValue().set(key(carId), String.valueOf(availableStock));
        } catch (RedisConnectionFailureException ignored) {
        }
    }

    public void deduct(Long carId) {
        CarStock stock = dbStock(carId);
        if (stock.getAvailableStock() <= 0) {
            throw new BusinessException("车辆库存不足");
        }
        stock.setAvailableStock(stock.getAvailableStock() - 1);
        stock.setLockedStock(stock.getLockedStock() + 1);
        stockMapper.updateById(stock);
        sync(carId, stock.getAvailableStock());
    }

    public void release(Long carId) {
        CarStock stock = dbStock(carId);
        stock.setAvailableStock(Math.min(stock.getTotalStock(), stock.getAvailableStock() + 1));
        stock.setLockedStock(Math.max(0, stock.getLockedStock() - 1));
        stockMapper.updateById(stock);
        sync(carId, stock.getAvailableStock());
    }

    private CarStock dbStock(Long carId) {
        CarStock stock = stockMapper.selectOne(new LambdaQueryWrapper<CarStock>().eq(CarStock::getCarId, carId));
        if (stock == null) {
            throw new BusinessException("车辆库存不存在");
        }
        return stock;
    }

    private String key(Long carId) {
        return STOCK_KEY_PREFIX + carId;
    }
}

