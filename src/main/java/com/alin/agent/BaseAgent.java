package com.alin.agent;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;



public interface BaseAgent {


    String call(@MemoryId String userId,@UserMessage String query);
}
