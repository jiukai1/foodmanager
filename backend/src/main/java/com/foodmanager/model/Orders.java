package com.foodmanager.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Orders {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long tableId;
    private BigDecimal totalAmount;
    /**
     * 状态（0:待支付 1:待制作 2:制作中 3:已出餐 4:已完成 5:已取消）
     */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
}
