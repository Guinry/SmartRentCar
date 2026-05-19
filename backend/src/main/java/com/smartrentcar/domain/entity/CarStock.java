package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CarStock {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long carId;
    private Integer totalStock;
    private Integer availableStock;
    private Integer lockedStock;
    private LocalDateTime updatedAt;
}

