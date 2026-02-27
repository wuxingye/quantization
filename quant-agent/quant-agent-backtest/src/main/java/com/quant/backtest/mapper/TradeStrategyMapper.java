package com.quant.backtest.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quant.backtest.entity.TradeStrategy;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradeStrategyMapper extends BaseMapper<TradeStrategy> {
}
