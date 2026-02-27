package com.quant.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quant.common.domain.Result;
import com.quant.backtest.entity.AgentTask;
import com.quant.backtest.service.AgentTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "智能体管理")
@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentTaskService agentTaskService;

    @Operation(summary = "获取智能体任务列表")
    @GetMapping("/task/list")
    public Result<List<AgentTask>> getTaskList() {
        return Result.success(agentTaskService.list(
                new LambdaQueryWrapper<AgentTask>().eq(AgentTask::getDeleted, 0)
                        .orderByDesc(AgentTask::getCreateTime)
        ));
    }

    @Operation(summary = "获取智能体任务详情")
    @GetMapping("/task/{id}")
    public Result<AgentTask> getTaskById(@PathVariable Long id) {
        return Result.success(agentTaskService.getById(id));
    }

    @Operation(summary = "创建智能体任务")
    @PostMapping("/task")
    public Result<Void> createTask(@RequestBody AgentTask task) {
        agentTaskService.save(task);
        return Result.success();
    }

    @Operation(summary = "更新智能体任务")
    @PutMapping("/task")
    public Result<Void> updateTask(@RequestBody AgentTask task) {
        agentTaskService.updateById(task);
        return Result.success();
    }

    @Operation(summary = "删除智能体任务")
    @DeleteMapping("/task/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        AgentTask task = new AgentTask();
        task.setId(id);
        task.setDeleted(1);
        agentTaskService.updateById(task);
        return Result.success();
    }

    @Operation(summary = "执行智能体任务")
    @PostMapping("/task/run/{id}")
    public Result<Void> runTask(@PathVariable Long id) {
        agentTaskService.runTask(id);
        return Result.success();
    }
}
