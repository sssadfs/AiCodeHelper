# AiCodeHelper

基于 Spring Boot 3 + LangChain4j 构建的 AI 编程助手，集成阿里云百炼 DashScope（通义千问）大模型，逐步演示从基础对话到 RAG、MCP 工具调用等完整 AI 应用开发流程。

## 技术栈

| 技术 | 版本 | 说明 |
|---|---|---|
| Java | 17+ | 运行环境 |
| Spring Boot | 3.5.4 | 应用框架 |
| LangChain4j | 1.17.0-beta27 | LLM 集成框架 |
| MyBatis-Plus | 3.5.7 | ORM 框架 |
| MySQL | 8.x | 持久化存储 |
| DashScope SDK | — | 阿里云百炼模型调用 |
| Vue.js + Element UI | — | 前端聊天界面 |

## 项目结构

```
src/main/java/org/sdau/aicodehelper/
├── AiCodeHelperApplication.java      # 启动类
├── AiCodeHelperFactory.java          # AI 服务工厂（装配模型、记忆、工具）
├── AiCodeHelperService.java          # AI 服务接口（step01～step09 渐进式方法）
├── config/
│   ├── AiAssistantProperties.java    # RAG 自定义配置属性
│   └── EmbeddingStoreConfig.java     # 向量存储配置（内存模式）
├── controller/
│   └── ChatController.java           # 聊天 REST 接口
├── dto/
│   └── UserDto.java                  # 结构化输出示例 DTO
├── entity/
│   ├── ChatMemoryEntity.java         # 对话记忆实体
│   └── MessageEntity.java            # 聊天消息实体
├── mapper/
│   ├── ChatMemoryMapper.java         # 对话记忆 Mapper
│   └── MessageMapper.java            # 消息 Mapper
├── mcp/
│   └── McpConfig.java                # MCP 客户端配置（智谱 Web Search）
├── memory/
│   └── MyChatMemoryStore.java        # 自定义 MySQL 对话记忆存储
├── rag/
│   ├── KnowledgeBaseInitializer.java # 知识库文档向量化入库
│   └── RagConfig.java               # RAG 内容检索器配置
├── service/
│   ├── MessageService.java           # 消息服务接口
│   └── MessageServiceImpl.java       # 消息服务实现
└── tools/
    ├── FileSystemTools.java          # 文件系统工具（本地文件浏览）
    └── UsefulTools.java              # 通用工具（日期时间等）
```

## 快速开始

### 1. 环境准备

- JDK 17+
- MySQL 8.x
- Maven 3.8+

### 2. 创建数据库

```sql
CREATE DATABASE ai_code_helper DEFAULT CHARACTER SET utf8mb4;

-- 对话记忆表
CREATE TABLE chat_memory (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    memory_id   INT          NOT NULL,
    message_json LONGTEXT    NULL,
    message_count INT        NULL,
    create_time DATETIME     NULL,
    update_time DATETIME     NULL
);

-- 聊天消息表
CREATE TABLE message (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    sender      VARCHAR(50)  NULL,
    user_id     INT          NULL,
    content     TEXT         NULL,
    create_time DATETIME     NULL
);
```

### 3. 配置 API Key

本项目使用环境变量管理敏感密钥，**不要将 API Key 直接写入配置文件**。

**方式一：系统环境变量（推荐用于部署）**

```bash
# Linux / macOS
export DASHSCOPE_API_KEY=你的百炼API_Key
export ZHIPU_API_KEY=你的智谱API_Key
export MYSQL_PASSWORD=你的数据库密码

# Windows PowerShell
$env:DASHSCOPE_API_KEY="你的百炼API_Key"
$env:ZHIPU_API_KEY="你的智谱API_Key"
$env:MYSQL_PASSWORD="你的数据库密码"
```

**方式二：`.env` 文件（推荐用于本地开发）**

```bash
# 复制模板文件
cp .env.example .env

# 编辑 .env，填入真实的 API Key
```

