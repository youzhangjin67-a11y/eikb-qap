<template>
  <el-dialog v-model="kb.dialogVisible" title="新建知识库" width="420px" @closed="resetForm">
    <el-form :model="kb.form" label-position="top">
      <el-form-item label="名称">
        <el-input v-model="kb.form.name" placeholder="例如：企业制度知识库" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="kb.form.description" type="textarea" :rows="3" placeholder="简要描述知识库用途" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="kb.dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="kb.saving" @click="kb.create()">创建</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { useKbStore } from '../../stores/kb'

const kb = useKbStore()

function resetForm() {
  kb.form = { name: '', description: '' }
}
</script>