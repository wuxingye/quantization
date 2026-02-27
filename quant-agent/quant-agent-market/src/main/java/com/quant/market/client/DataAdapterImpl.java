package com.quant.market.client;

import com.quant.market.entity.StockDaily;
import com.quant.market.entity.StockInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataAdapterImpl implements DataAdapter {

    private final EastMoneyClient eastMoneyClient;
    private final SinaFinanceClient sinaFinanceClient;

    @Override
    public BigDecimal getRealtimePrice(String stockCode) {
        BigDecimal price = eastMoneyClient.getRealtimePrice(stockCode);
        if (price == null) {
            log.info("东方财富实时价格获取失败，尝试使用新浪财经数据源");
            price = sinaFinanceClient.getRealtimePrice(stockCode);
        }
        return price;
    }

    @Override
    public List<StockDaily> getDailyKline(String stockCode, LocalDate startDate, LocalDate endDate) {
        List<StockDaily> result = eastMoneyClient.getDailyKline(stockCode, startDate, endDate);
        if (result.isEmpty()) {
            log.info("东方财富数据为空，尝试使用新浪财经数据源");
            result = sinaFinanceClient.getHistoryData(stockCode, startDate, endDate);
        }
        return result;
    }

    @Override
    public List<StockInfo> getStockList(String market) {
        return eastMoneyClient.getStockList(market);
    }
}
