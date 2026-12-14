<template>
  <div class="recipe-management-container">

    <el-card class="toolbar-card">
      <el-form :model="searchParams" :inline="true" @submit.prevent>
        <el-form-item label="菜谱名称">
          <el-input
            v-model="searchParams.name"
            placeholder="按菜谱名称搜索"
            clearable
            @keyup.enter.prevent="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            搜索
          </el-button>
        </el-form-item>

        <el-form-item style="float: right;">
          <el-button
            type="primary"
            :icon="Upload"
            @click="batchDialogVisible = true"
            plain
          >
            批量导入
          </el-button>
          <el-button
            type="success"
            :icon="Plus"
            @click="handleOpenDialog('create')"
          >
            新增菜谱
          </el-button>
        </el-form-item>
        </el-form>
    </el-card>

    <el-card>
      <el-table :data="recipeList" border stripe v-loading="loading">
        <el-table-column prop="recipeId" label="菜谱编号" width="100" />
        <el-table-column prop="name" label="菜谱名称" />
        <el-table-column prop="taste" label="口味" width="150" />

        <el-table-column
          prop="createTime"
          label="创建时间"
          width="200"
          :formatter="formatDateTime"
        />
        <el-table-column
          prop="updateTime"
          label="更新时间"
          width="200"
          :formatter="formatDateTime"
        />

        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              :icon="Edit"
              size="small"
              circle
              @click="handleOpenDialog('edit', row)"
              title="编辑"
            />
            <el-button
              type="danger"
              :icon="Delete"
              size="small"
              circle
              :loading="row.isDeleting"
              @click="handleDelete(row)"
              title="删除"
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
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '新增菜谱' : '编辑菜谱'"
      width="60%"
      :close-on-click-modal="false"
      @close="handleCloseDialog"
    >
      <el-form
        ref="recipeFormRef"
        :model="recipeForm"
        :rules="recipeRules"
        label-position="top"
        v-loading="dialogLoading"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="菜谱名称" prop="name">
              <el-input v-model="recipeForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="口味 (如：辣、酸、甜)" prop="taste">
              <el-input v-model="recipeForm.taste" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="菜谱封面" prop="cover">
          <el-upload
            class="recipe-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :on-error="handleUploadError"
            :disabled="dialogLoading"
          >
            <img v-if="recipeForm.cover" :src="recipeForm.cover" class="recipe-cover" alt="Recipe Cover" />
            <el-icon v-else class="recipe-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <el-text v-if="dialogMode === 'edit' && recipeForm.cover" type="info" size="small">
            图片无法显示？请检查 MinIO 存储桶的 CORS 策略是否允许 GET 请求。
          </el-text>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input v-model="recipeForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="所需食材 (请用换行分隔)" prop="ingredients">
          <el-input v-model="recipeForm.ingredients" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="烹饪步骤 (请用换行分隔)" prop="steps">
          <el-input v-model="recipeForm.steps" type="textarea" :rows="8" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="isSaving" @click="handleSubmit">
          确认保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="batchDialogVisible"
      title="批量导入菜谱 (UC-ADM-01)"
      width="60%"
      :close-on-click-modal="false"
    >
      <el-alert
        title="数据格式要求"
        type="info"
        show-icon
        :closable="false"
        description="请粘贴一个 JSON 数组，数组中每个对象必须符合 RecipeFormDto 结构 (包含 name, description, ingredients, steps, taste, cover)。"
        style="margin-bottom: 15px;"
      />
      <el-form label-position="top">
        <el-form-item label="粘贴 JSON 数组:">
          <el-input
            v-model="batchJsonText"
            type="textarea"
            :rows="15"
            placeholder='[
  {
    "name": "批量导入-测试菜谱1",
    "description": "这是描述1",
    "ingredients": "食材A\n食材B",
    "steps": "步骤1\n步骤2",
    "taste": "批量",
    "cover": "http://localhost:9000/chef-brain/default.png"
  },
  {
    "name": "批量导入-测试菜谱2",
    "description": "这是描述2",
    "ingredients": "食材C\n食材D",
    "steps": "步骤A\n步骤B",
    "taste": "批量",
    "cover": "http://localhost:9000/chef-brain/default.png"
  }
]'
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchLoading" @click="handleSubmitBatch">
          确认导入
        </el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Plus, Edit, Delete, Search, Upload } from '@element-plus/icons-vue'
