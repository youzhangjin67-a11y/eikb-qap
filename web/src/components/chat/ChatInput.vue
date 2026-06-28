<template>
  <div class="chat-input">
    <el-input
      :model-value="modelValue"
      @update:model-value="$emit('update:modelValue', $event)"
      :disabled="disabled"
      placeholder="输入需要从企业知识库确认的问题"
      @keyup.enter="handleSend"
    />
    <el-button
      type="primary"
      :loading="loading"
      :disabled="disabled || !modelValue?.trim()"
      @click="handleSend"
    >
      <el-icon><Promotion /></el-icon>
      发送
    </el-button>
  </div>
</template>

<script setup>
defineProps({
  modelValue: { type: String, default: '' },
  disabled: { type: Boolean, default: false },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'send'])

function handleSend() {
  emit('send')
}
</script>

<style scoped>
.chat-input {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
  padding: 14px 16px;
  border-top: 1px solid #eef0f3;
}
</style>