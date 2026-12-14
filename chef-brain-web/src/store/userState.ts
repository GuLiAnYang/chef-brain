/*
 * (!!) 优化：新建 store
 * 用于缓存用户在菜谱上的状态（收藏、购物清单）
 * 解决“重新进入后颜色就消失了”的问题
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getFavoriteIdsApi } from '@/api/interaction'
import { getShoppingListIdsApi } from '@/api/tools'

export const useUserStateStore = defineStore('userState', () => {
  // === State ===
  // (!!) 使用 Set 结构，查询效率 O(1)
  const favoriteRecipeIds = ref(new Set<number>())
  const shoppingListRecipeIds = ref(new Set<number>())

  const isLoaded = ref(false)

  // === Actions ===

  /**
   * (核心) 在应用加载时获取所有状态
   */
  async function fetchUserStates() {
    if (isLoaded.value) return // 避免重复加载

    console.log('[UserState] Fetching favorites and shopping list IDs...')
    try {
      // (!!) 并发请求
      const [favResponse, shopResponse] = await Promise.all([
        getFavoriteIdsApi(),
        getShoppingListIdsApi()
      ])

      if (favResponse.code === 200) {
        favoriteRecipeIds.value = new Set(favResponse.data)
      }
      if (shopResponse.code === 200) {
        shoppingListRecipeIds.value = new Set(shopResponse.data)
      }

      isLoaded.value = true
    } catch (error) {
      console.error('Failed to fetch user states:', error)
    }
  }

  // === Action: 用于在操作后*立即*更新状态 ===

  const addFavorite = (id: number) => favoriteRecipeIds.value.add(id)
  const removeFavorite = (id: number) => favoriteRecipeIds.value.delete(id)

  const addShoppingList = (id: number) => shoppingListRecipeIds.value.add(id)
  const removeShoppingList = (id: number) => shoppingListRecipeIds.value.delete(id)

  // (!!) 登出时清除
  const clearUserStates = () => {
    favoriteRecipeIds.value.clear()
    shoppingListRecipeIds.value.clear()
    isLoaded.value = false
  }

  return {
    favoriteRecipeIds,
    shoppingListRecipeIds,
    isLoaded,
    fetchUserStates,
    addFavorite,
    removeFavorite,
    addShoppingList,
    removeShoppingList,
    clearUserStates
  }
})
