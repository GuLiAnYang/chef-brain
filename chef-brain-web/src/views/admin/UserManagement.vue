<template>
  <div class="user-management-container">

    <el-card class="toolbar-card">
      <el-form :model="searchParams" :inline="true" @submit.prevent>
        <el-form-item label="用户名">
          <el-input
            v-model="searchParams.username"
            placeholder="按用户名搜索"
            clearable
            @keyup.enter.prevent="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            搜索
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="userList" border stripe v-loading="loading">
        <el-table-column prop="userId" label="序号" width="100" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="email" label="邮箱" />

        <el-table-column prop="role" label="角色" width="180">
          <template #default="{ row }">
            <el-select
              v-model="row.role"
              placeholder="选择角色"
              :disabled="row.isUpdating || row.userId === authStore.userInfo?.userId"
              @change="handleUserUpdate(row)"
            >
              <el-option label="普通用户" value="ROLE_USER" />
              <el-option label="管理员" value="ROLE_ADMIN" />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="150">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="0"
              :inactive-value="1"
              active-text="正常"
              inactive-text="禁用"
              inline-prompt
              :disabled="row.isUpdating || row.userId === authStore.userInfo?.userId"
              @change="handleUserUpdate(row)"
            />
          </template>
        </el-table-column>

        <el-table-column
          prop="createTime"
          label="注册时间"
          width="200"
          :formatter="formatDateTime"
        />

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-tooltip content="重置密码为 'Anyang2026'" placement="top" :disabled="row.userId === authStore.userInfo?.userId">
              <span style="margin-right: 5px;">
                <el-button
                  type="warning"
                  :icon="Lock"
                  size="small"
                  circle
                  @click="handleResetPassword(row)"
                  :loading="row.isResetting"
                  :disabled="row.userId === authStore.userInfo?.userId"
                />
              </span>
            </el-tooltip>

            <el-tooltip content="删除用户" placement="top" :disabled="row.userId === authStore.userInfo?.userId">
              <span style="margin-left: 5px;">
                <el-button
                  type="danger"
                  :icon="Delete"
                  size="small"
                  circle
                  :loading="row.isDeleting"
                  @click="handleDelete(row)"
                  :disabled="row.userId === authStore.userInfo?.userId"
                />
              </span>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Lock, Search } from '@element-plus/icons-vue'
import {
  getAdminUsersApi,
  updateAdminUserApi,
  adminResetPasswordApi,
  adminDeleteUserApi,
  type AdminUserDto,
  type AdminUserUpdateDto,
} from '@/api/admin'
import { useAuthStore } from '@/store/auth'

// 扩展 DTO 以包含前端加载状态
type UserWithLoading = AdminUserDto & {
  isUpdating?: boolean;
  isDeleting?: boolean;
  isResetting?: boolean;
}

const authStore = useAuthStore()
const loading = ref(true)
const userList = ref<UserWithLoading[]>([])

const searchParams = reactive({
  username: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// (!!) 1. 新增：日期时间格式化函数
const formatDateTime = (_row: any, _column: any, cellValue: string) => {
  if (!cellValue) return ''
  const date = new Date(cellValue)
  if (isNaN(date.getTime())) {
    return cellValue
  }

  const Y = date.getFullYear()
  const M = (date.getMonth() + 1).toString().padStart(2, '0')
  const D = date.getDate().toString().padStart(2, '0')
  const h = date.getHours().toString().padStart(2, '0')
  const m = date.getMinutes().toString().padStart(2, '0')
  const s = date.getSeconds().toString().padStart(2, '0')

  return `${Y}-${M}-${D} ${h}:${m}:${s}`
}


// (UC-ADM-02) 挂载时获取数据
onMounted(() => {
  fetchUsers()
})

const fetchUsers = async () => {
  try {
    loading.value = true
    const response = await getAdminUsersApi({
      page: pagination.page,
      size: pagination.size,
      username: searchParams.username || undefined
    })

    if (response.code === 200) {
      userList.value = response.data.records
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '获取用户列表失败')
    }
  } catch (error) {
    console.error('Fetch users error:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchUsers()
}

// 更新用户 (角色/状态)
const handleUserUpdate = async (user: UserWithLoading) => {
  user.isUpdating = true
  try {
    const updateDto: AdminUserUpdateDto = {
      role: user.role,
      status: user.status
    }

    const response = await updateAdminUserApi(user.userId, updateDto)

    if (response.code === 200) {
      ElMessage.success(`用户 ${user.username} ${response.message}`)
      await fetchUsers()
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error: any) {
    console.error('Update user error:', error)
    await fetchUsers()
  } finally {
    user.isUpdating = false
  }
}

// 实现一键重置密码
const handleResetPassword = async (user: UserWithLoading) => {
  try {
    await ElMessageBox.confirm(
      `确定要将用户 "${user.username}" 的密码重置为 <strong style="color: #e6a23c;">Anyang2026</strong> 吗？`,
      '确认重置密码',
      {
        type: 'warning',
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认重置',
        cancelButtonText: '取消'
      }
    )

    user.isResetting = true;
    const response = await adminResetPasswordApi(user.userId)

    if (response.code === 200) {
      ElMessage.success(response.message || '密码重置成功')
    } else {
      ElMessage.error(response.message || '重置失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Reset password error:', error)
    }
  } finally {
    user.isResetting = false;
  }
}


// 新增：删除用户
const handleDelete = async (user: UserWithLoading) => {
  try {
    await ElMessageBox.confirm(
      `确定要永久删除用户 "${user.username}" (ID: ${user.userId}) 吗？
      <br><strong>此操作不可撤销</strong>，该用户的所有评论、收藏、偏好等数据都将<strong style="color: red;">被级联删除</strong>。`,
      '高危操作确认',
      {
        type: 'warning',
        dangerouslyUseHTMLString: true,
        confirmButtonText: '我确定删除',
        cancelButtonText: '取消'
      }
    )

    user.isDeleting = true
    const response = await adminDeleteUserApi(user.userId)

    if (response.code === 200) {
      ElMessage.success(response.message || '用户删除成功')
      await fetchUsers() // 刷新列表
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Delete user error:', error)
    }
  } finally {
    user.isDeleting = false
  }
}


// 分页逻辑
const handleSizeChange = (newSize: number) => {
  pagination.size = newSize
  pagination.page = 1
  fetchUsers()
}

const handleCurrentChange = (newPage: number) => {
  pagination.page = newPage
  fetchUsers()
}
</script>

<style scoped>
.toolbar-card {
  margin-bottom: 20px;
}
.toolbar-card :deep(.el-card__body) {
  padding-bottom: 0;
}
.toolbar-card :deep(.el-form-item) {
  margin-bottom: 20px;
}
</style>
