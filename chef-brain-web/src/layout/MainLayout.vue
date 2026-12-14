<template>
  <el-container class="main-layout">
    <el-aside width="200px" class="layout-aside">
      <div class="app-logo">
        <svg
          class="logo-svg"
          viewBox="0 0 1024 1024"
          xmlns="http://www.w3.org/2000/svg"
        >
          <path
            fill="currentColor"
            d="M512 128c-141.4 0-256 114.6-256 256s114.6 256 256 256 256-114.6 256-256-114.6-256-256-256z m0 448c-106 0-192-86-192-192s86-192 192-192 192 86 192 192-86 192-192 192z"
          />
          <path
            fill="currentColor"
            d="M512 128c-141.4 0-256 114.6-256 256s114.6 256 256 256 256-114.6 256-256-114.6-256-256-256z m0 448c-106 0-192-86-192-192s86-192 192-192 192 86 192 192-86 192-192 192z"
            opacity=".3"
          />
          <path
            fill="currentColor"
            d="M512 32C246.4 32 32 246.4 32 512s214.4 480 480 480 480-214.4 480-480S777.6 32 512 32z m229.4 689.4c-32.4 24.2-70.2 43.3-112.2 56.4-3.5 1.1-7 1.7-10.6 1.7-18.2 0-33-14.8-33-33s14.8-33 33-33c1.3 0 2.6.1 3.9.3 64.9-19.1 118-62.8 152.1-124.5 10-18.2 31.7-25.5 50-15.4 18.2 10 25.5 31.7 15.4 50-13.6 24.8-30.2 48.2-48.6 70.8z m-28.8-135.5c-27.4-42.2-61-78.3-99.7-107-9-6.8-21.8-4.9-28.6 4.1-6.8 9-4.9 21.8 4.1 28.6 32.7 24.8 60.9 54.9 83.8 90.3 12.3 19 36.3 23.8 55.3 11.5 19-12.3 23.8-36.3 11.5-55.3z m-114.1-155c-22.3-15.6-46.1-28.7-71.1-39.2-19.4-8.2-41.2-3.1-53.8 13-12.6 16.1-7.5 37.9 8.6 50.5 19.3 15 41.7 26.6 66.1 34.5 20.8 6.7 42.6.8 60.9-15.2 16-13.9 18.6-37.4 5.9-53.6zM483.5 281c34.9 6.2 68.6 17.2 100.3 32.9 18.1 8.9 39.8 4.2 48.7-13.9 8.9-18.1 4.2-39.8-13.9-48.7-38-18.7-78.3-31.9-120.2-38.8-20.9-3.4-41.5 11.2-45 32.1-3.6 20.8 11.2 41.5 32.1 45zM276.5 738.5c-18.2-10-40-7.3-55 8.1-15 15.4-17.7 37.2-6.5 55.4 13.9 22.3 30.5 43.1 49.6 62.1 12 11.9 29.8 11.9 41.8.1 12-12 11.9-30 .1-41.9-16.1-16.1-30.3-33.8-43-52.5-9.6-13.1-25.1-18.6-37-11.3z"
          />
        </svg>
        <span>Chef Brain</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        class="layout-menu"
      >
        <el-menu-item index="/home">
          <el-icon><House /></el-icon>
          <span>为你推荐</span>
        </el-menu-item>
        <el-menu-item index="/recipes">
          <el-icon><Search /></el-icon>
          <span>菜谱库</span>
        </el-menu-item>
        <el-sub-menu index="/tools">
          <template #title>
            <el-icon><Suitcase /></el-icon>
            <span>烹饪工具</span>
          </template>
          <el-menu-item index="/tools/shopping-list">
            <el-icon><List /></el-icon>
            <span>购物清单</span>
          </el-menu-item>
          <el-menu-item index="/tools/meal-plan">
            <el-icon><Calendar /></el-icon>
            <span>周餐桌计划</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/profile">
          <el-icon><Setting /></el-icon>
          <span>个人偏好</span>
        </el-menu-item>


        <el-menu-item index="/admin" v-if="authStore.userRole === 'ROLE_ADMIN'">
          <el-icon><Platform /></el-icon>
          <span>后台管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item
            v-for="item in $route.meta.breadcrumb as string[] || ['首页']"
            :key="item"
          >
            {{ item }}
          </el-breadcrumb-item>
        </el-breadcrumb>

        <div class="header-user-menu">
          <el-button
            v-if="!authStore.isAuthenticated"
            type="primary"
            plain
            @click="gotoLogin"
          >
            登录 / 注册
          </el-button>

          <el-dropdown v-else>
            <span class="el-dropdown-link">
              欢迎, {{ authStore.userInfo?.username }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="gotoPersonalCenter">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>

                <el-dropdown-item @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import {
  House,
  Search,
  Suitcase,
  Setting,
  Platform,
  ArrowDown,
  SwitchButton,
  User,
  List,
  Calendar,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'
import { useRouter } from 'vue-router'
import { useMetaStore } from '@/store/meta'
import { useUserStateStore } from '@/store/userState'

const authStore = useAuthStore()
const router = useRouter()
const metaStore = useMetaStore()
const userStateStore = useUserStateStore()

onMounted(() => {
  // 3. 游客也会加载公开的Tastes
  metaStore.fetchTastes()
  // 4. 仅当登录时才加载用户私有状态
  if (authStore.isAuthenticated) {
    console.log('[MainLayout] Mounted. Fetching fast user states (Favorite IDs)...')
    userStateStore.fetchUserStates()
  }
})

const gotoPersonalCenter = () => {
  router.push('/personal-center')
}
const handleLogout = () => {
  authStore.logout()
}
// 5. 新增：跳转登录方法
const gotoLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
/* (样式保持不变) */
.main-layout {
  height: 100vh;
}
.layout-aside {
  background-color: var(--el-bg-color);
  border-right: 1px solid var(--el-border-color-light);
}
.app-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  color: var(--el-color-primary);
  gap: 8px; /* 2. 增加间距 */
}
/* 3. SVG Logo 样式 */
.logo-svg {
  height: 32px;
  width: 32px;
}
.layout-menu {
  border-right: none;
}
.layout-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--el-border-color-light);
  background-color: var(--el-bg-color);
}
.header-user-menu {
  cursor: pointer;
}
.el-dropdown-link {
  display: flex;
  align-items: center;
  color: var(--el-text-color-primary);
}
.layout-main {
  background-color: var(--el-bg-color-page);
  overflow-y: auto;
  height: calc(100vh - 60px);
  box-sizing: border-box;
}

.layout-main :deep(.el-card__body) {
  height: 100%;
  box-sizing: border-box;
}
.layout-main :deep(.el-card) {
  height: 100%;
  box-sizing: border-box;
}


.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
