package com.quant.agent.pipeline;

import com.quant.agent.agent.MarketAnalysisAgent;
import com.quant.agent.agent.RiskAgent;
import com.quant.agent.agent.StrategyAgent;
import com.quant.agent.agent.TradeAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgentPipeline {

    private final MarketAnalysisAgent marketAnalysisAgent;
    private final StrategyAgent strategyAgent;
    private final RiskAgent riskAgent;
    private final TradeAgent tradeAgent;

    public Map<String, String> runAnalysisPipeline(String stockCode, String stockName,
            String openPrice, String closePrice, String highPrice, String lowPrice,
            String volume, String changePct, String accountInfo) {
        
        log.info("开始智能体分析流程: stockCode={}", stockCode);
        
        Map<String, String> result = new HashMap<>();
        
        String marketAnalysis = marketAnalysisAgent.analyzeStock(
                stockCode, stockName, openPrice, closePrice, 
                highPrice, lowPrice, volume, changePct);
        result.put("marketAnalysis", marketAnalysis);
        log.debug("市场分析完成");
        
        String strategy = strategyAgent.makeStrategy(marketAnalysis);
        result.put("strategy", strategy);
        log.debug("策略制定完成");
        
        String riskAssessment = riskAgent.assessRisk(strategy, accountInfo);
        result.put("riskAssessment", riskAssessment);
        log.debug("风险评估完成");
        
        String executionDecision = tradeAgent.executeDecision(riskAssessment, strategy);
        result.put("executionDecision", executionDecision);
        log.debug("交易决策完成");
        
        log.info("智能体分析流程完成: stockCode={}", stockCode);
        
        return result;
    }
}
