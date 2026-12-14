<template>
  <div class="ai-assistant-container">
    <el-card class="ai-card">
      <el-tabs v-model="activeTab" class="ai-tabs">

        <el-tab-pane label="AI 烹饪问答 (RAG)" name="rag">
          <template #label>
            <span>
              <el-icon><ChatDotRound /></el-icon> AI 问答 (RAG)
            </span>
          </template>
          <div class="ai-tab-pane chat-tab-pane">
            <AiChatRag v-if="activeTab === 'rag'" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="“冰箱有啥”" name="generate">
          <template #label>
            <span>
              <el-icon><Refrigerator /></el-icon> “冰箱有啥”
            </span>
          </template>
          <div class="ai-tab-pane generate-tab-pane">
            <AiRecipeGenerator v-if="activeTab === 'generate'" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="AI 膳食规划" name="plan">
           <template #label>
            <span>
              <el-icon><Sunrise /></el-icon> AI 膳食规划
            </span>
          </template>
          <div class="ai-tab-pane generate-tab-pane">
            <AiMealPlanner v-if="activeTab === 'plan'" />
          </div>
        </el-tab-pane>

      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ChatDotRound, Refrigerator, Sunrise } from '@element-plus/icons-vue'

// (!!) 4. 导入三个子组件 (保持不变)
import AiChatRag from '@/components/ai/AiChatRag.vue'
import AiRecipeGenerator from '@/components/ai/AiRecipeGenerator.vue'
import AiMealPlanner from '@/components/ai/AiMealPlanner.vue'

const activeTab = ref('rag')
</script>

<style scoped>
/* --- 1. 容器样式 (确保布局占满) --- */
.ai-assistant-container {
  padding: 20px;
  height: 100%;
  box-sizing: border-box; /* 确保 padding 不会撑破高度 */
}

.ai-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.ai-card :deep(.el-card__body) {
  height: 100%;
  padding: 10px 20px 20px 20px;
  overflow: hidden;
}

.ai-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.ai-tabs :deep(.el-tabs__content) {
  flex: 1;
  height: 100%; /* (!!) 确保内容区占满剩余高度 */
  overflow: hidden; /* (!!) 优化：在子组件内部滚动 */
}

/* (!!) 2. 优化：统一定义 Tab Pane 的高度 */
.ai-tab-pane {
  height: 100%;
}

/* (!!) 3. 优化：为 "Generator" 和 "Planner" 定义共享布局样式 */
/* 这些样式适用于 AiRecipeGenerator 和 AiMealPlanner
  (原 .generate-wrapper, .generate-aside, .generate-main)
*/
.generate-tab-pane :deep(.generate-wrapper) {
  height: 100%;
}
.generate-tab-pane :deep(.generate-aside) {
  padding-right: 20px;
  border-right: 1px solid var(--el-border-color-light);
  height: 100%;
  overflow-y: auto; /* (!!) 确保侧边栏可滚动 */
}
.generate-tab-pane :deep(.generate-main) {
  padding-left: 20px;
  height: 100%;
}
.generate-tab-pane :deep(.generate-main .el-scrollbar) {
  height: 100%;
}
/* 修复步骤描述的字体颜色 */
.generate-tab-pane :deep(.el-step__description) {
  color: var(--el-text-color-regular);
}


/* (!!) 4. 优化：为 "Chat" 定义布局样式 (确保其占满) */
/* 这些样式适用于 AiChatRag (原 .chat-wrapper) */
.chat-tab-pane :deep(.chat-wrapper) {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.chat-tab-pane :deep(.chat-history) {
  flex: 1;
  padding: 10px;
  background-color: var(--el-fill-color-light);
  border-radius: var(--el-border-radius-base);
  /* 关键修改：允许垂直滚动，而非隐藏溢出内容 */
  overflow-y: auto;
  /* 添加滚动条样式优化（可选） */
  scrollbar-width: thin;
}
/* 新增：确保滚动到最新消息时的底部间距 */
.chat-tab-pane :deep(.chat-history > div:last-child) {
  margin-bottom: 10px;
}
.chat-tab-pane :deep(.chat-input-area) {
  padding-top: 15px;
  /* 固定输入区域在底部，防止被挤压 */
  min-height: 60px;
  border-top: 1px solid var(--el-border-color-light);
}
</style>
