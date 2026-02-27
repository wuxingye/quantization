package com.quant.backtest.engine;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TradeSignal {

    private String stockCode;
    private LocalDate tradeDate;
    private Integer direction;
    private BigDecimal price;
    private Integer quantity;
    private String reason;

    public static TradeSignal buy(String stockCode, LocalDate date, BigDecimal price, int quantity, String reason) {
        TradeSignal signal = new TradeSignal();
        signal.setStockCode(stockCode);
        signal.setTradeDate(date);
        signal.setDirection(1);
        signal.setPrice(price);
        signal.setQuantity(quantity);
        signal.setReason(reason);
        return signal;
    }

    public static TradeSignal sell(String stockCode, LocalDate date, BigDecimal price, int quantity, String reason) {
        TradeSignal signal = new TradeSignal();
        signal.setStockCode(stockCode);
        signal.setTradeDate(date);
        signal.setDirection(2);
        signal.setPrice(price);
        signal.setQuantity(quantity);
        signal.setReason(reason);
        return signal;
    }
}
