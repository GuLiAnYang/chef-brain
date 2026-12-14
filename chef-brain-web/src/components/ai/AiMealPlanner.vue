<template>
  <el-container class="planner-wrapper generate-wrapper">
    <el-aside width="300px" class="generate-aside">
      <el-form :model="planForm" label-position="top">
        <el-form-item label="您需要几天的计划?">
          <el-input-number v-model="planForm.days" :min="1" :max="7" />
        </el-form-item>

        <el-form-item label="规划哪一餐? (可多选)">
          <el-checkbox-group v-model="planForm.types">
            <el-checkbox label="lunch" border>午餐</el-checkbox>
            <el-checkbox label="dinner" border>晚餐</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            @click="handlePlanMeal"
            :loading="isPlanning"
            :disabled="planForm.types.length === 0"
          >
            <el-icon><MagicStick /></el-icon>
            AI 智能规划
          </el-button>
        </el-form-item>
      </el-form>

      <el-alert
        title="提示"
        type="info"
        :closable="false"
        show-icon
        description="AI 将自动读取您在“个人偏好”中设置的健康目标 (如减脂) 和禁忌。"
      />
    </el-aside>

    <el-main class="generate-main">
      <el-scrollbar class="planner-scrollbar">
        <el-skeleton :loading="isPlanning" animated>
          <template #template>
              <el-skeleton-item variant="h3" style="width: 50%; margin-bottom: 20px;" />
              <el-table :data="[{}, {}, {}]">
                <el-table-column label="天数" />
                <el-table-column label="菜谱" />
              </el-table>
          </template>

          <template #default>
            <div v-if="mealPlan.length > 0">
              <el-alert
                type="success"
                :closable="false"
                style="margin-bottom: 20px;"
              >
                <template #title>
                  <span style="font-weight: bold;">膳食计划生成完毕</span>
                </template>
                <div>
                  AI 已根据您的偏好，从系统菜谱库中为您规划了 {{ planForm.days }} 天的{{ mealTypesText }}。
                </div>
              </el-alert>

              <el-button
                type="success"
                @click="handleSavePlan"
                :loading="isSaving"
                style="margin-bottom: 20px;"
              >
                <el-icon><Collection /></el-icon>
                覆盖到我的“周餐桌计划”
              </el-button>

              <el-table :data="mealPlan" border stripe>
                <el-table-column prop="day" label="天数" width="100">
                  <template #default="{ row }">
                    <strong>第 {{ row.day }} 天</strong>
                  </template>
                </el-table-column>

                <el-table-column prop="type" label="餐类型" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.type === '午餐' ? 'primary' : 'success'">
                      {{ row.type }}
                    </el-tag>
                  </template>
                </el-table-column>

                <el-table-column prop="meal" label="推荐菜谱" />
              </el-table>
            </div>

            <el-empty
              v-else
              description="请选择天数和餐类型，开始规划"
            />
          </template>
        </el-skeleton>
      </el-scrollbar>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, Collection } from '@element-plus/icons-vue'
import { planMealApi, saveAiPlanApi, type MealInPlan, type PlanMealResponse } from '@/api/ai'
import { useAiPlannerStore } from '@/store/aiPlannerStore'

const isPlanning = ref(false)
const isSaving = ref(false)
const planForm = reactive({
  days: 3,
  types: ['lunch']
})
const mealPlan = ref<MealInPlan[]>([])
const aiPlannerStore = useAiPlannerStore()

onMounted(() => {
  if (aiPlannerStore.lastGeneratedPlan.length > 0) {
    mealPlan.value = aiPlannerStore.lastGeneratedPlan
  }
})

const mealTypesText = computed(() => {
  return planForm.types
    .map(t => (t === 'lunch' ? '午餐' : '晚餐'))
    .join('和');
});

const handlePlanMeal = async () => {
  if (planForm.types.length === 0) {
    ElMessage.warning('请至少选择一个要规划的餐类型')
    return
  }
  isPlanning.value = true
  mealPlan.value = []

  try {
    const response = await planMealApi(planForm)

    if (response.code === 200) {
      mealPlan.value = response.data.plan
      aiPlannerStore.setLastPlan(response.data.plan)
      ElMessage.success('膳食计划生成成功！')
    } else {
      ElMessage.error(response.message || 'AI 规划失败')
    }
  } catch (error: any) {
    console.error('Plan meal error:', error)
  } finally {
    isPlanning.value = false
  }
}

const handleSavePlan = async () => {
  if (mealPlan.value.length === 0) {
    ElMessage.warning('没有可保存的计划')
    return
  }
  isSaving.value = true
  try {
    const payload: PlanMealResponse = {
      plan: mealPlan.value
    }
    const response = await saveAiPlanApi(payload)

    if (response.code === 200) {
      ElMessage.success(response.message || '已成功覆盖周餐桌计划！')
      aiPlannerStore.clearLastPlan()
    } else {
      ElMessage.error(response.message || '保存失败')
    }

  } catch (error: any) {
    console.error('Save AI plan error:', error)
  } finally {
    isSaving.value = false
  }
}
</script>

<style scoped>
/* 确保布局占满 100% 高度 */
.planner-wrapper {
  height: 100%;
}
.generate-aside {
  padding-right: 20px;
  border-right: 1px solid var(--el-border-color-light);
  height: 100%;
  overflow-y: auto;
}
.generate-main {
  padding-left: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}
.planner-scrollbar {
  flex: 1;
  min-height: 0;
}
</style>
