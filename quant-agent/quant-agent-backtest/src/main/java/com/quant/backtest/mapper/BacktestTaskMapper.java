package com.quant.backtest.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quant.backtest.entity.BacktestTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BacktestTaskMapper extends BaseMapper<BacktestTask> {
}
