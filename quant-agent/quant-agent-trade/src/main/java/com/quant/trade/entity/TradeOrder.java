package com.quant.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.quant.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trade_order")
public class TradeOrder extends BaseEntity {

    private String orderNo;
    private Long strategyId;
    private String stockCode;
    private String stockName;
    private Integer direction;
    private Integer orderType;
    private BigDecimal orderPrice;
    private Integer orderQty;
    private Integer filledQty;
    private BigDecimal filledPrice;
    private BigDecimal filledAmt;
    private BigDecimal commission;
    private Integer status;
    private LocalDateTime orderTime;
    private LocalDateTime filledTime;
    private Long userId;
    private Long accountId;
    private String remark;
}
