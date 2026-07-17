package com.alin.registry;

import com.alin.agent.BaseAgent;

import java.util.HashMap;
import java.util.Map;

public class AgentRegistry {

    private static final Map<String, BaseAgent> agentMap = new HashMap<>();

    public static void registry(String agentId, BaseAgent agent) {
        agentMap.put(agentId, agent);
    }

    public static BaseAgent getAgent(String agentId) {
        return agentMap.get(agentId);
    }

}
