# 🐕 伴旅 AI - 智能旅游规划助手

> 基于 Spring AI + 阿里云通义千问构建的 AI 旅游规划助手，支持多轮对话、RAG 知识库、工具调用、MCP 协议和智能体架构。

## ✨ 核心特性

- **🤖 智能对话** - 基于通义千问的多轮对话，支持对话记忆和流式输出
- **📊 结构化输出** - 自动生成旅游规划报告（JSON 格式）
- **📚 RAG 知识库** - 支持本地向量存储和阿里云知识库服务
- **🔧 工具调用** - Web 搜索、网页抓取、PDF 生成、文件操作等
- **🌐 MCP 协议** - 集成高德地图 MCP 服务，支持自定义 MCP Server
- **🦮 Agent 架构** - ReAct Agent、Tool Call Agent、DogManus 超级智能体

## 🏗️ 项目结构

```
dog-ai-agent/
├── src/main/java/com/xiaolou/dogaiagent/
│   ├── agent/                    # Agent 核心架构
│   │   ├── BaseAgent.java        # Agent 基类
│   │   ├── ReActAgent.java       # ReAct 推理框架
│   │   ├── ToolCallAgent.java    # 工具调用 Agent
│   │   └── DogManus.java         # 超级智能体
│   ├── app/
│   │   └── TravelApp.java        # 旅游规划应用核心
│   ├── controller/
│   │   └── AiController.java     # REST API 控制器
│   ├── tools/                    # 工具集
│   │   ├── WebSearchTool.java    # Web 搜索
│   │   ├── WebScrapingTool.java  # 网页抓取
│   │   ├── PDFGenerationTool.java # PDF 生成
│   │   ├── FileOperationTool.java # 文件操作
│   │   ├── TerminalOperationTool.java # 终端操作
│   │   ├── ResourceDownloadTool.java  # 资源下载
│   │   └── TerminateTool.java    # 终止工具
│   ├── rag/                      # RAG 检索增强
│   │   ├── QueryRewriter.java    # 查询重写
│   │   ├── TravelAppDocumentLoader.java # 文档加载
│   │   └── TravelAppVectorStoreConfig.java # 向量存储配置
│   ├── chatmemory/
│   │   └── FileBasedChatMemory.java # 文件持久化对话记忆
│   └── advisor/
│       ├── MyLoggerAdvisor.java  # 日志拦截器
│       └── ReReadingAdvisor.java # 重读拦截器
├── src/main/resources/
│   ├── document/                 # RAG 知识库文档
│   ├── mcp-servers.json          # MCP 服务配置
│   └── application.yml           # 应用配置
├── dog-ai-agent-fronted/         # Vue 3 前端项目
└── dog-image-search-mcp-server/  # 自定义 MCP Server
```

## 🛠️ 技术栈

### 后端
- **Java 17** + **Spring Boot 3.5.6**
- **Spring AI 1.0.0-M6** - AI 应用开发框架
- **阿里云 DashScope SDK** - 通义千问模型调用
- **LangChain4j** - AI 应用工具链

### 前端
- **Vue 3** + **TypeScript**
- **Vite 7** - 构建工具
- **Axios** - HTTP 客户端

### AI 能力
- **通义千问 qwen-plus** - 主力对话模型
- **阿里云知识库服务** - 云端 RAG
- **Spring AI VectorStore** - 本地向量存储

## 🚀 快速开始

### 环境要求

- JDK 17+
- Node.js 18+ (前端)
- Maven 3.8+

### 配置 API Key

编辑 `src/main/resources/application-local.yml`：

```yaml
spring:
  ai:
    dashscope:
      api-key: your-dashscope-api-key

search-api:
  api-key: your-searchapi-key
```

### 启动后端

```bash
# 进入项目目录
cd dog-ai-agent

# 编译打包
mvn clean package -DskipTests

# 运行
java -jar target/dog-ai-agent-0.0.1-SNAPSHOT.jar
```

后端服务启动后访问：
- API 文档：http://localhost:8123/api/swagger-ui.html
- 健康检查：http://localhost:8123/api/health

### 启动前端

```bash
# 进入前端目录
cd dog-ai-agent-fronted

# 安装依赖
npm install

# 开发模式启动
npm run dev
```

## 📖 功能说明

### 1. AI 对话

支持多轮对话，自动保存对话历史：

```java
// 同步对话
GET /api/ai/travel_app/chat/sse?message=帮我规划杭州三日游&chatId=123

// 流式对话（SSE）
GET /api/ai/travel_app/chat/sse?message=...&chatId=123
```

### 2. 结构化输出

自动生成结构化的旅游规划报告：

```java
TravelReport report = travelApp.doChatWithReport("规划北京五日游", "chat-001");
// 返回: { title: "小王的旅游安排报告", suggestions: [...] }
```

### 3. RAG 知识库

基于旅游知识库的智能问答，内置旅游前/中/后常见问题：

```java
String answer = travelApp.doChatWithRag("如何选择旅游目的地？", "chat-001");
```

### 4. 工具调用

AI 自动调用工具完成复杂任务：

- **WebSearchTool** - 百度搜索获取实时信息
- **WebScrapingTool** - 抓取网页内容
- **PDFGenerationTool** - 生成 PDF 旅游报告
- **FileOperationTool** - 文件读写操作
- **ResourceDownloadTool** - 下载网络资源

### 5. MCP 协议

支持 Model Context Protocol，已集成：

- **高德地图 MCP** - 地理位置查询、路线规划
- **自定义 MCP Server** - 图片搜索等扩展能力

### 6. DogManus 智能体

超级智能体，自主规划和执行复杂任务：

```java
@GetMapping("/manus/chat")
public SseEmitter doChatWithManus(String message) {
    DogManus dogManus = new DogManus(allTools, dashscopeChatModel);
    return dogManus.runStream(message);
}
```

## 🏛️ 架构设计

### Agent 架构

```
BaseAgent (抽象基类)
    │
    ├── ReActAgent (ReAct 推理框架)
    │       │
    │       └── ToolCallAgent (工具调用能力)
    │               │
    │               └── DogManus (超级智能体)
```

### 核心流程

```
用户输入 → ChatClient → Advisor 链 → AI Model → 工具调用 → 响应输出
                ↓
         ChatMemory (对话记忆)
                ↓
         VectorStore (RAG 知识库)
```

## 📦 部署

### Docker 部署

```bash
# 构建镜像
docker build -t dog-ai-agent .

# 运行容器
docker run -p 8123:8123 dog-ai-agent
```

### 配置说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `server.port` | 服务端口 | 8123 |
| `spring.ai.dashscope.api-key` | 通义千问 API Key | - |
| `spring.ai.dashscope.chat.options.model` | 模型名称 | qwen-plus |
| `search-api.api-key` | SearchAPI 密钥 | - |

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License

## 🙏 致谢

- [Spring AI](https://spring.io/projects/spring-ai)
- [阿里云 DashScope](https://dashscope.aliyun.com/)
- [LangChain4j](https://langchain4j.dev/)
