/*
 * 路径: src/api/tools.ts
 * 新增: 添加 MealPlan 相关的 DTO 和 API
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'
import type { RecipeSummaryDto } from '@/api/recommend'
/**
 * 8.2 智能合并购物清单 响应 DTO
 */
export interface ShoppingListItemDto {
  name: string
  amount: string
}
// 1. 新增：定义餐桌计划 DTO
export interface MealPlanDay {
  // 优化：number | null -> number[] (必须是数组)
  lunch: number[]  | null
  dinner: number[] | null
}

export interface MealPlanDto {
  monday: MealPlanDay
  tuesday: MealPlanDay
  wednesday: MealPlanDay
  thursday: MealPlanDay
  friday: MealPlanDay
  saturday: MealPlanDay
  sunday: MealPlanDay
  [key: string]: MealPlanDay // 索引签名
}


/**
 * 8.1 添加菜谱到购物清单
 * 接口文档: POST /api/v1/tools/shopping-list/add/{recipeId}
 */
export const addRecipeToShoppingListApi = (recipeId: number) => {
  return request({
    url: `/tools/shopping-list/add/${recipeId}`,
    method: 'post'
  }) as Promise<ApiResponse<null>>
}

/**
 * 8.2 获取智能合并的购物清单
 * 接口文档: GET /api/v1/tools/shopping-list
 */
export const getShoppingListApi = () => {
  return request({
    url: '/tools/shopping-list',
    method: 'get'
  }) as Promise<ApiResponse<ShoppingListItemDto[]>>
}

/**
 * 2. 新增：8.4 获取周餐桌计划
 * 接口文档: GET /api/v1/tools/meal-plan
 */
export const getMealPlanApi = () => {
  return request({
    url: '/tools/meal-plan',
    method: 'get'
  }) as Promise<ApiResponse<MealPlanDto>>
}

/**
 * 3. 新增：8.3 更新周餐桌计划
 * 接口文档: PUT /api/v1/tools/meal-plan
 */
export const updateMealPlanApi = (data: MealPlanDto) => {
  return request({
    url: '/tools/meal-plan',
    method: 'put',
    data
  }) as Promise<ApiResponse<null>>
}

/**
 * 2. 新增：获取购物清单中的 *原始菜谱* 列表
 * GET /api/v1/tools/shopping-list/recipes
 */
export const getRawRecipesInShoppingListApi = () => {
  return request({
    url: '/tools/shopping-list/recipes',
    method: 'get'
  }) as Promise<ApiResponse<RecipeSummaryDto[]>>
}

/**
 * 3. 新增：获取购物清单 *ID 集合*
 * GET /api/v1/tools/shopping-list/ids
 */
export const getShoppingListIdsApi = () => {
  return request({
    url: '/tools/shopping-list/ids',
    method: 'get'
  }) as Promise<ApiResponse<number[]>> // 后端 Set<Long> -> 前端 number[]
}

/**
 * 4. 新增：从购物清单中删除
 * DELETE /api/v1/tools/shopping-list/{recipeId}
 */
export const deleteRecipeFromShoppingListApi = (recipeId: number | string) => {
  return request({
    url: `/tools/shopping-list/${recipeId}`,
    method: 'delete'
  }) as Promise<ApiResponse<null>>
}
