<template>
  <el-breadcrumb separator="/" class="page-breadcrumb">
    <el-breadcrumb-item>首页</el-breadcrumb-item>
    <el-breadcrumb-item v-if="parent">{{ parent }}</el-breadcrumb-item>
    <el-breadcrumb-item>{{ title }}</el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const title = computed(() => (route.meta.title as string) || '')
const parent = computed(() => (route.meta.parent as string) || '')
</script>

<style scoped>
.page-breadcrumb {
  margin-bottom: 16px;
}
</style>
