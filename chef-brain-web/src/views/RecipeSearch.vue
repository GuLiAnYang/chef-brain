<template>
  <div class="recipe-search-container">
    <el-card class="search-card">
      <el-form :model="searchParams" inline>
        <el-form-item label="关键词">
          <el-input v-model="searchParams.keyword"
          placeholder="搜索菜谱名、食材..."
            clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="口味">
          <el-select v-model="searchParams.taste"
          placeholder="筛选口味"
            clearable
            style="width: 150px;" >
            <el-option
              v-for="taste in metaStore.tastes"
              :key="taste"
              :label="taste"
              :value="taste"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            搜索
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="result-card" v-loading="loading">
      <el-row :gutter="20" v-if="!loading && recipeList.length > 0">
        <el-col
          v-for="recipe in recipeList"
          :key="recipe.recipeId"
          :xs="24" :sm="12" :md="8" :lg="6"
        >
          <el-card class="recipe-card" shadow="hover">
            <img
              :src="recipe.cover || 'https://via.placeholder.com/400x300.png?text=No+Image'"
              class="recipe-image"
              :alt="recipe.name"
              @click="gotoRecipeDetail(recipe.recipeId)"
            />
            <div class="recipe-info">
              <span class="recipe-name" @click="gotoRecipeDetail(recipe.recipeId)">
                {{ recipe.name }}
              </span>
              <div class="button-group" v-if="authStore.isAuthenticated">
                <el-button
                  :type="userStateStore.favoriteRecipeIds.has(recipe.recipeId) ? 'danger' : 'default'"
                  :icon="Star"
                  circle
                  class="action-button"
                  :title="userStateStore.favoriteRecipeIds.has(recipe.recipeId) ? '取消收藏' : '点击收藏'"
                  :loading="recipe.isFavoriteLoading"
                  @click.stop="handleToggleFavorite(recipe)"
                />
                <el-button
                  type="primary"
                  :icon="ShoppingCart"
                  circle
                  class="action-button"
                  title="加入购物清单"
                  @click.stop="handleAddToShoppingList(recipe)"
                  :loading="recipe.isAdding"
                  :disabled="userStateStore.shoppingListRecipeIds.has(recipe.recipeId)"
                />
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty
        v-if="!loading && recipeList.length === 0"
        description="未找到相关菜谱"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ShoppingCart, Star } from '@element-plus/icons-vue'
import { toggleFavoriteApi } from '@/api/interaction'
import { useUserStateStore } from '@/store/userState'
import { searchRecipesApi } from '@/api/recipe'
import type { RecipeSummaryDto } from '@/api/recommend'
import { addRecipeToShoppingListApi } from '@/api/tools'
import { useShoppingListStore } from '@/store/shoppingList'
import { useMetaStore } from '@/store/meta'
// 2. 导入 authStore
import { useAuthStore } from '@/store/auth'

type RecipeWithLoading = RecipeSummaryDto & {
  isAdding?: boolean;
  isFavoriteLoading?: boolean;
}
const router = useRouter()
const loading = ref(true)
const recipeList = ref<RecipeWithLoading[]>([])
const userStateStore = useUserStateStore()
// 3. 实例化 authStore
const authStore = useAuthStore()
const searchParams = reactive({
  keyword: '',
  taste: ''
})
const shoppingListStore = useShoppingListStore()
const metaStore = useMetaStore()

onMounted(() => {
  fetchRecipes()
  metaStore.fetchTastes()
  if (authStore.isAuthenticated) {
    userStateStore.fetchUserStates()
  }
})

const fetchRecipes = async () => {
  try {
    loading.value = true
    const response = await searchRecipesApi({
      keyword: searchParams.keyword || undefined,
      taste: searchParams.taste || undefined,
    })

    if (response.code === 200) {
      recipeList.value = response.data
    } else {
      ElMessage.error(response.message || '获取菜谱失败')
    }
  } catch (error) {
    console.error('Fetch recipes error:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchRecipes()
}

// 4. (此函数现在是安全的，因为按钮已受 v-if 保护)
const handleToggleFavorite = async (recipe: RecipeWithLoading) => {
  if (recipe.isFavoriteLoading) return
  recipe.isFavoriteLoading = true

  try {
    const response = await toggleFavoriteApi(recipe.recipeId)

    if (response.code === 200) {
      ElMessage.success(response.message)
      if (response.data.isFavorite) {
        userStateStore.addFavorite(recipe.recipeId)
      } else {
        userStateStore.removeFavorite(recipe.recipeId)
      }
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error: any) {
    console.error('Toggle favorite error:', error)
  } finally {
    recipe.isFavoriteLoading = false
  }
}

// 5. (此函数现在是安全的，因为按钮已受 v-if 保护)
const handleAddToShoppingList = async (recipe: RecipeWithLoading) => {
  if (recipe.isAdding) return
  recipe.isAdding = true

  try {
    const response = await addRecipeToShoppingListApi(recipe.recipeId)

    if (response.code === 200) {
      ElMessage.success(`'${recipe.name}' ${response.message}`)
      shoppingListStore.invalidateCache()
      userStateStore.addShoppingList(recipe.recipeId)
    } else {
      ElMessage.error(response.message || '添加失败')
    }
  } catch (error: any) {
    console.error('Add to shopping list error:', error)
  } finally {
    recipe.isAdding = false
  }
}

const gotoRecipeDetail = (recipeId: number) => {
  router.push({ name: 'RecipeDetail', params: { id: recipeId } })
}
</script>

<style scoped>
/* (样式保持不变) */
.recipe-search-container {
  padding: 20px;
}
.search-card {
  margin-bottom: 20px;
}
.recipe-card {
  margin-bottom: 20px;
}
.recipe-image {
  width: 100%;
  height: 160px;
  object-fit: cover;
  display: block;
  cursor: pointer;
}
.recipe-info {
  padding: 14px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.recipe-name {
  font-weight: bold;
  cursor: pointer;
}
.recipe-name:hover {
  color: var(--el-color-primary);
}
.recipe-card :deep(.el-card__body) {
  padding: 0;
}
.add-button {
  min-width: 32px;
  min-height: 32px;
}
</style>