import {
  getAdminRecipesApi,
  createAdminRecipeApi,
  updateAdminRecipeApi,
  deleteAdminRecipeApi,
  createAdminRecipeBatchApi,
  type AdminRecipeDto,
  type RecipeFormDto
} from '@/api/admin'
import { getRecipeDetailApi } from '@/api/recipe'
import { useAuthStore } from '@/store/auth'

// --- 状态 (表格、分页、搜索) ... ---
const loading = ref(true)
const recipeList = ref<AdminRecipeDto[]>([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})
const searchParams = reactive({
  name: ''
})

// --- 状态 (弹窗) ... ---
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isSaving = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentRecipeId = ref<number | null>(null)
const recipeFormRef = ref<FormInstance | null>(null)

const authStore = useAuthStore()

const uploadUrl = 'http://localhost:8080/api/v1/files/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${authStore.token}`
}))


const createEmptyRecipeForm = (): RecipeFormDto => ({
  name: '',
  description: '',
  ingredients: '',
  steps: '',
  taste: '',
  cover: ''
})

const recipeForm = reactive<RecipeFormDto>(createEmptyRecipeForm())

const recipeRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入菜谱名称', trigger: 'blur' }],
  taste: [{ required: true, message: '请输入菜谱口味', trigger: 'blur' }],
  ingredients: [{ required: true, message: '请输入所需食材', trigger: 'blur' }],
  steps: [{ required: true, message: '请输入烹饪步骤', trigger: 'blur' }],
  cover: [{ required: false, message: '请上传菜谱封面', trigger: 'change' }]
})

// 批量导入状态
const batchDialogVisible = ref(false)
const batchLoading = ref(false)
const batchJsonText = ref('')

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

// --- 核心方法 (onMounted, fetchRecipes, handleSearch, handleDelete 保持不变) ... ---
onMounted(() => {
  fetchRecipes()
})

