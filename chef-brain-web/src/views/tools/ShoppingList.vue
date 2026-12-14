<template>
  <div class="shopping-list-container">
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card v-loading="rawLoading">
          <template #header>
            <div class="card-header">
              <span>待购菜谱 ({{ rawRecipeList.length }})</span>
              <el-button
                type="primary"
                :icon="Refresh"
                @click="fetchRawRecipes"
                :loading="rawLoading"
                title="刷新列表"
                circle
              />
            </div>
          </template>

          <el-table :data="rawRecipeList" stripe class="raw-list-table">
            <el-table-column prop="name" label="菜谱名称" />
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button
                  type="danger"
                  :icon="Delete"
                  circle
                  size="small"
                  :loading="row.isDeleting"
                  @click="handleRemoveRecipe(row)"
                  title="从清单中移除"
                />
              </template>
            </el-table-column>
          </el-table>

          <el-empty
            v-if="!rawLoading && rawRecipeList.length === 0"
            description="购物清单为空。请在“菜谱库”中将菜谱添加到清单。"
          />
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card v-loading="aiLoading">
          <template #header>
            <div class="card-header">
              <span>智能购物清单</span>
              <el-button
                type="primary"
                :icon="MagicStick"
                @click="handleRefreshAiList"
                :loading="aiLoading"
                :disabled="rawRecipeList.length === 0"
              >
                AI 智能合并
              </el-button>
            </div>
          </template>

          <el-alert
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom: 20px;"
          >
            <template #title>
              智能合并
            </template>
            <p>
              此列表由 AI 自动合并。点击“AI 智能合并”按钮可强制 AI 重新分析您的“待购菜谱”列表。
            </p>
          </el-alert>

          <el-table :data="mergedList" border stripe v-if="!aiLoading && mergedList.length > 0">
            <el-table-column prop="name" label="食材名称" width="250" />
            <el-table-column prop="amount" label="合计数量" />
          </el-table>

          <el-empty
            v-if="!aiLoading && mergedList.length === 0"
            :description="rawRecipeList.length === 0 ? '请先添加菜谱' : '请点击“AI 智能合并”按钮'"
          />
          </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus' // (!!) 移除 ElMessageBox
import { Refresh, Delete, MagicStick } from '@element-plus/icons-vue'
import { storeToRefs } from 'pinia'
import { useShoppingListStore } from '@/store/shoppingList'
import { getRawRecipesInShoppingListApi, deleteRecipeFromShoppingListApi } from '@/api/tools'
import type { RecipeSummaryDto } from '@/api/recommend'
import { useUserStateStore } from '@/store/userState'

type RawRecipeWithLoading = RecipeSummaryDto & { isDeleting?: boolean }

const shoppingListStore = useShoppingListStore()
const userStateStore = useUserStateStore()
const { mergedList, isLoading: aiLoading } = storeToRefs(shoppingListStore)

const rawRecipeList = ref<RawRecipeWithLoading[]>([])
const rawLoading = ref(true)

onMounted(() => {
  fetchRawRecipes()
  shoppingListStore.fetchMergedList()
})

const fetchRawRecipes = async () => {
  rawLoading.value = true
  try {
    const response = await getRawRecipesInShoppingListApi()
    if (response.code === 200) {
      rawRecipeList.value = response.data
    } else {
      ElMessage.error(response.message || '获取待购菜谱失败')
    }
  } catch (error) {
    console.error('Fetch raw recipes error:', error)
  } finally {
    rawLoading.value = false
  }
}

// (!!) 优化：删除菜谱 (移除弹窗)
const handleRemoveRecipe = async (recipe: RawRecipeWithLoading) => {
  if (recipe.isDeleting) return

  recipe.isDeleting = true
  try {
    // 接口: DELETE /api/v1/tools/shopping-list/{recipeId}
    const response = await deleteRecipeFromShoppingListApi(recipe.recipeId)

    if (response.code === 200) {
      ElMessage.success(response.message || '移除成功')
      userStateStore.removeShoppingList(recipe.recipeId)
      shoppingListStore.invalidateCache()
      await fetchRawRecipes() // 刷新
    } else {
      ElMessage.error(response.message || '移除失败')
    }
  } catch (error: any) {
    console.error('Remove from shopping list error:', error)
  } finally {
    recipe.isDeleting = false
  }
}

const handleRefreshAiList = () => {
  shoppingListStore.invalidateCache()
  shoppingListStore.fetchMergedList()
}
</script>

<style scoped>
/* (样式保持不变) */
.shopping-list-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.raw-list-table {
  min-height: 200px; /* 避免空列表时太小 */
}
</style>
