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
public class DoubleMAStrategy implements Strategy {

    private String name = "双均线策略";
    private String description = "短期均线上穿长期均线买入，下穿卖出";
    private int shortPeriod = 5;
    private int longPeriod = 20;
    private List<StockDaily> historyData;

    @Override
    public void init() {
    }

    @Override
    public TradeSignal analyze(StockDaily daily, BacktestContext context) {
        if (historyData == null || historyData.size() < longPeriod) {
            return null;
        }

        int index = -1;
        for (int i = 0; i < historyData.size(); i++) {
            if (historyData.get(i).getTradeDate().equals(daily.getTradeDate())) {
                index = i;
                break;
            }
        }

        if (index < longPeriod) {
            return null;
        }

        BigDecimal shortMa = calculateMA(index, shortPeriod);
        BigDecimal longMa = calculateMA(index, longPeriod);
        BigDecimal prevShortMa = calculateMA(index - 1, shortPeriod);
        BigDecimal prevLongMa = calculateMA(index - 1, longPeriod);

        boolean hasPosition = context.getCurrentPosition().compareTo(BigDecimal.ZERO) > 0;

        if (prevShortMa.compareTo(prevLongMa) <= 0 && shortMa.compareTo(longMa) > 0) {
            if (!hasPosition) {
                int quantity = calculateQuantity(context.getCurrentCash(), daily.getClosePrice());
                if (quantity > 0) {
                    return TradeSignal.buy(daily.getStockCode(), daily.getTradeDate(), 
                            daily.getClosePrice(), quantity, "短期均线上穿长期均线");
                }
            }
        } else if (prevShortMa.compareTo(prevLongMa) >= 0 && shortMa.compareTo(longMa) < 0) {
            if (hasPosition) {
                int quantity = context.getCurrentPosition().intValue();
                return TradeSignal.sell(daily.getStockCode(), daily.getTradeDate(),
                        daily.getClosePrice(), quantity, "短期均线下穿长期均线");
            }
        }

        return null;
    }

    private BigDecimal calculateMA(int endIndex, int period) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = endIndex - period + 1; i <= endIndex; i++) {
            sum = sum.add(historyData.get(i).getClosePrice());
        }
        return sum.divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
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
}
