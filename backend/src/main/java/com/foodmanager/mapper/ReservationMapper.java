package com.foodmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodmanager.model.Reservation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
}
