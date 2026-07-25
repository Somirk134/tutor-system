<template>
  <div class="placeholder-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item>首页</el-breadcrumb-item>
      <el-breadcrumb-item v-if="parent">{{ parent }}</el-breadcrumb-item>
      <el-breadcrumb-item>{{ title }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="panel-card placeholder-card">
      <el-empty :description="`「${title}」页面建设中，敬请期待`" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const title = computed(() => (route.meta.title as string) || '页面')
const parent = computed(() => (route.meta.parent as string) || '')
</script>

<style scoped>
.breadcrumb {
  margin-bottom: 16px;
}

.placeholder-card {
  min-height: calc(100vh - 220px);
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
