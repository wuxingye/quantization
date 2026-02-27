package com.quant.market.service;

import com.quant.market.entity.StockDaily;
import com.quant.market.entity.StockInfo;

import java.time.LocalDate;
import java.util.List;

public interface MarketDataService {

    void syncStockList(String market);

    void syncDailyKline(String stockCode, LocalDate startDate, LocalDate endDate);

    List<StockInfo> getStockList(String market, String keyword);

    List<StockDaily> getDailyKline(String stockCode, LocalDate startDate, LocalDate endDate);
}
