/*
 * (!!) 优化：新建 store
 * 用于缓存 AI 膳食规划 (UC-AIA-03) 的最后一次生成结果
 * 解决“关闭窗口记录就没了”的问题
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { MealInPlan } from '@/api/ai' // 导入 DTO

export const useAiPlannerStore = defineStore('aiPlanner', () => {
  // === State ===
  // (!!) 缓存 AI 返回的原始数据
  const lastGeneratedPlan = ref<MealInPlan[]>([])

  // === Actions ===

  /**
   * (!!) 保存最后一次的规划
   */
  function setLastPlan(plan: MealInPlan[]) {
    lastGeneratedPlan.value = plan
  }

  /**
   * (!!) 清除规划 (例如，在“保存成功”或登出时)
   */
  function clearLastPlan() {
    lastGeneratedPlan.value = []
  }

  return {
    lastGeneratedPlan,
    setLastPlan,
    clearLastPlan
  }
})
