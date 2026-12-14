package com.chefbrain.modules.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chefbrain.modules.ai.dto.*;
import com.chefbrain.modules.profile.entity.UserPreference;
import com.chefbrain.modules.profile.service.UserPreferenceService;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import com.chefbrain.modules.tools.dto.DayPlanDto;
import com.chefbrain.modules.tools.dto.MealPlanDto;
import com.chefbrain.modules.tools.dto.MergedShoppingListDto;
import com.chefbrain.modules.tools.dto.ShoppingListItemDto;
import com.chefbrain.modules.tools.service.MealPlanService;
import com.chefbrain.security.utils.SecurityUtils;
import com.pgvector.PGvector; // 1. (!! 修正 !!) 确保导入 PGvector
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.ai.parser.BeanOutputParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service; // (移除了 @Qualifier，在您的配置中非必需)
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 模块五：Spring AI 智能助手
 * 业务逻辑实现
 * @author Anyang
 */
@Slf4j
@Service
public class AiAssistantService {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private EmbeddingClient embeddingClient;

    @Autowired
    private UserPreferenceService userPreferenceService;

    @Autowired
    private MealPlanService mealPlanService;

    private static final Map<Integer, String> DAY_MAP = Map.of(
            1, "monday", 2, "tuesday", 3, "wednesday",
            4, "thursday", 5, "friday", 6, "saturday", 7, "sunday"
    );


    /**
     * AI 膳食规划
     */
    public PlanMealResponse planMeals(PlanMealRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 处理 types 列表
        List<String> types = request.getTypes();
        String mealTypeString = "餐";

        if (types != null && !types.isEmpty()) {
            // ["lunch"] -> "午餐", ["lunch", "dinner"] -> "午餐和晚餐"
            mealTypeString = types.stream()
                    .map(type -> "lunch".equals(type) ? "午餐" : "晚餐")
                    .collect(Collectors.joining("和"));
        }

        log.info("[AI-Plan] 收到用户 {} 的膳食规划请求: {} 天, {}",
                currentUserId, request.getDays(), mealTypeString);

        // 1. (获取偏好) 获取当前用户的偏好实体
        UserPreference preference = userPreferenceService.getOrCreateByUserId(currentUserId);

        // 1.1 构筑偏好文本
        String healthGoal = preference.getHealthGoal() != null ? preference.getHealthGoal() : "无特定目标";
        String taboos = (preference.getTaboos() != null && !preference.getTaboos().isEmpty()) ?
                String.join(", ", preference.getTaboos()) : "无";

        log.info("[AI-Plan] 用户 {} 的偏好: 目标={}, 禁忌={}", currentUserId, healthGoal, taboos);

        // 2. (检索 R)
        // 根据用户的偏好向量，从数据库中召回 Top 20 相关的菜谱作为 AI 的“知识库”
        List<Recipe> relevantRecipes = recipeService.findPersonalizedRecipes(currentUserId, 20);
        String contextRecipes = "无";

        // 如果个性化推荐 (RAG) 失败 (例如用户画像向量为空)，则提供一个通用菜谱列表作为备选
        if (relevantRecipes == null || relevantRecipes.isEmpty()) {
            log.warn("[AI-Plan] 未能为用户 {} 召回任何 *个性化* 菜谱，启用通用菜谱备选...", currentUserId);
            // (!! 从数据库中获取最多 20 个菜谱作为备选知识库)
            relevantRecipes = recipeService.list(
                    new LambdaQueryWrapper<Recipe>().last("LIMIT 20")
            );
        }

        if (relevantRecipes != null && !relevantRecipes.isEmpty()) {
            contextRecipes = relevantRecipes.stream()
                    .map(Recipe::getName)
                    .collect(Collectors.joining("\n"));
            log.info("[AI-Plan] 成功召回 {} 个相关菜谱名称作为上下文", relevantRecipes.size());
        } else {
            log.warn("[AI-Plan] 严重警告：数据库中连通用菜谱也未能找到！AI 将无法规划。");
            // (此时 contextRecipes 仍为 "无")
        }

        // 3. (增强 A / 生成 G) 定义输出解析器
        BeanOutputParser<PlanMealResponse> outputParser =
                new BeanOutputParser<>(PlanMealResponse.class);

        // 4. (增强 A) 构建 Prompt
        String promptString = """
            你是一个专业的营养师和膳食规划助手。
            请根据用户的 [健康目标] 和 [饮食禁忌]，为用户制定一个 {days} 天的 {type} 计划。

            [健康目标]: {healthGoal}
            [饮食禁忌]: {taboos}

            (RAG 约束 - 极其重要):
            1. 你必须且仅能从以下 [系统菜谱库] 列表中选择菜谱名称来填充 "meal" 字段。
            2. 你的计划必须包含 {days} 天。
            3. (!!) 你的计划必须为每一天包含 {type}。例如，如果用户请求 "午餐和晚餐"，你每天都必须提供一个午餐和一个晚餐。
            4. (!!) 你必须在 "type" 字段中准确标注 "午餐" 或 "晚餐"。
            5. 不允许编造 [系统菜谱库] 中不存在的菜谱名。

            [系统菜谱库]:
            {contextRecipes}

            (输出约束):
            你必须严格按照以下 JSON 格式返回，不得包含 "```json" 标记：
            {format}
            """;

        PromptTemplate promptTemplate = new PromptTemplate(promptString);
        Prompt prompt = promptTemplate.create(Map.of(
                "days", request.getDays(),
                "type", mealTypeString,
                "healthGoal", healthGoal,
                "taboos", taboos,
                "contextRecipes", contextRecipes,
                "format", outputParser.getFormat()
        ));

        log.debug("[AI-Plan] 最终 Prompt: {}", prompt.getContents());

        // 5. (生成 G) 调用 AI
        try {
            ChatResponse chatResponse = chatClient.call(prompt);
            String aiResponseContent = chatResponse.getResult().getOutput().getContent();
            log.info("[AI-Plan] AI (通义千问) 膳食规划响应成功，正在解析 JSON...");
            log.debug("[AI-Plan] 原始响应: {}", aiResponseContent);

            PlanMealResponse response = outputParser.parse(aiResponseContent);
            log.info("[AI-Plan] AI 响应解析 Pojo 成功");
            return response;

        } catch (Exception e) {
            log.error("[AI-Plan] AI 膳食规划响应 JSON 解析失败! 原始响应: {}", e.getMessage(), e);
            if (e instanceof RestClientException) {
                throw (RestClientException) e;
            }
            throw new RuntimeException("AI 生成膳食规划时响应格式错误");
        }
    }

