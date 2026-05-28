package com.foodmanager.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private Long userId;
    private Long tableId;
    private BigDecimal totalAmount;
    private Integer status;
    private String createTime;
    private String payTime;
    private List<OrderDetailDTO> details;
}
