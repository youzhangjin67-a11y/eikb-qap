<template>
  <AppLayout>
    <div class="workspace">
      <KbPanel />
      <ChatPanel />
      <DocumentPanel />
    </div>
    <KbCreateDialog />
  </AppLayout>
</template>

<script setup>
import { onMounted } from 'vue'
import AppLayout from '../components/layout/AppLayout.vue'
import KbPanel from '../components/kb/KbPanel.vue'
import KbCreateDialog from '../components/kb/KbCreateDialog.vue'
import ChatPanel from '../components/chat/ChatPanel.vue'
import DocumentPanel from '../components/document/DocumentPanel.vue'
import { useKbStore } from '../stores/kb'
import { useChatStore } from '../stores/chat'
import { useDocumentStore } from '../stores/document'

const kbStore = useKbStore()
const chatStore = useChatStore()
const docStore = useDocumentStore()

onMounted(async () => {
  await Promise.all([
    kbStore.fetchAll(),
    chatStore.fetchSessions()
  ])
  // 当知识库选中变化时同步加载文档
  if (kbStore.selectedId) {
    await docStore.fetchAll()
  }
})
</script>

<style scoped>
.workspace {
  display: grid;
  grid-template-columns: 320px minmax(520px, 1fr) 360px;
  gap: 16px;
  padding: 16px;
}

@media (max-width: 1180px) {
  .workspace {
    grid-template-columns: 280px minmax(420px, 1fr);
  }
}

@media (max-width: 860px) {
  .workspace {
    grid-template-columns: 1fr;
  }
}
</style>