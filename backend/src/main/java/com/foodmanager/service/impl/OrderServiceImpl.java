package com.foodmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.dto.OrderDTO;
import com.foodmanager.dto.OrderDetailDTO;
import com.foodmanager.mapper.*;
import com.foodmanager.model.*;
import com.foodmanager.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartMapper cartMapper;
    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final DishMapper dishMapper;
    private final DiningTableMapper diningTableMapper;

    @Override
    public void addToCart(Long userId, Long dishId, Integer quantity) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("dish_id", dishId);
        Cart existCart = cartMapper.selectOne(queryWrapper);

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + quantity);
            cartMapper.updateById(existCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setDishId(dishId);
            cart.setQuantity(quantity);
            cartMapper.insert(cart);
        }
    }

    @Override
    public List<Cart> getCart(Long userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return cartMapper.selectList(queryWrapper);
    }

    @Override
    public void updateCart(Long cartId, Integer quantity) {
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
    }

    @Override
    public void removeFromCart(Long cartId) {
        cartMapper.deleteById(cartId);
    }

    @Override
    public void clearCart(Long userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        cartMapper.delete(queryWrapper);
    }

    @Override
    @Transactional
    public Long submitOrder(Long userId, Long tableId) {
        List<Cart> cartList = getCart(userId);
        if (cartList.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            Dish dish = dishMapper.selectById(cart.getDishId());
            if (dish != null) {
                totalAmount = totalAmount.add(dish.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            }
        }

        Orders order = new Orders();
        order.setUserId(userId);
        order.setTableId(tableId);
        order.setTotalAmount(totalAmount);
        order.setStatus(0); // 待支付
        order.setCreateTime(LocalDateTime.now());
        ordersMapper.insert(order);

        for (Cart cart : cartList) {
            Dish dish = dishMapper.selectById(cart.getDishId());
            if (dish != null) {
                OrderDetail detail = new OrderDetail();
                detail.setOrderId(order.getId());
                detail.setDishId(cart.getDishId());
                detail.setQuantity(cart.getQuantity());
                detail.setPrice(dish.getPrice());
                orderDetailMapper.insert(detail);
            }
        }

        clearCart(userId);

        // 下单后将餐桌状态更新为占用
        if (tableId != null) {
            DiningTable table = diningTableMapper.selectById(tableId);
            if (table != null) {
                table.setStatus(1);
                diningTableMapper.updateById(table);
            }
        }

        return order.getId();
    }

    @Override
    public void payOrder(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(1); // 待制作
            order.setPayTime(LocalDateTime.now());
            ordersMapper.updateById(order);

            QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("order_id", orderId);
            List<OrderDetail> details = orderDetailMapper.selectList(queryWrapper);
            for (OrderDetail detail : details) {
                Dish dish = dishMapper.selectById(detail.getDishId());
                if (dish != null) {
                    dish.setSales(dish.getSales() + detail.getQuantity());
                    dishMapper.updateById(dish);
                }
            }
        }
    }

    @Override
    public Page<OrderDTO> getOrderPage(int pageNum, int pageSize) {
        Page<Orders> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        Page<Orders> ordersPage = ordersMapper.selectPage(page, queryWrapper);
        return convertToOrderDTOPage(ordersPage);
    }

    @Override
    public Page<OrderDTO> getUserOrders(Long userId, int pageNum, int pageSize) {
        Page<Orders> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        Page<Orders> ordersPage = ordersMapper.selectPage(page, queryWrapper);
        return convertToOrderDTOPage(ordersPage);
    }

    @Override
    public void updateOrderStatus(Long orderId, Integer status) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) return;
        order.setStatus(status);
        // 当订单变为待制作状态且未设置支付时间时，自动设置支付时间
        if (status == 1 && order.getPayTime() == null) {
            order.setPayTime(LocalDateTime.now());
        }
        ordersMapper.updateById(order);

        // 订单完成(3)或已取消(4)时，将餐桌状态改回空闲
        if ((status == 3 || status == 4) && order.getTableId() != null) {
            DiningTable table = diningTableMapper.selectById(order.getTableId());
            if (table != null) {
                table.setStatus(0);
                diningTableMapper.updateById(table);
            }
        }
    }

    @Override
    public OrderDTO getOrderDetail(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            return null;
        }

        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setTableId(order.getTableId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setCreateTime(order.getCreateTime() != null ? order.getCreateTime().toString() : null);
        dto.setPayTime(order.getPayTime() != null ? order.getPayTime().toString() : null);

        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", orderId);
        List<OrderDetail> details = orderDetailMapper.selectList(detailQuery);
        List<OrderDetailDTO> detailDTOs = details.stream().map(detail -> {
            OrderDetailDTO detailDTO = new OrderDetailDTO();
            detailDTO.setId(detail.getId());
            detailDTO.setOrderId(detail.getOrderId());
            detailDTO.setDishId(detail.getDishId());
            detailDTO.setQuantity(detail.getQuantity());
            detailDTO.setPrice(detail.getPrice());

            Dish dish = dishMapper.selectById(detail.getDishId());
            if (dish != null) {
                detailDTO.setDishName(dish.getName());
            }
            return detailDTO;
        }).collect(Collectors.toList());
        dto.setDetails(detailDTOs);

        return dto;
    }

    private Page<OrderDTO> convertToOrderDTOPage(Page<Orders> ordersPage) {
        Page<OrderDTO> dtoPage = new Page<>(ordersPage.getCurrent(), ordersPage.getSize());
        dtoPage.setTotal(ordersPage.getTotal());
        dtoPage.setRecords(ordersPage.getRecords().stream().map(order -> {
            OrderDTO dto = new OrderDTO();
            dto.setId(order.getId());
            dto.setUserId(order.getUserId());
            dto.setTableId(order.getTableId());
            dto.setTotalAmount(order.getTotalAmount());
            dto.setStatus(order.getStatus());
            dto.setCreateTime(order.getCreateTime() != null ? order.getCreateTime().toString() : null);
            dto.setPayTime(order.getPayTime() != null ? order.getPayTime().toString() : null);
            return dto;
        }).collect(Collectors.toList()));
        return dtoPage;
    }
}
