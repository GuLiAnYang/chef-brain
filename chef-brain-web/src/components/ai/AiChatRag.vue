<template>
  <div class="chat-wrapper">
    <div ref="historyRef" class="chat-history">
      <div v-for="(message, index) in ragMessages" :key="index" class="message-row">
        <el-avatar
          :src="message.role === 'user' ? UserAvatar : AiAvatar"
          class="chat-avatar"
        />
        <div
          class="message-bubble"
          :class="{ 'user-message': message.role === 'user', 'ai-message': message.role === 'ai' }"
        >
          <el-icon v-if="message.loading" class="is-loading"><Loading /></el-icon>

          <span v-else v-html="message.contentHTML || message.content"></span>

          <div v-if="message.suggestions" class="suggestions">
            <el-button
              v-for="(suggestion, i) in message.suggestions" :key="i"
              plain
              size="small"
              class="suggestion-btn"
              @click="handleSuggestionClick(suggestion.prompt)"
            >
              {{ suggestion.text }}
            </el-button>
          </div>

        </div>
      </div>
    </div>

    <div class="chat-input-area">
      <el-input
        v-model="ragInput"
        placeholder="试试问我：适合减脂的鸡肉做法有哪些？"
        :disabled="isRagLoading"
        @keyup.enter="handleSendRagMessage"
      >
        <template #append>
          <el-button
            type="primary"
            @click="handleSendRagMessage"
            :loading="isRagLoading"
          >
            发送
          </el-button>
        </template>
      </el-input>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
// 2. 移除了 ElScrollbar 的类型导入
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { askRAGApi } from '@/api/ai'
import { searchRecipesApi } from '@/api/recipe'
import type { RecipeSummaryDto } from '@/api/recommend'
import UserAvatar from '@/assets/user-avatar.png'
import AiAvatar from '@/assets/ai-avatar.png'
import router from '@/router'

interface Suggestion {
  text: string;
  prompt: string;
}
interface RagMessage {
  role: 'user' | 'ai'
  content: string
  contentHTML?: string
  loading?: boolean
  suggestions?: Suggestion[]
}

// 3. 修改 Ref
const historyRef = ref<HTMLDivElement | null>(null)
const ragInput = ref('')
const isRagLoading = ref(false)
const recipeList = ref<RecipeSummaryDto[]>([])

const ragMessages = ref<RagMessage[]>([
  {
    role: 'ai',
    content: '您好，我是您的 AI 烹饪助手。您可以问我任何关于菜谱的问题。'
  }
])

onMounted(() => {
  fetchWelcomeRecipes()
})

const fetchWelcomeRecipes = async () => {
  try {
    const response = await searchRecipesApi({ keyword: '' })
    if (response.code === 200 && response.data.length > 0) {
      recipeList.value = response.data.slice(0, 3)

      let html = '您好，我是您的 AI 烹饪助手。您可以问我任何关于菜谱的问题。<br>比如，您可以点击查看：'
      recipeList.value.forEach(recipe => {
        html += `<br>· <span class="recipe-link" data-recipe-id="${recipe.recipeId}">${recipe.name}</span>`
      })
      html += '<br><br>或者试试以下热门问题：'

      ragMessages.value = [{
        role: 'ai',
        content: '',
        contentHTML: html,
        suggestions: [
          { text: '适合减脂的鸡肉做法？', prompt: '适合减脂的鸡肉做法？' },
          { text: '如何做红烧肉？', prompt: '如何做红烧肉？' },
        ]
      }]

      await nextTick()
      // 4. 修改 DOM 事件绑定
      const historyEl = historyRef.value
      if (!historyEl) return

      historyEl.querySelectorAll('.recipe-link').forEach(link => {
        link.addEventListener('click', (e) => {
          const target = e.target as HTMLElement
          const id = target.dataset.recipeId
          if (id) {
            router.push({ name: 'RecipeDetail', params: { id } })
          }
        })
      })

    }
  } catch (error) {
    console.warn('Failed to fetch welcome recipes', error)
    if (ragMessages.value[0]) ragMessages.value[0].content = '您好，我是您的 AI 烹饪助手。您可以问我任何关于菜谱的问题。'
  }
}

// 5. 更新 scrollToBottom 使用原生 DOM
const scrollToBottom = () => {
  nextTick(() => {
    if (historyRef.value) {
      historyRef.value.scrollTop = historyRef.value.scrollHeight
    }
  })
}

const handleSuggestionClick = (question: string) => {
  if (isRagLoading.value) return
  ragInput.value = question
  handleSendRagMessage()
}

const handleSendRagMessage = async () => {
  const question = ragInput.value.trim()
  if (!question || isRagLoading.value) return

  const firstMsg = ragMessages.value[0]
  if (firstMsg?.role === 'ai' && firstMsg.suggestions) {
    delete firstMsg.suggestions
    firstMsg.content = '您好，我是您的 AI 烹饪助手。您可以问我任何关于菜谱的问题。'
    delete firstMsg.contentHTML
  }

  ragMessages.value.push({ role: 'user', content: question })
  ragInput.value = ''
  scrollToBottom()

  ragMessages.value.push({ role: 'ai', content: '', loading: true })
  isRagLoading.value = true
  scrollToBottom()

  try {
    const response = await askRAGApi({ question })
    if (response.code === 200) {
      ragMessages.value[ragMessages.value.length - 1] = {
        role: 'ai',
        content: response.data.answer
      }
    } else {
      ragMessages.value[ragMessages.value.length - 1] = {
        role: 'ai',
        content: `抱歉，回答出错: ${response.message}`
      }
      ElMessage.error(response.message || 'AI 响应失败')
    }
  } catch (error: any) {
    ragMessages.value[ragMessages.value.length - 1] = {
      role: 'ai',
      content: `抱歉，请求失败: ${error.message || '网络错误'}`
    }
  } finally {
    isRagLoading.value = false
    scrollToBottom()
  }
}
</script>

<style scoped>
/* 6. 更新样式 */
.chat-wrapper {
  flex: 1;
  min-height: 0; /* 关键：允许 flex 容器收缩 */
  display: flex;
  flex-direction: column;
  height: 100%;
}
.chat-history {
  flex: 1; /* 关键：占据所有剩余空间 */
  min-height: 0; /* 关键：允许收缩 */
  overflow-y: auto; /* 关键：原生滚动条 */
  padding: 10px;
  background-color: var(--el-fill-color-light);
  border-radius: var(--el-border-radius-base);
}
.chat-input-area {
  padding-top: 15px;
  flex-shrink: 0; /* 关键：防止输入框被压缩 */
}
.message-row {
  display: flex;
  margin-bottom: 15px;
}
.chat-avatar {
  margin-right: 10px;
  flex-shrink: 0;
}
.message-bubble {
  padding: 10px 15px;
  border-radius: var(--el-border-radius-base);
  max-width: 70%;
  word-wrap: break-word;
  white-space: pre-wrap;
}
.user-message {
  background-color: var(--el-color-primary);
  color: #fff;
}
.ai-message {
  background-color: var(--el-bg-color-overlay);
}

.suggestions {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-start;
}
.suggestion-btn {
  background-color: var(--el-bg-color-page);
  height: auto;
  white-space: normal;
  line-height: 1.4;
  text-align: left;
}

.ai-message :deep(.recipe-link) {
  cursor: pointer;
  color: var(--el-color-primary);
  font-weight: 500;
}
.ai-message :deep(.recipe-link:hover) {
  color: var(--el-color-primary-light-3);
}
</style>
