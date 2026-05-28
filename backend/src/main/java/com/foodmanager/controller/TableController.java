package com.foodmanager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.common.Result;
import com.foodmanager.model.DiningTable;
import com.foodmanager.model.Reservation;
import com.foodmanager.service.DiningTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/table")
@RequiredArgsConstructor
public class TableController {

    private final DiningTableService diningTableService;

    @GetMapping("/list")
    public Result<List<DiningTable>> getTableList() {
        List<DiningTable> tables = diningTableService.getAllTables();
        return Result.success(tables);
    }

    @PostMapping
    public Result<String> addTable(@RequestBody DiningTable table) {
        diningTableService.addTable(table);
        return Result.success("餐桌添加成功");
    }

    @PutMapping
    public Result<String> updateTable(@RequestBody DiningTable table) {
        diningTableService.updateTable(table);
        return Result.success("餐桌更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteTable(@PathVariable Long id) {
        diningTableService.deleteTable(id);
        return Result.success("餐桌删除成功");
    }

    @PostMapping("/reservation/create")
    public Result<String> createReservation(@RequestBody Reservation reservation) {
        diningTableService.createReservation(reservation);
        return Result.success("预订成功");
    }

    @GetMapping("/reservation/page")
    public Result<Page<Reservation>> getReservationPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Reservation> page = diningTableService.getReservationPage(pageNum, pageSize);
        return Result.success(page);
    }

    @PutMapping("/reservation/status/{id}/{status}")
    public Result<String> updateReservationStatus(@PathVariable Long id, @PathVariable Integer status) {
        diningTableService.updateReservationStatus(id, status);
        return Result.success("预订状态更新成功");
    }

    @GetMapping("/reservation/user/{userId}")
    public Result<Page<Reservation>> getUserReservations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Reservation> page = diningTableService.getUserReservations(userId, pageNum, pageSize);
        return Result.success(page);
    }
}
