package com.foodmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.foodmanager.mapper.DishMapper;
import com.foodmanager.mapper.OrderDetailMapper;
import com.foodmanager.mapper.OrdersMapper;
import com.foodmanager.model.Dish;
import com.foodmanager.model.OrderDetail;
import com.foodmanager.model.Orders;
import com.foodmanager.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final DishMapper dishMapper;

    @Override
    public List<Map<String, Object>> getRevenueStats(int days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startTime = date.atStartOfDay();
            LocalDateTime endTime = date.atTime(LocalTime.MAX);

            QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
            queryWrapper.ge("pay_time", startTime)
                    .le("pay_time", endTime)
                    .eq("status", 4); // 已完成

            List<Orders> orders = ordersMapper.selectList(queryWrapper);
            BigDecimal totalAmount = orders.stream()
                    .map(Orders::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> data = new HashMap<>();
            data.put("date", date.toString());
            data.put("amount", totalAmount);
            result.add(data);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getTopDishes(int limit) {
        // 获取所有已完成订单的明细
        QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
        List<OrderDetail> details = orderDetailMapper.selectList(queryWrapper);

        // 按菜品ID分组统计销量
        Map<Long, Integer> dishSalesMap = details.stream()
                .collect(Collectors.groupingBy(
                        OrderDetail::getDishId,
                        Collectors.summingInt(OrderDetail::getQuantity)
                ));

        // 转换为排序列表
        List<Map<String, Object>> result = dishSalesMap.entrySet().stream()
                .map(entry -> {
                    Dish dish = dishMapper.selectById(entry.getKey());
                    Map<String, Object> data = new HashMap<>();
                    if (dish != null) {
                        data.put("dishId", entry.getKey());
                        data.put("dishName", dish.getName());
                        data.put("salesQuantity", entry.getValue());
                        data.put("price", dish.getPrice());
                    }
                    return data;
                })
                .filter(map -> map.containsKey("dishId"))
                .sorted((a, b) -> ((Integer) b.get("salesQuantity")).compareTo((Integer) a.get("salesQuantity")))
                .limit(limit)
                .collect(Collectors.toList());

        return result;
    }
}
