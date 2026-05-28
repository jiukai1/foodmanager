package com.foodmanager.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DishDTO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String image;
    private String description;
    private Integer status;
}
