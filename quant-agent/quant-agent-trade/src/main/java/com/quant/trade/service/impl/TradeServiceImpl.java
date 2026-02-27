package com.quant.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quant.common.exception.BusinessException;
import com.quant.market.client.DataAdapter;
import com.quant.trade.entity.TradeAccount;
import com.quant.trade.entity.TradeOrder;
import com.quant.trade.entity.TradePosition;
import com.quant.trade.mapper.TradeAccountMapper;
import com.quant.trade.mapper.TradeOrderMapper;
import com.quant.trade.mapper.TradePositionMapper;
import com.quant.trade.service.TradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

    private final TradeAccountMapper accountMapper;
    private final TradeOrderMapper orderMapper;
    private final TradePositionMapper positionMapper;
    private final DataAdapter dataAdapter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TradeAccount createAccount(Long userId, String accountName, BigDecimal initialCapital) {
        TradeAccount account = new TradeAccount();
        account.setUserId(userId);
        account.setAccountName(accountName);
        account.setAccountType(1);
        account.setInitialCapital(initialCapital);
        account.setAvailableCash(initialCapital);
        account.setFrozenCash(BigDecimal.ZERO);
        account.setTotalAsset(initialCapital);
        account.setMarketValue(BigDecimal.ZERO);
        account.setTotalProfit(BigDecimal.ZERO);
        account.setTotalProfitPct(BigDecimal.ZERO);
        account.setStatus(0);
        accountMapper.insert(account);
        log.info("创建模拟账户成功: userId={}, accountId={}", userId, account.getId());
        return account;
    }

    @Override
    public TradeAccount getAccount(Long accountId) {
        return accountMapper.selectById(accountId);
    }

    @Override
    public List<TradeAccount> getAccountsByUserId(Long userId) {
        return accountMapper.selectList(
                new LambdaQueryWrapper<TradeAccount>()
                        .eq(TradeAccount::getUserId, userId)
                        .orderByDesc(TradeAccount::getCreateTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TradeOrder placeOrder(Long accountId, String stockCode, Integer direction,
            Integer orderType, BigDecimal price, Integer quantity) {
        
        TradeAccount account = getAccount(accountId);
        if (account == null) {
            throw new BusinessException("账户不存在");
        }

        BigDecimal currentPrice = dataAdapter.getRealtimePrice(stockCode);
        if (currentPrice == null) {
            throw new BusinessException("无法获取股票实时价格");
        }

        BigDecimal executePrice = orderType == 1 ? price : currentPrice;
        BigDecimal orderAmount = executePrice.multiply(BigDecimal.valueOf(quantity));

        if (direction == 1) {
            if (account.getAvailableCash().compareTo(orderAmount) < 0) {
                throw new BusinessException("可用资金不足");
            }
        } else if (direction == 2) {
            TradePosition position = positionMapper.selectOne(
                    new LambdaQueryWrapper<TradePosition>()
                            .eq(TradePosition::getAccountId, accountId)
                            .eq(TradePosition::getStockCode, stockCode)
            );
            if (position == null || position.getAvailableQty() < quantity) {
                throw new BusinessException("持仓数量不足");
            }
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setStockCode(stockCode);
        order.setDirection(direction);
        order.setOrderType(orderType);
        order.setOrderPrice(price);
        order.setOrderQty(quantity);
        order.setFilledQty(quantity);
        order.setFilledPrice(executePrice);
        order.setFilledAmt(orderAmount);
        order.setCommission(calculateCommission(orderAmount));
        order.setStatus(3);
        order.setOrderTime(LocalDateTime.now());
        order.setFilledTime(LocalDateTime.now());
        order.setUserId(account.getUserId());
        order.setAccountId(accountId);
        orderMapper.insert(order);

        if (direction == 1) {
            executeBuy(account, stockCode, quantity, executePrice, orderAmount);
        } else {
            executeSell(account, stockCode, quantity, executePrice, orderAmount);
        }

        log.info("下单成功: orderNo={}, stockCode={}, direction={}, quantity={}, price={}",
                order.getOrderNo(), stockCode, direction, quantity, executePrice);
        
        return order;
    }

    private void executeBuy(TradeAccount account, String stockCode, int quantity, 
            BigDecimal price, BigDecimal amount) {
        
        account.setAvailableCash(account.getAvailableCash().subtract(amount));
        
        TradePosition position = positionMapper.selectOne(
                new LambdaQueryWrapper<TradePosition>()
                        .eq(TradePosition::getAccountId, account.getId())
                        .eq(TradePosition::getStockCode, stockCode)
        );
        
        if (position == null) {
            position = new TradePosition();
            position.setAccountId(account.getId());
            position.setStockCode(stockCode);
            position.setTotalQty(quantity);
            position.setAvailableQty(quantity);
            position.setCostPrice(price);
            position.setCurrentPrice(price);
            position.setMarketValue(amount);
            position.setProfitLoss(BigDecimal.ZERO);
            position.setProfitLossPct(BigDecimal.ZERO);
            position.setUserId(account.getUserId());
            positionMapper.insert(position);
        } else {
            int totalQty = position.getTotalQty() + quantity;
            BigDecimal totalCost = position.getCostPrice()
                    .multiply(BigDecimal.valueOf(position.getTotalQty()))
                    .add(amount);
            BigDecimal newCostPrice = totalCost.divide(BigDecimal.valueOf(totalQty), 4, RoundingMode.HALF_UP);
            
            position.setTotalQty(totalQty);
            position.setAvailableQty(position.getAvailableQty() + quantity);
            position.setCostPrice(newCostPrice);
            positionMapper.updateById(position);
        }
        
        refreshAccountAsset(account.getId());
    }

    private void executeSell(TradeAccount account, String stockCode, int quantity,
            BigDecimal price, BigDecimal amount) {
        
        account.setAvailableCash(account.getAvailableCash().add(amount));
        
        TradePosition position = positionMapper.selectOne(
                new LambdaQueryWrapper<TradePosition>()
                        .eq(TradePosition::getAccountId, account.getId())
                        .eq(TradePosition::getStockCode, stockCode)
        );
        
        if (position != null) {
            int newQty = position.getTotalQty() - quantity;
            if (newQty <= 0) {
                positionMapper.deleteById(position.getId());
            } else {
                position.setTotalQty(newQty);
                position.setAvailableQty(position.getAvailableQty() - quantity);
                positionMapper.updateById(position);
            }
        }
        
        refreshAccountAsset(account.getId());
    }

    @Override
    public TradeOrder getOrder(Long orderId) {
        return orderMapper.selectById(orderId);
    }

    @Override
    public List<TradeOrder> getOrdersByAccountId(Long accountId) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<TradeOrder>()
                        .eq(TradeOrder::getAccountId, accountId)
                        .orderByDesc(TradeOrder::getOrderTime)
        );
    }

    @Override
    public List<TradePosition> getPositionsByAccountId(Long accountId) {
        return positionMapper.selectList(
                new LambdaQueryWrapper<TradePosition>()
                        .eq(TradePosition::getAccountId, accountId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePositionPrice(Long accountId, String stockCode, BigDecimal currentPrice) {
        TradePosition position = positionMapper.selectOne(
                new LambdaQueryWrapper<TradePosition>()
                        .eq(TradePosition::getAccountId, accountId)
                        .eq(TradePosition::getStockCode, stockCode)
        );
        
        if (position != null) {
            BigDecimal marketValue = currentPrice.multiply(BigDecimal.valueOf(position.getTotalQty()));
            BigDecimal profitLoss = marketValue.subtract(
                    position.getCostPrice().multiply(BigDecimal.valueOf(position.getTotalQty()))
            );
            BigDecimal profitLossPct = profitLoss.divide(
                    position.getCostPrice().multiply(BigDecimal.valueOf(position.getTotalQty())),
                    4, RoundingMode.HALF_UP
            ).multiply(BigDecimal.valueOf(100));
            
            position.setCurrentPrice(currentPrice);
            position.setMarketValue(marketValue);
            position.setProfitLoss(profitLoss);
            position.setProfitLossPct(profitLossPct);
            positionMapper.updateById(position);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshAccountAsset(Long accountId) {
        TradeAccount account = getAccount(accountId);
        List<TradePosition> positions = getPositionsByAccountId(accountId);
        
        BigDecimal totalMarketValue = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;
        
        for (TradePosition position : positions) {
            totalMarketValue = totalMarketValue.add(position.getMarketValue());
            totalProfit = totalProfit.add(position.getProfitLoss());
        }
        
        BigDecimal totalAsset = account.getAvailableCash().add(totalMarketValue);
        BigDecimal totalProfitPct = totalProfit.divide(account.getInitialCapital(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        
        account.setMarketValue(totalMarketValue);
        account.setTotalAsset(totalAsset);
        account.setTotalProfit(totalProfit);
        account.setTotalProfitPct(totalProfitPct);
        accountMapper.updateById(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        TradeOrder order = getOrder(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new BusinessException("订单状态不允许撤单");
        }
        order.setStatus(4);
        orderMapper.updateById(order);
        log.info("撤单成功: orderId={}", orderId);
    }

    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "O" + dateStr + random;
    }

    private BigDecimal calculateCommission(BigDecimal amount) {
        BigDecimal rate = new BigDecimal("0.0003");
        BigDecimal commission = amount.multiply(rate);
        BigDecimal minCommission = new BigDecimal("5");
        return commission.max(minCommission);
    }
}
