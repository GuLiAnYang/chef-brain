/*
 * @Date: 2025-11-09 00:51:51
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-09 00:51:58
 * @FilePath: \chef-brain-web\src\api\interaction.ts
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'

/**
 * 7.1 收藏/取消收藏 响应 DTO
 */
export interface FavoriteResponseDto {
  isFavorite: boolean
}

/**
 * 7.2 发表评论/评分 请求 DTO
 */
export interface ReviewRequestDto {
  score: number
  comment: string
}

/**
 * 7.1 收藏/取消收藏菜谱 (Toggle)
 * 接口文档: POST /api/v1/interactions/favorite/{recipeId}
 */
export const toggleFavoriteApi = (recipeId: number | string) => {
  return request({
    url: `/interactions/favorite/${recipeId}`,
    method: 'post'
  }) as Promise<ApiResponse<FavoriteResponseDto>>
}

/**
 * 7.2 发表评论/评分
 * 接口文档: POST /api/v1/interactions/review/{recipeId}
 */
export const addReviewApi = (recipeId: number | string, data: ReviewRequestDto) => {
  return request({
    url: `/interactions/review/${recipeId}`,
    method: 'post',
    data
  }) as Promise<ApiResponse<null>> // 响应 201, data 为 null
}

/**
 * (!!) 1. 新增：获取用户收藏 *ID 集合*
 * 接口文档: GET /api/v1/interactions/favorites/ids
 */
export const getFavoriteIdsApi = () => {
  return request({
    url: '/interactions/favorites/ids',
    method: 'get'
  }) as Promise<ApiResponse<number[]>> // (!!) 后端 Set<Long> -> 前端 number[]
}
