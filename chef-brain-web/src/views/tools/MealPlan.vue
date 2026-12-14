<template>
  <div class="meal-plan-container" v-loading="pageLoading">

    <el-row :gutter="20" class="full-height-row">

      <el-col :span="6" class="full-height-col">
        <el-card class="recipe-source-card" v-loading="recipeLoading">
          <template #header>
            <div class="card-header">
              <span>菜谱库 (可拖拽)</span>
              <el-button
                type="primary"
                :icon="Collection"
                :loading="isSaving"
                @click="handleSavePlan"
              >
                保存计划
              </el-button>
            </div>
          </template>

          <el-input
            v-model="recipeSearch"
            :icon="Search"
            placeholder="搜索菜谱..."
            clearable
            class="search-input"
          />

          <el-scrollbar class="draggable-list-scrollbar">
            <draggable
              v-model="filteredRecipeList"
              :group="{ name: 'recipes', pull: 'clone', put: false }"
              :sort="false"
              item-key="recipeId"
              class="draggable-list"
            >
              <template #item="{ element }">
                <div class="recipe-drag-item">
                  <el-icon><Dish /></el-icon>
                  <span>{{ element.name }}</span>
                </div>
              </template>
            </draggable>
            <el-empty v-if="filteredRecipeList.length === 0" description="未找到菜谱" :image-size="80" />
          </el-scrollbar>

        </el-card>
      </el-col>

      <el-col :span="18" class="full-height-col">
        <el-card class="meal-plan-card">
          <template #header>
            <div class="card-header">
              <span>周餐桌计划 (拖拽区域)</span>
              <el-button
                type="danger"
                :icon="Delete"
                title="清空所有计划"
                @click="handleClearAll"
                plain
              >
                一键清空
              </el-button>
            </div>
          </template>

          <el-scrollbar class="plan-table-scrollbar">
            <el-table :data="daysOfWeek" border row-key="key" class="plan-table">
              <el-table-column label="星期" prop="name" width="100" fixed />

              <el-table-column label="午餐 (Lunch)">
                <template #default="{ row }">
                  <draggable
                    v-model="dayPlan(row.key).lunch"
                    :group="{ name: 'recipes', put: true }"
                    item-key="recipeId"
                    class="drop-zone"
                  >
                    <template #item="{ element, index }">
                      <el-tag
                        closable
                        @close="removeRecipeItem(dayPlan(row.key).lunch, index)"
                      >
                        {{ element.name }}
                      </el-tag>
                    </template>
                  </draggable>
                </template>
              </el-table-column>

              <el-table-column label="晚餐 (Dinner)">
                <template #default="{ row }">
                  <draggable
                    v-model="dayPlan(row.key).dinner"
                    :group="{ name: 'recipes', put: true }"
                    item-key="recipeId"
                    class="drop-zone"
                  >
                    <template #item="{ element, index }">
                      <el-tag
                        closable
                        @close="removeRecipeItem(dayPlan(row.key).dinner, index)"
                      >
                        {{ element.name }}
                      </el-tag>
                    </template>
                  </draggable>
                </template>
              </el-table-column>

              <el-table-column label="操作" width="80" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button
                    type="danger"
                    :icon="Delete"
                    circle
                    plain
                    size="small"
                    title="清空本行"
                    @click="handleClearRow(row.key)"
                  />
                </template>
              </el-table-column>
            </el-table>
          </el-scrollbar>
        </el-card>
      </el-col>
    </el-row>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import draggable from 'vuedraggable'
import { Collection, Search, Dish, Delete } from '@element-plus/icons-vue'
import { getMealPlanApi, updateMealPlanApi, type MealPlanDto } from '@/api/tools' // 移除了 MealPlanDay
import { searchRecipesApi } from '@/api/recipe'
import type { RecipeSummaryDto } from '@/api/recommend'

// --- State ---
const pageLoading = ref(true)
const recipeLoading = ref(true)
const isSaving = ref(false)
const recipeList = ref<RecipeSummaryDto[]>([])
const recipeSearch = ref('')

const filteredRecipeList = computed(() => {
  if (!recipeSearch.value) {
    return recipeList.value
  }
  return recipeList.value.filter(recipe =>
    recipe.name.toLowerCase().includes(recipeSearch.value.toLowerCase())
  )
})

interface PlanDayVm {
  lunch: RecipeSummaryDto[]
  dinner: RecipeSummaryDto[]
}
interface PlanVm {
  monday: PlanDayVm
  tuesday: PlanDayVm
  wednesday: PlanDayVm
  thursday: PlanDayVm
  friday: PlanDayVm
  saturday: PlanDayVm
  sunday: PlanDayVm
}

const plan = reactive<PlanVm>({
  monday:    { lunch: [], dinner: [] },
  tuesday:   { lunch: [], dinner: [] },
  wednesday: { lunch: [], dinner: [] },
  thursday:  { lunch: [], dinner: [] },
  friday:    { lunch: [], dinner: [] },
  saturday:  { lunch: [], dinner: [] },
  sunday:    { lunch: [], dinner: [] }
})

const dayPlan = (key: keyof PlanVm) => plan[key]

const daysOfWeek: { key: keyof PlanVm, name: string }[] = [
  { key: 'monday',    name: '星期一' },
  { key: 'tuesday',   name: '星期二' },
  { key: 'wednesday', name: '星期三' },
  { key: 'thursday',  name: '星期四' },
  { key: 'friday',    name: '星期五' },
  { key: 'saturday',  name: '星期六' },
  { key: 'sunday',    name: '星期日' }
]

const recipeMap = new Map<number, RecipeSummaryDto>()

// --- Methods ---

