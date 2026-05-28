package com.foodmanager.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reservation")
public class Reservation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long tableId;
    private LocalDateTime reserveTime;
    /**
     * 订单状态（0:待确认 1:已确认 2:已取消）
     */
    private Integer status;
    private LocalDateTime createTime;
}
