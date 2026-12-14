<template>
  <div class="personal-center-container">
    <el-card class="profile-card">
      <el-tabs v-model="activeTab" tab-position="left" style="min-height: 400px;">

        <el-tab-pane label="基本资料" name="info">
          <template #label>
            <span><el-icon><User /></el-icon> 基本资料</span>
          </template>

          <el-form
            :model="profileForm"
            :rules="profileRules"
            ref="profileFormRef"
            label-width="100px"
            style="max-width: 500px;"
            v-loading="profileLoading"
          >
            <el-alert title="提示" type="info" :closable="false" show-icon description="更新用户名或邮箱后，可能需要重新登录。" style="margin-bottom: 20px;"/>

            <el-form-item label="用户ID">
              <el-input :value="authStore.userInfo?.userId" disabled />
            </el-form-item>
            <el-form-item label="角色">
              <el-input :value="authStore.userInfo?.role" disabled />
            </el-form-item>
            <el-form-item label="用户名" prop="username">
              <el-input v-model="profileForm.username" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="isProfileSaving" @click="handleUpdateProfile">
                保存资料
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <template #label>
            <span><el-icon><Lock /></el-icon> 修改密码</span>
          </template>

          <el-form
            :model="passwordForm"
            :rules="passwordRules"
            ref="passwordFormRef"
            label-width="100px"
            style="max-width: 500px;"
            @keyup.enter="handleUpdatePassword"
          >
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                autocomplete="new-password"
              />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                show-password
                autocomplete="new-password"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="isPasswordSaving" @click="handleUpdatePassword">
                确认修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'
import { updateProfileInfoApi, updatePasswordApi } from '@/api/auth'

const authStore = useAuthStore()
const activeTab = ref('info')

// --- 个人资料 ---
const profileLoading = ref(false)
const isProfileSaving = ref(false)
const profileFormRef = ref<FormInstance | null>(null)
const profileForm = reactive({
  username: '',
  email: ''
})
const profileRules = reactive<FormRules>({
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  email: [
    { required: true, message: '邮箱不能为空', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
  ]
})

// --- 修改密码 ---
const isPasswordSaving = ref(false)
const passwordFormRef = ref<FormInstance | null>(null)
const passwordForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

// (校验) 确认密码
const validateConfirmPassword = (_rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error("两次输入的新密码不一致!"))
  } else {
    callback()
  }
}

const passwordRules = reactive<FormRules>({
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 30, message: '长度在 6 到 30 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

// --- Methods ---

// 挂载时，用 Pinia 的数据填充表单
onMounted(() => {
  if (authStore.userInfo) {
    profileForm.username = authStore.userInfo.username
    profileForm.email = authStore.userInfo.email
  }
})

// (后端待实现) 更新资料
const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      isProfileSaving.value = true
      try {
        const response = await updateProfileInfoApi(profileForm)

        if (response.code === 200) {
          ElMessage.success('个人资料更新成功')
          await authStore.fetchUserInfo()
          profileForm.username = authStore.userInfo?.username || ''
          profileForm.email = authStore.userInfo?.email || ''
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } catch (error) {
        console.error('Update profile error:', error)
      } finally {
        isProfileSaving.value = false
      }
    }
  })
}

// (!!) 3. 修改：更新密码 (V2)
const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      isPasswordSaving.value = true
      try {
        const response = await updatePasswordApi({
          newPassword: passwordForm.newPassword
        })

        if (response.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          authStore.logout()
          window.location.href = '/login'
        } else {
          ElMessage.error(response.message || '修改失败')
        }
      } catch (error) {
        console.error('Update password error:', error)
      } finally {
        isPasswordSaving.value = false
      }
    }
  })
}
</script>

<style scoped>
.personal-center-container {
  padding: 20px;
}
.profile-card {
  max-width: 800px;
}
</style>
