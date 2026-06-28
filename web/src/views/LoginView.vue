<template>
  <div class="login-view">
    <div class="login-panel">
      <h1>企业智能知识库问答平台</h1>
      <p>上传企业文档，构建向量知识库，通过 RAG 问答快速定位可信答案。</p>
      <el-form :model="authForm" label-position="top" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="authForm.username" size="large" placeholder="demo" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="authForm.password"
            size="large"
            type="password"
            show-password
            placeholder="至少 6 位"
          />
        </el-form-item>
        <el-button type="primary" size="large" :loading="auth.loading" @click="handleLogin">
          <el-icon><Key /></el-icon>
          登录
        </el-button>
        <el-button size="large" :loading="auth.loading" @click="handleRegister">
          <el-icon><UserFilled /></el-icon>
          注册演示账号
        </el-button>
      </el-form>
    </div>
    <div class="login-visual">
      <div class="system-map">
        <div class="map-node">
          <strong>文档解析</strong>
          <span>PDF/DOCX 清洗切片，形成可检索知识片段。</span>
        </div>
        <div class="map-node">
          <strong>PGVector</strong>
          <span>Embedding 向量入库，按用户和知识库隔离召回。</span>
        </div>
        <div class="map-node">
          <strong>RAG 问答</strong>
          <span>TopK 召回上下文，通义千问生成引用答案。</span>
        </div>
        <div class="map-node">
          <strong>Agent 编排</strong>
          <span>问题改写、检索、生成、引用整理形成稳定流程。</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const authForm = ref({
  username: 'demo',
  password: 'demo123456'
})

async function handleLogin() {
  try {
    await auth.login(authForm.value)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/workspace'
    router.push(redirect)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '登录失败')
  }
}

async function handleRegister() {
  try {
    await auth.register(authForm.value)
    ElMessage.success('注册成功')
    router.push('/workspace')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '注册失败')
  }
}
</script>

<style scoped>
.login-view {
  display: grid;
  grid-template-columns: minmax(280px, 420px) minmax(360px, 1fr);
  min-height: 100vh;
}

.login-panel {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 48px;
  background: #ffffff;
  border-right: 1px solid #e4e7ed;
}

.login-panel h1 {
  margin: 0 0 12px;
  font-size: 28px;
  font-weight: 700;
}

.login-panel p {
  margin: 0 0 32px;
  color: #667085;
  line-height: 1.7;
}

.login-visual {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 56px;
  background:
    linear-gradient(135deg, rgba(22, 119, 255, 0.10), rgba(45, 212, 191, 0.10)),
    #eef5f4;
}

.system-map {
  display: grid;
  grid-template-columns: repeat(2, minmax(160px, 1fr));
  gap: 16px;
  max-width: 720px;
}

.map-node {
  min-height: 120px;
  padding: 20px;
  border: 1px solid #d6dde5;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.84);
}

.map-node strong {
  display: block;
  margin-bottom: 8px;
  font-size: 16px;
}

.map-node span {
  color: #667085;
  line-height: 1.6;
}

@media (max-width: 860px) {
  .login-view {
    grid-template-columns: 1fr;
  }

  .login-visual {
    display: none;
  }
}
</style>