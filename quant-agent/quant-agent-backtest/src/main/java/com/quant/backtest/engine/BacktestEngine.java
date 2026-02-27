package com.quant.backtest.engine;

import com.quant.backtest.calculator.PerformanceCalculator;
import com.quant.backtest.chart.EquityCurveChart;
import com.quant.backtest.report.BacktestReport;
import com.quant.market.entity.StockDaily;
import com.quant.market.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BacktestEngine {

    private final MarketDataService marketDataService;
    private final PerformanceCalculator performanceCalculator;
    private final EquityCurveChart equityCurveChart;

    public BacktestReport runBacktest(Long strategyId, String stockCode, 
            LocalDate startDate, LocalDate endDate, BigDecimal initialCapital) {
        
        log.info("开始回测: stockCode={}, startDate={}, endDate={}, initialCapital={}", 
                stockCode, startDate, endDate, initialCapital);

        BacktestContext context = new BacktestContext();
        context.setStrategyId(strategyId);
        context.setStockCode(stockCode);
        context.setStartDate(startDate);
        context.setEndDate(endDate);
        context.setInitialCapital(initialCapital);
        context.setCurrentCash(initialCapital);
        context.setCurrentPosition(BigDecimal.ZERO);
        context.setTotalAsset(initialCapital);
        context.setMaxAsset(initialCapital);
        context.setMaxDrawdown(BigDecimal.ZERO);
        context.setTradeCount(0);
        context.setWinCount(0);
        context.setTotalProfit(BigDecimal.ZERO);
        context.setTotalLoss(BigDecimal.ZERO);
        context.setStartTime(LocalDateTime.now());

        Strategy strategy = createStrategy(strategyId);
        strategy.init();

        List<StockDaily> dailyList = marketDataService.getDailyKline(stockCode, startDate, endDate);
        if (dailyList == null || dailyList.isEmpty()) {
            log.warn("没有找到历史数据: stockCode={}", stockCode);
            return null;
        }

        if (strategy instanceof DoubleMAStrategy) {
            ((DoubleMAStrategy) strategy).setHistoryData(dailyList);
        }

        List<BigDecimal> equityCurve = new ArrayList<>();
        List<LocalDate> dates = new ArrayList<>();
        List<BacktestTrade> trades = new ArrayList<>();
        BigDecimal buyPrice = BigDecimal.ZERO;

        for (StockDaily daily : dailyList) {
            context.setCurrentPrice(daily.getClosePrice());
            
            if (context.getCurrentPosition().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal positionValue = context.getCurrentPosition().multiply(daily.getClosePrice());
                context.setTotalAsset(context.getCurrentCash().add(positionValue));
            }

            if (context.getTotalAsset().compareTo(context.getMaxAsset()) > 0) {
                context.setMaxAsset(context.getTotalAsset());
            }

            BigDecimal drawdown = context.getMaxAsset().subtract(context.getTotalAsset())
                    .divide(context.getMaxAsset(), 6, RoundingMode.HALF_UP);
            if (drawdown.compareTo(context.getMaxDrawdown()) > 0) {
                context.setMaxDrawdown(drawdown);
            }

            equityCurve.add(context.getTotalAsset());
            dates.add(daily.getTradeDate());

            TradeSignal signal = strategy.analyze(daily, context);
            if (signal != null) {
                BacktestTrade trade = executeTrade(signal, context);
                if (trade != null) {
                    trades.add(trade);
                    context.setTradeCount(context.getTradeCount() + 1);
                    
                    if (signal.getDirection() == 2 && buyPrice.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal profit = daily.getClosePrice().subtract(buyPrice)
                                .multiply(BigDecimal.valueOf(signal.getQuantity()));
                        if (profit.compareTo(BigDecimal.ZERO) > 0) {
                            context.setWinCount(context.getWinCount() + 1);
                            context.setTotalProfit(context.getTotalProfit().add(profit));
                        } else {
                            context.setTotalLoss(context.getTotalLoss().add(profit.abs()));
                        }
                        buyPrice = BigDecimal.ZERO;
                    } else if (signal.getDirection() == 1) {
                        buyPrice = daily.getClosePrice();
                    }
                }
            }
        }

        strategy.destroy();
        context.setEndTime(LocalDateTime.now());

        BacktestReport report = new BacktestReport();
        report.setStrategyId(strategyId);
        report.setStockCode(stockCode);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setInitialCapital(initialCapital);
        report.setFinalCapital(context.getTotalAsset());
        report.setTotalReturn(calculateReturn(initialCapital, context.getTotalAsset()));
        report.setAnnualizedReturn(calculateAnnualizedReturn(startDate, endDate, report.getTotalReturn()));
        report.setMaxDrawdown(context.getMaxDrawdown());
        report.setTradeCount(context.getTradeCount());
        report.setWinRate(calculateWinRate(context.getTradeCount(), context.getWinCount()));
        report.setProfitLossRatio(calculateProfitLossRatio(context.getTotalProfit(), context.getTotalLoss()));
        report.setTrades(trades);
        report.setEquityCurve(equityCurve);
        report.setDates(dates);

        try {
            byte[] chartImage = equityCurveChart.generateChart(dates, equityCurve, "策略收益曲线");
            report.setEquityCurveImage(chartImage);
        } catch (Exception e) {
            log.error("生成收益曲线图失败", e);
        }

        log.info("回测完成: totalReturn={}%, maxDrawdown={}%, tradeCount={}", 
                report.getTotalReturn(), report.getMaxDrawdown(), report.getTradeCount());

        return report;
    }

    private Strategy createStrategy(Long strategyId) {
        return new DoubleMAStrategy();
    }

    private BacktestTrade executeTrade(TradeSignal signal, BacktestContext context) {
        BacktestTrade trade = new BacktestTrade();
        trade.setStockCode(signal.getStockCode());
        trade.setTradeDate(signal.getTradeDate());
        trade.setDirection(signal.getDirection());
        trade.setTradePrice(signal.getPrice());
        trade.setTradeQty(signal.getQuantity());
        trade.setReason(signal.getReason());

        BigDecimal tradeAmount = signal.getPrice().multiply(BigDecimal.valueOf(signal.getQuantity()));

        if (signal.getDirection() == 1) {
            if (context.getCurrentCash().compareTo(tradeAmount) >= 0) {
                context.setCurrentCash(context.getCurrentCash().subtract(tradeAmount));
                context.setCurrentPosition(BigDecimal.valueOf(signal.getQuantity()));
                trade.setTradeAmt(tradeAmount);
                return trade;
            }
        } else if (signal.getDirection() == 2) {
            if (context.getCurrentPosition().compareTo(BigDecimal.valueOf(signal.getQuantity())) >= 0) {
                BigDecimal sellAmount = signal.getPrice().multiply(BigDecimal.valueOf(signal.getQuantity()));
                context.setCurrentCash(context.getCurrentCash().add(sellAmount));
                context.setCurrentPosition(BigDecimal.ZERO);
                trade.setTradeAmt(sellAmount);
                return trade;
            }
        }

        return null;
    }

    private BigDecimal calculateReturn(BigDecimal initial, BigDecimal final_) {
        return final_.subtract(initial).divide(initial, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    private BigDecimal calculateAnnualizedReturn(LocalDate start, LocalDate end, BigDecimal totalReturn) {
        long days = java.time.temporal.ChronoUnit.DAYS.between(start, end);
        if (days <= 0) {
            return BigDecimal.ZERO;
        }
        double years = days / 365.0;
        double annualized = Math.pow(1 + totalReturn.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP).doubleValue(), 
                1.0 / years) - 1;
        return BigDecimal.valueOf(annualized * 100);
    }

    private BigDecimal calculateWinRate(int tradeCount, int winCount) {
        if (tradeCount == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(winCount).divide(BigDecimal.valueOf(tradeCount), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    private BigDecimal calculateProfitLossRatio(BigDecimal totalProfit, BigDecimal totalLoss) {
        if (totalLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalProfit.divide(totalLoss, 4, RoundingMode.HALF_UP);
    }
}
