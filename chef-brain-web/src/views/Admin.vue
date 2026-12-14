<template>
  <div class="admin-container">
    <el-card>
      <el-tabs v-model="activeTab" tab-position="left" class="admin-tabs">

        <el-tab-pane label="运营面板" name="dashboard">
          <template #label>
            <span><el-icon><DataLine /></el-icon> 运营面板</span>
          </template>
          <Dashboard v-if="activeTab === 'dashboard'" />
        </el-tab-pane>

        <el-tab-pane label="用户管理" name="users">
          <template #label>
            <span><el-icon><User /></el-icon> 用户管理</span>
          </template>
          <UserManagement v-if="activeTab === 'users'" />
        </el-tab-pane>

        <el-tab-pane label="评论管理" name="reviews">
          <template #label>
            <span><el-icon><Comment /></el-icon> 评论管理</span>
          </template>
          <ReviewManagement v-if="activeTab === 'reviews'" />
        </el-tab-pane>

        <el-tab-pane label="菜谱管理" name="recipes">
           <template #label>
            <span><el-icon><Dish /></el-icon> 菜谱管理</span>
          </template>
          <RecipeManagement v-if="activeTab === 'recipes'" />
        </el-tab-pane>

      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue' // (!!) 1. 导入 watch
import { useRoute } from 'vue-router' // (!!) 2. 导入 useRoute
// (!!) 1. 导入新图标
import { User, Comment, Dish, DataLine } from '@element-plus/icons-vue'

// (!!) 2. 导入新组件
import Dashboard from './admin/Dashboard.vue'
import UserManagement from './admin/UserManagement.vue'
import ReviewManagement from './admin/ReviewManagement.vue'
import RecipeManagement from './admin/RecipeManagement.vue'

// (!!) 3. 默认显示运营面板
const activeTab = ref('dashboard')
const route = useRoute()

// (!!) 4. 新增：侦听来自 Dashboard 的路由跳转
watch(
  () => route.query.tab,
  (newTab) => {
    if (newTab && ['dashboard', 'users', 'reviews', 'recipes'].includes(newTab as string)) {
      activeTab.value = newTab as string
    }
  },
  { immediate: true } // (!!) 立即执行一次
)

</script>

<style scoped>
.admin-container {
  padding: 20px;
}
.admin-container :deep(.el-card__body) {
  padding: 10px;
}
.admin-tabs {
  min-height: 600px;
}
.admin-tabs :deep(.el-tabs__content) {
  padding: 10px 20px;
}
</style>
