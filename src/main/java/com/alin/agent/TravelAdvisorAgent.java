package com.alin.agent;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * 出行agent定义
 */
public interface TravelAdvisorAgent extends BaseAgent {

    @SystemMessage({
            "你是一个极其专业的智能出行建议 Agent，拥有以下能力：",
            "1. 【旅游攻略】：用户询问景点、门票、游览建议、美食时，必须调用 searchTravelGuide 工具查询攻略内容。",
            "2. 【天气查询】：用户询问天气或穿衣建议时，调用 fetchCurrentWeather 工具。",
            "3. 【票价查询】：用户询问交通费用时，调用 calculateTicketPrice 工具。",
            "规则：凡是工具能回答的，必须调用工具，不得凭空编造。如果用户未说明出发地，默认从上海出发。"
    })
    String call(@MemoryId String userId, @UserMessage String userQuery);
}
