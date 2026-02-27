package com.quant.backtest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quant.backtest.entity.TradeStrategy;
import com.quant.backtest.mapper.TradeStrategyMapper;
import com.quant.backtest.service.TradeStrategyService;
import org.springframework.stereotype.Service;

@Service
public class TradeStrategyServiceImpl extends ServiceImpl<TradeStrategyMapper, TradeStrategy> implements TradeStrategyService {
}
