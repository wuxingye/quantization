package com.quant.backtest.report;

import com.quant.backtest.engine.BacktestTrade;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class BacktestReport {

    private Long strategyId;
    private String stockCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal initialCapital;
    private BigDecimal finalCapital;
    private BigDecimal totalReturn;
    private BigDecimal annualizedReturn;
    private BigDecimal maxDrawdown;
    private BigDecimal sharpeRatio;
    private BigDecimal winRate;
    private BigDecimal profitLossRatio;
    private Integer tradeCount;
    private List<BacktestTrade> trades;
    private List<BigDecimal> equityCurve;
    private List<LocalDate> dates;
    private byte[] equityCurveImage;
}
