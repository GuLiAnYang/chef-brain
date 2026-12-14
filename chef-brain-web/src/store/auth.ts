/*
 * @Date: 2025-11-08 23:09:25
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-09 03:15:01
 * @FilePath: \chef-brain-web\src\store\auth.ts
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
// (!!) 1. 修复：现在导入会成功
import { loginApi, getInfoApi } from '@/api/auth'
import { ElMessage } from 'element-plus'

// (!!) 2. 导入所有需要被 Auth 触发的 store
import { useUserStateStore } from '@/store/userState'
import { useShoppingListStore } from '@/store/shoppingList'
import { useAiPlannerStore } from '@/store/aiPlannerStore'
import { useMetaStore } from '@/store/meta'
import router from '@/router' // (!!) 3. 导入 router

// (类型定义)
interface UserInfo {
  userId: number
  username: string
  email: string
  role: string
}

export const useAuthStore = defineStore('auth', () => {
  // === State ===
  const token = ref<string | null>(localStorage.getItem('token') || null)
  const userInfo = ref<UserInfo | null>(null)

  // === Getters ===
  const isAuthenticated = computed(() => !!userInfo.value)
  const userRole = computed(() => userInfo.value?.role || '')

  // === Actions ===

  /**
   * 登录 (UC-USR-02)
   */
  async function login(loginData: object) {
    try {
      // 1. 登录 (快速)
      const response = await loginApi(loginData)

      token.value = response.data.token
      localStorage.setItem('token', response.data.token)

      // 2. (!!) 修复：只获取用户信息 (快速)
      await fetchUserInfo()

      ElMessage.success(response.message || '登录成功')

      // 3. (!!) 修复：立即跳转到首页
      // (MainLayout 将在 onMounted 时加载其他数据)
      await router.push('/')

      return true

    } catch (error) {
      console.error('Login action chain failed:', error)
      return false
    }
  }

  /**
   * 获取用户信息 (UC-USR-03)
   * (!!) 4. 修复：此函数现在只负责快速获取 UserInfo
   * (它会在“登录”和“页面刷新”时被调用)
   */
  async function fetchUserInfo() {
    if (!token.value) {
      logout()
      return
    }

    try {
      // 1. 只获取用户信息 (快速)
      const response = await getInfoApi()
      userInfo.value = response.data

      // 2. (!!) 修复：移除慢速的 Promise.all[...]
      // (加载任务已移至 MainLayout.vue)
      console.log('[AuthStore] User info loaded.')

    } catch (error) {
      console.error('Fetch user info error:', error)
      logout() // (!!) 如果获取信息失败（例如Token无效），强制登出
      throw error
    }
  }

  /**
   * 登出
   */
  function logout() {
    console.log('[AuthStore] Logging out...')

    // (!!) [核心修复] 检查用户是否真的处于登录状态
    const wasLoggedIn = !!token.value

    token.value = null
    userInfo.value = null
    localStorage.removeItem('token')

    // (!!) 5. 修复：清空所有 store 的缓存
    useUserStateStore().clearUserStates()
    useShoppingListStore().invalidateCache()
    useAiPlannerStore().clearLastPlan()
    const metaStore = useMetaStore()
    metaStore.isTastesLoaded = false // (!!) 重置 meta store
    metaStore.tastes = []

    // (!!) 6. 修复：强制跳转到登录页
    router.push('/').then(() => {
        // (!!) [核心修复] 只有在用户确实是登录状态时才提示 "退出成功"
        // 这可以防止 401 拦截器调用时给游客弹出奇怪的提示
        if (wasLoggedIn) {
          ElMessage.success('退出登录成功')
        }
    })
  }

  return {
    token,
    userInfo,
    isAuthenticated,
    userRole,
    login,
    fetchUserInfo,
    logout
  }
})
