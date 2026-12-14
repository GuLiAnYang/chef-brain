/*
 * @Date: 2025-11-09 00:00:57
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-14 20:16:19
 * @FilePath: \chef-brain-web\src\api\recommend.ts
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'

// (DTO 类型)
// 对应 4.1 响应 data: [ ... ]
// (我们复用 5.2 搜索的 DTO，如 RecipeSummaryDto)
export interface RecipeSummaryDto {
  recipeId: number
  name: string
  cover: string // (!!) 1. 修复：补全 cover 属性
  // score: number // (未来可添加)
}

/**
 * 4.1 获取“为你推荐” (个性化)
 * 接口文档: GET /api/v1/recommend/personalized
 * @param params - { size: number }
 */
export const getPersonalizedApi = (params: { size: number }) => {
  return request({
    url: '/recommend/personalized',
    method: 'get',
    params
  }) as Promise<ApiResponse<RecipeSummaryDto[]>> // (!!) R.data 是一个数组
}

/**
 * 4.2 获取“相似菜谱”
 * 接口文档: GET /api/v1/recommend/similar/{recipeId}
 * @param recipeId
 * @param params - { size: number }
 */
export const getSimilarApi = (recipeId: number, params: { size: number }) => {
  return request({
    url: `/recommend/similar/${recipeId}`,
    method: 'get',
    params
  }) as Promise<ApiResponse<RecipeSummaryDto[]>>
}
