package com.quant.backtest.engine;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BacktestContext {

    private Long taskId;
    private Long strategyId;
    private String stockCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal initialCapital;
    private BigDecimal currentCash;
    private BigDecimal currentPosition;
    private BigDecimal currentPrice;
    private BigDecimal totalAsset;
    private BigDecimal maxAsset;
    private BigDecimal maxDrawdown;
    private int tradeCount;
    private int winCount;
    private BigDecimal totalProfit;
    private BigDecimal totalLoss;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
