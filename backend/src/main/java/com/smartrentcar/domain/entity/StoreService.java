package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class StoreService {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long storeId;
    private String serviceType;
    private String businessHours;
    private Boolean selfService;
    private String description;
}

