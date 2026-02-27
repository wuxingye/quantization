package com.quant.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.quant.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trade_position")
public class TradePosition extends BaseEntity {

    private Long accountId;
    private String stockCode;
    private String stockName;
    private Integer totalQty;
    private Integer availableQty;
    private BigDecimal costPrice;
    private BigDecimal currentPrice;
    private BigDecimal marketValue;
    private BigDecimal profitLoss;
    private BigDecimal profitLossPct;
    private Long userId;
}
