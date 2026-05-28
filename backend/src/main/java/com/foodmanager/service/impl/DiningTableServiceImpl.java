package com.foodmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.mapper.DiningTableMapper;
import com.foodmanager.mapper.ReservationMapper;
import com.foodmanager.model.DiningTable;
import com.foodmanager.model.Reservation;
import com.foodmanager.service.DiningTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DiningTableServiceImpl implements DiningTableService {

    private final DiningTableMapper diningTableMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public List<DiningTable> getAllTables() {
        return diningTableMapper.selectList(null);
    }

    @Override
    public void addTable(DiningTable table) {
        table.setStatus(0);
        diningTableMapper.insert(table);
    }

    @Override
    public void updateTable(DiningTable table) {
        diningTableMapper.updateById(table);
    }

    @Override
    public void deleteTable(Long id) {
        diningTableMapper.deleteById(id);
    }

    @Override
    public DiningTable getTableById(Long id) {
        return diningTableMapper.selectById(id);
    }

    @Override
    public void createReservation(Reservation reservation) {
        reservation.setStatus(0);
        reservation.setCreateTime(LocalDateTime.now());
        reservationMapper.insert(reservation);
        
        // 更新餐桌状态为预订
        DiningTable table = diningTableMapper.selectById(reservation.getTableId());
        if (table != null) {
            table.setStatus(2);
            diningTableMapper.updateById(table);
        }
    }

    @Override
    public Page<Reservation> getReservationPage(int pageNum, int pageSize) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        return reservationMapper.selectPage(page, queryWrapper);
    }

    @Override
    public void updateReservationStatus(Long id, Integer status) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation != null) {
            reservation.setStatus(status);
            reservationMapper.updateById(reservation);
            
            // 如果取消预订，更新餐桌状态为空闲
            if (status == 2) {
                DiningTable table = diningTableMapper.selectById(reservation.getTableId());
                if (table != null) {
                    table.setStatus(0);
                    diningTableMapper.updateById(table);
                }
            }
        }
    }

    @Override
    public Page<Reservation> getUserReservations(Long userId, int pageNum, int pageSize) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        return reservationMapper.selectPage(page, queryWrapper);
    }
}
