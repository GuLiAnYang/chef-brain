<template>
  <div class="review-management-container">

    <el-card class="toolbar-card">
      <el-form :model="searchParams" :inline="true" @submit.prevent>
        <el-form-item label="分数低于">
          <el-input-number
            v-model="searchParams.scoreLessThan"
            :min="1"
            :max="10"
            controls-position="right"
            placeholder="e.g., 3"
            clearable
            style="width: 140px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            搜索
          </el-button>
          <el-button :icon="RefreshRight" @click="handleResetSearch">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-table :data="reviewList" border stripe v-loading="loading">
      <el-table-column prop="reviewId" label="序号" width="100" />
      <el-table-column prop="username" label="评论用户" width="150" />
      <el-table-column prop="recipeName" label="评论菜谱" />

      <el-table-column prop="score" label="评分" width="100">
        <template #default="{ row }">
          <el-rate v-model="row.score" :max="10" disabled show-score text-color="#ff9900" />
        </template>
      </el-table-column>

      <el-table-column prop="comment" label="评论内容" min-width="200" />

      <el-table-column
        prop="createTime"
        label="评论时间"
        width="200"
        :formatter="formatDateTime"
      />

      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button
            type="danger"
            :icon="Delete"
            size="small"
            circle
            :loading="row.isDeleting"
            @click="handleDelete(row)"
            title="删除评论"
          />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Search, RefreshRight } from '@element-plus/icons-vue'
import { getAdminReviewsApi, deleteAdminReviewApi, type AdminReviewDto } from '@/api/admin'

// 扩展 DTO 以包含前端加载状态
type ReviewWithLoading = AdminReviewDto & { isDeleting?: boolean }

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const reviewList = ref<ReviewWithLoading[]>([])

const searchParams = reactive<{ scoreLessThan?: number }>({
  scoreLessThan: undefined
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


// (UC-ADM-03) 挂载时获取数据
onMounted(() => {
  if (route.query.scoreLessThan) {
    searchParams.scoreLessThan = Number(route.query.scoreLessThan)
    router.replace({ query: {} })
  }
  fetchReviews()
})

const fetchReviews = async () => {
  try {
    loading.value = true
    const response = await getAdminReviewsApi({
      page: pagination.page,
      size: pagination.size,
      scoreLessThan: searchParams.scoreLessThan
    })

    if (response.code === 200) {
      reviewList.value = response.data.records
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '获取评论列表失败')
    }
  } catch (error) {
    console.error('Fetch reviews error:', error)
  } finally {
    loading.value = false
  }
}

// 新增：搜索/重置
const handleSearch = () => {
  pagination.page = 1
  fetchReviews()
}
const handleResetSearch = () => {
  searchParams.scoreLessThan = undefined
  pagination.page = 1
  fetchReviews()
}


// (UC-ADM-03) 删除评论
const handleDelete = async (review: ReviewWithLoading) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${review.username}" 对 "${review.recipeName}" 的评论吗？此操作不可撤销。`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    review.isDeleting = true
    const response = await deleteAdminReviewApi(review.reviewId)

    if (response.code === 200) {
      ElMessage.success(response.message || '评论删除成功')
      await fetchReviews()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    if (error === 'cancel') {
      ElMessage.info('已取消删除')
    } else {
      console.error('Delete review error:', error)
    }
  } finally {
    review.isDeleting = false
  }
}

// 分页逻辑
const handleSizeChange = (newSize: number) => {
  pagination.size = newSize
  pagination.page = 1
  fetchReviews()
}

const handleCurrentChange = (newPage: number) => {
  pagination.page = newPage
  fetchReviews()
}
</script>

<style scoped>
.el-rate {
  height: auto;
}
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
