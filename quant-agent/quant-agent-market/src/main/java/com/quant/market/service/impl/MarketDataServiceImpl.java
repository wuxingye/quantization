package com.quant.market.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quant.market.client.DataAdapter;
import com.quant.market.entity.StockDaily;
import com.quant.market.entity.StockInfo;
import com.quant.market.mapper.StockDailyMapper;
import com.quant.market.mapper.StockInfoMapper;
import com.quant.market.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MarketDataServiceImpl implements MarketDataService {

    private final DataAdapter dataAdapter;
    private final StockInfoMapper stockInfoMapper;
    private final StockDailyMapper stockDailyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncStockList(String market) {
        List<StockInfo> stockList = dataAdapter.getStockList(market);
        for (StockInfo stock : stockList) {
            StockInfo exist = stockInfoMapper.selectOne(
                    new LambdaQueryWrapper<StockInfo>().eq(StockInfo::getStockCode, stock.getStockCode())
            );
            if (exist == null) {
                stockInfoMapper.insert(stock);
            } else {
                stock.setId(exist.getId());
                stockInfoMapper.updateById(stock);
            }
        }
        log.info("同步股票列表完成: market={}, count={}", market, stockList.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncDailyKline(String stockCode, LocalDate startDate, LocalDate endDate) {
        List<StockDaily> dailyList = dataAdapter.getDailyKline(stockCode, startDate, endDate);
        for (StockDaily daily : dailyList) {
            StockDaily exist = stockDailyMapper.selectOne(
                    new LambdaQueryWrapper<StockDaily>()
                            .eq(StockDaily::getStockCode, daily.getStockCode())
                            .eq(StockDaily::getTradeDate, daily.getTradeDate())
            );
            if (exist == null) {
                stockDailyMapper.insert(daily);
            } else {
                daily.setId(exist.getId());
                stockDailyMapper.updateById(daily);
            }
        }
        log.info("同步日线数据完成: stockCode={}, count={}", stockCode, dailyList.size());
    }

    @Override
    public List<StockInfo> getStockList(String market, String keyword) {
        LambdaQueryWrapper<StockInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(market), StockInfo::getMarket, market)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(StockInfo::getStockCode, keyword)
                        .or()
                        .like(StockInfo::getStockName, keyword)
                )
                .orderByAsc(StockInfo::getStockCode);
        return stockInfoMapper.selectList(wrapper);
    }

    @Override
    public List<StockDaily> getDailyKline(String stockCode, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StockDaily> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockDaily::getStockCode, stockCode)
                .ge(startDate != null, StockDaily::getTradeDate, startDate)
                .le(endDate != null, StockDaily::getTradeDate, endDate)
                .orderByAsc(StockDaily::getTradeDate);
        return stockDailyMapper.selectList(wrapper);
    }
}
