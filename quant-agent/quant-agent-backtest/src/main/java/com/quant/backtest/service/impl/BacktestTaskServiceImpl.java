package com.quant.backtest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quant.backtest.entity.BacktestTask;
import com.quant.backtest.mapper.BacktestTaskMapper;
import com.quant.backtest.service.BacktestTaskService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BacktestTaskServiceImpl extends ServiceImpl<BacktestTaskMapper, BacktestTask> implements BacktestTaskService {
    
    @Override
    public List<BacktestTask> getTaskList(Long userId) {
        return list(new LambdaQueryWrapper<BacktestTask>()
                .eq(BacktestTask::getDeleted, 0)
                .eq(userId != null, BacktestTask::getUserId, userId)
                .orderByDesc(BacktestTask::getCreateTime));
    }
}
