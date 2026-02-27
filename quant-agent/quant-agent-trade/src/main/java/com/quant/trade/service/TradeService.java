package com.quant.trade.service;

import com.quant.trade.entity.TradeAccount;
import com.quant.trade.entity.TradeOrder;
import com.quant.trade.entity.TradePosition;

import java.math.BigDecimal;
import java.util.List;

public interface TradeService {

    TradeAccount createAccount(Long userId, String accountName, BigDecimal initialCapital);

    TradeAccount getAccount(Long accountId);

    List<TradeAccount> getAccountsByUserId(Long userId);

    TradeOrder placeOrder(Long accountId, String stockCode, Integer direction,
            Integer orderType, BigDecimal price, Integer quantity);

    TradeOrder getOrder(Long orderId);

    List<TradeOrder> getOrdersByAccountId(Long accountId);

    List<TradePosition> getPositionsByAccountId(Long accountId);

    void updatePositionPrice(Long accountId, String stockCode, BigDecimal currentPrice);

    void refreshAccountAsset(Long accountId);

    void cancelOrder(Long orderId);
}
