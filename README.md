# Chef Brain

**What can I cook with what I have?** Search recipes by meaning, ask questions about the collection, then drag recipes into a weekly lunch and dinner plan. The app pairs Vue 3 with Spring AI and PostgreSQL. Recipe and preference vectors share a 1,024-dimensional space.

[Watch the original demo on Bilibili](https://www.bilibili.com/video/BV1WNCGBSEUx/) · [中文使用说明](README.zh-CN.md)

## Run locally

Use JDK 21, Maven, Node 22.12+ and Docker Compose. From the repository root, set a DashScope key with access to the configured chat and embedding models in your shell as `OPENAI_API_KEY`. The variable name follows the OpenAI-compatible client. Prompts and text for embedding go to the provider. Use sample ingredients and preferences.

For a **fresh** local installation, generate credentials once and keep them in a local secret store. On subsequent runs reuse those values with the existing volumes.

```sh
export POSTGRES_PASSWORD="$(openssl rand -hex 24)"
export MINIO_ROOT_PASSWORD="$(openssl rand -hex 24)"
export JWT_SECRET="$(openssl rand -hex 64)"
docker compose up -d
docker compose ps
# Once PostgreSQL and MinIO are ready
(cd chef-brain-server && mvn spring-boot:run)
```

In another terminal run `cd chef-brain-web && npm ci && npm run dev`. Open the local URL printed by Vite. The API listens on localhost port 8080. Compose runs infrastructure only. PostgreSQL loads init.sql on first initialization. The schema starts empty, so add recipes before testing retrieval.

## Try one meal

Start with a recipe you have added. Search for it by an ingredient, open the result, and drag it into Monday lunch. Save, reload and check that the same recipe appears. This checks retrieval and persistence separately from the model's prose.

Build with `mvn -DskipTests package` in chef-brain-server and `npm run build` in chef-brain-web. The latter runs Vue type checking before bundling.

## License

The original code in this project is licensed under the [Apache License, Version 2.0](LICENSE). Third-party dependencies, models and assets remain subject to their own licenses.
