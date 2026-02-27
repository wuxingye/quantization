package com.quant.market.client;

import com.quant.market.entity.StockDaily;
import com.quant.market.entity.StockInfo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DataAdapter {

    BigDecimal getRealtimePrice(String stockCode);

    List<StockDaily> getDailyKline(String stockCode, LocalDate startDate, LocalDate endDate);

    List<StockInfo> getStockList(String market);
}
