/*
 * @Date: 2025-11-09 00:41:10
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-09 00:41:17
 * @FilePath: \chef-brain-web\src\store\shoppingList.ts
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getShoppingListApi, type ShoppingListItemDto } from '@/api/tools'

export const useShoppingListStore = defineStore('shoppingList', () => {
  // === State ===
  // (NFR-06) 缓存 AI 合并后的列表
  const mergedList = ref<ShoppingListItemDto[]>([])
  // (!!) 缓存是否已加载的标志
  const isLoaded = ref(false)
  // (!!) 共享的加载状态
  const isLoading = ref(false)

  // === Actions ===

  /**
   * (核心) 获取智能合并的购物清单 (带缓存)
   * 对应 UC-TOOL-01
   */
  async function fetchMergedList() {
    // (!!) 1. 检查缓存
    // 如果已加载且不在加载中，则直接返回缓存，避免 AI 调用
    if (isLoaded.value && !isLoading.value) {
      console.log('ShoppingList Store: Cache hit. Returning cached data.')
      return
    }

    // (!!) 2. 如果没有缓存，则从 API 获取
    console.log('ShoppingList Store: Cache miss. Fetching from API (AI merge)...')
    isLoading.value = true
    try {
      // 接口文档 8.2: GET /api/v1/tools/shopping-list
      const response = await getShoppingListApi()

      if (response.code === 200) {
        mergedList.value = response.data
        isLoaded.value = true // (!!) 标记为已加载
      } else {
        ElMessage.error(response.message || '获取清单失败')
      }
    } catch (error) {
      console.error('Fetch shopping list error:', error)
    } finally {
      isLoading.value = false
    }
  }

  /**
   * (核心) 使缓存失效
   * 当用户添加/删除菜谱时，必须调用此函数
   */
  function invalidateCache() {
    console.log('ShoppingList Store: Cache invalidated.')
    isLoaded.value = false
    mergedList.value = [] // (可选：立即清空)
  }

  return {
    mergedList,
    isLoaded,
    isLoading,
    fetchMergedList,
    invalidateCache
  }
})
