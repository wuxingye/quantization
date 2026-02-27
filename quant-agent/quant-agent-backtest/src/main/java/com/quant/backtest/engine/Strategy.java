package com.quant.backtest.engine;

import com.quant.backtest.engine.TradeSignal;
import com.quant.market.entity.StockDaily;

import java.util.List;

public interface Strategy {

    String getName();

    String getDescription();

    void init();

    TradeSignal analyze(StockDaily daily, BacktestContext context);

    void destroy();
}