    /**
     * (核心) AI 烹饪问答 (RAG)
     * 实现 RAG -> Fallback 逻辑
     */
    public AskResponse generateRAGAnswer(AskRequest request) {
        String question = request.getQuestion();
        log.info("[AI-RAG] 收到 RAG 请求，问题: {}", question);

        // 1. (检索 R) 将用户问题向量化
        log.debug("[AI-RAG] 步骤 1: 将问题向量化...");
        List<Double> questionVectorList = embeddingClient.embed(question);
        PGvector questionPgVector = convertToPGvector(questionVectorList);

        if (questionPgVector == null) {
            log.warn("[AI-RAG] 向量化失败，返回空向量");
            return new AskResponse("抱歉，处理您的问题时出现错误，无法生成向量。");
        }

        // 2. (检索 R) 在 PGVector 中查找相似的菜谱 (召回 Top 3)
        log.debug("[AI-RAG] 步骤 2: 在 PGVector 中检索相似菜谱...");
        List<Recipe> relatedRecipes = recipeService.findRecipesByVector(questionPgVector, 3);

        // 3. 决策 RAG 路径还是 Fallback 路径
        String promptString;
        Map<String, Object> promptParams = new HashMap<>();
        promptParams.put("question", question);

        if (relatedRecipes != null && !relatedRecipes.isEmpty()) {
            //  3.1 RAG 路径
            log.info("[AI-RAG] 路径决策：RAG (召回 {} 个菜谱)", relatedRecipes.size());

            // (增强 A) 构建 RAG 上下文 (Context)
            String context = relatedRecipes.stream()
                    .map(recipe -> String.format(
                            "菜谱名称: %s, 描述: %s, 主要食材: %s",
                            recipe.getName(),
                            recipe.getDescription(),
                            recipe.getIngredients()
                    ))
                    .collect(Collectors.joining("\n"));

            promptParams.put("context", context);

            // (增强 A) 使用严格的 RAG 提示词
            promptString = """
                你是一个专业、友好的烹饪助手。
                请严格基于以下 [系统知识库]（即菜谱上下文）来回答用户的 [问题]。

                [系统知识库]:
                {context}

                [问题]:
                {question}

                (约束：回答格式为普通文本，请不要使用Markdown格式，如果[系统知识库]中的信息足以回答问题，请使用它。如果[系统知识Wå]为"无"或内容不相关，请利用你广泛的烹饪知识来提供一个有帮助的、高质量的回答，但需要提示用户当前生成的结果是基于LLM调用获得。)
                """;
        } else {
            //  3.2 Fallback 路径 (通用 AI)
            log.info("[AI-RAG] 路径决策：Fallback (未召回菜谱，使用 AI 通用知识)");

            // (增强 A) 使用通用的 AI 提示词
            promptString = """
                你是一个专业、友好的烹饪助手。
                用户向你提出了一个烹饪问题。

                [问题]:
                {question}

                (约束：请直接回答这个问题。由于没有在本地知识库中找到相关菜谱，请利用你广泛的烹饪知识来提供一个有帮助的、高质量的回答。)
                """;
            // promptParams 中只有 question
        }


        // 4. (生成 G) 构建 Prompt
        PromptTemplate promptTemplate = new PromptTemplate(promptString);
        Prompt prompt = promptTemplate.create(promptParams);

        log.debug("[AI-RAG] 步骤 4: 最终 Prompt: {}", prompt.getContents());

        // 5. (生成 G) 调用 ChatClient
        ChatResponse chatResponse = chatClient.call(prompt);
        String answer = chatResponse.getResult().getOutput().getContent();

        log.info("[AI-RAG] 步骤 5: AI (通义千问) 响应成功");
        return new AskResponse(answer);
    }

