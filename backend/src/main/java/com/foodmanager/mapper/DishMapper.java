package com.foodmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodmanager.model.Dish;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {
}
