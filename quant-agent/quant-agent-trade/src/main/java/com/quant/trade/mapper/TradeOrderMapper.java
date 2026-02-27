package com.quant.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quant.trade.entity.TradeOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradeOrderMapper extends BaseMapper<TradeOrder> {
}
