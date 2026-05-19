package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.entity.Store;
import com.smartrentcar.domain.entity.StoreService;
import com.smartrentcar.dto.store.StoreView;
import com.smartrentcar.mapper.StoreMapper;
import com.smartrentcar.mapper.StoreServiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreQueryService {
    private final StoreMapper storeMapper;
    private final StoreServiceMapper storeServiceMapper;

    public List<StoreView> list(String city) {
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<Store>();
        if (StringUtils.hasText(city)) {
            wrapper.eq(Store::getCity, city);
        }
        return storeMapper.selectList(wrapper).stream()
                .sorted(Comparator.comparing(Store::getCity).thenComparing(Store::getId))
                .map(this::toView)
                .toList();
    }

    public StoreView detail(Long id) {
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new BusinessException("门店不存在");
        }
        return toView(store);
    }

    private StoreView toView(Store store) {
        List<StoreService> services = storeServiceMapper.selectList(new LambdaQueryWrapper<StoreService>().eq(StoreService::getStoreId, store.getId()));
        return StoreView.from(store, services);
    }
}
