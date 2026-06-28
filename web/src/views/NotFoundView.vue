<template>
  <div class="not-found">
    <el-result icon="warning" title="404" sub-title="页面未找到">
      <template #extra>
        <el-button type="primary" @click="$router.push('/workspace')">返回工作台</el-button>
        <el-button @click="$router.push('/login')">重新登录</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
// NotFoundView: 404 兜底页面 - 无需额外逻辑
</script>

<style scoped>
.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: #f5f7fa;
}
</style>