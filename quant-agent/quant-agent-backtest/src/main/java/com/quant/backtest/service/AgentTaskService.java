package com.quant.backtest.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quant.backtest.entity.AgentTask;

public interface AgentTaskService extends IService<AgentTask> {
    void runTask(Long id);
}
