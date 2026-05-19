package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.Store;
import com.smartrentcar.mapper.MerchantMapper;
import com.smartrentcar.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MerchantService {
    private final MerchantMapper merchantMapper;
    private final StoreMapper storeMapper;

    public Merchant merchantByUserId(Long userId) {
        Merchant merchant = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId));
        if (merchant == null) {
            throw new BusinessException("商家信息不存在");
        }
        return merchant;
    }

    public Store defaultStore(Long merchantId) {
        Store store = storeMapper.selectOne(new LambdaQueryWrapper<Store>().eq(Store::getMerchantId, merchantId).last("limit 1"));
        if (store == null) {
            throw new BusinessException("门店信息不存在");
        }
        return store;
    }
}

