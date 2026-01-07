# LangChain4JDemo 总览

本仓库是一个多模块的 LangChain4J 示例集合，聚焦于在 Spring Boot 应用中逐步演示从基础对话到高级 RAG/MCP 的完整能力栈。整体结构采用“总-分”组织方式：先给出整体概览与使用方式，再对每个模块（章节）进行功能点拆解，方便快速定位学习路径与示例代码。

## 整体结构与使用方式（总）

- **多模块 Maven 工程**：每个 `LangChain4J-XX-*` 子目录对应一个独立示例，包含独立的 `pom.xml`、`Spring Boot` 启动类与演示接口。
- **统一配置思路**：各模块通常包含 `LLMConfig` 或相关配置类，集中处理模型与依赖组件（如向量库、内存存储、MCP 客户端等）的初始化。
- **运行方式**：进入任意模块目录后执行 `mvn spring-boot:run`，或在根目录使用 `mvn -pl <module> spring-boot:run` 启动指定模块。
- **接口演示为主**：多数模块提供 `Controller` 与 `Service` 组合，直观体现调用 LangChain4J 的方式与扩展点。

## 章节与功能点（分）

### 第 1 章：LangChain4J-01-HelloWorld
- **基础模型配置**：`LLMConfig` 负责模型与客户端的基本初始化。
- **最小可运行示例**：通过 `HelloWorldApplication` 启动服务，配合 `HelloController` 完成最简对话调用。
- **接口演示**：提供 HTTP 接口验证模型调用链路。

### 第 2 章：LangChain4J-02-SpringBootIntegration
- **Spring Boot 集成模式**：以 `SpringBootIntegrationApplication` 为入口，展示工程化接入方式。
- **服务抽象**：`Assistant` 服务类封装对话能力，体现与控制层解耦的写法。
- **控制层交互**：`SpringBootIntegrationController` 暴露对外接口，形成标准 Web 访问链路。

### 第 3 章：LangChain4J-03-HighApi
- **低/高阶 API 对比**：`LowApiController` 与 `HighApiController` 对比展示不同调用层级。
- **对话服务封装**：`ChatAssistant` 统一管理高阶调用方式。
- **基础配置复用**：`LLMConfig` 保持统一模型配置入口。

### 第 4 章：LangChain4J-04-Parameter
- **参数化调用示例**：`ParameterController` 展示提示词与参数组合的调用方式。
- **可配置启动类**：`ParametersLangChain4JApp` 作为模块入口。
- **模型参数配置**：`LLMConfig` 管理模型与参数的初始化。

### 第 5 章：LangChain4J-05-Image
- **多模态/图像能力演示**：`ImageController` 对外提供图像相关调用接口。
- **应用入口**：`ImageApplication` 启动图像能力示例。
- **模型与依赖配置**：`LLMConfig` 统一完成图像模型接入配置。

### 第 6 章：LangChain4J-06-Stream
- **流式响应**：`StreamController` 展示流式输出接口。
- **对话服务抽象**：`ChatAssistant` 处理流式对话逻辑。
- **配置复用**：`LLMConfig` 与 `StreamApplication` 构成可运行示例。

### 第 7 章：LangChain4J-07-Memory
- **对话记忆**：`ChatMemoryAssistant` 与 `ChatAssistant` 展示带记忆/不带记忆的对话差异。
- **控制层验证**：`MemoryController` 提供对话记忆测试接口。
- **统一配置**：`LLMConfig` 配置模型与记忆组件。

### 第 8 章：LangChain4J-08-Prompt
- **提示词模板化**：`HistoryPrompt`、`HistoryAssistant`、`LawAssistant` 展示提示词与角色化表达。
- **控制层组合**：`PromptController` 提供多种提示词策略入口。
- **标准应用结构**：`PromptApplication` + `LLMConfig` 保持通用工程结构。

### 第 9 章：LangChain4J-09-Persistence
- **会话持久化**：`RedisConfig` 与 `RedisChatMemoryStore` 处理对话记忆持久化。
- **持久化对话服务**：`ChatPersistenceAssistant` 结合持久化存储增强对话体验。
- **功能复用**：`HistoryAssistant`、`HistoryPrompt`、`LawAssistant` 复用提示词与角色能力。
- **接口演示**：`PersistenceController` 对外提供持久化对话接口。

### 第 10 章：LangChain4J-10-FunctionCall
- **工具/函数调用**：`FunctionAssistant` 展示调用外部函数或工具的流程。
- **示例工具实现**：`WeatherService` 与 `InvoiceHandler` 提供可触发的函数能力。
- **控制层编排**：`FunctionCallController` 统一对外提供函数调用入口。

### 第 11 章：LangChain4J-11-Embedding
- **向量化能力**：`LLMConfig` 与 `QdrantConfig` 负责 Embedding 与向量库配置。
- **知识工具扩展**：`KnowledgeTools` 展示嵌入知识工具的用法。
- **对话与函数复用**：`ChatAssistant`、`FunctionAssistant` 结合 `WeatherService`、`InvoiceHandler` 展示多能力融合。
- **控制层入口**：`EmbeddingController` 提供嵌入相关功能调用。

### 第 12 章：LangChain4J-12-RAG
- **RAG 基础流程**：`ChatAssistant` 结合 `RAGController` 展示检索增强生成的调用方式。
- **统一配置**：`LLMConfig` 处理模型与检索组件配置。
- **可运行示例**：`RAGApplication` 作为模块入口。

### 第 13 章：LangChain4J-13-MCP
- **MCP 基础接入**：`McpService` 演示 MCP 客户端基础使用方式。
- **控制层入口**：`MCPController` 暴露 MCP 调用接口。
- **启动与配置**：`MCPApplication` + `LLMConfig` 形成标准结构。

### 第 14 章：LangChain4J-14-MCP-Advanced
- **高级 MCP 客户端配置**：`McpClientConfiguration`、`McpClientSettings` 管理高级接入参数。
- **MCP 使用示例**：`McpUsageExamples` 展示多种调用场景。
- **RAG 进阶组合**：`NaiveRagService`、`EasyRagService`、`AdvancedRagService` 展示不同复杂度的 RAG 方案。
- **统一启动**：`McpAdvancedApplication` 作为高级示例入口。

---

如果你希望从零开始学习，建议从第 1 章开始逐步推进；如果要快速定位某一功能（如 RAG、Embedding、Function Call、MCP），可直接进入对应章节模块。
