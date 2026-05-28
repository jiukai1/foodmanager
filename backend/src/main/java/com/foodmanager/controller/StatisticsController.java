package com.foodmanager.controller;

import com.foodmanager.common.Result;
import com.foodmanager.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/revenue")
    public Result<List<Map<String, Object>>> getRevenueStats(
            @RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> stats = statisticsService.getRevenueStats(days);
        return Result.success(stats);
    }

    @GetMapping("/top-dishes")
    public Result<List<Map<String, Object>>> getTopDishes(
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> topDishes = statisticsService.getTopDishes(limit);
        return Result.success(topDishes);
    }
}
