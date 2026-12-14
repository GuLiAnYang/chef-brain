import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/store/auth.ts'
import { ElMessage } from 'element-plus'
import MainLayout from '@/layout/MainLayout.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    // 1. 移除父路由的 meta: { requiresAuth: true }
    redirect: '/recipes', // 2. 将默认路由重定向到菜谱库 (游客友好)
    children: [
      {
        path: 'home', // 3. 将 '为你推荐' 的路径从 '' 改为 'home'
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: {
          title: '为你推荐',
          breadcrumb: ['首页', '为你推荐'],
          requiresAuth: true // 4. 单独保护此路由
        }
      },
      {
        path: 'recipes',
        name: 'RecipeSearch',
        component: () => import('@/views/RecipeSearch.vue'),
        meta: {
          title: '菜谱库',
          breadcrumb: ['菜谱库']
          // 5. 此路由为公开，不设置 requiresAuth
        }
      },
      {
        path: 'recipe/:id',
        name: 'RecipeDetail',
        component: () => import('@/views/RecipeDetail.vue'),
        meta: {
          title: '菜谱详情',
          breadcrumb: ['菜谱库', '详情']
          // 6. 此路由为公开，不设置 requiresAuth
        }
      },
      {
        path: 'tools/shopping-list',
        name: 'ShoppingList',
        component: () => import('@/views/tools/ShoppingList.vue'),
        meta: {
          title: '购物清单',
          breadcrumb: ['烹饪工具', '购物清单'],
          requiresAuth: true // 7. 单独保护此路由
        }
      },
      {
        path: 'tools/meal-plan',
        name: 'MealPlan',
        component: () => import('@/views/tools/MealPlan.vue'),
        meta: {
          title: '周餐桌计划',
          breadcrumb: ['烹饪工具', '周餐桌计划'],
          requiresAuth: true // 8. 单独保护此路由
        }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: {
          title: '个人偏好',
          breadcrumb: ['个人偏好'],
          requiresAuth: true // 9. 单独保护此路由
        }
      },
      {
        path: 'personal-center',
        name: 'PersonalCenter',
        component: () => import('@/views/PersonalCenter.vue'),
        meta: {
          title: '个人中心',
          breadcrumb: ['个人中心'],
          requiresAuth: true // 10. 单独保护此路由
        }
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/Admin.vue'),
        meta: {
          title: '后台管理',
          breadcrumb: ['后台管理'],
          requiresAuth: true, // 11. 单独保护此路由
          requiresAdmin: true
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore()

  if (authStore.token && !authStore.isAuthenticated) {
    try {
      await authStore.fetchUserInfo()
    } catch (error) {
      console.error('Token recovery failed:', error)
    }
  }

  const isAuthenticated = authStore.isAuthenticated
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin)

  // 游客访问 /recipe/:id, requiresAuth 为 false -> 通过
  // 游客访问 /profile, requiresAuth 为 true, !isAuthenticated 为 true -> 拦截
  if (requiresAuth && !isAuthenticated) {
    ElMessage.warning('请先登录')
    next({ name: 'Login' })
  } else if (to.name === 'Login' && isAuthenticated) {
    next({ name: 'Home' })
  } else if (requiresAdmin && authStore.userRole !== 'ROLE_ADMIN') {
    ElMessage.error('权限不足，禁止访问')
    next(from)
  } else {
    next()
  }
})

export default router
