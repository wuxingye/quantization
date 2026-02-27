package com.quant.backtest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quant.backtest.entity.AgentTask;
import com.quant.backtest.mapper.AgentTaskMapper;
import com.quant.backtest.service.AgentTaskService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class AgentTaskServiceImpl extends ServiceImpl<AgentTaskMapper, AgentTask> implements AgentTaskService {
    
    @Override
    public void runTask(Long id) {
        AgentTask task = getById(id);
        if (task != null) {
            task.setStatus(1);
            task.setStartTime(LocalDateTime.now());
            updateById(task);
            
            task.setStatus(2);
            task.setEndTime(LocalDateTime.now());
            task.setResult("任务执行成功");
            updateById(task);
        }
    }
}
