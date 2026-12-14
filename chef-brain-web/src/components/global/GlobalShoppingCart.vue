<template>
  <div>
    <el-badge :value="rawList.length" :hidden="rawList.length === 0" class="cart-fab-badge">
      <el-button
        type="warning"
        :icon="ShoppingCart"
        circle
        size="large"
        class="cart-fab"
        @click="drawerVisible = true"
      />
    </el-badge>

    <el-drawer
      v-model="drawerVisible"
      title="待购菜谱清单"
      direction="rtl"
      size="400px"
      @open="fetchRawList"
    >
      <div v-loading="loading">
        <el-alert
          title="这是您的待购菜谱列表"
          description="您可以在此管理列表，删除菜谱将自动更新全局状态和 'AI智能合并' 的数据源。"
          type="info"
          show-icon
          :closable="false"
          style="margin-bottom: 15px;"
        />

        <el-table :data="rawList" stripe size="small">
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
          v-if="!loading && rawList.length === 0"
          description="购物清单为空"
        />
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ShoppingCart, Delete } from '@element-plus/icons-vue'
import {
  getRawRecipesInShoppingListApi,
  deleteRecipeFromShoppingListApi
} from '@/api/tools'
import type { RecipeSummaryDto } from '@/api/recommend'
import { useUserStateStore } from '@/store/userState'
import { useShoppingListStore } from '@/store/shoppingList'

type RawRecipeWithLoading = RecipeSummaryDto & { isDeleting?: boolean }

const drawerVisible = ref(false)
const loading = ref(true)
const rawList = ref<RawRecipeWithLoading[]>([])

const userStateStore = useUserStateStore()
const aiShoppingListStore = useShoppingListStore() // (用于失效 AI 缓存)

// (在抽屉打开时) 获取原始菜谱列表
const fetchRawList = async () => {
  loading.value = true
  try {
    // 接口: GET /api/v1/tools/shopping-list/recipes
    const response = await getRawRecipesInShoppingListApi()
    if (response.code === 200) {
      rawList.value = response.data
    } else {
      ElMessage.error(response.message || '获取待购菜谱失败')
    }
  } catch (error) {
    console.error('Fetch raw recipes error:', error)
  } finally {
    loading.value = false
  }
}

// 删除菜谱
const handleRemoveRecipe = async (recipe: RawRecipeWithLoading) => {
  try {
    await ElMessageBox.confirm(
      `确定要从购物清单中移除 "${recipe.name}" 吗？`,
      '确认移除',
      { type: 'warning' }
    )

    recipe.isDeleting = true
    // 接口: DELETE /api/v1/tools/shopping-list/{recipeId}
    const response = await deleteRecipeFromShoppingListApi(recipe.recipeId)

    if (response.code === 200) {
      ElMessage.success(response.message || '移除成功')

      // [核心] 1. 更新全局 ID 状态 (让菜谱库按钮恢复)
      userStateStore.removeShoppingList(recipe.recipeId)

      // [核心] 2. 使 AI 合并列表的缓存失效
      aiShoppingListStore.invalidateCache()

      // [核心] 3. 刷新当前抽屉的列表
      await fetchRawList()
    } else {
      ElMessage.error(response.message || '移除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Remove from shopping list error:', error)
    }
  } finally {
    recipe.isDeleting = false
  }
}
</script>

<style scoped>
/* 1. 悬浮球徽章 (Badge) 定位 */
.cart-fab-badge {
  position: fixed;
  /* (!!) 定位在 AI 悬浮球的 *上方* */
  right: 40px;
  bottom: 110px; /* 55px (AI球) + 15px (间距) + 40px (边距) */
  z-index: 2000;
}

/* 2. 悬浮球按钮 (Button) */
.cart-fab {
  width: 55px;
  height: 55px;
  box-shadow: var(--el-box-shadow-dark);
}
</style>
