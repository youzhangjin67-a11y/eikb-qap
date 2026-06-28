<template>
  <section class="panel side-detail">
    <div class="panel-header">
      <h3>文档与引用</h3>
      <el-button size="small" :disabled="!kb.selectedId" @click="docStore.fetchAll()">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>
    <div class="panel-body">
      <!-- 上传区 -->
      <el-upload
        class="upload-zone"
        drag
        :disabled="!kb.selectedId"
        :show-file-list="false"
        :http-request="docStore.upload"
        accept=".pdf,.docx"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">拖拽 PDF/DOCX 到此处或点击上传</div>
      </el-upload>

      <!-- 文档列表 -->
      <el-table class="doc-table" :data="docStore.list" size="small" height="210">
        <el-table-column prop="filename" label="文件" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="96">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 文档状态图表 -->
      <div ref="chartRef" class="chart"></div>

      <el-divider />

      <!-- 引用来源 -->
      <CitationList :citations="docStore.citations" />
    </div>
  </section>
</template>

<script setup>
import { ref, watch, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useDocumentStore } from '../../stores/document'
import { useKbStore } from '../../stores/kb'
import CitationList from './CitationList.vue'

const docStore = useDocumentStore()
const kb = useKbStore()

const chartRef = ref(null)
let chartInstance = null

function statusType(status) {
  if (status === 'READY') return 'success'
  if (status === 'FAILED') return 'danger'
  return 'warning'
}

function renderChart() {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  chartInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { fontSize: 11 } },
    series: [
      {
        name: '文档状态',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '42%'],
        data: [
          { value: docStore.readyCount, name: 'READY' },
          { value: docStore.processingCount, name: 'PROCESSING' },
          { value: docStore.failedCount, name: 'FAILED' }
        ]
      }
    ]
  })
}

watch(() => docStore.list, () => {
  nextTick(renderChart)
}, { deep: true })

onMounted(() => {
  nextTick(renderChart)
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

.panel-header h3 {
  margin: 0;
  font-size: 16px;
}

.panel-body {
  padding: 16px;
}

.upload-zone {
  margin-bottom: 14px;
}

.doc-table {
  margin-bottom: 18px;
}

.chart {
  height: 180px;
}

@media (max-width: 1180px) {
  .side-detail {
    grid-column: 1 / -1;
    min-height: auto;
  }
}
</style>