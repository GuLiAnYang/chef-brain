/*
 * 路径: src/api/admin.ts
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'
import type { RecipeDetailDto } from '@/api/recipe'

// --- 类型定义 ---

// 1. 运营面板 K-V DTO
export interface DashboardStatsDto {
  totalUsers: number
  totalRecipes: number
  totalReviews: number
  totalBadReviews: number // 新增
}

// 2. ECharts 7日 DTO
export interface DailyStatsDto {
  date: string // e.g., "2025-11-09"
  count: number
}

// 3. 新增：ECharts 饼图 DTO
export interface LabelCountDto {
  name: string
  count: number
}

// 4. 新增：ECharts 饼图 DTO (Wrapper)
export interface PreferenceStatsDto {
  tasteStats: LabelCountDto[]
  goalStats: LabelCountDto[]
}

// 5. 新增：排行榜 DTO
export interface RecipeRankDto {
  recipeId: number
  name: string
  count: number
}

// --- (用户管理 DTO 保持不变) ---
export interface AdminUserDto {
  userId: number
  username: string
  email: string
  role: string
  status: number
  createTime: string
  updateTime: string
}
export interface AdminUserUpdateDto {
  role: string
  status: number
}

// --- (评论管理 DTO 保持不变) ---
export interface AdminReviewDto {
  reviewId: number
  score: number
  comment: string
  createTime: string
  userId: number
  username: string
  recipeId: number
  recipeName: string
}

// --- (通用分页 保持不变) ---
export interface PaginatedResponse<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

// --- (菜谱管理 DTO 保持不变) ---
export interface RecipeFormDto {
  name: string
  description: string
  ingredients: string
  steps: string
  taste: string
  cover: string
}

export interface AdminRecipeDto {
  recipeId: number
  name: string
  taste: string
  createTime: string
  updateTime: string
}

// --- API 函数 ---

/**
 * (Admin) 分页获取所有用户 (支持搜索)
 * GET /api/v1/admin/users
 */
export const getAdminUsersApi = (params: {
  page: number;
  size: number;
  username?: string
}) => {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  }) as Promise<ApiResponse<PaginatedResponse<AdminUserDto>>>
}

/**
 * (Admin) 更新用户信息 (角色/状态)
 * PUT /api/v1/admin/users/{id}
 */
export const updateAdminUserApi = (userId: number, data: AdminUserUpdateDto) => {
  return request({
    url: `/admin/users/${userId}`,
    method: 'put',
    data
  }) as Promise<ApiResponse<AdminUserDto>>
}

/**
 * 5. 修改：(Admin) 重置用户密码
 * POST /api/v1/admin/users/{id}/reset-password
 */
export const adminResetPasswordApi = (userId: number) => {
  return request({
    url: `/admin/users/${userId}/reset-password`,
    method: 'post' // 更改为 post，移除 data
  }) as Promise<ApiResponse<null>>
}

/**
 * 6. 新增：(Admin) 删除用户
 * DELETE /api/v1/admin/users/{id}
 */
export const adminDeleteUserApi = (userId: number) => {
  return request({
    url: `/admin/users/${userId}`,
    method: 'delete'
  }) as Promise<ApiResponse<null>>
}


/**
 * (Admin) 分页获取所有评论
 * 7. 修改：添加 scoreLessThan
 */
export const getAdminReviewsApi = (params: {
  page: number;
  size: number;
  scoreLessThan?: number;
}) => {
  return request({
    url: '/admin/reviews',
    method: 'get',
    params
  }) as Promise<ApiResponse<PaginatedResponse<AdminReviewDto>>>
}

/**
 * (Admin) UC-ADM-03: 删除指定评论
 * DELETE /api/v1/admin/reviews/{reviewId}
 */
export const deleteAdminReviewApi = (reviewId: number) => {
  return request({
    url: `/admin/reviews/${reviewId}`,
    method: 'delete'
  }) as Promise<ApiResponse<null>>
}


// --- (菜谱管理 API 保持不变) ---
export const createAdminRecipeApi = (data: RecipeFormDto) => {
  return request({
    url: '/admin/recipes',
    method: 'post',
    data
  }) as Promise<ApiResponse<RecipeDetailDto>>
}
export const createAdminRecipeBatchApi = (data: RecipeFormDto[]) => {
  return request({
    url: '/admin/recipes/batch',
    method: 'post',
    data
  }) as Promise<ApiResponse<string>>
}
export const updateAdminRecipeApi = (recipeId: number, data: RecipeFormDto) => {
  return request({
    url: `/admin/recipes/${recipeId}`,
    method: 'put',
    data
  }) as Promise<ApiResponse<RecipeDetailDto>>
}
export const deleteAdminRecipeApi = (recipeId: number) => {
  return request({
    url: `/admin/recipes/${recipeId}`,
    method: 'delete'
  }) as Promise<ApiResponse<null>>
}
export const getAdminRecipesApi = (params: {
  page: number;
  size: number;
  name?: string
}) => {
  return request({
    url: '/admin/recipes',
    method: 'get',
    params
  }) as Promise<ApiResponse<PaginatedResponse<AdminRecipeDto>>>
}

// --- 8. 新增：Dashboard API ---

/**
 * (Admin) 获取运营面板统计数据 (K-V卡片)
 * 接口: GET /api/v1/admin/dashboard/stats
 */
export const getDashboardStatsApi = () => {
  return request({
    url: '/admin/dashboard/stats',
    method: 'get'
  }) as Promise<ApiResponse<DashboardStatsDto>>
}

/**
* (Admin) ECharts: 获取7日用户增长
* 接口: GET /api/v1/admin/dashboard/stats/daily-users
*/
export const getDailyUserStatsApi = () => {
  return request({
    url: '/admin/dashboard/stats/daily-users',
    method: 'get'
  }) as Promise<ApiResponse<DailyStatsDto[]>>
}

/**
* (Admin) ECharts: 获取偏好统计
* 接口: GET /api/v1/admin/dashboard/stats/preferences
*/
export const getPreferenceStatsApi = () => {
  return request({
    url: '/admin/dashboard/stats/preferences',
    method: 'get'
  }) as Promise<ApiResponse<PreferenceStatsDto>>
}

/**
* (Admin) Rank: 获取收藏排行榜
* 接口: GET /api/v1/admin/dashboard/stats/top-favorited
*/
export const getTopFavoritedApi = () => {
  return request({
    url: '/admin/dashboard/stats/top-favorited',
    method: 'get'
  }) as Promise<ApiResponse<RecipeRankDto[]>>
}

/**
* (Admin) Rank: 获取待购清单排行榜
* 接口: GET /api/v1/admin/dashboard/stats/top-shopping-list
*/
export const getTopShoppingListApi = () => {
  return request({
    url: '/admin/dashboard/stats/top-shopping-list',
    method: 'get'
  }) as Promise<ApiResponse<RecipeRankDto[]>>
}
