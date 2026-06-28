import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 知识库状态管理
 * 职责：知识库列表 CRUD、选中状态、新建对话框
 */
export const useKbStore = defineStore('kb', () => {
  // ---- state ----
  const list = ref([])
  const selected = ref(null)
  const dialogVisible = ref(false)
  const saving = ref(false)
  const form = ref({ name: '企业制度知识库', description: '' })

  // ---- getters ----
  const isEmpty = computed(() => list.value.length === 0)
  const selectedId = computed(() => selected.value?.id ?? null)

  // ---- actions ----
  async function fetchAll() {
    const { data } = await api.get('/kbs')
    list.value = data
    if (!selected.value && data.length > 0) {
      select(data[0])
    }
  }

  async function create() {
    if (!form.value.name.trim()) {
      ElMessage.warning('请输入知识库名称')
      return
    }
    saving.value = true
    try {
      const { data } = await api.post('/kbs', form.value)
      list.value.unshift(data)
      dialogVisible.value = false
      select(data)
      ElMessage.success('知识库创建成功')
    } finally {
      saving.value = false
    }
  }

  async function remove(id) {
    await ElMessageBox.confirm('确认删除该知识库及其文档和会话？', '删除知识库', { type: 'warning' })
    await api.delete(`/kbs/${id}`)
    if (selected.value?.id === id) {
      selected.value = null
    }
    await fetchAll()
    ElMessage.success('知识库已删除')
  }

  function select(kb) {
    selected.value = kb
  }

  function openDialog() {
    form.value = { name: '', description: '' }
    dialogVisible.value = true
  }

  return {
    list,
    selected,
    dialogVisible,
    saving,
    form,
    isEmpty,
    selectedId,
    fetchAll,
    create,
    remove,
    select,
    openDialog
  }
})