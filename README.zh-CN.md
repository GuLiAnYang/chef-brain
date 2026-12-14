# Chef Brain · 今天吃什么

从冰箱里剩下的食材出发，查找菜谱、询问做法，再把想吃的菜拖到一周的午餐和晚餐栏里。

[原版演示视频](https://www.bilibili.com/video/BV1WNCGBSEUx/) · [启动命令](README.md#run-locally)

使用 JDK 21、Maven、Node 22.12 及以上版本和 Docker Compose。将通义千问兼容接口的密钥设为环境变量 `OPENAI_API_KEY`。对话与向量化会调用外部服务，请用示例数据试用。

首次启动前保存好本地数据库、对象存储和 JWT 的密钥。再次启动时沿用原值。Compose 只启动 PostgreSQL 和 MinIO，后端与前端需要分别启动。SQL 仅在新数据卷初始化时执行，默认不带菜谱。先录入一道菜，再测试检索、排餐和保存后刷新。

## 许可证

本项目的原创代码采用 [Apache-2.0 许可证](LICENSE)。第三方依赖、模型和素材遵循各自的许可条款。
