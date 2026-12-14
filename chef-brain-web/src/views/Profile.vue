<template>
  <div class="profile-container">
    <el-card
      class="profile-card"
      v-loading="loading"
    >
      <template #header>
        <div class="card-header">
          <span>个性化画像设置</span>
          <el-text size="small" type="info">
            (将根据您的偏好，为您推荐适合的菜谱)
          </el-text>
        </div>
      </template>

      <el-form :model="profileForm" label-position="top">

        <el-form-item label="我的健康目标">
          <el-radio-group v-model="profileForm.healthGoal">
            <el-radio
              v-for="goal in metaStore.healthGoals"
              :key="goal"
              :label="goal"
              border
            />
          </el-radio-group>
        </el-form-item>

        <el-form-item label="我的口味偏好">
          <el-checkbox-group v-model="profileForm.tastes">
            <el-checkbox
              v-for="taste in metaStore.tastes"
              :key="taste"
              :label="taste"
              border
            />
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="我的饮食禁忌 (可输入自定义标签)">
          <el-select-v2
            v-model="profileForm.taboos"
            :options="metaStore.commonTaboos"
            placeholder="输入禁忌项后按回车"
            style="width: 100%;"
            multiple
            filterable
            allow-create
            default-first-option
            :reserve-keyword="false"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="saving"
            @click="handleSave"
          >
            保存偏好
          </el-button>
        </el-form-item>
      </el-form>

    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfileApi, updateProfileApi, type ProfileData } from '@/api/profile'
// 1. 导入 meta store
import { useMetaStore } from '@/store/meta'

// 2. 实例化
const metaStore = useMetaStore()

const loading = ref(true) // 页面加载 Loading
const saving = ref(false)  // 保存按钮 Loading
const profileForm = reactive<ProfileData>({
  taboos: [],
  tastes: [],
  healthGoal: '无特定目标'
})

// 1. 获取用户偏好
onMounted(async () => {
  // 3. 确保 metaStore(口味) 和 profile 都被加载
  await Promise.all([
    fetchProfileData(),
    metaStore.fetchTastes() // (healthGoals 和 commonTaboos 是静态的, 无需 await)
  ])
})

const fetchProfileData = async () => {
  try {
    loading.value = true
    // 接口文档 3.1: GET /api/v1/profiles/preferences
    const response = await getProfileApi()

    if (response.code === 200) {
      // 确保即使后端返回 null 字段，前端也有默认值
      profileForm.taboos = response.data.taboos || []
      profileForm.tastes = response.data.tastes || []
      profileForm.healthGoal = response.data.healthGoal || '无特定目标'
    } else {
      ElMessage.error(response.message || '获取偏好失败')
    }
  } catch (error) {
    console.error('Fetch profile error:', error)
  } finally {
    loading.value = false
  }
}

// 2. 更新用户偏好 (逻辑保持不变)
const handleSave = async () => {
  try {
    saving.value = true
    // 接口文档 3.2: PUT /api/v1/profiles/preferences
    const response = await updateProfileApi(profileForm)

    if (response.code === 200) {
      ElMessage.success(response.message || '偏好更新成功')
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('Save profile error:', error)
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
}
.profile-card {
  max-width: 800px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
