<template>
  <div class="login-container">
    <el-card class="login-card" header="欢迎使用 Chef Brain 智能菜谱">
      <el-tabs v-model="activeTab">

        <el-tab-pane label="登录" name="login">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-width="80px"
            @keyup.enter="handleLogin"
          >
            <el-form-item label="用户名" prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                class="login-button"
                :loading="loading"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            label-width="80px"
            @keyup.enter="handleRegister"
          >
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入用户名 (3-20位)" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="registerForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码 (6-30位)"
                show-password
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                class="login-button"
                :loading="loading"
                @click="handleRegister"
              >
                注册
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts"> // (!!) 关键: lang="ts"
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus' // (!!) 关键: 导入 TS 类型
import { useAuthStore } from '@/store/auth'
import { registerApi } from '@/api/auth'

// --- 基础 ---
const router = useRouter()
const authStore = useAuthStore()
const activeTab = ref('login')
const loading = ref(false)

// --- 登录逻辑 (UC-USR-02) ---
const loginFormRef = ref<FormInstance | null>(null) // (!!) 关键: 类型
const loginForm = reactive({
  username: '',
  password: '',
})

const loginRules = reactive<FormRules>({ // (!!) 关键: 类型
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const success = await authStore.login({ ...loginForm })
        if (success) {
          await router.push('/') // 登录成功，跳转到首页
        }
      } catch (error) {
        console.error('Login submission error', error)
      } finally {
        loading.value = false
      }
    }
  })
}

// --- 注册逻辑 (UC-USR-01) ---
const registerFormRef = ref<FormInstance | null>(null) // (!!) 关键: 类型
const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
})

// 自定义密码确认校验
const validatePassConfirm = (_rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error("两次输入的密码不一致!"))
  } else {
    callback()
  }
}

const registerRules = reactive<FormRules>({ // (!!) 关键: 类型
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '长度在 6 到 30 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, validator: validatePassConfirm, trigger: 'blur' },
  ],
})

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 接口文档 2.1: POST /api/v1/auth/register
        const response = await registerApi({
          username: registerForm.username,
          password: registerForm.password,
          email: registerForm.email,
        })

        if (response.code === 200) {
          ElMessage.success(response.message || '注册成功，请登录')
          activeTab.value = 'login'
          registerFormRef.value?.resetFields()
        } else {
          ElMessage.error(response.message || '注册失败')
        }
      } catch (error) {
        console.error('Register submission error', error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  /* 遵循 Element Plus 规范 */
  background-color: var(--el-bg-color-page);
}
.login-card {
  width: 450px;
}
.login-button {
  width: 100%;
}
</style>
