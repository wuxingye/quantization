package com.quant.backtest.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quant.backtest.entity.BacktestTask;
import java.util.List;

public interface BacktestTaskService extends IService<BacktestTask> {
    List<BacktestTask> getTaskList(Long userId);
}
