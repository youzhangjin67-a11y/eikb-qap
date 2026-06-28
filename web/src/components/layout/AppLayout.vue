<template>
  <div class="app-layout">
    <TopBar />
    <main class="layout-main">
      <slot />
    </main>
  </div>
</template>

<script setup>
import TopBar from './TopBar.vue'
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: #f5f7fa;
}

.layout-main {
  /* 主内容区由各页面自行布局 */
}
</style>