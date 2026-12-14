/*
 * @Date: 2025-11-09 00:08:47
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-09 00:08:54
 * @FilePath: \chef-brain-web\src\api\ai.ts
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'

// 6.1 AI 烹饪问答 (RAG) DTO
export interface AskRequest {
  question: string
}
export interface AskResponse {
  answer: string
}

// 6.2 “冰箱有啥” DTO
export interface GenerateRecipeRequest {
  ingredients: string[]
}
export interface GeneratedRecipeResponse {
  name: string
  time: string
  steps: string[]
}

// 6.3 AI 膳食规划 DTO
export interface PlanMealRequest {
  days: number
  types: string[]
}
export interface MealInPlan {
  day: number
  type: string
  meal: string
}
export interface PlanMealResponse {
  plan: MealInPlan[]
}


/**
 * 6.1 AI 烹饪问答 (RAG)
 * 接口文档: POST /api/v1/ai/ask
 */
export const askRAGApi = (data: AskRequest) => {
  return request({
    url: '/ai/ask',
    method: 'post',
    data
  }) as Promise<ApiResponse<AskResponse>>
}

/**
 * 6.2 “冰箱有啥”菜谱生成
 * 接口文档: POST /api/v1/ai/generate-recipe
 */
export const generateRecipeApi = (data: GenerateRecipeRequest) => {
  return request({
    url: '/ai/generate-recipe',
    method: 'post',
    data
  }) as Promise<ApiResponse<GeneratedRecipeResponse>>
}

/**
 * 6.3 AI 膳食规划
 * 接口文档: POST /api/v1/ai/plan-meal
 */
export const planMealApi = (data: PlanMealRequest) => {
  return request({
    url: '/ai/plan-meal',
    method: 'post',
    data
  }) as Promise<ApiResponse<PlanMealResponse>>
}

/**
 * (!!) 4. 新增：(新功能) 保存 AI 膳食规划
 * 接口文档: POST /api/v1/ai/plan-meal/save
 */
export const saveAiPlanApi = (data: PlanMealResponse) => {
  return request({
    url: '/ai/plan-meal/save',
    method: 'post',
    data // (!!) 发送 AI 返回的原始数据
  }) as Promise<ApiResponse<null>> // 响应 200, data 为 null
}
