package com.quant.agent.agent;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.ChatModel;
import io.agentscope.core.message.Msg;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MarketAnalysisAgent {

    private static final String SYSTEM_PROMPT = """
你是一个专业的股票市场分析师。你的职责是：
1. 分析股票的技术指标（MA、MACD、RSI、KDJ等）
2. 识别市场趋势（上涨、下跌、震荡）
3. 分析成交量变化
4. 提供市场情绪判断

请根据提供的数据，给出专业的市场分析报告。
分析报告应包含：
- 技术指标解读
- 趋势判断
- 支撑位和压力位
- 风险提示
""";

    private final ReActAgent agent;

    public MarketAnalysisAgent(ChatModel chatModel) {
        this.agent = ReActAgent.builder()
                .name("MarketAnalysisAgent")
                .sysPrompt(SYSTEM_PROMPT)
                .model(chatModel)
                .build();
    }

    public String analyze(String marketData) {
        try {
            Msg response = agent.call(Msg.builder()
                    .textContent(marketData)
                    .build()).block();
            return response.getTextContent();
        } catch (Exception e) {
            log.error("市场分析失败", e);
            return "分析失败: " + e.getMessage();
        }
    }

    public String analyzeStock(String stockCode, String stockName, 
            String openPrice, String closePrice, String highPrice, String lowPrice,
            String volume, String changePct) {
        
        String prompt = String.format("""
请分析以下股票的市场情况：

股票代码: %s
股票名称: %s
开盘价: %s
收盘价: %s
最高价: %s
最低价: %s
成交量: %s
涨跌幅: %s%%

请给出详细的市场分析报告。
""", stockCode, stockName, openPrice, closePrice, highPrice, lowPrice, volume, changePct);
        
        return analyze(prompt);
    }
}
