package com.quant.web.controller;

import com.quant.backtest.engine.BacktestEngine;
import com.quant.backtest.entity.BacktestTask;
import com.quant.backtest.report.BacktestReport;
import com.quant.backtest.service.BacktestTaskService;
import com.quant.common.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "回测管理")
@RestController
@RequestMapping("/backtest")
@RequiredArgsConstructor
public class BacktestController {

    private final BacktestEngine backtestEngine;
    private final BacktestTaskService backtestTaskService;

    @Operation(summary = "执行回测")
    @PostMapping("/run")
    public Result<BacktestReport> runBacktest(
            @RequestParam(value = "strategyId") Long strategyId,
            @RequestParam(value = "stockCode") String stockCode,
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(value = "initialCapital", defaultValue = "1000000") BigDecimal initialCapital) {
        
        BacktestReport report = backtestEngine.runBacktest(strategyId, stockCode, startDate, endDate, initialCapital);
        return Result.success(report);
    }

    @Operation(summary = "获取回测报告列表")
    @GetMapping("/report/list")
    public Result<List<BacktestTask>> getBacktestReportList() {
        return Result.success(backtestTaskService.getTaskList(null));
    }

    @Operation(summary = "获取回测报告详情")
    @GetMapping("/report/{id}")
    public Result<BacktestTask> getBacktestReport(@PathVariable Long id) {
        return Result.success(backtestTaskService.getById(id));
    }

    @Operation(summary = "获取收益曲线图")
    @GetMapping("/chart/{taskId}")
    public void getEquityCurveChart(@PathVariable Long taskId) {
    }
}
