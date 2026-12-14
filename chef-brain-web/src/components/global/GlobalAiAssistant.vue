<template>
  <div>
    <el-button
      type="primary"
      :icon="MagicStick"
      circle
      size="large"
      class="ai-fab"
      :style="{ right: fabPosition.right, bottom: fabPosition.bottom }"
      @mousedown.left="onDragStart"
      @click="onClickFab"
      title="AI 智能助手"
    />

    <el-drawer
      v-model="drawerVisible"
      title="AI 智能助手"
      direction="rtl"
      size="50%"
      :with-header="true"
    >
      <div class="ai-drawer-content">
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
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onUnmounted } from 'vue'
import {
  MagicStick,
  ChatDotRound,
  Refrigerator,
  Sunrise
} from '@element-plus/icons-vue'
import AiChatRag from '@/components/ai/AiChatRag.vue'
import AiRecipeGenerator from '@/components/ai/AiRecipeGenerator.vue'
import AiMealPlanner from '@/components/ai/AiMealPlanner.vue'

const drawerVisible = ref(false)
const activeTab = ref('rag')

// --- 拖动悬浮球 (逻辑保持不变) ---
const fabPosition = reactive({
  right: '40px',
  bottom: '40px',
})
const isDragging = ref(false)
const hasMoved = ref(false)
const dragStartX = ref(0)
const dragStartY = ref(0)
const fabInitialRight = ref(40)
const fabInitialBottom = ref(40)

const onDragStart = (e: MouseEvent) => {
  if (e.button !== 0) return;
  isDragging.value = true
  hasMoved.value = false
  dragStartX.value = e.clientX
  dragStartY.value = e.clientY
  fabInitialRight.value = parseInt(fabPosition.right, 10)
  fabInitialBottom.value = parseInt(fabPosition.bottom, 10)
  document.addEventListener('mousemove', onDragMove)
  document.addEventListener('mouseup', onDragEnd)
}

const onDragMove = (e: MouseEvent) => {
  if (!isDragging.value) return
  const dx = e.clientX - dragStartX.value
  const dy = e.clientY - dragStartY.value
  if (!hasMoved.value && (Math.abs(dx) > 5 || Math.abs(dy) > 5)) {
    hasMoved.value = true
  }
  let newRight = fabInitialRight.value - dx
  let newBottom = fabInitialBottom.value - dy
  const fabWidth = 55
  const fabHeight = 55
  const screenWidth = window.innerWidth
  const screenHeight = window.innerHeight
  const padding = 10
  if (newRight < padding) newRight = padding
  if (newBottom < padding) newBottom = padding
  if (newRight > screenWidth - fabWidth - padding) newRight = screenWidth - fabWidth - padding
  if (newBottom > screenHeight - fabHeight - padding) newBottom = screenHeight - fabHeight - padding
  fabPosition.right = `${newRight}px`
  fabPosition.bottom = `${newBottom}px`
}

const onDragEnd = () => {
  isDragging.value = false
  document.removeEventListener('mousemove', onDragMove)
  document.removeEventListener('mouseup', onDragEnd)
}

const onClickFab = () => {
  if (!hasMoved.value) {
    drawerVisible.value = true
  }
}

onUnmounted(() => {
  document.removeEventListener('mousemove', onDragMove)
  document.removeEventListener('mouseup', onDragEnd)
})
</script>

<style scoped>
/* 1. 悬浮球样式 (逻辑不变) */
.ai-fab {
  position: fixed;
  z-index: 2000;
  width: 55px;
  height: 55px;
  cursor: grab;
  background-color: #7367f0;
  border-color: #7367f0;
  color: #ffffff;
  background-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  animation: pulse 2s infinite;
  box-shadow: 0 0 0 0 rgba(115, 103, 240, 0.7);
}
.ai-fab:hover,
.ai-fab:focus {
  background-color: #7367f0;
  border-color: #7367f0;
  color: #ffffff;
  background-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  opacity: 0.9;
}
.ai-fab:active {
  cursor: grabbing;
}

/* (!!) 抽屉布局 (V5 - 最终修复版) */

/* 1. 抽屉主体 (el-drawer__body) */
:deep(.el-drawer__body) {
  padding: 0 20px 20px 20px;
  display: flex; /* 启用 flex */
  flex-direction: column; /* 纵向 */
  overflow-y: hidden; /* 自身不滚动 */
  /* (!!) 关键：设置一个基于视口的固定高度 (60px 为抽屉标题栏) */
  height: calc(100vh - 60px);
}

/* 2. 抽屉内容根 */
.ai-drawer-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  flex: 1; /* 占据 drawer__body 的所有空间 */
  min-height: 0; /* 允许收缩 */
}

/* 3. Tabs 容器 */
.ai-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0; /* 允许收缩 */
}

/* 4. Tabs 内容区 (el-tabs__content) */
.ai-tabs :deep(.el-tabs__content) {
  flex: 1;
  height: 100%;
  overflow: hidden; /* 自身不滚动 */
  min-height: 0; /* 允许收缩 */
}

/* 5. Tab Pane (所有) */
.ai-tab-pane {
  height: 100%;
  padding: 5px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  min-height: 0; /* 允许收缩 */
}


@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(115, 103, 240, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(115, 103, 240, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(115, 103, 240, 0);
  }
}

/* 6. (Generator/Planner) 样式 (保持不变) */
.generate-tab-pane :deep(.generate-wrapper) {
  height: 100%;
}
.generate-tab-pane :deep(.generate-aside) {
  padding-right: 20px;
  border-right: 1px solid var(--el-border-color-light);
  height: 100%;
  overflow-y: auto;
}
.generate-tab-pane :deep(.generate-main) {
  padding-left: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}
.generate-tab-pane :deep(.generate-main .el-scrollbar) {
  flex: 1;
  min-height: 0;
}
.generate-tab-pane :deep(.el-step__description) {
  color: var(--el-text-color-regular);
}

/* 7. (RAG) 样式 (!!) */
/* (我们不再需要 :deep(.chat-history) 因为逻辑已移到子组件) */
.chat-tab-pane :deep(.chat-wrapper) {
  flex: 1; /* 确保 chat-wrapper 占满 ai-tab-pane */
  min-height: 0;
  /* ( .chat-history 的 flex: 1 和 overflow: auto 在子组件中) */
}
.chat-tab-pane :deep(.chat-input-area) {
  flex-shrink: 0; /* 确保输入框不被压缩 */
}
</style>
