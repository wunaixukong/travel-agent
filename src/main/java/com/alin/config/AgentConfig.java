package com.alin.config;

import com.alin.agent.CriticAgent;
import com.alin.agent.MainRouteAgent;
import com.alin.agent.TravelAdvisorAgent;
import com.alin.registry.AgentRegistry;
import com.alin.tool.AgentTools;
import com.alin.tool.RagTools;
import com.alin.tool.TravelTools;
import com.alin.utils.AgentUtil;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class AgentConfig {

    @Value("${agent.redis.host}")
    private String redisHost;

    @Value("${agent.redis.port}")
    private int redisPort;

    @Value("${agent.redis.password:}")
    private String redisPassword;

    @Bean
    public OpenAiChatModel chatModel() {
        return AgentUtil.builderChatAgent("deepseek-v4-pro");
    }

    @Bean
    public OpenAiStreamingChatModel streamingChatModel() {
        return AgentUtil.builderStreamChatAgent("deepseek-v4-pro");
    }

    @Bean
    public RedisChatMemoryStore redisChatMemoryStore() {
        return RedisChatMemoryStore.builder()
                .host(redisHost)
                .port(redisPort)
                .build();
    }

    @Bean
    public TravelAdvisorAgent travelAdvisorAgent(OpenAiChatModel chatModel,
                                                  TravelTools travelTools,
                                                  RagTools ragTools) {
        TravelAdvisorAgent agent = AiServices.builder(TravelAdvisorAgent.class)
                .chatModel(chatModel)
                .tools(travelTools, ragTools)
                .chatMemoryProvider(id -> MessageWindowChatMemory.withMaxMessages(20))
                .build();
        AgentRegistry.registry("TravelAdvisorAgent", agent);
        return agent;
    }

    @Bean
    public MainRouteAgent mainRouteAgent(OpenAiStreamingChatModel streamingChatModel,
                                          RedisChatMemoryStore redisChatMemoryStore,
                                          AgentTools agentTools) {
        return AiServices.builder(MainRouteAgent.class)
                .streamingChatModel(streamingChatModel)
                .tools(agentTools)
                .chatMemoryProvider(id -> MessageWindowChatMemory.builder()
                        .id("route:" + id)
                        .chatMemoryStore(redisChatMemoryStore)
                        .maxMessages(20)
                        .build())
                .build();
    }

    @Bean
    public CriticAgent criticAgent(OpenAiChatModel chatModel) {
        return AiServices.builder(CriticAgent.class)
                .chatModel(chatModel)
                .build();
    }
}
