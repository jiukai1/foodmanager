package com.foodmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodmanager.model.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}
