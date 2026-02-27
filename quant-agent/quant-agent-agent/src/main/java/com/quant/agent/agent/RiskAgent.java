package com.quant.agent.agent;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.ChatModel;
import io.agentscope.core.message.Msg;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RiskAgent {

    private static final String SYSTEM_PROMPT = """
你是一个专业的风险管理专家。你的职责是：
1. 评估交易风险等级
2. 计算最大可承受损失
3. 建议风险控制措施
4. 监控账户风险敞口

请根据交易策略，给出风险评估报告。
风险评估报告应包含：
- 风险等级（高/中/低）
- 最大回撤预估
- 风险提示
- 风险控制建议
""";

    private final ReActAgent agent;

    public RiskAgent(ChatModel chatModel) {
        this.agent = ReActAgent.builder()
                .name("RiskAgent")
                .sysPrompt(SYSTEM_PROMPT)
                .model(chatModel)
                .build();
    }

    public String assessRisk(String strategy, String accountInfo) {
        try {
            String prompt = String.format("""
交易策略：
%s

账户信息：
%s

请评估本次交易的风险。
""", strategy, accountInfo);
            
            Msg response = agent.call(Msg.builder()
                    .textContent(prompt)
                    .build()).block();
            return response.getTextContent();
        } catch (Exception e) {
            log.error("风险评估失败", e);
            return "风险评估失败: " + e.getMessage();
        }
    }
}
