package com.smartrentcar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartrentcar.domain.entity.RentOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RentOrderMapper extends BaseMapper<RentOrder> {
}

