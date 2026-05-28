package com.foodmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodmanager.model.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderDetailMapper extends BaseMapper<OrderDetail> {
}
