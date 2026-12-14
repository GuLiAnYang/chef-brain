<template>
  <div class="home-container">
    <el-skeleton :loading="loading" animated>
      <template #template>
        <el-row :gutter="20">
          <el-col :span="6" v-for="i in 4" :key="i">
            <el-skeleton-item variant="image" style="width: 100%; height: 180px;" />
            <div style="padding: 14px;">
              <el-skeleton-item variant="p" style="width: 50%" />
            </div>
          </el-col>
        </el-row>
      </template>

      <template #default>
        <el-row :gutter="20" v-if="recommendList.length > 0">
          <el-col
            v-for="recipe in recommendList"
            :key="recipe.recipeId"
            :xs="24" :sm="12" :md="8" :lg="6"
          >
            <el-card class="recipe-card" shadow="hover" @click="gotoRecipeDetail(recipe.recipeId)">
              <img
                :src="recipe.cover || 'https://via.placeholder.com/400x300.png?text=No+Image'"
                class="recipe-image"
                :alt="recipe.name"
              />
              <div class="recipe-info">
                <span>{{ recipe.name }}</span>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-empty
          v-else
          description="暂无个性化推荐，请先去 '个人偏好' 完善您的口味画像"
        />
      </template>
    </el-skeleton>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPersonalizedApi, type RecipeSummaryDto } from '@/api/recommend'

const router = useRouter()
const loading = ref(true)
const recommendList = ref<RecipeSummaryDto[]>([]) // 存储推荐列表

// (UC-REC-01) 页面加载时获取“为你推荐”
onMounted(async () => {
  await fetchPersonalizedRecipes()
})

const fetchPersonalizedRecipes = async () => {
  try {
    loading.value = true
    // 接口文档 4.1: GET /api/v1/recommend/personalized
    const response = await getPersonalizedApi({ size: 20 })

    if (response.code === 200) {
      recommendList.value = response.data
    } else {
      ElMessage.error(response.message || '获取推荐失败')
    }
  } catch (error) {
    // request.ts 拦截器已处理 HTTP 错误
    console.error('Failed to fetch recommendations:', error)
  } finally {
    loading.value = false
  }
}

// (!!) 修正：去掉 ElMessage.info，实现真实跳转
const gotoRecipeDetail = (recipeId: number) => {
  router.push({ name: 'RecipeDetail', params: { id: recipeId } })
}

</script>

<style scoped>
.home-container {
  padding: 20px;
}

.recipe-card {
  cursor: pointer;
  margin-bottom: 20px;
}

.recipe-image {
  width: 100%;
  height: 180px; /* 固定高度 */
  object-fit: cover; /* 保持图片比例 */
  display: block;
}

.recipe-info {
  padding: 14px;
  text-align: center;
}

/* 移除 Card 的默认 padding，让图片占满 */
.recipe-card :deep(.el-card__body) {
  padding: 0;
}
</style>
