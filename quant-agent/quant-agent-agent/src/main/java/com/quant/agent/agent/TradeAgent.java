package com.quant.agent.agent;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.ChatModel;
import io.agentscope.core.message.Msg;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TradeAgent {

    private static final String SYSTEM_PROMPT = """
你是一个专业的交易执行专家。你的职责是：
1. 执行交易决策
2. 优化订单执行
3. 监控交易状态
4. 处理异常情况

请根据风险评估结果，决定是否执行交易，并给出执行方案。
执行方案应包含：
- 执行决策（执行/不执行/观望）
- 执行价格建议
- 执行数量
- 执行时机
""";

    private final ReActAgent agent;

    public TradeAgent(ChatModel chatModel) {
        this.agent = ReActAgent.builder()
                .name("TradeAgent")
                .sysPrompt(SYSTEM_PROMPT)
                .model(chatModel)
                .build();
    }

    public String executeDecision(String riskAssessment, String strategy) {
        try {
            String prompt = String.format("""
风险评估报告：
%s

交易策略：
%s

请给出交易执行决策。
""", riskAssessment, strategy);
            
            Msg response = agent.call(Msg.builder()
                    .textContent(prompt)
                    .build()).block();
            return response.getTextContent();
        } catch (Exception e) {
            log.error("交易决策失败", e);
            return "交易决策失败: " + e.getMessage();
        }
    }
}
