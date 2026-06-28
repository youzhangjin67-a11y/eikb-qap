# 企业智能知识库问答平台

基于 Spring Boot 3、Vue 3、PGVector 和通义千问 DashScope 的企业知识库问答 MVP。当前版本聚焦本地可演示闭环：登录、知识库管理、PDF/DOCX 上传、文档切片向量化、RAG 问答、引用来源展示。

## 技术栈

- 后端：Spring Boot 3、Spring Security、JWT、MyBatis-Plus、PostgreSQL、PGVector、PDFBox、Apache POI
- AI：DashScope 通义千问文本生成、DashScope Embedding；未配置 API Key 时自动使用本地演示模式
- 前端：Vue 3、Vite、Element Plus、Axios、ECharts
- 部署：Docker Compose、Nginx

## 本地启动

1. 复制环境变量文件：

```bash
cp .env.example .env
```

2. 在 `.env` 中配置 `DASHSCOPE_API_KEY`。不配置也能跑通流程，但回答和向量会使用本地 mock。

3. 启动：

```bash
docker compose up --build
```

4. 访问：

- 前端：http://localhost:5173
- 后端：http://localhost:8080
- PostgreSQL：localhost:5432，库名 `eikb_qap`

## 演示流程

1. 注册或登录演示账号。
2. 新建知识库。
3. 上传 PDF 或 DOCX 文档。
4. 等待文档状态变为 `READY`。
5. 创建会话并围绕文档内容提问。
6. 在右侧查看召回引用片段和相似度分数。

## API 概览

- `POST /api/auth/register`：注册演示用户
- `POST /api/auth/login`：登录并获取 JWT
- `GET /api/kbs`：知识库列表
- `POST /api/kbs`：创建知识库
- `PUT /api/kbs/{kbId}`：更新知识库
- `DELETE /api/kbs/{kbId}`：删除知识库
- `POST /api/kbs/{kbId}/documents/upload`：上传 PDF/DOCX
- `GET /api/kbs/{kbId}/documents`：查看文档状态
- `POST /api/chat/sessions`：创建问答会话
- `POST /api/chat/sessions/{sessionId}/ask`：提交问题
- `GET /api/chat/sessions/{sessionId}/messages`：查看历史消息

## 后续增强

- 后端补断点续传和分片合并接口。
- 增加更细粒度 RBAC、知识库协作授权。
- 将 Agent 编排升级为可配置流程。
- 接入线上 Nginx HTTPS 和域名证书自动续期。
