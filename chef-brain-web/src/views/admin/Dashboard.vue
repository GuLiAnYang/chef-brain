<template>
  <div class="dashboard-container">

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-item" v-loading="loading.stats">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #409eff"><User /></el-icon>
            <el-statistic title="总用户数" :value="stats.totalUsers" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-item" v-loading="loading.stats">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #67c23a"><Dish /></el-icon>
            <el-statistic title="总菜谱数" :value="stats.totalRecipes" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-item" v-loading="loading.stats">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #e6a23c"><Comment /></el-icon>
            <el-statistic title="总评论数" :value="stats.totalReviews" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card
          shadow="hover"
          class="stat-card-item stat-card-clickable"
          v-loading="loading.stats"
          @click="gotoBadReviews"
        >
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #f56c6c"><Warning /></el-icon>
            <el-statistic title="异常评论" :value="stats.totalBadReviews" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover" class="full-height-card">
          <template #header>
            <div class="card-header">
              <span>近 7 日用户注册趋势</span>
            </div>
          </template>
          <div v-loading="loading.dailyUsers" ref="dailyUserChartRef" class="chart-placeholder"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="welcome-card full-height-card">
          <div class="user-info">
            <el-avatar :size="60" :src="UserAvatar" class="user-avatar" />
            <div class="user-info-text">
              <h3 class="welcome-title">
                欢迎回来, {{ authStore.userInfo?.username }}!
              </h3>
              <p class="welcome-desc">
                {{ adminGreeting }}
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover" class="full-height-card">
          <template #header>
            <div class="card-header">
              <span>菜谱收藏排行榜 (Top 5)</span>
            </div>
          </template>
          <el-table :data="rankings.topFavorited" v-loading="loading.topFavorited" stripe height="250px">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="name" label="菜谱名称" />
            <el-table-column prop="count" label="收藏次数" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="full-height-card">
          <template #header>
            <div class="card-header">
              <span>菜谱待购排行榜 (Top 5)</span>
            </div>
          </template>
          <el-table :data="rankings.topShoppingList" v-loading="loading.topShoppingList" stripe height="250px">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="name" label="菜谱名称" />
            <el-table-column prop="count" label="加入次数" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover" class="full-height-card">
          <template #header>
            <div class="card-header">
              <span>用户口味偏好</span>
            </div>
          </template>
          <div v-loading="loading.preferences" ref="tasteChartRef" class="chart-placeholder"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="full-height-card">
          <template #header>
            <div class="card-header">
              <span>用户健康目标</span>
            </div>
          </template>
          <div v-loading="loading.preferences" ref="goalChartRef" class="chart-placeholder"></div>
        </el-card>
      </el-col>
    </el-row>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Dish, Comment, Warning } from '@element-plus/icons-vue'
import {
  getDashboardStatsApi,
  getDailyUserStatsApi,
  getPreferenceStatsApi,
  getTopFavoritedApi,
  getTopShoppingListApi,
  type DashboardStatsDto,
  type RecipeRankDto,
} from '@/api/admin'
import { useAuthStore } from '@/store/auth'
import UserAvatar from '@/assets/user-avatar.png'
import * as echarts from 'echarts'

// --- 状态 ---
const router = useRouter()
const authStore = useAuthStore()

const loading = reactive({
  stats: true,
  dailyUsers: true,
  preferences: true,
  topFavorited: true,
  topShoppingList: true,
})

const stats = ref<DashboardStatsDto>({ totalUsers: 0, totalRecipes: 0, totalReviews: 0, totalBadReviews: 0 })
const rankings = reactive({
  topFavorited: [] as RecipeRankDto[],
  topShoppingList: [] as RecipeRankDto[],
})

// ECharts 实例
const dailyUserChartRef = ref<HTMLElement | null>(null)
const tasteChartRef = ref<HTMLElement | null>(null)
const goalChartRef = ref<HTMLElement | null>(null)
let dailyUserChart: echarts.ECharts | null = null
let tasteChart: echarts.ECharts | null = null
let goalChart: echarts.ECharts | null = null

// --- 生命周期 ---
onMounted(() => {
  fetchAllData()
  nextTick(() => {
    initCharts()
  })
})

const initCharts = () => {
    if (dailyUserChartRef.value) {
      dailyUserChart = echarts.init(dailyUserChartRef.value)
    }
    if (tasteChartRef.value) {
      tasteChart = echarts.init(tasteChartRef.value)
    }
    if (goalChartRef.value) {
      goalChart = echarts.init(goalChartRef.value)
    }
}

// --- 问候语 (不变) ---
const adminGreeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '早上好, 开始新一天的工作吧！'
  if (hour < 18) return '下午好, 喝杯咖啡休息一下。'
  return '晚上好, 今天也辛苦了！'
})

// --- 跳转 ---
const gotoBadReviews = () => {
  router.push({
    name: 'Admin',
    query: { tab: 'reviews', scoreLessThan: 3 }
  })
}

// --- 数据获取 ---

