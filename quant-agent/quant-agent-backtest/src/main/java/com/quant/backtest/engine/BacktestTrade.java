package com.quant.backtest.engine;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BacktestTrade {

    private String stockCode;
    private LocalDate tradeDate;
    private Integer direction;
    private BigDecimal tradePrice;
    private Integer tradeQty;
    private BigDecimal tradeAmt;
    private BigDecimal profitLoss;
    private String reason;
}
