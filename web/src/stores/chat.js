import { defineStore } from 'pinia'
import { ref } from 'vue'
import { api } from '../api'
import { ElMessage } from 'element-plus'
import { useKbStore } from './kb'

/**
 * 问答会话状态管理
 * 职责：会话管理、消息收发、引用来源
 */
export const useChatStore = defineStore('chat', () => {
  // ---- state ----
  const sessions = ref([])
  const activeSession = ref(null)
  const messages = ref([])
  const question = ref('')
  const asking = ref(false)

  // ---- actions ----
  async function fetchSessions() {
    const { data } = await api.get('/chat/sessions')
    sessions.value = data
  }

  async function createSession() {
    const kbStore = useKbStore()
    if (!kbStore.selectedId) return null

    const { data } = await api.post('/chat/sessions', {
      kbId: kbStore.selectedId,
      title: `${kbStore.selected.name} 问答`
    })
    activeSession.value = data
    messages.value = []
    await fetchSessions()
    return data
  }

  async function selectSession(session) {
    activeSession.value = session
    await fetchMessages(session.id)
  }

  async function fetchMessages(sessionId) {
    const { data } = await api.get(`/chat/sessions/${sessionId}/messages`)
    // 历史消息直接显示，不需要打字机效果
    messages.value = (data || []).map(m => ({
      localId: m.id,
      question: m.question,
      answer: m.answer,
      citations: m.citations || [],
      displayAnswer: m.answer,  // 历史消息直接完整显示
      typingDone: true          // 标记已完成，跳过打字机
    }))
  }

  async function ask() {
    if (!activeSession.value || !question.value.trim()) return
    const asked = question.value.trim()
    question.value = ''

    // 立即显示用户消息
    const localId = Date.now()
    messages.value.push({
      localId,
      question: asked,
      answer: '',
      thinking: true,
      citations: []
    })
    asking.value = true

    try {
      const { data } = await api.post(`/chat/sessions/${activeSession.value.id}/ask`, { question: asked })
      // 关闭思考状态，触发打字机效果
      const msg = messages.value.find(m => m.localId === localId)
      if (msg) {
        msg.thinking = false
        msg.answer = data.answer
        msg.citations = data.citations || []
      }
      return data.citations || []
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '问答失败')
      const msg = messages.value.find(m => m.localId === localId)
      if (msg) {
        msg.thinking = false
        msg.answer = '问答失败，请重试。'
      }
      question.value = asked
      return []
    } finally {
      asking.value = false
    }
  }

  function clearMessages() {
    messages.value = []
  }

  function reset() {
    activeSession.value = null
    messages.value = []
    question.value = ''
  }

  function clearTypingState(msg) {
    // 强制完成打字机状态（用于切换会话时）
    if (msg) {
      msg.displayAnswer = msg.answer
      msg.typing = false
      msg.thinking = false
    }
  }

  return {
    sessions,
    activeSession,
    messages,
    question,
    asking,
    fetchSessions,
    createSession,
    selectSession,
    fetchMessages,
    ask,
    clearMessages,
    reset
  }
})