<template>
  <div class="recipe-detail-container" v-loading="loading" element-loading-text="正在加载菜谱详情...">

    <el-row :gutter="20" v-if="recipe">

      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <h1>{{ recipe.name }}</h1>
                <el-tag size="large" class="taste-tag">{{ recipe.taste || '未知口味' }}</el-tag>
              </div>
              <el-button
                v-if="authStore.isAuthenticated"
                :type="isFavorite ? 'danger' : 'default'"
                :icon="Star"
                circle
                :loading="isFavoriteLoading"
                @click="handleToggleFavorite"
                :title="isFavorite ? '取消收藏' : '点击收藏'"
              />
            </div>
          </template>

          <img
            :src="recipe.cover || 'https://via.placeholder.com/400x300.png?text=No+Image'"
            class="recipe-image"
            :alt="recipe.name"
          />

          <el-divider content-position="left"><h3>菜谱描述</h3></el-divider>
          <p class="recipe-text-block">{{ recipe.description || '暂无描述' }}</p>

          <el-divider content-position="left"><h3>主要食材</h3></el-divider>
          <ul class="ingredient-list">
            <li v-for="(item, index) in processedIngredients" :key="index">
              {{ item }}
            </li>
          </ul>

          <el-divider content-position="left"><h3>烹饪步骤</h3></el-divider>

          <el-steps direction="vertical" :space="100">
             <el-step
              v-for="(step, index) in processedSteps"
              :key="index"
              :title="`步骤 ${index + 1}`"
              :description="step"
            />
          </el-steps>

        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="action-card-tabs">
          <el-tabs v-model="activeTab">

            <el-tab-pane label="评价菜谱" name="review" v-if="authStore.isAuthenticated">
              <el-form :model="reviewForm" ref="reviewFormRef" :rules="reviewRules" label-position="top">
                <el-form-item label="我的评分 (1-10)" prop="score">
                  <el-rate
                    v-model="reviewForm.score"
                    :max="10"
                    show-score
                    text-color="#ff9900"
                  />
                </el-form-item>
                <el-form-item label="我的评论" prop="comment">
                  <el-input
                    v-model="reviewForm.comment"
                    type="textarea"
                    :rows="3"
                    placeholder="非常好吃！"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="isReviewLoading" @click="handleSubmitReview">
                    提交评价
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="相似菜谱" name="similar">
              <el-skeleton :loading="isSimilarLoading" animated v-if="isSimilarLoading">
                 <template #template>
                    <div v-for="i in 3" :key="i" style="padding-bottom: 10px;">
                      <el-skeleton-item variant="text" style="width: 60%;" />
                    </div>
                 </template>
              </el-skeleton>

              <el-empty v-if="!isSimilarLoading && similarRecipes.length === 0" description="暂无相似菜谱" />

              <ul class="similar-list" v-if="!isSimilarLoading && similarRecipes.length > 0">
                <li
                  v-for="simRecipe in similarRecipes"
                  :key="simRecipe.recipeId"
                  class="similar-item"
                  @click="gotoSimilarRecipe(simRecipe.recipeId)"
                >
                  {{ simRecipe.name }}
                </li>
              </ul>
            </el-tab-pane>

          </el-tabs>
        </el-card>
      </el-col>

    </el-row>

    <el-empty v-if="!loading && !recipe" description="菜谱未找到 (404)">
      <el-button type="primary" @click="$router.push('/recipes')">返回菜谱库</el-button>
    </el-empty>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { getRecipeDetailApi, type RecipeDetailDto } from '@/api/recipe'
import { toggleFavoriteApi, addReviewApi, type ReviewRequestDto } from '@/api/interaction'
import { getSimilarApi, type RecipeSummaryDto } from '@/api/recommend'
import { useUserStateStore } from '@/store/userState'
// (!!) 3. 导入 authStore
import { useAuthStore } from '@/store/auth'

const route = useRoute()
const router = useRouter()
const userStateStore = useUserStateStore()
// (!!) 4. 实例化 authStore
const authStore = useAuthStore()

const loading = ref(true)
const recipe = ref<RecipeDetailDto | null>(null)
const recipeId = ref(route.params.id as string)
// (!!) 5. 修正：默认 Tab 应为 'similar'
const activeTab = ref('similar')

// --- 收藏 ---
const isFavorite = computed(() => {
  if (!userStateStore.isLoaded) return false
  return userStateStore.favoriteRecipeIds.has(Number(recipeId.value))
})
const isFavoriteLoading = ref(false)

// --- 评论 ---
const reviewFormRef = ref<FormInstance | null>(null)
const isReviewLoading = ref(false)
const reviewForm = reactive<ReviewRequestDto>({
  score: 0,
  comment: ''
})
const reviewRules = reactive<FormRules>({
  score: [{ required: true, message: '请提供评分', trigger: 'change', type: 'number', min: 1 }],
  comment: [{ required: true, message: '请输入评论内容', trigger: 'blur' }]
})

