package com.foodmanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.model.DiningTable;
import com.foodmanager.model.Reservation;

import java.util.List;

public interface DiningTableService {
    /**
     * 获取所有餐桌
     */
    List<DiningTable> getAllTables();

    /**
     * 新增餐桌
     */
    void addTable(DiningTable table);

    /**
     * 修改餐桌
     */
    void updateTable(DiningTable table);

    /**
     * 删除餐桌
     */
    void deleteTable(Long id);

    /**
     * 根据ID获取餐桌
     */
    DiningTable getTableById(Long id);

    /**
     * 创建预订
     */
    void createReservation(Reservation reservation);

    /**
     * 分页查询预订
     */
    Page<Reservation> getReservationPage(int pageNum, int pageSize);

    /**
     * 更新预订状态
     */
    void updateReservationStatus(Long id, Integer status);

    /**
     * 获取用户的预订记录
     */
    Page<Reservation> getUserReservations(Long userId, int pageNum, int pageSize);
}