    /**
     * “冰箱有啥”菜谱生成
     */
    public GeneratedRecipeResponse generateRecipeFromIngredients(List<String> ingredients) {
        log.info("开始调用 AI (通义千问) 生成菜谱，食材: {}", ingredients);

        // 1. (AI) 定义输出解析器 (让 AI 返回 JSON 而不是纯文本)
        BeanOutputParser<GeneratedRecipeResponse> outputParser =
                new BeanOutputParser<>(GeneratedRecipeResponse.class);

        // 2. (AI) 构建 Prompt 模板
        String promptString = """
            你是一个经验丰富的高级厨师。请根据用户提供的以下食材：
            {ingredients}

            生成一道美味、步骤清晰的菜谱。

            (约束：你必须严格按照以下 JSON 格式返回，不得包含 "```json" 标记)：
            {format}
            """;

        PromptTemplate promptTemplate = new PromptTemplate(promptString);

        // 3. (AI) 填充模板
        Prompt prompt = promptTemplate.create(Map.of(
                "ingredients", String.join(", ", ingredients),
                "format", outputParser.getFormat()
        ));

        log.debug("AI 生成菜谱 - 最终 Prompt: {}", prompt.getContents());

        // 4. (AI) 调用 ChatClient
        ChatResponse chatResponse = chatClient.call(prompt);
        String aiResponseContent = chatResponse.getResult().getOutput().getContent();

        log.info("AI (通义千问) 响应成功，正在解析 JSON...");
        log.debug("AI 原始响应: {}", aiResponseContent);

        // 5. (AI) 解析 AI 返回的 JSON 字符串为 Java Pojo
        try {
            GeneratedRecipeResponse generatedRecipe = outputParser.parse(aiResponseContent);
            log.info("AI 响应解析 Pojo 成功: {}", generatedRecipe.getName());
            return generatedRecipe;
        } catch (Exception e) {
            log.error("AI 响应 JSON 解析失败! 原始响应: {}", aiResponseContent, e);
            // 检查 e 的根本原因，如果是 AI 调用失败，则抛出 RestClientException
            if (e.getCause() instanceof RestClientException) {
                throw (RestClientException) e.getCause();
            }
            throw new RuntimeException("AI 生成菜谱时响应格式错误");
        }
    }

    /**
     * RAG 步骤 1.1 所需的辅助方法
     * 辅助方法：将 List<Double> 转换为 PGvector 对象
     */
    private PGvector convertToPGvector(List<Double> vectorList) {
        if (vectorList == null || vectorList.isEmpty()) {
            log.warn("convert To PGvector 失败：输入的 vectorList 为空");
            return null;
        }
        float[] vecArray = new float[vectorList.size()];
        for (int j = 0; j < vectorList.size(); j++) {
            vecArray[j] = vectorList.get(j).floatValue();
        }
        return new PGvector(vecArray);
    }

