package com.quant.web.controller;

import com.quant.common.domain.Result;
import com.quant.trade.entity.TradeAccount;
import com.quant.trade.entity.TradeOrder;
import com.quant.trade.entity.TradePosition;
import com.quant.trade.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "交易管理")
@RestController
@RequestMapping("/trade")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    @Operation(summary = "创建模拟账户")
    @PostMapping("/account")
    public Result<TradeAccount> createAccount(
            @RequestParam(value = "accountName") String accountName,
            @RequestParam(value = "initialCapital") BigDecimal initialCapital,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = 1L;
        return Result.success(tradeService.createAccount(userId, accountName, initialCapital));
    }

    @Operation(summary = "获取账户列表")
    @GetMapping("/account/list")
    public Result<List<TradeAccount>> getAccountList(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = 1L;
        return Result.success(tradeService.getAccountsByUserId(userId));
    }

    @Operation(summary = "获取账户详情")
    @GetMapping("/account/{id}")
    public Result<TradeAccount> getAccount(@PathVariable Long id) {
        return Result.success(tradeService.getAccount(id));
    }

    @Operation(summary = "下单")
    @PostMapping("/order")
    public Result<TradeOrder> placeOrder(
            @RequestParam(value = "accountId") Long accountId,
            @RequestParam(value = "stockCode") String stockCode,
            @RequestParam(value = "direction") Integer direction,
            @RequestParam(value = "orderType", defaultValue = "2") Integer orderType,
            @RequestParam(value = "price", required = false) BigDecimal price,
            @RequestParam(value = "quantity") Integer quantity) {
        return Result.success(tradeService.placeOrder(accountId, stockCode, direction, orderType, price, quantity));
    }

    @Operation(summary = "获取订单列表")
    @GetMapping("/order/list")
    public Result<List<TradeOrder>> getOrderList(@RequestParam(value = "accountId") Long accountId) {
        return Result.success(tradeService.getOrdersByAccountId(accountId));
    }

    @Operation(summary = "获取持仓列表")
    @GetMapping("/position/list")
    public Result<List<TradePosition>> getPositionList(@RequestParam(value = "accountId") Long accountId) {
        return Result.success(tradeService.getPositionsByAccountId(accountId));
    }

    @Operation(summary = "撤单")
    @PostMapping("/order/cancel/{id}")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        tradeService.cancelOrder(id);
        return Result.success();
    }
}
