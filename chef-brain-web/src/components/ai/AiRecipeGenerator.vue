<template>
  <el-container class="generate-wrapper">
    <el-aside width="300px" class="generate-aside">
      <el-form label-position="top">
        <el-form-item label="请输入您冰箱中的食材:">
          <el-select-v2
            v-model="generateIngredients"
            :options="ingredientOptions"
            placeholder="输入食材后按回车"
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
            @click="handleGenerateRecipe"
            :loading="isGenerating"
            :disabled="generateIngredients.length === 0"
          >
            <el-icon><MagicStick /></el-icon>
            AI 生成菜谱
          </el-button>
        </el-form-item>
      </el-form>
    </el-aside>

    <el-main class="generate-main">
      <el-scrollbar>
        <el-skeleton :loading="isGenerating" animated>
          <template #template>
            <el-card>
              <el-skeleton-item variant="h3" style="width: 50%" />
              <el-skeleton-item variant="text" style="margin-top: 15px;" />
              <el-skeleton-item variant="text" style="width: 30%;" />
              <el-skeleton-item variant="text" style="margin-top: 25px;" />
              <el-skeleton-item variant="text" />
              <el-skeleton-item variant="text" />
            </el-card>
          </template>

          <template #default>
            <div v-if="generatedRecipe">
              <el-card>
                <template #header>
                  <span style="font-size: 1.2em; font-weight: bold;">{{ generatedRecipe.name }}</span>
                </template>
                <el-descriptions :column="1" border>
                  <el-descriptions-item label="预计用时">
                    <el-tag size="small">{{ generatedRecipe.time }}</el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="详细步骤">
                    <el-steps direction="vertical" :space="50">
                      <el-step
                        v-for="(step, index) in generatedRecipe.steps"
                        :key="index"
                        :title="`步骤 ${index + 1}`"
                        :description="step"
                      />
                    </el-steps>
                  </el-descriptions-item>
                </el-descriptions>
              </el-card>
            </div>
            <el-empty
              v-else
              description="请输入食材，点击“AI 生成菜谱”"
            />
          </template>
        </el-skeleton>
      </el-scrollbar>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
// ... <script setup> 内容保持不变 ...
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import { generateRecipeApi, type GeneratedRecipeResponse } from '@/api/ai'

const isGenerating = ref(false)
const generateIngredients = ref<string[]>([])
const generatedRecipe = ref<GeneratedRecipeResponse | null>(null)

watch(generateIngredients, () => {
  generatedRecipe.value = null
})

const ingredientOptions = ref([
  { value: '鸡蛋', label: '鸡蛋' },
  { value: '西红柿', label: '西红柿' },
  { value: '土豆', label: '土豆' },
  { value: '青菜', label: '青菜' },
  { value: '黄瓜', label: '黄瓜' },
  { value: '胡萝卜', label: '胡萝卜' },
  { value: '青椒', label: '青椒' },
  { value: '西兰花', label: '西兰花' },
  { value: '洋葱', label: '洋葱' },
  { value: '茄子', label: '茄子' },
  { value: '菠菜', label: '菠菜' },
  { value: '芹菜', label: '芹菜' },
  { value: '芦笋', label: '芦笋' },
  { value: '秋葵', label: '秋葵' },
  { value: '鸡胸肉', label: '鸡胸肉' },
  { value: '牛里脊', label: '牛里脊' },
  { value: '五花肉', label: '五花W' },
  { value: '猪瘦肉', label: '猪瘦肉' },
  { value: '羊腿肉', label: '羊腿肉' },
  { value: '鸡翅', label: '鸡翅' },
  { value: '排骨', label: '排骨' },
  { value: '鲜虾', label: '鲜虾' },
  { value: '鲈鱼', label: '鲈鱼' },
  { value: '三文鱼', label: '三文鱼' },
  { value: '扇贝', label: '扇贝' },
  { value: '鱿鱼', label: '鱿鱼' },
  { value: '花甲', label: '花甲' },
  { value: '香菇', label: '香菇' },
  { value: '金针菇', label: '金针菇' },
  { value: '杏鲍菇', label: '杏鲍菇' },
  { value: '平菇', label: '平菇' },
  { value: '豆腐', label: '豆腐' },
  { value: '豆干', label: '豆干' },
  { value: '腐竹', label: '腐竹' },
  { value: '千张', label: '千张' },
  { value: '山药', label: '山药' },
  { value: '红薯', label: '红薯' },
  { value: '莲藕', label: '莲藕' },
])

const handleGenerateRecipe = async () => {
  if (generateIngredients.value.length === 0 || isGenerating.value) return
  isGenerating.value = true
  generatedRecipe.value = null
  try {
    const response = await generateRecipeApi({
      ingredients: generateIngredients.value
    })
    if (response.code === 200) {
      generatedRecipe.value = response.data
      ElMessage.success('菜谱生成成功！')
    } else {
      ElMessage.error(response.message || 'AI 生成菜谱失败')
    }
  } catch (error: any) {
    console.error('Generate recipe error:', error)
  } finally {
    isGenerating.value = false
  }
}
</script>

<style scoped>
</style>
