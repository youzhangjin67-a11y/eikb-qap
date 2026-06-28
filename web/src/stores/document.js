import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from '../api'
import { ElMessage } from 'element-plus'
import { useKbStore } from './kb'

/**
 * 文档状态管理
 * 职责：文档上传、列表、引用来源、文档状态统计
 */
export const useDocumentStore = defineStore('document', () => {
  // ---- state ----
  const list = ref([])
  const citations = ref([])

  // ---- getters ----
  const readyCount = computed(() => list.value.filter(d => d.status === 'READY').length)
  const processingCount = computed(() => list.value.filter(d => d.status === 'PROCESSING').length)
  const failedCount = computed(() => list.value.filter(d => d.status === 'FAILED').length)

  // ---- actions ----
  async function fetchAll() {
    const kbStore = useKbStore()
    if (!kbStore.selectedId) {
      list.value = []
      return
    }
    const { data } = await api.get(`/kbs/${kbStore.selectedId}/documents`)
    list.value = data
  }

  async function upload(option) {
    const kbStore = useKbStore()
    if (!kbStore.selectedId) return

    const formData = new FormData()
    formData.append('file', option.file)
    await api.post(`/kbs/${kbStore.selectedId}/documents/upload`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    ElMessage.success('上传成功，后台正在解析向量化')
    await fetchAll()
    // 自动轮询刷新状态
    setTimeout(() => fetchAll(), 2500)
  }

  function setCitations(cit) {
    citations.value = cit || []
  }

  function clear() {
    list.value = []
    citations.value = []
  }

  return {
    list,
    citations,
    readyCount,
    processingCount,
    failedCount,
    fetchAll,
    upload,
    setCitations,
    clear
  }
})