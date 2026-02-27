package com.quant.agent.config;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentScopeConfig {

    @Value("${agentscope.api-key:}")
    private String apiKey;

    @Value("${agentscope.model-name:qwen-max}")
    private String modelName;

    @Value("${agentscope.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String baseUrl;

    @Bean
    public ChatModel chatModel() {
        return ChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .baseUrl(baseUrl)
                .build();
    }
}
