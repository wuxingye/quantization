package com.quant.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quant.market.entity.StockDaily;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StockDailyMapper extends BaseMapper<StockDaily> {
}
