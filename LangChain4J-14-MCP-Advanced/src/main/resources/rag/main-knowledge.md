# LangChain4j + MCP + RAG 速查

- MCP（Model Context Protocol）支持 STDIO 与 SSE 两种主要传输方式。
- STDIO 适合本地工具或通过 npx 启动的 MCP Server。
- SSE 适合远程 MCP Server，前后端通过 HTTP 即可连接。
- RAG 通常包含：检索（Retrieve）+增强（Augment）+生成（Generate）。
- Easy RAG：最少配置即可完成检索增强问答。
- Naive RAG：手动完成向量检索、拼接上下文、再让模型回答。
- Advanced RAG：加入查询改写、多源检索、重排等步骤提升效果。
