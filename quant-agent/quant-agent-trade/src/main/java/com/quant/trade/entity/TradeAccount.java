package com.quant.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.quant.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trade_account")
public class TradeAccount extends BaseEntity {

    private String accountName;
    private Integer accountType;
    private BigDecimal initialCapital;
    private BigDecimal availableCash;
    private BigDecimal frozenCash;
    private BigDecimal totalAsset;
    private BigDecimal marketValue;
    private BigDecimal totalProfit;
    private BigDecimal totalProfitPct;
    private Long userId;
    private Integer status;
}
