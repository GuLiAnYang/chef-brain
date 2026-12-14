/*
 * (!!) 优化：新建 store
 * 用于缓存应用范围内的元数据 (口味、健康目标、禁忌建议等)
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getTastesApi } from '@/api/recipe' // (!!) 1. 导入 tastes API

export const useMetaStore = defineStore('meta', () => {
  // === State ===

  // (!!) 1. 口味 (来自后端 API)
  const tastes = ref<string[]>([])
  const isTastesLoaded = ref(false)

  const healthGoals = ref([
    '减脂',
    '减肥',
    '增肌',
    '增重',
    '均衡饮食',
    '无特定目标'
  ])

  // (这些是 'allow-create' 的建议项)
  const commonTaboos = ref([
    { value: '香菜', label: '香菜' },
    { value: '海鲜', label: '海鲜' },
    { value: '花生', label: '花生' },
    { value: '牛奶', label: '牛奶' },
    { value: '酒精', label: '酒精' },
    { value: '辛辣', label: '辛辣' },
    { value: '油腻', label: '油腻' },
  ])

  // === Actions ===

  // (!!) 4. 获取口味的 Action
  async function fetchTastes() {
    if (isTastesLoaded.value) {
      return // 已加载，跳过
    }

    try {
      // 接口: GET /api/v1/recipes/tastes
      const response = await getTastesApi()
      if (response.code === 200) {
        tastes.value = response.data
        isTastesLoaded.value = true
      } else {
        ElMessage.error(response.message || '获取口味数据失败')
      }
    } catch (error) {
      console.error('Fetch tastes error:', error)
    }
  }

  return {
    tastes,
    isTastesLoaded,
    healthGoals,
    commonTaboos,
    fetchTastes
  }
})
