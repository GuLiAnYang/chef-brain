# Chef Brain

English · [简体中文](README.zh-CN.md)　·　Java 21 · Spring AI · pgvector · Vue 3

**What can I cook with tomatoes and eggs?** Ask the cooking assistant, compare recipes in your collection, then drag one into Monday’s lunch slot. The interface and sample prompts are in Chinese.

![From ingredients to up to three related recipes and a manually planned lunch](docs/workflow.svg)

[Watch the original demo](https://www.bilibili.com/video/BV1WNCGBSEUx/) · [Local setup](#local-setup) · [Troubleshooting](#troubleshooting)

## Three ways to pick dinner

| Try this | What happens | Entry point |
| --- | --- | --- |
| Find a familiar dish | Filter the catalog by keyword and taste. No model call is needed for the search. | `GET /api/v1/recipes/search` |
| Ask a question | Embed the question and retrieve up to three recipes. The assistant uses their names, descriptions and ingredients. | `POST /api/v1/ai/ask` |
| Cook with leftovers | Generate an idea from ingredients on hand. Treat it as a suggestion until you check it. | `POST /api/v1/ai/generate-recipe` |

**How to tell whether retrieval worked.** If the lookup returns no recipes, the assistant can still generate an answer. Search for a known recipe and check its vector before treating a fluent answer as evidence of a match.

## Local setup

Install JDK 21, Maven, Node.js 22.12+ and Docker Compose. Compose starts PostgreSQL 16 with pgvector and MinIO. Run the server and web client separately.

```sh
git clone https://github.com/GuLiAnYang/chef-brain.git
cd chef-brain
```

### 1. Configure a fresh installation

In a Bash or Zsh terminal, provide a DashScope key as `OPENAI_API_KEY`. This is the name used by the OpenAI-compatible client. The defaults are `qwen-turbo` and `text-embedding-v3`. Prompts and embedding inputs may go to the provider. Use sample data.

Generate the following values **once**. Store them privately and export the same values again when reusing volumes. The backend needs all four variables in its environment.

```sh
export POSTGRES_PASSWORD="$(openssl rand -hex 24)"
export MINIO_ROOT_PASSWORD="$(openssl rand -hex 24)"
export JWT_SECRET="$(openssl rand -hex 64)"
docker compose up -d
docker compose ps
```

### 2. Start both applications

Once the containers are ready, run the server in the same terminal.

```sh
(cd chef-brain-server && mvn spring-boot:run)
```

From the repository root in a second terminal, try a public search before starting Vite. Open the URL Vite prints.

```sh
curl -fsS --get http://localhost:8080/api/v1/recipes/search --data-urlencode 'keyword=番茄'
cd chef-brain-web
npm ci
npm run dev
```

### 3. Try a complete meal

[init.sql](init.sql) creates tables on first database initialization. It seeds **no recipes or administrator**. An empty list on first search is normal. Registration creates a regular user. To populate a new catalog, have the instance owner provision an administrator.

1. As an administrator, add a recipe named 番茄炒蛋 with ingredients and steps. Recipe embedding runs asynchronously.
2. Sign in and ask `番茄和鸡蛋能做什么？`. Compare the answer with the recipe.
3. Drag the recipe to Monday lunch, save and reload. The plan uses `PUT` and `GET /api/v1/tools/meal-plan`. Check the saved dish separately from the AI response.
4. Add a recipe to the shopping list and compare the ingredients with what is already in the fridge.

## Troubleshooting

| Symptom | First check |
| --- | --- |
| Tables missing | [Compose](docker-compose.yaml) mounts the initialization SQL for a fresh volume. Inspect the existing schema before changing it. |
| Search works but AI fails | Check the key, model access and [provider settings](chef-brain-server/src/main/resources/application.yaml). Database vectors and model output must both use 1,024 dimensions. |
| Images fail to load | Check MinIO on port 9000 and the configured bucket. Port 9001 is the console. |

## Code map

- [RecipeAIService](chef-brain-server/src/main/java/com/chefbrain/modules/recipe/service/RecipeAIService.java) · Recipe embeddings
- [AiAssistantService](chef-brain-server/src/main/java/com/chefbrain/modules/ai/service/AiAssistantService.java) · Retrieval, prompt construction and fallback
- [MealPlan.vue](chef-brain-web/src/views/tools/MealPlan.vue) · Drag-and-drop editing and save logic

Build locally with `mvn -DskipTests package` in chef-brain-server and `npm run build` in chef-brain-web. These check packaging and TypeScript compilation. Live storage and model calls need a configured instance.

## License

Original code is licensed under [Apache-2.0](LICENSE). Third-party libraries, models and assets retain their own terms.