> `.env` 文件已被 `.gitignore` 排除，不会被提交到 Git。
> IntelliJ IDEA 的 Run Configuration 支持直接加载 `.env` 文件（需安装 [EnvFile 插件](https://plugins.jetbrains.com/plugin/7861-envfile)）。

**所需环境变量一览：**

| 变量名 | 说明 | 获取地址 |
|---|---|---|
| `DASHSCOPE_API_KEY` | 阿里云百炼 API Key | [百炼控制台](https://bailian.console.aliyun.com/) |
| `ZHIPU_API_KEY` | 智谱 MCP Web Search API Key | [智谱开放平台](https://open.bigmodel.cn/) |
| `MYSQL_PASSWORD` | MySQL 数据库密码 | — |

### 4. 配置 RAG 知识库（可选）

在 `src/main/resources/docs/` 目录下放入文档（.txt、.md 等），然后在 `AiCodeHelperFactory` 中取消 `.contentRetriever(contentRetriever)` 的注释，并在 `KnowledgeBaseInitializer.ingestorDocument()` 方法上取消 `@PostConstruct` 的注释。

### 5. 启动项目

```bash
mvn spring-boot:run
```

启动后访问：
- 聊天界面：http://localhost:8080/chat.html
- 普通对话 API：`GET /chat/call?msg=你好`
- 流式对话 API：`GET /chat/stream?userMsg=你好`
- 聊天历史 API：`GET /chat/chatHistory`

## 功能概览

本项目通过 `AiCodeHelperService` 接口中的 9 个方法，逐步演示 LangChain4j 的核心能力：

| 方法 | 功能 | 技术点 |
|---|---|---|
| `step01Chat1` | 基础对话 | `@SystemMessage` 设定助手角色 |
| `step01Chat2` | 从文件加载系统提示词 | `fromResource` 加载外部 prompt 模板 |
| `step02MultiUserChat` | 多用户会话隔离 | `@MemoryId` + `MessageWindowChatMemory` 实现多用户记忆 |
| `step03PersistentMemoryChat` | 持久化对话记忆 | 自定义 `MyChatMemoryStore` 将对话存入 MySQL |
| `step04PromptEngineeringChat` | 提示词工程 | 通过 prompt 模板约束大模型输出 JSON 格式 |
| `step05StructuredOutputChat` | 结构化输出 | 直接返回 Java POJO（`UserDto`） |
| `step06StructuredOutputForRecord` | 结构化输出（Record） | 使用 Java Record 接收返回值 |
| `step07StreamChat` | 流式对话 | `Flux<String>` 实现 SSE 流式输出 |
| `step08RagChat` | RAG 检索增强生成 | `ContentRetriever` + 文档向量化 + 相似度检索 |
| `step09ToolChat` | MCP 工具调用 | 接入智谱 Web Search MCP Server 实现联网搜索 |

## 主要特性

### 多用户对话记忆

通过 `@MemoryId` 隔离不同用户的对话上下文，每个用户保留最近 10 条对话记录。记忆可配置为窗口模式（`MessageWindowChatMemory`）或持久化到 MySQL（`MyChatMemoryStore`）。

### RAG 检索增强生成

- 支持从本地文档目录加载文档，自动分割、向量化
- 使用 DashScope `text-embedding-v4` 模型生成向量
- 基于 `EmbeddingStoreContentRetriever` 进行语义检索
- 可配置最大检索数量、相似度阈值、分块大小

### MCP 工具集成

通过 LangChain4j MCP 客户端接入智谱 Web Search MCP Server，让大模型具备联网搜索能力：

```yaml
ai:
  mcp:
    zhipu-search:
      enabled: true
      api-key: <智谱API Key>
```

### 自定义工具

项目内置了两个 `@Tool` 工具供大模型自主调用：

- **FileSystemTools** — 列出本地目录文件
- **UsefulTools** — 获取当前北京时间

## API 接口

### 普通对话

```
GET /chat/call?msg=你的问题
```

返回纯文本回答。

### 流式对话

```
GET /chat/stream?userMsg=你的问题
```

返回 SSE 流式文本（`text/plain`），逐字符推送。

### 聊天历史

```
GET /chat/chatHistory
```

返回 JSON 格式的历史消息列表。

## 打包部署

```bash
mvn clean package -DskipTests
java -jar target/AiCodeHelper-0.0.1-SNAPSHOT.jar
```

> 注意：打包时需确保 MySQL 数据库已启动并完成建表，否则测试用例会失败。可添加 `-DskipTests` 跳过测试。
