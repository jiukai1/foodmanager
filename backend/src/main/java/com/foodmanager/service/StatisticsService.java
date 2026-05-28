package com.foodmanager.service;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    /**
     * 获取营收统计数据
     */
    List<Map<String, Object>> getRevenueStats(int days);

    /**
     * 获取热销菜品排名
     */
    List<Map<String, Object>> getTopDishes(int limit);
}
