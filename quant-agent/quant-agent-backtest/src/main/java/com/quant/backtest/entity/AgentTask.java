package com.quant.backtest.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("agent_task")
public class AgentTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskName;
    private String agentType;
    private String agentConfig;
    private Integer triggerType;
    private String cronExpression;
    private Integer status;
    private String result;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long userId;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