// --- 相似菜谱 ---
const similarRecipes = ref<RecipeSummaryDto[]>([])
const isSimilarLoading = ref(true)

const processedSteps = computed(() => {
  if (recipe.value && recipe.value.steps) {
    return recipe.value.steps.split('\n').filter(step => step.trim().length > 0)
  }
  return ['暂未填写步骤']
})

const processedIngredients = computed(() => {
  if (recipe.value && recipe.value.ingredients) {
    return recipe.value.ingredients.split('\n').filter(item => item.trim().length > 0)
  }
  return ['暂未填写食材']
})


onMounted(async () => {
  if (authStore.isAuthenticated) {
    await userStateStore.fetchUserStates()
  }
  await fetchRecipeDetail()
  await fetchSimilarRecipes()

  // (!!) 6. 动态设置默认 Tab
  activeTab.value = authStore.isAuthenticated ? 'review' : 'similar'
})

watch(() => route.params.id, (newId) => {
  if (newId && newId !== recipeId.value) {
    recipeId.value = newId as string
    loading.value = true
    recipe.value = null

    isFavoriteLoading.value = false
    reviewFormRef.value?.resetFields()
    // (!!) 7. 动态设置默认 Tab
    activeTab.value = authStore.isAuthenticated ? 'review' : 'similar'

    fetchRecipeDetail()
    fetchSimilarRecipes()
  }
})

const fetchRecipeDetail = async () => {
  try {
    loading.value = true
    const response = await getRecipeDetailApi(recipeId.value)
    if (response.code === 200) {
      recipe.value = response.data
    } else {
      ElMessage.error(response.message)
      recipe.value = null
    }
  } catch (error: any) {
    console.error('Fetch recipe detail error:', error)
    recipe.value = null
  } finally {
    loading.value = false
  }
}

const fetchSimilarRecipes = async () => {
  isSimilarLoading.value = true
  try {
    const response = await getSimilarApi(Number(recipeId.value), { size: 5 })
    if (response.code === 200) {
      similarRecipes.value = response.data
    } else {
      ElMessage.error(response.message || '获取相似菜谱失败')
    }
  } catch (error) {
    console.error('Fetch similar recipes error:', error)
  } finally {
    isSimilarLoading.value = false
  }
}

const gotoSimilarRecipe = (id: number) => {
  router.push({ name: 'RecipeDetail', params: { id } })
}

// (!!) 8. (此函数现在是安全的，因为按钮已受 v-if 保护)
const handleToggleFavorite = async () => {
  isFavoriteLoading.value = true
  try {
    const response = await toggleFavoriteApi(recipeId.value)
    if (response.code === 200) {
      if (response.data.isFavorite) {
        userStateStore.addFavorite(Number(recipeId.value))
      } else {
        userStateStore.removeFavorite(Number(recipeId.value))
      }
      ElMessage.success(response.message)
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('Toggle favorite error:', error)
  } finally {
    isFavoriteLoading.value = false
  }
}

// (!!) 9. (此函数现在是安全的，因为 Tab 选项卡已受 v-if 保护)
const handleSubmitReview = async () => {
  if (!reviewFormRef.value) return
  await reviewFormRef.value.validate(async (valid) => {
    if (valid) {
      isReviewLoading.value = true
      try {
        const response = await addReviewApi(recipeId.value, reviewForm)
        if (response.code === 200 || response.code === 201) {
          ElMessage.success(response.message || '评论成功')
          reviewFormRef.value?.resetFields()
        } else {
          ElMessage.error(response.message || '评论失败')
        }
      } catch (error: any) {
        console.error('Submit review error:', error)
      } finally {
        isReviewLoading.value = false
      }
    }
  })
}
</script>

<style scoped>
/* (样式保持不变) */
.recipe-detail-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}
.header-left h1 {
  margin: 0;
  font-size: 1.5em;
}
.taste-tag {
  font-size: 14px;
}

.recipe-image {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
  border-radius: var(--el-border-radius-base);
}

.recipe-text-block {
  font-size: 14px;
  line-height: 1.7;
  color: var(--el-text-color-regular);
  padding: 0 10px;
}
.ingredient-list {
  font-size: 14px;
  line-height: 1.8;
  color: var(--el-text-color-regular);
  padding-left: 30px;
}

.action-card-tabs {
  margin-bottom: 20px;
}
.action-card-tabs :deep(.el-tabs__content) {
  padding: 0;
}
.action-card-tabs :deep(.el-tab-pane) {
  padding-top: 15px;
}


.similar-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.similar-item {
  padding: 8px 0;
  cursor: pointer;
  font-size: 14px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.similar-item:last-child {
  border-bottom: none;
}
.similar-item:hover {
  color: var(--el-color-primary);
}

.el-steps :deep(.el-step__description) {
  white-space: pre-wrap;
  color: var(--el-text-color-primary);
}
.el-steps :deep(.el-step__title) {
  color: var(--el-text-color-primary);
}
</style>
