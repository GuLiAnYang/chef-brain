# Chef Brain

[English](README.md) · 简体中文　·　Java 21 · Spring AI · pgvector · Vue 3

**冰箱只剩番茄和鸡蛋，周一中午吃什么？** 问问烹饪助手，在菜谱库里挑一道合适的菜，再把它拖到周一午餐栏。

![从食材问题检索最多三道相关菜谱，再手动排入周一午餐](docs/workflow.svg)

[原版演示视频](https://www.bilibili.com/video/BV1WNCGBSEUx/) · [本地启动](#本地启动) · [常见问题](#常见问题)

## 三种选菜方式

| 尝试 | 处理方式 | 入口 |
| --- | --- | --- |
| 查一道熟悉的菜 | 用关键词和口味筛选菜谱，搜索本身无需调用模型。 | `GET /api/v1/recipes/search` |
| 问一道烹饪问题 | 将问题向量化，最多检索三道菜，把名称、描述和主要食材交给模型。 | `POST /api/v1/ai/ask` |
| 消耗剩余食材 | 从已有食材生成一道新菜的做法，使用前请核对建议。 | `POST /api/v1/ai/generate-recipe` |

**怎么知道检索是否生效？** 没找到菜谱时，模型仍可能直接给出回答。先用已知菜名搜索，再检查该菜的向量是否生成。仅凭回答流畅无法判断是否命中菜谱库。

## 本地启动

准备 JDK 21、Maven、Node.js 22.12 以上版本和 Docker Compose。Compose 启动带 pgvector 的 PostgreSQL 16 与 MinIO，后端和网页分别启动。

```sh
git clone https://github.com/GuLiAnYang/chef-brain.git
cd chef-brain
```

### 1. 配置新环境

在 Bash 或 Zsh 中将百炼 DashScope 密钥设为 `OPENAI_API_KEY`。变量名来自 OpenAI 兼容客户端。默认使用 `qwen-turbo` 和 `text-embedding-v3`，提问与向量化文本会发往服务商，请使用示例数据。

以下三个值**只生成一次**，请自行安全保管。复用数据卷时重新导出原值。启动后端的终端需要同时具备上述密钥和以下三个变量。

```sh
export POSTGRES_PASSWORD="$(openssl rand -hex 24)"
export MINIO_ROOT_PASSWORD="$(openssl rand -hex 24)"
export JWT_SECRET="$(openssl rand -hex 64)"
docker compose up -d
docker compose ps
```

### 2. 启动后端与网页

容器就绪后，在刚才设置环境变量的终端启动后端。

```sh
(cd chef-brain-server && mvn spring-boot:run)
```

另开终端，在仓库根目录先请求公开搜索接口，再启动前端。打开 Vite 输出的本地地址。

```sh
curl -fsS --get http://localhost:8080/api/v1/recipes/search --data-urlencode 'keyword=番茄'
cd chef-brain-web
npm ci
npm run dev
```

### 3. 完成一次排餐

[init.sql](init.sql) 在数据库首次初始化时建表，**不会预置菜谱和管理员**。第一次搜索返回空列表是正常现象。注册得到普通用户，首次录入菜谱需由环境维护者配置管理员。

1. 管理员录入一道「番茄炒蛋」，填写食材和步骤。菜谱向量在后台异步生成。
2. 登录后在烹饪问答输入「番茄和鸡蛋能做什么？」，对照已有菜谱查看回答。
3. 将菜谱拖到周一午餐栏，保存后刷新。周计划通过 `PUT` 写入、`GET` 读取同一个 `/api/v1/tools/meal-plan` 接口。单独确认刷新后菜名仍在。
4. 将菜谱加入购物清单，和冰箱里的食材对照，确定还缺什么。

## 常见问题

| 现象 | 排查方法 |
| --- | --- |
| 找不到表 | [Compose](docker-compose.yaml) 只在新数据卷初始化时执行脚本。已有卷先核对表结构。 |
| 能搜索但 AI 报错 | 检查密钥、模型权限和[服务端配置](chef-brain-server/src/main/resources/application.yaml)。数据库与嵌入模型都需要 1024 维。 |
| 图片不显示 | 核对 MinIO 的 9000 接口和存储桶。9001 是管理控制台。 |

## 源码导航

- [RecipeAIService](chef-brain-server/src/main/java/com/chefbrain/modules/recipe/service/RecipeAIService.java) · 菜谱向量生成
- [AiAssistantService](chef-brain-server/src/main/java/com/chefbrain/modules/ai/service/AiAssistantService.java) · 检索、提示构建与空结果处理
- [MealPlan.vue](chef-brain-web/src/views/tools/MealPlan.vue) · 拖拽编辑和保存

在 chef-brain-server 运行 `mvn -DskipTests package`，在 chef-brain-web 运行 `npm run build`。前者跳过测试打包，后者先检查类型再构建。对象存储与模型调用需另行联调。

## 许可证

项目原创代码采用 [Apache-2.0](LICENSE)。第三方库、模型和素材仍遵循各自的许可条款。
