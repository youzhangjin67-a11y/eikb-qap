<template>
  <header class="topbar">
    <div class="brand">
      <strong>企业智能知识库问答平台</strong>
      <span>{{ auth.username }} 的本地 MVP 工作台</span>
    </div>
    <el-button @click="handleLogout">
      <el-icon><SwitchButton /></el-icon>
      退出
    </el-button>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const auth = useAuthStore()

function handleLogout() {
  auth.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.topbar {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #ffffff;
  border-bottom: 1px solid #e4e7ed;
}

.brand {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand strong {
  font-size: 18px;
}

.brand span {
  color: #667085;
  font-size: 12px;
}
</style>