    /**
     * 智能合并购物清单
     */
    public List<ShoppingListItemDto> mergeIngredients(List<String> ingredientLists) {
        if (ingredientLists == null || ingredientLists.isEmpty()) {
            log.info("[AI-Merge] 食材列表为空，无需合并");
            return Collections.emptyList();
        }

        log.info("[AI-Merge] 收到 {} 个菜谱的食材列表，准备调用 AI 进行合并...", ingredientLists.size());

        // 1. 将多个菜谱的食材字符串列表合并为单一的上下文
        String context = String.join("\n---\n", ingredientLists);

        // 2. 定义 AI 输出格式
        BeanOutputParser<MergedShoppingListDto> outputParser =
                new BeanOutputParser<>(MergedShoppingListDto.class);

        // 3. 构建 Prompt
        String promptString = """
            你是一个严谨的购物清单助手。
            请智能解析并合并以下所有 [食材列表] 中的同类项。

            [食材列表]:
            {context}

            (合并规则):
            1. 准确识别食材名称 (例如 "鸡蛋" 和 "笨鸡蛋" 应合并为 "鸡蛋")。
            2. 智能合并单位 (例如 "1个" + "2个" = "3个"; "100g" + "0.5kg" = "600g")。
            3. 对于无法合并的单位 (如 "少许", "适量")，请保留原样，例如 "葱: 少许, 适量"。

            (输出约束):
            你必须严格按照以下 JSON 格式返回合并后的结果，不得包含 "```json" 标记：
            {format}
            """;

        PromptTemplate promptTemplate = new PromptTemplate(promptString);
        Prompt prompt = promptTemplate.create(Map.of(
                "context", context,
                "format", outputParser.getFormat()
        ));

        log.debug("[AI-Merge] 最终 Prompt: {}", prompt.getContents());

        // 4. (生成 G) 调用 AI
        try {
            ChatResponse chatResponse = chatClient.call(prompt);
            String aiResponseContent = chatResponse.getResult().getOutput().getContent();
            log.info("[AI-Merge] AI (通义千问) 智能合并响应成功，正在解析 JSON...");
            log.debug("[AI-Merge] 原始响应: {}", aiResponseContent);

            MergedShoppingListDto response = outputParser.parse(aiResponseContent);

            return response.getItems(); // (返回包装器内的列表)

        } catch (Exception e) {
            log.error("[AI-Merge] AI 智能合并响应 JSON 解析失败! 原始响应: {}", e.getMessage(), e);

            if (e instanceof RestClientException) {
                throw (RestClientException) e; // (如果是 AI 调用失败，直接抛出)
            }
            throw new RuntimeException("AI 解析购物清单时响应格式错误"); // (如果是 JSON 解析失败)
        }
    }
    /**
     * 4. 新增：(新功能) 保存 AI 膳食规划
     * 将 AI (PlanMealResponse) 转换为 MealPlanDto 并保存
     */
    @Transactional
    public void saveAiPlanToUserMealPlan(Long userId, PlanMealResponse aiPlan) {
        log.info("[AI-Save] Service: 正在为用户 {} 转换并保存 AI 规划...", userId);

        if (aiPlan == null || aiPlan.getPlan() == null || aiPlan.getPlan().isEmpty()) {
            throw new IllegalArgumentException("AI 规划为空，无法保存");
        }

        // 1. 提取 AI 规划中的所有 *唯一* 菜谱名称
        Set<String> recipeNames = aiPlan.getPlan().stream()
                .map(MealInPlan::getMeal)
                .collect(Collectors.toSet());

        // 2. (数据库) 根据名称批量查询菜谱实体
        List<Recipe> recipes = recipeService.list(
                new LambdaQueryWrapper<Recipe>().in(Recipe::getName, recipeNames)
        );

        // 3. (核心) 创建一个 (菜谱名称 -> 菜谱ID) 的映射
        Map<String, Long> nameToIdMap = recipes.stream()
                .collect(Collectors.toMap(Recipe::getName, Recipe::getRecipeId, (id1, id2) -> id1));

        log.debug("[AI-Save] 成功将 {} 个菜谱名称映射到 ID", nameToIdMap.size());

        // 4. (转换) 创建用于保存的 DTO (餐桌计划格式)
        MealPlanDto mealPlanToSave = new MealPlanDto();

        // 5. (转换) 遍历 AI 返回的 `plan` 列表
        for (MealInPlan item : aiPlan.getPlan()) {
            String dayName = DAY_MAP.get(item.getDay()); // e.g., 1 -> "monday"
            Long recipeId = nameToIdMap.get(item.getMeal()); // e.g., "红烧鱼" -> 101

            if (dayName == null || recipeId == null) {
                log.warn("[AI-Save] 跳过无效条目: Day={}, Meal={}, ID={}", item.getDay(), item.getMeal(), recipeId);
                continue;
            }

            // 6. (转换) 获取或创建 "monday" 对应的 DayPlanDto
            DayPlanDto dayPlan = mealPlanToSave.getDays().computeIfAbsent(dayName, k -> new DayPlanDto());

            // 7. (转换) 填充数据
            if ("午餐".equals(item.getType())) {
                if (dayPlan.getLunch() == null) {
                    dayPlan.setLunch(new ArrayList<>());
                }
                dayPlan.getLunch().add(recipeId);
            } else if ("晚餐".equals(item.getType())) {
                if (dayPlan.getDinner() == null) {
                    dayPlan.setDinner(new ArrayList<>());
                }
                dayPlan.getDinner().add(recipeId);
            }
        }

        log.info("[AI-Save] AI 规划已转换为 MealPlanDto 格式，准备调用 updateMealPlan...");

        // 8. (保存) 调用周餐桌计划服务，覆盖保存
        mealPlanService.updateMealPlan(userId, mealPlanToSave);

        log.info("[AI-Save] 用户 {} 的 AI 规划已成功保存！", userId);
    }
}
