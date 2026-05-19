package com.smartrentcar.dto.store;

import com.smartrentcar.domain.entity.Store;
import com.smartrentcar.domain.entity.StoreService;

import java.util.List;

public record StoreView(
        Long id,
        Long merchantId,
        String name,
        String city,
        String address,
        String phone,
        List<StoreService> services
) {
    public static StoreView from(Store store, List<StoreService> services) {
        return new StoreView(
                store.getId(),
                store.getMerchantId(),
                store.getName(),
                store.getCity(),
                store.getAddress(),
                store.getPhone(),
                services
        );
    }
}

