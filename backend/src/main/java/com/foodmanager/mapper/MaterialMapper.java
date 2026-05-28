package com.foodmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodmanager.model.Material;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MaterialMapper extends BaseMapper<Material> {
}
