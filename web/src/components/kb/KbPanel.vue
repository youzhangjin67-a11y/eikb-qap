<template>
  <section class="panel">
    <div class="panel-header">
      <h2>知识库</h2>
      <el-button type="primary" size="small" @click="kb.openDialog()">
        <el-icon><Plus /></el-icon>
        新建
      </el-button>
    </div>
    <div class="panel-body">
      <el-empty v-if="kb.isEmpty" description="暂无知识库" />
      <div
        v-for="item in kb.list"
        :key="item.id"
        class="kb-item"
        :class="{ active: kb.selected?.id === item.id }"
        @click="handleSelect(item)"
      >
        <div class="kb-title">
          <span>{{ item.name }}</span>
          <el-button text type="danger" size="small" @click.stop="kb.remove(item.id)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
        <div class="kb-desc">{{ item.description || '暂无描述' }}</div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { watch } from 'vue'
import { useKbStore } from '../../stores/kb'
import { useDocumentStore } from '../../stores/document'
import { useChatStore } from '../../stores/chat'

const props = defineProps({
  /** 无需额外 props，通过 store 驱动 */
})

const kb = useKbStore()
const docStore = useDocumentStore()
const chatStore = useChatStore()

async function handleSelect(item) {
  kb.select(item)
  await docStore.fetchAll()
  chatStore.reset()
}

// 当知识库选中变化时，重置文档和会话
watch(() => kb.selected, () => {
  chatStore.reset()
})
</script>

<style scoped>
.panel {
  min-height: calc(100vh - 96px);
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

.panel-header h2 {
  margin: 0;
  font-size: 16px;
}

.panel-body {
  padding: 16px;
}

.kb-item {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.15s, background 0.15s;
}

.kb-item + .kb-item {
  margin-top: 10px;
}

.kb-item.active {
  border-color: #1677ff;
  background: #f0f7ff;
}

.kb-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-weight: 600;
}

.kb-desc {
  margin-top: 6px;
  min-height: 20px;
  color: #667085;
  font-size: 13px;
  line-height: 1.5;
}
</style>