package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;
    private String name;
    private String subtitle;
    private String description;
    private String icon;
    private String status;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}

