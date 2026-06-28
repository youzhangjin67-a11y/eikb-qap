<template>
  <section class="panel chat-area">
    <div class="panel-header">
      <h2>问答工作台</h2>
      <div class="header-actions">
        <el-select
          v-if="chat.sessions.length > 0"
          :model-value="chat.activeSession?.id || ''"
          placeholder="选择历史会话"
          size="small"
          style="width: 160px"
          @change="handleSelectSession"
        >
          <el-option
            v-for="session in chat.sessions"
            :key="session.id"
            :label="session.title"
            :value="session.id"
          />
        </el-select>
        <el-button type="primary" size="small" :disabled="!kb.selectedId" @click="handleCreateSession">
          <el-icon><ChatRound /></el-icon>
          新会话
        </el-button>
      </div>
    </div>
    <div ref="messagesContainer" class="messages">
      <el-empty v-if="chat.messages.length === 0" description="选择知识库并创建会话后开始提问" />
      <div v-for="message in chat.messages" :key="message.localId">
        <div class="message user">{{ message.question }}</div>
        <div class="message assistant">
          <div v-if="message.thinking" class="thinking">
            <span class="dot"></span>
            <span class="dot"></span>
            <span class="dot"></span>
            <span class="thinking-text">正在思考</span>
          </div>
          <div v-else-if="message.displayAnswer !== undefined" class="typewriter">{{ message.displayAnswer }}<span class="cursor" v-if="message.typing">|</span></div>
          <div v-else class="empty-answer"></div>
        </div>
      </div>
    </div>
    <ChatInput
      :disabled="!chat.activeSession"
      :loading="chat.asking"
      v-model="chat.question"
      @send="handleAsk"
    />
  </section>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { useChatStore } from '../../stores/chat'
import { useKbStore } from '../../stores/kb'
import { useDocumentStore } from '../../stores/document'
import ChatInput from './ChatInput.vue'

const chat = useChatStore()
const kb = useKbStore()
const docStore = useDocumentStore()
const messagesContainer = ref(null)

// 打字机效果状态
const typewriterTimers = {}

async function handleCreateSession() {
  await chat.createSession()
}

function handleSelectSession(sessionId) {
  const session = chat.sessions.find(s => s.id === sessionId)
  if (session) {
    chat.selectSession(session)
  }
}

async function handleAsk() {
  const citations = await chat.ask()
  docStore.setCitations(citations)
}

// 监听消息变化，触发打字机效果
watch(
  () => chat.messages,
  (msgs) => {
    nextTick(() => {
      // 自动滚动到底部
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }

      // 消息列表被清空时，清除所有打字机定时器
      if (msgs.length === 0) {
        Object.values(typewriterTimers).forEach(clearInterval)
        for (const key in typewriterTimers) delete typewriterTimers[key]
        return
      }

      msgs.forEach((msg) => {
        if (msg.thinking || !msg.answer) return
        // 打字机已完成或正在运行，跳过
        if (msg.typingDone || typewriterTimers[msg.localId]) return

        // 初始化打字机
        msg.displayAnswer = ''
        msg.typing = true
        msg.typingDone = false
        const fullText = msg.answer
        let idx = 0

        typewriterTimers[msg.localId] = setInterval(() => {
          if (idx < fullText.length) {
            msg.displayAnswer = fullText.slice(0, idx + 3)
            idx += 3
            nextTick(() => {
              if (messagesContainer.value) {
                messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
              }
            })
          } else {
            msg.typing = false
            msg.typingDone = true
            clearInterval(typewriterTimers[msg.localId])
            delete typewriterTimers[msg.localId]
          }
        }, 20)
      })
    })
  },
  { deep: true }
)
</script>

<style scoped>
.panel {
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-bottom: 1px solid #eef0f3;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-header h2 {
  margin: 0;
  font-size: 16px;
}

.chat-area {
  display: flex;
  flex-direction: column;
}

.messages {
  height: calc(100vh - 278px);
  min-height: 340px;
  overflow-y: auto;
  padding: 16px;
  background: #fbfcfd;
}

.message {
  max-width: 86%;
  margin-bottom: 14px;
  padding: 12px 14px;
  border-radius: 8px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.message.user {
  margin-left: auto;
  color: #ffffff;
  background: #1677ff;
}

.message.assistant {
  margin-right: auto;
  color: #172026;
  background: #ffffff;
  border: 1px solid #e4e7ed;
}

/* 思考动画 */
.thinking {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
}

.thinking-text {
  margin-left: 4px;
  color: #909399;
  font-size: 14px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #909399;
  animation: dotBounce 1.4s infinite ease-in-out both;
}

.dot:nth-child(1) { animation-delay: -0.32s; }
.dot:nth-child(2) { animation-delay: -0.16s; }

@keyframes dotBounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* 打字机光标 */
.cursor {
  display: inline-block;
  width: 2px;
  animation: blink 0.8s infinite;
  margin-left: 1px;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.empty-answer {
  min-height: 20px;
}
</style>