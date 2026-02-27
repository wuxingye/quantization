package com.quant.agent.service;

import com.quant.agent.agent.MarketAnalysisAgent;
import com.quant.agent.agent.RiskAgent;
import com.quant.agent.agent.StrategyAgent;
import com.quant.agent.agent.TradeAgent;
import com.quant.agent.pipeline.AgentPipeline;
import io.agentscope.core.model.ChatModel;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final ChatModel chatModel;
    
    private MarketAnalysisAgent marketAnalysisAgent;
    private StrategyAgent strategyAgent;
    private RiskAgent riskAgent;
    private TradeAgent tradeAgent;
    private AgentPipeline agentPipeline;

    @PostConstruct
    public void init() {
        this.marketAnalysisAgent = new MarketAnalysisAgent(chatModel);
        this.strategyAgent = new StrategyAgent(chatModel);
        this.riskAgent = new RiskAgent(chatModel);
        this.tradeAgent = new TradeAgent(chatModel);
        this.agentPipeline = new AgentPipeline(marketAnalysisAgent, strategyAgent, riskAgent, tradeAgent);
        log.info("智能体服务初始化完成");
    }

    public Map<String, String> analyzeStock(String stockCode, String stockName,
            String openPrice, String closePrice, String highPrice, String lowPrice,
            String volume, String changePct, String accountInfo) {
        return agentPipeline.runAnalysisPipeline(stockCode, stockName, 
                openPrice, closePrice, highPrice, lowPrice, volume, changePct, accountInfo);
    }

    public String marketAnalysis(String marketData) {
        return marketAnalysisAgent.analyze(marketData);
    }

    public String makeStrategy(String marketAnalysis) {
        return strategyAgent.makeStrategy(marketAnalysis);
    }

    public String assessRisk(String strategy, String accountInfo) {
        return riskAgent.assessRisk(strategy, accountInfo);
    }

    public String executeDecision(String riskAssessment, String strategy) {
        return tradeAgent.executeDecision(riskAssessment, strategy);
    }
}
