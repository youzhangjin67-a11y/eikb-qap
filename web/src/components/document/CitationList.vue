<template>
  <div>
    <el-empty v-if="!citations.length" description="暂无引用来源" />
    <div v-for="citation in citations" :key="citation.chunkId" class="citation">
      <div class="citation-meta">
        <span>{{ citation.filename }} · #{{ citation.chunkIndex }}</span>
        <span>{{ Number(citation.score || 0).toFixed(3) }}</span>
      </div>
      <div class="citation-content">{{ citation.content }}</div>
    </div>
  </div>
</template>

<script setup>
/**
 * 引用来源列表组件
 * Props:
 *   citations: Array<{ chunkId, filename, chunkIndex, score, content }>
 */
defineProps({
  citations: {
    type: Array,
    default: () => []
  }
})
</script>

<style scoped>
.citation {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #ffffff;
}

.citation + .citation {
  margin-top: 10px;
}

.citation-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 12px;
  color: #667085;
}

.citation-content {
  max-height: 110px;
  overflow: hidden;
  color: #344054;
  font-size: 13px;
  line-height: 1.6;
}
</style>