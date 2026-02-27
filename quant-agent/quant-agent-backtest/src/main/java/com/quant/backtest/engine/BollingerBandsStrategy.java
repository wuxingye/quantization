package com.quant.backtest.engine;

import com.quant.backtest.engine.BacktestContext;
import com.quant.backtest.engine.Strategy;
import com.quant.backtest.engine.TradeSignal;
import com.quant.market.entity.StockDaily;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Data
public class BollingerBandsStrategy implements Strategy {

    private String name = "布林带策略";
    private String description = "价格触及下轨买入，触及上轨卖出";
    private int period = 20;
    private BigDecimal stdDevMultiplier = new BigDecimal("2");
    private List<StockDaily> historyData;

    @Override
    public void init() {
    }

    @Override
    public TradeSignal analyze(StockDaily daily, BacktestContext context) {
        if (historyData == null || historyData.size() < period) {
            return null;
        }

        int index = -1;
        for (int i = 0; i < historyData.size(); i++) {
            if (historyData.get(i).getTradeDate().equals(daily.getTradeDate())) {
                index = i;
                break;
            }
        }

        if (index < period) {
            return null;
        }

        BollingerBands bands = calculateBollingerBands(index);
        BigDecimal price = daily.getClosePrice();

        boolean hasPosition = context.getCurrentPosition().compareTo(BigDecimal.ZERO) > 0;

        if (price.compareTo(bands.lowerBand) <= 0) {
            if (!hasPosition) {
                int quantity = calculateQuantity(context.getCurrentCash(), price);
                if (quantity > 0) {
                    return TradeSignal.buy(daily.getStockCode(), daily.getTradeDate(),
                            price, quantity, "价格触及布林带下轨");
                }
            }
        } else if (price.compareTo(bands.upperBand) >= 0) {
            if (hasPosition) {
                int quantity = context.getCurrentPosition().intValue();
                return TradeSignal.sell(daily.getStockCode(), daily.getTradeDate(),
                        price, quantity, "价格触及布林带上轨");
            }
        }

        return null;
    }

    private BollingerBands calculateBollingerBands(int endIndex) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = endIndex - period + 1; i <= endIndex; i++) {
            sum = sum.add(historyData.get(i).getClosePrice());
        }
        BigDecimal middleBand = sum.divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);

        BigDecimal sumSquares = BigDecimal.ZERO;
        for (int i = endIndex - period + 1; i <= endIndex; i++) {
            BigDecimal diff = historyData.get(i).getClosePrice().subtract(middleBand);
            sumSquares = sumSquares.add(diff.multiply(diff));
        }
        BigDecimal variance = sumSquares.divide(BigDecimal.valueOf(period), 6, RoundingMode.HALF_UP);
        BigDecimal stdDev = BigDecimal.valueOf(Math.sqrt(variance.doubleValue()));

        BollingerBands bands = new BollingerBands();
        bands.middleBand = middleBand;
        bands.upperBand = middleBand.add(stdDev.multiply(stdDevMultiplier));
        bands.lowerBand = middleBand.subtract(stdDev.multiply(stdDevMultiplier));
        return bands;
    }

    private int calculateQuantity(BigDecimal cash, BigDecimal price) {
        BigDecimal available = cash.multiply(BigDecimal.valueOf(0.95));
        int quantity = available.divide(price, 0, RoundingMode.DOWN).intValue();
        return (quantity / 100) * 100;
    }

    @Override
    public void destroy() {
        if (historyData != null) {
            historyData.clear();
        }
    }

    @Data
    private static class BollingerBands {
        private BigDecimal upperBand;
        private BigDecimal middleBand;
        private BigDecimal lowerBand;
    }
}
