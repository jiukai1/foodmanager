package com.foodmanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.dto.OrderDTO;
import com.foodmanager.model.Cart;
import com.foodmanager.model.Orders;

import java.util.List;

public interface OrderService {
    /**
     * 添加到购物车
     */
    void addToCart(Long userId, Long dishId, Integer quantity);

    /**
     * 获取购物车
     */
    List<Cart> getCart(Long userId);

    /**
     * 更新购物车商品数量
     */
    void updateCart(Long cartId, Integer quantity);

    /**
     * 删除购物车商品
     */
    void removeFromCart(Long cartId);

    /**
     * 清空购物车
     */
    void clearCart(Long userId);

    /**
     * 提交订单
     */
    Long submitOrder(Long userId, Long tableId);

    /**
     * 支付订单
     */
    void payOrder(Long orderId);

    /**
     * 分页查询订单
     */
    Page<OrderDTO> getOrderPage(int pageNum, int pageSize);

    /**
     * 获取用户订单
     */
    Page<OrderDTO> getUserOrders(Long userId, int pageNum, int pageSize);

    /**
     * 更新订单状态
     */
    void updateOrderStatus(Long orderId, Integer status);

    /**
     * 获取订单详情
     */
    OrderDTO getOrderDetail(Long orderId);
}
