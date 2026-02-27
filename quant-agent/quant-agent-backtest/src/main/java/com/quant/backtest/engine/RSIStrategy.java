package com.quant.backtest.engine;

import com.quant.market.entity.StockDaily;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Data
public class RSIStrategy implements Strategy {

    private String name = "RSI策略";
    private String description = "RSI超卖买入，超买卖出";
    private int period = 14;
    private BigDecimal oversoldThreshold = new BigDecimal("30");
    private BigDecimal overboughtThreshold = new BigDecimal("70");
    private List<StockDaily> historyData;

    @Override
    public void init() {
    }

    @Override
    public TradeSignal analyze(StockDaily daily, BacktestContext context) {
        if (historyData == null || historyData.size() < period + 1) {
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

        BigDecimal rsi = calculateRSI(index);
        BigDecimal prevRsi = calculateRSI(index - 1);

        boolean hasPosition = context.getCurrentPosition().compareTo(BigDecimal.ZERO) > 0;

        if (prevRsi.compareTo(oversoldThreshold) <= 0 && rsi.compareTo(oversoldThreshold) > 0) {
            if (!hasPosition) {
                int quantity = calculateQuantity(context.getCurrentCash(), daily.getClosePrice());
                if (quantity > 0) {
                    return TradeSignal.buy(daily.getStockCode(), daily.getTradeDate(),
                            daily.getClosePrice(), quantity, "RSI超卖反弹");
                }
            }
        } else if (prevRsi.compareTo(overboughtThreshold) >= 0 && rsi.compareTo(overboughtThreshold) < 0) {
            if (hasPosition) {
                int quantity = context.getCurrentPosition().intValue();
                return TradeSignal.sell(daily.getStockCode(), daily.getTradeDate(),
                        daily.getClosePrice(), quantity, "RSI超买回落");
            }
        }

        return null;
    }

    private BigDecimal calculateRSI(int endIndex) {
        BigDecimal gainSum = BigDecimal.ZERO;
        BigDecimal lossSum = BigDecimal.ZERO;

        for (int i = endIndex - period + 1; i <= endIndex; i++) {
            BigDecimal change = historyData.get(i).getClosePrice()
                    .subtract(historyData.get(i - 1).getClosePrice());
            if (change.compareTo(BigDecimal.ZERO) > 0) {
                gainSum = gainSum.add(change);
            } else {
                lossSum = lossSum.add(change.abs());
            }
        }

        BigDecimal avgGain = gainSum.divide(BigDecimal.valueOf(period), 6, RoundingMode.HALF_UP);
        BigDecimal avgLoss = lossSum.divide(BigDecimal.valueOf(period), 6, RoundingMode.HALF_UP);

        if (avgLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(100);
        }

        BigDecimal rs = avgGain.divide(avgLoss, 6, RoundingMode.HALF_UP);
        BigDecimal rsi = BigDecimal.valueOf(100)
                .subtract(BigDecimal.valueOf(100).divide(BigDecimal.ONE.add(rs), 2, RoundingMode.HALF_UP));

        return rsi;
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
