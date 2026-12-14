CREATE EXTENSION IF NOT EXISTS vector;

-- 2. 创建 sys_user 表 (对应 User.java)
CREATE TABLE IF NOT EXISTS sys_user (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    -- 'ROLE_USER' (普通用户), 'ROLE_ADMIN' (管理员)
    role VARCHAR(50) NOT NULL DEFAULT 'ROLE_USER',
    -- (!!) 状态字段 (0=正常, 1=禁用)
    status SMALLINT NOT NULL DEFAULT 0,
    create_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- 3. 创建 recipe 表 (对应 Recipe.java)
-- (注意: 向量维度必须和 application.yaml 中 AI 模型的维度一致)
CREATE TABLE IF NOT EXISTS recipe (
    recipe_id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    ingredients TEXT,
    steps TEXT,
    taste VARCHAR(100),
    recipe_vector VECTOR(1024),
    create_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_recipe_vector_hnsw
ON recipe
USING HNSW (recipe_vector vector_cosine_ops);


-- 4. 创建 user_preference 表 (对应 UserPreference.java)
CREATE TABLE IF NOT EXISTS user_preference (
    preference_id SERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES sys_user(user_id) ON DELETE CASCADE,
    taboos TEXT[], -- 字符串数组
    tastes TEXT[], -- 字符串数组
    health_goal VARCHAR(255),
    preference_vector VECTOR(1024), -- 向量维度必须与 recipe 表一致
    update_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_preference_vector_hnsw
ON user_preference
USING HNSW (preference_vector vector_cosine_ops);

-- 5. (可选) 创建触发器自动更新 update_time
CREATE OR REPLACE FUNCTION trigger_set_timestamp()
RETURNS TRIGGER AS $$
BEGIN
  NEW.update_time = NOW();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER set_recipe_update_time
BEFORE UPDATE ON recipe
FOR EACH ROW
EXECUTE FUNCTION trigger_set_timestamp();

CREATE OR REPLACE TRIGGER set_user_update_time
BEFORE UPDATE ON sys_user
FOR EACH ROW
EXECUTE FUNCTION trigger_set_timestamp();

CREATE OR REPLACE TRIGGER set_preference_update_time
BEFORE UPDATE ON user_preference
FOR EACH ROW
EXECUTE FUNCTION trigger_set_timestamp();

-- 6. (UC-LIB-04) 用户菜谱收藏表 (多对多连接表)
CREATE TABLE IF NOT EXISTS user_recipe_favorite (
    user_id BIGINT NOT NULL REFERENCES sys_user(user_id) ON DELETE CASCADE,
    recipe_id BIGINT NOT NULL REFERENCES recipe(recipe_id) ON DELETE CASCADE,
    create_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,

    -- 复合主键, 确保一个用户只能收藏一个菜谱一次
    PRIMARY KEY (user_id, recipe_id)
);

-- 7. (UC-LIB-03) 菜谱评论与评分表
CREATE TABLE IF NOT EXISTS recipe_review (
    review_id SERIAL PRIMARY KEY,
    recipe_id BIGINT NOT NULL REFERENCES recipe(recipe_id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES sys_user(user_id) ON DELETE CASCADE,

    score SMALLINT NOT NULL CHECK (score >= 1 AND score <= 10), -- 评分 (1-10)
    comment TEXT, -- 评论内容

    create_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (recipe_id, user_id)
);

-- 8. (UC-TOOL-01) 购物清单关联表 (多对多)
CREATE TABLE IF NOT EXISTS user_shopping_list_recipe (
    user_id BIGINT NOT NULL REFERENCES sys_user(user_id) ON DELETE CASCADE,
    recipe_id BIGINT NOT NULL REFERENCES recipe(recipe_id) ON DELETE CASCADE,
    create_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,

    -- 复合主键, 确保一个菜谱在清单中只出现一次
    PRIMARY KEY (user_id, recipe_id)
);

-- 9. (UC-TOOL-02) 用户周餐桌计划表
CREATE TABLE IF NOT EXISTS user_meal_plan (
    user_id BIGINT PRIMARY KEY NOT NULL REFERENCES sys_user(user_id) ON DELETE CASCADE,

    -- (核心) 使用 jsonb 类型存储灵活的餐桌计划
    -- 结构: { "monday": {"lunch": [101], "dinner": [102]}, ... }
    plan_data JSONB,

    update_time TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);
