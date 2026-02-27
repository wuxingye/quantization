package com.quant.backtest.factory;

import com.quant.backtest.engine.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class StrategyFactory {

    private static final Map<String, Class<? extends Strategy>> STRATEGY_MAP = new HashMap<>();

    static {
        STRATEGY_MAP.put("DOUBLE_MA", DoubleMAStrategy.class);
        STRATEGY_MAP.put("MA_CROSS", MACrossStrategy.class);
        STRATEGY_MAP.put("RSI", RSIStrategy.class);
        STRATEGY_MAP.put("MACD", MACDStrategy.class);
        STRATEGY_MAP.put("BOLLINGER", BollingerBandsStrategy.class);
    }

    public Strategy createStrategy(String strategyType) {
        Class<? extends Strategy> strategyClass = STRATEGY_MAP.get(strategyType);
        if (strategyClass == null) {
            throw new IllegalArgumentException("未知的策略类型: " + strategyType);
        }
        try {
            return strategyClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("创建策略实例失败: " + strategyType, e);
        }
    }

    public Strategy createStrategy(Long strategyId) {
        String strategyType = getStrategyTypeById(strategyId);
        return createStrategy(strategyType);
    }

    private String getStrategyTypeById(Long strategyId) {
        return switch (strategyId.intValue()) {
            case 1 -> "DOUBLE_MA";
            case 2 -> "MA_CROSS";
            case 3 -> "RSI";
            case 4 -> "MACD";
            case 5 -> "BOLLINGER";
            default -> "DOUBLE_MA";
        };
    }

    public static Map<String, String> getAvailableStrategies() {
        Map<String, String> strategies = new HashMap<>();
        strategies.put("DOUBLE_MA", "双均线策略");
        strategies.put("MA_CROSS", "均线交叉策略");
        strategies.put("RSI", "RSI策略");
        strategies.put("MACD", "MACD策略");
        strategies.put("BOLLINGER", "布林带策略");
        return strategies;
    }
}
