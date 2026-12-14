/*
 * @Date: 2025-11-09 00:34:18
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-14 20:16:27
 * @FilePath: \chef-brain-web\src\api\recipe.ts
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'
// (!!) 复用我们在 recommend.ts 中定义的类型
import type { RecipeSummaryDto } from '@/api/recommend'

/**
 * 5.2 (前台) 关键词搜索与多维筛选
 * 接口文档: GET /api/v1/recipes/search
 * @param params - { keyword?: string, taste?: string }
 */
export const searchRecipesApi = (params: { keyword?: string; taste?: string }) => {
  return request({
    url: '/recipes/search',
    method: 'get',
    params
  }) as Promise<ApiResponse<RecipeSummaryDto[]>> // R.data 是一个数组
}

/**
 * 5.3 (前台) 获取菜谱详情 DTO
 * (!!) 优化：增加 isFavorite 字段
 * (!!) 备注：cover 字段从 RecipeSummaryDto 继承而来
 */
export interface RecipeDetailDto extends RecipeSummaryDto {
  description: string
  ingredients: string
  steps: string
  taste: string
  createTime: string
  isFavorite?: boolean // (!!) 优化：添加可选的收藏状态字段
}

/**
 * 5.3 (前台) 获取菜谱详情
 * 接口文档: GET /api/v1/recipes/{recipeId}
 * @param recipeId 菜谱ID
 */
export const getRecipeDetailApi = (recipeId: number | string) => {
  return request({
    url: `/recipes/${recipeId}`,
    method: 'get'
  }) as Promise<ApiResponse<RecipeDetailDto>>
}
/**
 * 获取所有唯一的口味列表
 * 接口文档: GET /api/v1/recipes/tastes
 */
export const getTastesApi = () => {
  return request({
    url: '/recipes/tastes',
    method: 'get'
  }) as Promise<ApiResponse<string[]>> // R.data 是一个字符串数组
}
