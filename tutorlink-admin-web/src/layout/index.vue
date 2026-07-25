<template>
  <div class="layout">
    <Sidebar :collapsed="collapsed" />
    <div class="layout-main">
      <Header :collapsed="collapsed" @toggle="collapsed = !collapsed" />
      <main class="layout-content">
        <router-view />
        <footer class="layout-footer">
          <span>
            Copyright © 2024 <strong>TutorLink 家教平台管理系统</strong> All rights reserved.
          </span>
          <span>版本 v2.1.0</span>
        </footer>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'

const collapsed = ref(false)
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.layout-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px 0;
}

.layout-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 4px;
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
}

.layout-footer strong {
  color: #606266;
  font-weight: 600;
}
</style>
