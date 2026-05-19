package com.smartrentcar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartrentcar.domain.entity.CarStock;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CarStockMapper extends BaseMapper<CarStock> {
}

