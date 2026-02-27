package com.quant.web.controller;

import com.quant.common.domain.Result;
import com.quant.market.entity.StockDaily;
import com.quant.market.entity.StockInfo;
import com.quant.market.service.MarketDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "行情数据管理")
@RestController
@RequestMapping("/market")
@RequiredArgsConstructor
public class MarketController {

    private final MarketDataService marketDataService;

    @Operation(summary = "获取股票列表")
    @GetMapping("/stock/list")
    public Result<List<StockInfo>> getStockList(
            @RequestParam(value = "market", required = false) String market,
            @RequestParam(value = "keyword", required = false) String keyword) {
        return Result.success(marketDataService.getStockList(market, keyword));
    }

    @Operation(summary = "获取日线数据")
    @GetMapping("/daily")
    public Result<List<StockDaily>> getDailyKline(
            @RequestParam(value = "stockCode") String stockCode,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(marketDataService.getDailyKline(stockCode, startDate, endDate));
    }

    @Operation(summary = "同步股票列表")
    @PostMapping("/sync/stock")
    public Result<Void> syncStockList(@RequestParam(value = "market") String market) {
        marketDataService.syncStockList(market);
        return Result.success();
    }

    @Operation(summary = "同步日线数据")
    @PostMapping("/sync/daily")
    public Result<Void> syncDailyKline(
            @RequestParam(value = "stockCode") String stockCode,
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        marketDataService.syncDailyKline(stockCode, startDate, endDate);
        return Result.success();
    }
}
