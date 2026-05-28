package com.foodmanager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.common.Result;
import com.foodmanager.dto.OrderDTO;
import com.foodmanager.model.Cart;
import com.foodmanager.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/cart/add")
    public Result<String> addToCart(@RequestBody Map<String, Object> params) {
        Long userId = Long.parseLong(params.get("userId").toString());
        Long dishId = Long.parseLong(params.get("dishId").toString());
        Integer quantity = Integer.parseInt(params.get("quantity").toString());
        orderService.addToCart(userId, dishId, quantity);
        return Result.success("添加到购物车成功");
    }

    @GetMapping("/cart/{userId}")
    public Result<List<Cart>> getCart(@PathVariable Long userId) {
        List<Cart> cart = orderService.getCart(userId);
        return Result.success(cart);
    }

    @PutMapping("/cart/update")
    public Result<String> updateCart(@RequestBody Map<String, Object> params) {
        Long cartId = Long.parseLong(params.get("cartId").toString());
        Integer quantity = Integer.parseInt(params.get("quantity").toString());
        orderService.updateCart(cartId, quantity);
        return Result.success("购物车更新成功");
    }

    @DeleteMapping("/cart/{cartId}")
    public Result<String> removeFromCart(@PathVariable Long cartId) {
        orderService.removeFromCart(cartId);
        return Result.success("从购物车移除成功");
    }

    @PostMapping("/submit")
    public Result<Long> submitOrder(@RequestBody Map<String, Object> params) {
        Long userId = Long.parseLong(params.get("userId").toString());
        Long tableId = Long.parseLong(params.get("tableId").toString());
        Long orderId = orderService.submitOrder(userId, tableId);
        return Result.success(orderId);
    }

    @PostMapping("/pay/{orderId}")
    public Result<String> payOrder(@PathVariable Long orderId) {
        orderService.payOrder(orderId);
        return Result.success("支付成功");
    }

    @GetMapping("/page")
    public Result<Page<OrderDTO>> getOrderPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<OrderDTO> page = orderService.getOrderPage(pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/user/{userId}")
    public Result<Page<OrderDTO>> getUserOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<OrderDTO> page = orderService.getUserOrders(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @PutMapping("/status/{orderId}/{status}")
    public Result<String> updateOrderStatus(@PathVariable Long orderId, @PathVariable Integer status) {
        orderService.updateOrderStatus(orderId, status);
        return Result.success("订单状态更新成功");
    }

    @GetMapping("/{orderId}")
    public Result<OrderDTO> getOrderDetail(@PathVariable Long orderId) {
        OrderDTO order = orderService.getOrderDetail(orderId);
        return Result.success(order);
    }
}
