package com.quant.backtest.engine;

import com.quant.market.entity.StockDaily;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Data
public class MACDStrategy implements Strategy {

    private String name = "MACD策略";
    private String description = "MACD金叉买入，死叉卖出";
    private int shortPeriod = 12;
    private int longPeriod = 26;
    private int signalPeriod = 9;
    private List<StockDaily> historyData;

    @Override
    public void init() {
    }

    @Override
    public TradeSignal analyze(StockDaily daily, BacktestContext context) {
        if (historyData == null || historyData.size() < longPeriod + signalPeriod) {
            return null;
        }

        int index = -1;
        for (int i = 0; i < historyData.size(); i++) {
            if (historyData.get(i).getTradeDate().equals(daily.getTradeDate())) {
                index = i;
                break;
            }
        }

        if (index < longPeriod + signalPeriod) {
            return null;
        }

        MACDResult macd = calculateMACD(index);
        MACDResult prevMacd = calculateMACD(index - 1);

        boolean hasPosition = context.getCurrentPosition().compareTo(BigDecimal.ZERO) > 0;

        if (prevMacd.histogram.compareTo(BigDecimal.ZERO) <= 0 && macd.histogram.compareTo(BigDecimal.ZERO) > 0) {
            if (!hasPosition) {
                int quantity = calculateQuantity(context.getCurrentCash(), daily.getClosePrice());
                if (quantity > 0) {
                    return TradeSignal.buy(daily.getStockCode(), daily.getTradeDate(),
                            daily.getClosePrice(), quantity, "MACD金叉");
                }
            }
        } else if (prevMacd.histogram.compareTo(BigDecimal.ZERO) >= 0 && macd.histogram.compareTo(BigDecimal.ZERO) < 0) {
            if (hasPosition) {
                int quantity = context.getCurrentPosition().intValue();
                return TradeSignal.sell(daily.getStockCode(), daily.getTradeDate(),
                        daily.getClosePrice(), quantity, "MACD死叉");
            }
        }

        return null;
    }

    private MACDResult calculateMACD(int endIndex) {
        BigDecimal shortEma = calculateEMA(endIndex, shortPeriod);
        BigDecimal longEma = calculateEMA(endIndex, longPeriod);
        BigDecimal dif = shortEma.subtract(longEma);

        List<BigDecimal> difList = new ArrayList<>();
        for (int i = endIndex - signalPeriod + 1; i <= endIndex; i++) {
            BigDecimal s = calculateEMA(i, shortPeriod);
            BigDecimal l = calculateEMA(i, longPeriod);
            difList.add(s.subtract(l));
        }

        BigDecimal dea = calculateEMA(difList, signalPeriod);
        BigDecimal histogram = dif.subtract(dea).multiply(BigDecimal.valueOf(2));

        MACDResult result = new MACDResult();
        result.dif = dif;
        result.dea = dea;
        result.histogram = histogram;
        return result;
    }

    private BigDecimal calculateEMA(int endIndex, int period) {
        BigDecimal multiplier = BigDecimal.valueOf(2)
                .divide(BigDecimal.valueOf(period + 1), 6, RoundingMode.HALF_UP);
        
        BigDecimal ema = historyData.get(endIndex - period + 1).getClosePrice();
        for (int i = endIndex - period + 2; i <= endIndex; i++) {
            BigDecimal close = historyData.get(i).getClosePrice();
            ema = close.multiply(multiplier).add(ema.multiply(BigDecimal.ONE.subtract(multiplier)));
        }
        return ema;
    }

    private BigDecimal calculateEMA(List<BigDecimal> values, int period) {
        BigDecimal multiplier = BigDecimal.valueOf(2)
                .divide(BigDecimal.valueOf(period + 1), 6, RoundingMode.HALF_UP);
        
        BigDecimal ema = values.get(0);
        for (int i = 1; i < values.size(); i++) {
            ema = values.get(i).multiply(multiplier).add(ema.multiply(BigDecimal.ONE.subtract(multiplier)));
        }
        return ema;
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
    private static class MACDResult {
        private BigDecimal dif;
        private BigDecimal dea;
        private BigDecimal histogram;
    }
}
