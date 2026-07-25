<template>
  <header class="header">
    <!-- 左侧：折叠按钮 -->
    <div class="header-left">
      <el-icon class="collapse-btn" :size="20" @click="$emit('toggle')">
        <Fold v-if="!collapsed" />
        <Expand v-else />
      </el-icon>
    </div>

    <!-- 右侧：搜索 / 消息 / 管理员 -->
    <div class="header-right">
      <div class="header-search">
        <el-icon :size="15" color="#909399"><Search /></el-icon>
        <input class="search-input" type="text" placeholder="搜索功能、用户、订单等..." />
      </div>

      <el-badge :value="12" :max="99" class="header-badge">
        <el-icon class="header-icon" :size="19"><Bell /></el-icon>
      </el-badge>
      <el-badge :value="8" :max="99" class="header-badge">
        <el-icon class="header-icon" :size="19"><ChatDotRound /></el-icon>
      </el-badge>
      <el-badge :value="23" :max="99" class="header-badge">
        <el-icon class="header-icon" :size="19"><Message /></el-icon>
      </el-badge>

      <el-dropdown trigger="click">
        <div class="header-admin">
          <el-avatar :size="36" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <div class="admin-info">
            <div class="admin-name">管理员</div>
            <div class="admin-role">超级管理员</div>
          </div>
          <el-icon :size="12" color="#909399"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item>个人中心</el-dropdown-item>
            <el-dropdown-item>修改密码</el-dropdown-item>
            <el-dropdown-item divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
defineProps<{ collapsed: boolean }>()
defineEmits<{ (e: 'toggle'): void }>()
</script>

<style scoped>
.header {
  height: 64px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(21, 34, 66, 0.06);
  position: relative;
  z-index: 10;
}

.collapse-btn {
  cursor: pointer;
  color: #303133;
}

.collapse-btn:hover {
  color: #3b6ef5;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 22px;
}

.header-search {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 280px;
  height: 36px;
  background: #f2f3f7;
  border-radius: 18px;
  padding: 0 14px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: #303133;
}

.search-input::placeholder {
  color: #a8abb2;
}

.header-badge :deep(.el-badge__content) {
  font-size: 11px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
}

.header-icon {
  color: #606266;
  cursor: pointer;
}

.header-icon:hover {
  color: #3b6ef5;
}

.header-admin {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.admin-info {
  line-height: 1.3;
}

.admin-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.admin-role {
  font-size: 12px;
  color: #909399;
}
</style>
