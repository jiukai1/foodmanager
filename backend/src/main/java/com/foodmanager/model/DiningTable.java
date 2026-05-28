package com.foodmanager.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dining_table")
public class DiningTable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String tableNumber;
    private Integer capacity;
    /**
     * 餐桌状态（0:空闲 1:占用 2:预订）
     */
    private Integer status;
}
