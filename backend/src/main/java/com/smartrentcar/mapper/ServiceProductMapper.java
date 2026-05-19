package com.smartrentcar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartrentcar.domain.entity.ServiceProduct;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ServiceProductMapper extends BaseMapper<ServiceProduct> {
}

