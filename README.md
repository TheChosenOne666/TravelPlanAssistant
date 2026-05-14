# TravelPlanAssistant - AI 旅游规划助手

这是一个基于 Spring AI 和 LangChain4j 的 AI 旅游规划助手，同时实现了一个通用的 AI Agent 框架（类似 Manus 的能力）。用户可以用自然语言描述旅行需求，AI 会搜索实时信息、抓取网页内容、生成完整的旅行方案。

## 📸 平台预览

<p align="center">
  <img src="https://raw.githubusercontent.com/TheChosenOne666/TravelPlanAssistant/main/docs/platform-overview-1.png" alt="旅游规划助手首页" width="45%" />
  &nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/TheChosenOne666/TravelPlanAssistant/main/docs/platform-overview-2.png" alt="AI Agent 对话界面" width="45%" />
</p>

## 做了什么

项目包含两个核心能力和一套自研的 Agent 框架：

**1. 旅游规划助手（TravelGPT）**
- 基于大模型的多轮对话，能根据用户偏好（预算、时间、风格）生成个性化旅行方案
- 接入了 RAG 知识库，旅游前/中/后三个阶段的常见问题文档通过向量检索增强回答质量
- 查询重写（Query Rewriting）：用户输入会先经过 AI 改写，补充语义信息，提高检索准确率
- 结构化输出：AI 返回的旅行报告按固定格式（标题+建议列表）输出，方便前端解析展示

**2. 通用 AI Agent（DogManus）**
- 参考 Manus 的思路，实现了一个能自主调用工具完成复杂任务的 Agent
- 基于 ReAct（Reasoning + Acting）范式：先思考需要做什么，再调用合适的工具，循环执行直到任务完成
- 自研了 BaseAgent → ReActAgent → ToolCallAgent 三层抽象，手写 think/act 循环，没有依赖外部 Agent 框架

**3. Agent 工具链（7 个工具）**
- WebSearch：百度搜索引擎接入，获取实时信息
- WebScraping：Jsoup 抓取网页内容，提取有用信息
- FileOperation：文件读写，Agent 可以把中间结果存下来
- ResourceDownload：资源下载，比如下载图片
- TerminalOperation：执行终端命令，扩展 Agent 的能力边界
- PDFGeneration：iText 生成 PDF 旅行报告，支持中文
- Terminate：Agent 自主判断任务完成时调用，主动结束循环

**4. MCP 图片搜索服务**
- 独立部署的 MCP Server，提供图片搜索能力
- 接入 Pexels API，按关键词搜索高质量图片
- 遵循 Spring AI MCP 协议，可以灵活接入任何 Agent

## 技术栈

**后端**
- Spring Boot 3.5 / Java 17 & 21
- Spring AI（ChatClient、ToolCalling、RAG、结构化输出、MCP Client/Server）
- LangChain4j（DashScope 集成）
- 阿里云 DashScope（通义千问大模型）
- Ollama（本地模型支持）
- iText 9（PDF 生成）、Jsoup（网页抓取）、Kryo（序列化）
- Docker 部署

**前端**
- Vue 3.5 + TypeScript + Vite 7
- SSE（Server-Sent Events）流式对话

## 项目结构

```
TravelPlanAssistant/
├── src/                                        # 主服务（旅游规划 + Agent）
│   ├── main/java/.../agent/                    #   自研 Agent 框架
│   │   ├── BaseAgent.java                      #     基础 Agent（状态管理、消息记忆）
│   │   ├── ReActAgent.java                     #     ReAct 范式（思考-行动循环）
│   │   ├── ToolCallAgent.java                  #     工具调用 Agent（具体实现）
│   │   └── DogManus.java                       #     通用超级 Agent（Manus 风格）
│   ├── main/java/.../app/TravelApp.java        #   旅游规划应用
│   ├── main/java/.../tools/                    #   Agent 工具链（7 个工具）
│   ├── main/java/.../rag/                      #   RAG 知识库
│   │   ├── TravelAppDocumentLoader.java        #     Markdown 文档加载
│   │   ├── TravelAppVectorStoreConfig.java     #     向量存储配置
│   │   ├── QueryRewriter.java                  #     查询重写
│   │   └── TravelAppRagCustomAdvisorFactory.java  # 自定义 RAG Advisor
│   ├── main/java/.../advisor/                  #   ChatClient Advisor
│   └── main/resources/document/                #   知识库文档（旅游常见问题）
│
├── dog-image-search-mcp-server/                # MCP 图片搜索服务（独立部署）
│   └── ImageSearchTool.java                    #   Pexels 图片搜索
│
├── dog-ai-agent-fronted/                       # 前端
│   └── src/
│       ├── views/TravelChat.vue                #   旅游规划对话页面
│       ├── views/ManusChat.vue                 #   Agent 对话页面
│       └── components/ChatRoom.vue             #   通用聊天组件
│
└── Dockerfile                                  # Docker 部署配置
```

## 几个有意思的技术点

**自己造了一个 Agent 框架**

没有用 LangGraph 之类的现成框架，从零实现了 BaseAgent → ReActAgent → ToolCallAgent 的继承体系。BaseAgent 管状态（IDLE/RUNNING/STOPPED）和消息列表，ReActAgent 实现 think→act 循环，ToolCallAgent 在 think 里判断模型是否要调工具、在 act 里执行工具并把结果回传给模型。禁用了 Spring AI 内置的 tool calling 机制，自己维护 ChatOptions 和消息上下文，这样对整个流程有完全控制权。

**RAG 做了多层优化**

不是简单地把文档塞进向量库就完事。文档加载时从文件名提取元数据（旅游前/中/后阶段），检索时可以按阶段过滤。查询先经过 AI 重写补充语义，再用自定义的 Advisor 包装检索器，控制 topK 和相似度阈值。还保留了阿里云知识库和 PGVector 的接入方案，可以按需切换。

**文件系统对话记忆**

实现了 FileBasedChatMemory，把对话历史持久化到本地文件，不用依赖 Redis。适合单机部署场景，重启不丢上下文。

**结构化输出**

用 Spring AI 的 entity() 方法把模型输出直接映射成 Java Record，不用自己解析 JSON。TravelReport 直接定义为 record，模型返回的内容自动反序列化。

## 快速开始

```bash
# 1. 配置 API Key
# 修改 src/main/resources/application.yml 中的 dashscope api-key 和 search-api.api-key

# 2. 启动主服务
mvn spring-boot:run

# 3. 启动 MCP 图片搜索服务（可选）
cd dog-image-search-mcp-server
mvn spring-boot:run

# 4. 启动前端
cd dog-ai-agent-fronted
npm install
npm run dev

# 5. Docker 部署（主服务）
docker build -t travel-plan-assistant .
docker run -p 8123:8123 travel-plan-assistant
```

---

License: Apache-2.0