const fetchAllData = () => {
  // (K-V 卡片)
  getDashboardStatsApi().then(res => {
    stats.value = res.data
  }).catch(err => {
    console.error('Fetch dashboard stats error:', err)
    ElMessage.error('获取核心统计失败')
  }).finally(() => {
    loading.stats = false
  })

  // (7日用户增长 折线图)
  getDailyUserStatsApi().then(res => {
    if (dailyUserChart) {
      const dates = res.data.map(item => item.date)
      const counts = res.data.map(item => item.count)
      renderLineChart(dailyUserChart, dates, counts)
    }
  }).catch(err => {
    console.error('Fetch daily stats error:', err)
  }).finally(() => {
    loading.dailyUsers = false
  })

  // (偏好统计 饼图)
  getPreferenceStatsApi().then(res => {
    // (!!) 2. 修复：在这里进行数据转换
    if (tasteChart && res.data.tasteStats) {
      const tasteData = res.data.tasteStats.map(item => ({
        name: item.name,
        value: item.count
      }))
      renderPieChart(tasteChart, '口味偏好', tasteData)
    }
    if (goalChart && res.data.goalStats) {
      // (!!) 3. 修复：在这里进行数据转换
      const goalData = res.data.goalStats.map(item => ({
        name: item.name,
        value: item.count
      }))
      renderPieChart(goalChart, '健康目标', goalData)
    }
  }).catch(err => {
    console.error('Fetch preference stats error:', err)
  }).finally(() => {
    loading.preferences = false
  })

  // (收藏榜)
  getTopFavoritedApi().then(res => {
    rankings.topFavorited = res.data
  }).catch(err => {
    console.error('Fetch top favorited error:', err)
  }).finally(() => {
    loading.topFavorited = false
  })

  // (待购榜)
  getTopShoppingListApi().then(res => {
    rankings.topShoppingList = res.data
  }).catch(err => {
    console.error('Fetch top shopping list error:', err)
  }).finally(() => {
    loading.topShoppingList = false
  })
}

// --- ECharts 渲染函数 ---

// (!!) 4. 渲染折线图 (类型正确)
const renderLineChart = (chartInstance: echarts.ECharts, dates: string[], counts: number[]) => {
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: dates },
    yAxis: { type: 'value', name: '注册数' },
    series: [{
      name: '新注册用户',
      type: 'line',
      data: counts,
      smooth: true,
      itemStyle: { color: '#409eff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0)' }
        ])
      }
    }]
  })
}

// (!!) 5. 渲染饼图 (类型正确)
const renderPieChart = (chartInstance: echarts.ECharts, name: string, data: { name: string, value: number }[]) => {
  chartInstance.setOption({
    tooltip: { trigger: 'item', formatter: '{b} : {c} ({d}%)' },
    legend: {
        orient: 'vertical',
        left: 'left',
        top: 'middle',
        type: 'scroll'
    },
    series: [{
      name: name,
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['65%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
          show: false,
      },
      emphasis: {
        label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
        }
      },
      labelLine: {
          show: false
      },
      data: data
    }]
  })
}


// (!!) 18. (可选) 确保在窗口大小改变时图表自适应
window.addEventListener('resize', () => {
  dailyUserChart?.resize()
  tasteChart?.resize()
  goalChart?.resize()
})

</script>

<style scoped>
.dashboard-container {
  padding-top: 10px;
}

/* (!!) 19. 新增：卡片高度统一 */
.full-height-card {
  height: 100%;
}

/* (!!) 20. 优化：排行榜卡片 body 样式 */
.full-height-card :deep(.el-card__body) {
  padding: 0; /* 移除表格卡片的 padding */
}
/* (!!) 21. 优化：欢迎卡片 body 样式 */
.welcome-card :deep(.el-card__body) {
  padding: 20px;
  display: flex;
  align-items: center;
  height: 100%;
  box-sizing: border-box;
}

/* 欢迎卡片 */
.welcome-card {
  min-height: 360px; /* (!!) 匹配折线图高度 */
}
.user-info {
  display: flex;
  align-items: center;
}
.user-avatar {
  margin-right: 20px;
  border: 2px solid var(--el-color-primary-light-3);
}
.user-info-text {
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.welcome-title {
  font-size: 1.3em;
  font-weight: 600;
  margin: 0 0 5px 0;
  color: var(--el-text-color-primary);
}
.welcome-desc {
  font-size: 0.9em;
  color: var(--el-text-color-secondary);
  margin: 0;
}

/* 统计卡片 */
.stat-card-item {
  height: 140px;
}
.stat-card-clickable {
  cursor: pointer;
  transition: transform 0.2s ease-in-out;
}
.stat-card-clickable:hover {
  transform: translateY(-3px);
  box-shadow: var(--el-box-shadow-light);
}
.stat-card-item :deep(.el-card__body) {
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 25px;
}
.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}
.stat-icon {
  font-size: 40px;
  background-color: var(--el-bg-color-page);
  padding: 10px;
  border-radius: 8px;
}
.stat-content :deep(.el-statistic__title) {
  font-size: 16px;
  font-weight: 500;
  color: var(--el-text-color-secondary);
}
.stat-content :deep(.el-statistic__content) {
  font-size: 28px;
  font-weight: bold;
}

/* (!!) 22. 图表占位符样式 */
.chart-placeholder {
  height: 300px; /* 必须给 ECharts 一个具体的高度 */
  width: 100%;
}
.card-header {
  font-weight: 600;
}
</style>
