package com.alin.utils;

import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

@Slf4j
public class AgentUtil {

    private static final String API_KEY;
    private static final String BASE_URL;

    static {
        try (InputStream in = AgentUtil.class.getClassLoader().getResourceAsStream("agent.properties")) {
            Properties props = new Properties();
            props.load(in);
            API_KEY = props.getProperty("API_KEY");
            BASE_URL = props.getProperty("BASE_URL");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private static final ChatModelListener TOOL_LOG_LISTENER = new ChatModelListener() {
        @Override
        public void onResponse(ChatModelResponseContext ctx) {
            var requests = ctx.chatResponse().aiMessage().toolExecutionRequests();
            if (requests != null) {
                requests.forEach(t -> log.info("[子Agent工具] {} | 入参: {}", t.name(), t.arguments()));
            }
        }
    };

    public static OpenAiStreamingChatModel builderStreamChatAgent(String model) {
        return OpenAiStreamingChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(API_KEY)
                .modelName(model)
                .temperature(0.2)
                .build();
    }

    public static OpenAiChatModel builderChatAgent(String model) {

        return OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(API_KEY)
                .modelName(model)
                .temperature(0.2)
                .listeners(List.of(TOOL_LOG_LISTENER))
                .build();
    }
}
