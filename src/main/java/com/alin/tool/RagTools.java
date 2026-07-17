package com.alin.tool;

import com.alin.rag.retriever.TravelRetriever;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RagTools {

    private final TravelRetriever travelRetriever;

    @Tool("查询目的地的旅游攻略，包括景点介绍、门票价格、游览建议、美食推荐等")
    public String searchTravelGuide(@P("目的地城市名，如：北京、上海") String destination) {
        String result = travelRetriever.search(destination);
        if (result.isEmpty()) {
            return "暂无 " + destination + " 的旅游攻略，建议直接咨询当地旅游局。";
        }
        return result;
    }
}