const fetchRecipes = async () => {
  try {
    loading.value = true
    const response = await getAdminRecipesApi({
      page: pagination.page,
      size: pagination.size,
      name: searchParams.name || undefined
    })

    if (response.code === 200) {
      recipeList.value = response.data.records
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '获取菜谱列表失败')
    }
  } catch (error) {
    console.error('Fetch recipes error:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchRecipes()
}

const handleDelete = async (row: AdminRecipeDto) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除菜谱 "${row.name}" 吗？此操作会同步删除向量库，请谨慎。`,
      '警告',
      { type: 'warning' }
    )

    // @ts-ignore
    row.isDeleting = true
    const response = await deleteAdminRecipeApi(row.recipeId)

    if (response.code === 200) {
      ElMessage.success(response.message || '删除成功')
      await fetchRecipes() // 刷新
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Delete recipe error:', error)
    }
  } finally {
    // @ts-ignore
    row.isDeleting = false
  }
}


// (Create/Update) 打开弹窗 (逻辑不变)
const handleOpenDialog = async (mode: 'create' | 'edit', row?: AdminRecipeDto) => {
  Object.assign(recipeForm, createEmptyRecipeForm())
  dialogMode.value = mode

  if (mode === 'edit' && row) {
    dialogLoading.value = true
    currentRecipeId.value = row.recipeId
    dialogVisible.value = true

    try {
      const response = await getRecipeDetailApi(row.recipeId)
      if (response.code === 200) {
        recipeForm.name = response.data.name;
        recipeForm.description = response.data.description;
        recipeForm.ingredients = response.data.ingredients;
        recipeForm.steps = response.data.steps;
        recipeForm.taste = response.data.taste;
        recipeForm.cover = response.data.cover || '';
      } else {
        ElMessage.error('获取菜谱详情失败')
        dialogVisible.value = false
      }
    } catch (error) {
      console.error('Fetch detail for edit error:', error)
      dialogVisible.value = false
    } finally {
      dialogLoading.value = false
    }
  } else {
    currentRecipeId.value = null
    dialogVisible.value = true
  }
}

// (Create/Update) 提交表单 (逻辑不变)
const handleSubmit = async () => {
  if (!recipeFormRef.value) return
  await recipeFormRef.value.validate(async (valid) => {
    if (valid) {

      // (!!) 增加一个对 cover 的手动校验
      if (!recipeForm.cover) {
        ElMessage.warning('请先上传菜谱封面图片');
        return;
      }

      isSaving.value = true
      try {
        let response
        if (dialogMode.value === 'create') {
          response = await createAdminRecipeApi(recipeForm)
        } else {
          if (!currentRecipeId.value) return
          response = await updateAdminRecipeApi(currentRecipeId.value, recipeForm)
        }

        if (response.code === 200 || response.code === 201) {
          ElMessage.success(response.message || '保存成功')
          dialogVisible.value = false
          await fetchRecipes() // 刷新列表
        } else {
          ElMessage.error(response.message || '保存失败')
        }
      } catch (error: any) {
        console.error('Save recipe error:', error)
      } finally {
        isSaving.value = false
      }
    }
  })
}

// 批量导入提交
const handleSubmitBatch = async () => {
  if (!batchJsonText.value) {
    ElMessage.warning('请输入 JSON 数据')
    return
  }

  let batchData: RecipeFormDto[] = []
  try {
    batchData = JSON.parse(batchJsonText.value)
    if (!Array.isArray(batchData) || batchData.length === 0) {
      throw new Error('数据必须是一个非空数组')
    }

  } catch (error: any) {
    ElMessage.error(`JSON 解析失败: ${error.message}`)
    return
  }

  batchLoading.value = true
  try {
    const response = await createAdminRecipeBatchApi(batchData)

    if (response.code === 200) {
      ElMessage.success(response.data || '批量导入成功')
      batchDialogVisible.value = false
      batchJsonText.value = ''
      await fetchRecipes() // 刷新列表
    } else {
      ElMessage.error(response.message || '批量导入失败')
    }
  } catch (error: any) {
    console.error('Batch create error:', error)
  } finally {
    batchLoading.value = false
  }
}


// (Util) 关闭弹窗时 (逻辑不变)
const handleCloseDialog = () => {
  Object.assign(recipeForm, createEmptyRecipeForm())
  recipeFormRef.value?.clearValidate()
}

// (Util) 分页 (逻辑不变)
const handleSizeChange = (newSize: number) => {
  pagination.size = newSize
  pagination.page = 1
  fetchRecipes()
}
const handleCurrentChange = (newPage: number) => {
  pagination.page = newPage
  fetchRecipes()
}


// (!!) 9. (核心) el-upload 相关的回调函数
/**
 * 上传成功回调
 */
const handleUploadSuccess: UploadProps['onSuccess'] = (response, _uploadFile) => {
  if (response.code === 200) {
    recipeForm.cover = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

/**
 * 上传前校验
 */
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  if (!rawFile.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件 (png, jpg, jpeg)!')
    return false
  }
  if (rawFile.size / 1024 / 1024 > 5) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

/**
 * 上传失败回调
 */
const handleUploadError: UploadProps['onError'] = (error) => {
  ElMessage.error('图片上传失败，请检查网络或联系管理员')
  console.error("Upload Error:", error)
}

</script>

<style scoped>
.recipe-uploader {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 200px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--el-fill-color-lighter);
}
.recipe-uploader:hover {
  border-color: var(--el-color-primary);
}
.recipe-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 150px;
  text-align: center;
  line-height: 150px;
}
.recipe-cover {
  width: 200px;
  height: 150px;
  object-fit: cover;
  display: block;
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
