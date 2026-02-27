package com.quant.backtest.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("trade_strategy")
public class TradeStrategy {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String strategyName;
    private String strategyType;
    private String strategyDesc;
    private String params;
    private Integer status;
    private Long userId;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
