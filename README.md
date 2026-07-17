# Travel Agent

基于 Java + LangChain4j 实现的旅行智能助理，支持多轮对话、RAG 知识检索、Function Calling 工具调用，并内置 Critic 自动评审与重试机制。

## 系统架构

```mermaid
flowchart TD
    User([用户输入]) --> Runner[AgentRunner\n对话入口]
    Runner --> Route[MainRouteAgent\n主调度 Agent]

    Route -->|调用工具| Tools
    Route -->|知识检索| RAG

    subgraph Tools [Function Calling 工具]
        T1[fetchCurrentWeather\n实时天气]
        T2[calculateTicketPrice\n高铁/火车票价]
        T3[RAG 知识检索工具]
    end

    subgraph RAG [RAG 检索链路]
        R1[Embedding 模型\n文本向量化] --> R2[EmbeddingStore\n向量数据库]
        R2 --> R3[Top-K 语义召回]
    end

    Route --> Answer[生成回答]
    Answer --> Critic[CriticAgent\n结果评审]

    Critic -->|PASS| Output([输出给用户])
    Critic -->|RETRY| Route
    Critic -->|ABORT| Output
```

## 核心模块

| 模块 | 说明 |
|------|------|
| `MainRouteAgent` | 主调度 Agent，负责理解意图、调用工具、汇总结果 |
| `CriticAgent` | 结果评审 Agent，判断回答是否满足需求，支持 PASS / RETRY / ABORT |
| `AgentRunner` | 命令行对话入口，含最多 3 次自动重试循环 |
| `TravelTools` | 工具集：实时天气查询、高铁/火车票价查询 |
| `TravelRetriever` | RAG 检索器：Embedding 向量化 + Top-K 语义召回 |
| `TravelDocStore` | 文档加载与向量入库（支持本地文件 / 网页） |

## 技术栈

- **语言**：Java 17
- **框架**：Spring Boot 3
- **Agent 框架**：LangChain4j
- **LLM**：DeepSeek（通过 OpenAI 兼容接口接入）
- **向量存储**：Elasticsearch（向量索引）
- **缓存**：Redis（会话记忆）
- **构建工具**：Maven

## 快速开始

### 1. 环境依赖

- JDK 17+
- Maven 3.8+
- Elasticsearch 8.x（向量检索）
- Redis（会话记忆，可选）

### 2. 配置 API Key

复制配置模板并填入真实 Key：

```bash
cp src/main/resources/agent.properties.example src/main/resources/agent.properties
```

编辑 `agent.properties`：

```properties
BASE_URL=https://api.deepseek.com/v1
API_KEY=your_deepseek_api_key_here
```

同样创建本地配置文件 `src/main/resources/application-local.yml`，填入 ES 和 Redis 地址（参考 `application.yml` 中的变量说明）。

### 3. 启动

```bash
mvn spring-boot:run
```

启动后在终端直接输入问题即可对话：

```
帮我查一下今天杭州的天气，以及从杭州坐高铁去北京多少钱
```

## 对话示例

```
用户：帮我查一下今天杭州的天气，以及从杭州坐高铁去北京多少钱

[工具] fetchCurrentWeather | 入参: {"city":"杭州"} | 结果: 杭州: ⛅️ +32°C
[工具] calculateTicketPrice | 入参: {"from":"杭州","to":"北京","type":"高铁"} | 结果: 杭州 → 北京 高铁票价：693 元

Agent：今天杭州天气晴转多云，气温 32°C。杭州到北京高铁二等座票价约 693 元。
```

## 项目结构

```
src/main/java/com/alin/
├── agent/          # Agent 接口定义（Main / Critic / Base）
├── config/         # Agent、Redis、ES 配置
├── rag/            # RAG 检索链路（向量化、存储、召回）
├── registry/       # Agent 注册中心
├── runner/         # 命令行对话入口
├── tool/           # Function Calling 工具集
├── translate/      # 网页翻译模块（独立功能）
└── utils/          # 工具类
```
