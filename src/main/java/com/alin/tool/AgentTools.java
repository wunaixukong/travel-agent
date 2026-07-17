package com.alin.tool;

import com.alin.agent.BaseAgent;
import com.alin.registry.AgentRegistry;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class AgentTools {

    @Tool("处理所有出行相关需求，包括：旅游景点介绍、旅游攻略、天气查询、交通票价查询等")
    public String callTravelAdvisor(String query) {
        BaseAgent agent = AgentRegistry.getAgent("TravelAdvisorAgent");
        return agent.call("sub-agent", query);
    }



}