onMounted(async () => {
  pageLoading.value = true
  await fetchAllRecipes()
  await fetchMealPlan()
  pageLoading.value = false
})

const fetchAllRecipes = async () => {
  recipeLoading.value = true
  try {
    const response = await searchRecipesApi({})
    if (response.code === 200) {
      recipeList.value = response.data
      recipeMap.clear()
      response.data.forEach(recipe => {
        recipeMap.set(recipe.recipeId, recipe)
      })
    } else {
      ElMessage.error('加载菜谱库失败')
    }
  } catch (error) {
    console.error('Fetch all recipes error:', error)
  } finally {
    recipeLoading.value = false
  }
}

const fetchMealPlan = async () => {
  try {
    const response = await getMealPlanApi()

    if (response.code !== 200 || !response.data) {
      console.log('MealPlan: 未找到已保存的计划。')
      return
    }

    const apiData: MealPlanDto = response.data
    console.log('MealPlan: 成功获取到数据', apiData)

    for (const day of daysOfWeek) {
      const dayKey = day.key
      const apiDay = apiData[dayKey]
      if (!apiDay) {
        continue
      }

      const populateMeal = (meal: 'lunch' | 'dinner') => {
        const recipeIds = apiDay[meal]

        if (recipeIds && recipeIds.length > 0) {
          plan[dayKey][meal] = recipeIds
            .map(id => recipeMap.get(id))
            .filter(Boolean) as RecipeSummaryDto[]
        } else {
          plan[dayKey][meal] = []
        }
      }

      populateMeal('lunch')
      populateMeal('dinner')
    }
  } catch (error) {
    console.error('Fetch meal plan error:', error)
  }
}

const handleSavePlan = async () => {
  isSaving.value = true
  try {
    const apiPayload: MealPlanDto = {
      monday:    { lunch: [], dinner: [] },
      tuesday:   { lunch: [], dinner: [] },
      wednesday: { lunch: [], dinner: [] },
      thursday:  { lunch: [], dinner: [] },
      friday:    { lunch: [], dinner: [] },
      saturday:  { lunch: [], dinner: [] },
      sunday:    { lunch: [], dinner: [] }
    };

    for (const day of daysOfWeek) {
      const dayKey = day.key

      const lunchRecipeVm = plan[dayKey].lunch
      if (lunchRecipeVm && lunchRecipeVm.length > 0) {
        apiPayload[dayKey].lunch = lunchRecipeVm.map(recipe => recipe.recipeId)
      } else {
        apiPayload[dayKey].lunch = [] // (!!) 确保空数组被提交
      }

      const dinnerRecipeVm = plan[dayKey].dinner
      if (dinnerRecipeVm && dinnerRecipeVm.length > 0) {
        apiPayload[dayKey].dinner = dinnerRecipeVm.map(recipe => recipe.recipeId)
      } else {
        apiPayload[dayKey].dinner = [] // (!!) 确保空数组被提交
      }
    }

    console.log('MealPlan: 正在保存 (PUT)', apiPayload)
    const response = await updateMealPlanApi(apiPayload)

    if (response.code === 200) {
      ElMessage.success(response.message || '餐桌计划已更新')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('Save meal plan error:', error)
  } finally {
    isSaving.value = false
  }
}

const removeRecipeItem = (mealArray: RecipeSummaryDto[], index: number) => {
  mealArray.splice(index, 1)
}

const handleClearAll = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空周一到周日的所有餐食计划吗？',
      '确认清空',
      { type: 'warning' }
    )
    for (const day of daysOfWeek) {
      plan[day.key].lunch = []
      plan[day.key].dinner = []
    }
    ElMessage.success('已清空所有计划')
  } catch (error) {
    ElMessage.info('已取消操作')
  }
}

const handleClearRow = (dayKey: keyof PlanVm) => {
  plan[dayKey].lunch = []
  plan[dayKey].dinner = []
}
</script>

<style scoped>
/* (!!) 4. 修复： card-header 样式 */
.recipe-source-card :deep(.el-card__header),
.meal-plan-card :deep(.el-card__header) {
  padding-top: 15px;
  padding-bottom: 15px;
}
.card-header .el-button-group {
  margin-left: 10px;
}
.meal-plan-container {
  padding: 20px;
  height: 100%;
  box-sizing: border-box;
}
.full-height-row {
  height: 100%;
}
.full-height-col {
  height: 100%;
}
.recipe-source-card, .meal-plan-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.recipe-source-card :deep(.el-card__body),
.meal-plan-card :deep(.el-card__body) {
  flex: 1;
  overflow: hidden;
  padding: 15px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-input {
  margin-bottom: 15px;
}
.draggable-list-scrollbar {
  height: calc(100% - 50px);
}
.draggable-list {
  min-height: 50px;
}
.plan-table-scrollbar {
  height: 100%;
}
.recipe-drag-item {
  padding: 8px 12px;
  margin: 5px;
  background-color: var(--el-fill-color-light);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: var(--el-border-radius-base);
  cursor: grab;
  display: flex;
  align-items: center;
  font-size: 14px;
}
.recipe-drag-item .el-icon {
  margin-right: 6px;
}
.recipe-drag-item:hover {
  background-color: var(--el-color-primary-light-9);
  border-color: var(--el-color-primary-light-5);
}
.drop-zone {
  min-height: 60px;
  width: 100%;
  padding: 5px;
  background-color: var(--el-bg-color-page);
  border-radius: var(--el-border-radius-base);
  transition: background-color 0.2s;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}
.drop-zone:hover {
  background-color: var(--el-fill-color);
}
.drop-zone .el-tag {
  cursor: grab;
  height: 32px;
  font-size: 14px;
}
</style>
