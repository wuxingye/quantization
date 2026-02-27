package com.quant.market.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.quant.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_daily")
public class StockDaily extends BaseEntity {

    private String stockCode;
    private LocalDate tradeDate;
    private BigDecimal openPrice;
    private BigDecimal highPrice;
    private BigDecimal lowPrice;
    private BigDecimal closePrice;
    private BigDecimal preClose;
    private BigDecimal changePct;
    private BigDecimal changeAmt;
    private BigDecimal volume;
    private BigDecimal amount;
    private BigDecimal turnoverRate;
}
