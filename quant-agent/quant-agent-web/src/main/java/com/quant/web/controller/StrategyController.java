package com.quant.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quant.common.domain.Result;
import com.quant.backtest.entity.TradeStrategy;
import com.quant.backtest.service.TradeStrategyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "策略管理")
@RestController
@RequestMapping("/strategy")
@RequiredArgsConstructor
public class StrategyController {

    private final TradeStrategyService tradeStrategyService;

    @Operation(summary = "获取策略列表")
    @GetMapping("/list")
    public Result<List<TradeStrategy>> getStrategyList() {
        return Result.success(tradeStrategyService.list(
                new LambdaQueryWrapper<TradeStrategy>().eq(TradeStrategy::getDeleted, 0)
                        .orderByDesc(TradeStrategy::getCreateTime)
        ));
    }

    @Operation(summary = "获取策略分页")
    @GetMapping("/page")
    public Result<Page<TradeStrategy>> getStrategyPage(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(tradeStrategyService.page(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<TradeStrategy>().eq(TradeStrategy::getDeleted, 0)
                        .orderByDesc(TradeStrategy::getCreateTime)
        ));
    }

    @Operation(summary = "获取策略详情")
    @GetMapping("/{id}")
    public Result<TradeStrategy> getStrategyById(@PathVariable Long id) {
        return Result.success(tradeStrategyService.getById(id));
    }

    @Operation(summary = "创建策略")
    @PostMapping
    public Result<Void> createStrategy(@RequestBody TradeStrategy strategy) {
        tradeStrategyService.save(strategy);
        return Result.success();
    }

    @Operation(summary = "更新策略")
    @PutMapping
    public Result<Void> updateStrategy(@RequestBody TradeStrategy strategy) {
        tradeStrategyService.updateById(strategy);
        return Result.success();
    }

    @Operation(summary = "删除策略")
    @DeleteMapping("/{id}")
    public Result<Void> deleteStrategy(@PathVariable Long id) {
        TradeStrategy strategy = new TradeStrategy();
        strategy.setId(id);
        strategy.setDeleted(1);
        tradeStrategyService.updateById(strategy);
        return Result.success();
    }
}
