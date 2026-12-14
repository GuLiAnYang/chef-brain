/*
 * @Date: 2025-11-08 23:19:38
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-14 19:45:49
 * @FilePath: \chef-brain-web\src\api\auth.ts
 */
import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'

// (DTO 类型)
interface LoginResponseDto {
  token: string
}

// (!!) 1. 新增：更新个人资料 DTO
export interface UpdateProfileDto {
  username: string
  email: string
}

// (!!) 2. 修改：修改密码 DTO (V2: 移除 oldPassword)
export interface UpdatePasswordDto {
  // oldPassword: string
  newPassword: string
}
interface UserInfoResponseDto {
  userId: number
  username: string
  email: string
  role: string
}

/**
 * 2.2 用户登录 (UC-USR-02)
 * @param data - { username, password }
 */
export const loginApi = (data: object) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  }) as Promise<ApiResponse<LoginResponseDto>>
}

/**
 * 2.1 用户注册 (UC-USR-01)
 * @param data - { username, password, email }
 */
export const registerApi = (data: object) => {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  }) as Promise<ApiResponse<null>>
}

/**
 * (!!) 3. 修复：添加回缺失的 getInfoApi
 * 2.3 获取当前用户信息 (UC-USR-03)
 */
export const getInfoApi = () => {
  return request({
    url: '/users/me',
    method: 'get'
  }) as Promise<ApiResponse<UserInfoResponseDto>>
}

/**
 * (!!) 4. 新增：更新个人资料 (用户名/邮箱)
 * 接口: PUT /api/v1/users/me/profile
 */
export const updateProfileInfoApi = (data: UpdateProfileDto) => {
  return request({
    url: '/users/me/profile',
    method: 'put',
    data
  }) as Promise<ApiResponse<UserInfoResponseDto>> // 成功后返回更新后的用户信息
}

/**
 * (!!) 5. 新增：修改密码
 * 接口: PUT /api/v1/users/me/password
 */
export const updatePasswordApi = (data: UpdatePasswordDto) => {
  return request({
    url: '/users/me/password',
    method: 'put',
    data
  }) as Promise<ApiResponse<null>> // 成功后 data 为 null
}
