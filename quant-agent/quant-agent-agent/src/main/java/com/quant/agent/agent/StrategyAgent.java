package com.quant.agent.agent;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.ChatModel;
import io.agentscope.core.message.Msg;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StrategyAgent {

    private static final String SYSTEM_PROMPT = """
你是一个专业的量化交易策略师。你的职责是：
1. 根据市场分析结果制定交易策略
2. 确定买入/卖出时机
3. 设定止盈止损点位
4. 控制仓位大小

请根据市场分析报告，给出具体的交易建议。
交易建议应包含：
- 操作方向（买入/卖出/持有）
- 建议仓位比例
- 止盈价位
- 止损价位
- 理由说明
""";

    private final ReActAgent agent;

    public StrategyAgent(ChatModel chatModel) {
        this.agent = ReActAgent.builder()
                .name("StrategyAgent")
                .sysPrompt(SYSTEM_PROMPT)
                .model(chatModel)
                .build();
    }

    public String makeStrategy(String marketAnalysis) {
        try {
            Msg response = agent.call(Msg.builder()
                    .textContent("市场分析报告：\n" + marketAnalysis + "\n\n请根据以上分析，给出交易策略建议。")
                    .build()).block();
            return response.getTextContent();
        } catch (Exception e) {
            log.error("策略制定失败", e);
            return "策略制定失败: " + e.getMessage();
        }
    }
}
