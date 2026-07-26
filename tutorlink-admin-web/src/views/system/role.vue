<template>
  <div>
    <PageHeader />

    <div class="panel-card">
      <el-tabs v-model="activeTab">
        <!-- 管理员账号 -->
        <el-tab-pane label="管理员账号" name="admin">
          <div class="tab-toolbar">
            <span class="tab-tip">管理后台登录账号及其角色分配</span>
            <el-button type="primary" :icon="Plus" size="small" @click="onAddAdmin">新增管理员</el-button>
          </div>
          <el-table v-loading="adminLoading" :data="adminList" style="width: 100%">
            <el-table-column prop="username" label="账号" min-width="110" />
            <el-table-column prop="name" label="姓名" min-width="90" />
            <el-table-column label="角色" min-width="120">
              <template #default="{ row }">
                <el-tag effect="plain">{{ row.role }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="手机号" min-width="120" />
            <el-table-column prop="lastLogin" label="最近登录" min-width="160" />
            <el-table-column label="状态" width="85">
              <template #default="{ row }">
                <el-tag :type="row.status === '启用' ? 'success' : 'danger'" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" align="center">
              <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="onEditAdmin(row)">编辑</el-link>
                <el-link
                  :type="row.status === '启用' ? 'danger' : 'success'"
                  :underline="false"
                  class="op-link"
                  :class="{ disabled: row.username === 'admin' }"
                  @click="toggleAdmin(row)"
                >
                  {{ row.status === '启用' ? '禁用' : '启用' }}
                </el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 角色权限 -->
        <el-tab-pane label="角色权限" name="role">
          <div class="tab-toolbar">
            <span class="tab-tip">基于 RBAC 的角色与权限配置</span>
            <el-button type="primary" :icon="Plus" size="small" @click="msg('新增角色（演示环境）')">新增角色</el-button>
          </div>
          <el-table v-loading="roleLoading" :data="roleList" style="width: 100%">
            <el-table-column prop="name" label="角色名称" min-width="110" />
            <el-table-column prop="code" label="角色编码" min-width="130" />
            <el-table-column prop="desc" label="角色描述" min-width="160" />
            <el-table-column label="权限范围" min-width="280">
              <template #default="{ row }">
                <el-tag v-for="p in row.permissions" :key="p" size="small" class="perm-tag" effect="plain">{{ p }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="memberCount" label="成员数" width="80" align="center" />
            <el-table-column label="操作" width="140" align="center">
              <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="openPerm(row)">配置权限</el-link>
                <el-link
                  type="danger"
                  :underline="false"
                  class="op-link"
                  :class="{ disabled: row.code === 'SUPER_ADMIN' }"
                  @click="deleteRole(row)"
                >删除</el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 菜单管理 -->
        <el-tab-pane label="菜单管理" name="menu">
          <div class="tab-toolbar">
            <span class="tab-tip">系统动态菜单配置</span>
          </div>
          <el-table v-loading="menuLoading" :data="menus" row-key="id" default-expand-all style="width: 100%">
            <el-table-column prop="name" label="菜单名称" min-width="160" />
            <el-table-column prop="path" label="路由地址" min-width="160" />
            <el-table-column prop="sort" label="排序" width="80" align="center" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === '启用' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ row }">
                <el-link
                  :type="row.status === '启用' ? 'warning' : 'success'"
                  :underline="false"
                  @click="toggleMenu(row)"
                >
                  {{ row.status === '启用' ? '停用' : '启用' }}
                </el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 操作日志 -->
        <el-tab-pane label="操作日志" name="log">
          <div class="tab-toolbar">
            <span class="tab-tip">管理员操作审计记录</span>
          </div>
          <el-table v-loading="logLoading" :data="logList" style="width: 100%">
            <el-table-column prop="operator" label="操作人" min-width="90" />
            <el-table-column label="操作模块" width="120">
              <template #default="{ row }">
                <el-tag effect="plain" size="small">{{ row.module }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="action" label="操作内容" min-width="260" show-overflow-tooltip />
            <el-table-column prop="ip" label="IP地址" min-width="120" />
            <el-table-column prop="time" label="操作时间" min-width="160" />
          </el-table>
          <div class="pager-wrap">
            <el-pagination
              background
              layout="total, prev, pager, next"
              :total="logTotal"
              :page-size="logPageSize"
              :current-page="logPage"
              @current-change="onLogPageChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 管理员编辑弹窗 -->
    <el-dialog v-model="adminDialogVisible" :title="adminDialogTitle" width="440px">
      <el-form label-width="80px">
        <el-form-item label="账号"><el-input v-model="adminForm.username" :disabled="!!adminEditTarget" placeholder="请输入登录账号" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="adminForm.name" placeholder="请输入姓名" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="adminForm.phone" placeholder="请输入手机号" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="adminForm.roleId" style="width: 100%">
            <el-option v-for="r in roleList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adminDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAdmin">保存</el-button>
      </template>
    </el-dialog>

    <!-- 权限配置弹窗 -->
    <el-dialog v-model="permDialogVisible" :title="`配置权限 - ${permRole?.name || ''}`" width="440px">
      <el-checkbox-group v-model="permChecked" class="perm-group">
        <el-checkbox v-for="p in allPermissions" :key="p" :value="p">{{ p }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePerm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { systemApi } from '@/api'

type Admin = Record<string, any>
type Role = Record<string, any>

const activeTab = ref('admin')

const adminList = ref<Admin[]>([])
const adminLoading = ref(false)
const roleList = ref<Role[]>([])
const roleLoading = ref(false)
const menus = ref<Record<string, any>[]>([])
const menuLoading = ref(false)

const logList = ref<Record<string, any>[]>([])
const logTotal = ref(0)
const logPage = ref(1)
const logPageSize = 10
const logLoading = ref(false)

const loadAdmins = async () => {
  adminLoading.value = true
  try {
    const data = await systemApi.admins({ page: 1, pageSize: 100 })
    adminList.value = data.list
  } finally {
    adminLoading.value = false
  }
}

const loadRoles = async () => {
  roleLoading.value = true
  try {
    roleList.value = await systemApi.roles()
  } finally {
    roleLoading.value = false
  }
}

const loadMenus = async () => {
  menuLoading.value = true
  try {
    menus.value = await systemApi.menus()
  } finally {
    menuLoading.value = false
  }
}

const loadLogs = async () => {
  logLoading.value = true
  try {
    const data = await systemApi.logs({ page: logPage.value, pageSize: logPageSize })
    logList.value = data.list
    logTotal.value = data.total
  } finally {
    logLoading.value = false
  }
}

const onLogPageChange = (p: number) => {
  logPage.value = p
  loadLogs()
}

onMounted(() => {
  loadAdmins()
  loadRoles()
  loadMenus()
  loadLogs()
})

const allPermissions = [
  '数据概览', '用户管理', '教师管理', '课程管理', '课程审核', '订单管理',
  '评价管理', '退款管理', '教学管理', '财务管理', '提现管理', '账单明细',
  '内容管理', '角色权限', '系统设置'
]

const msg = (text: string) => ElMessage.info(text)

// 管理员
const adminDialogVisible = ref(false)
const adminDialogTitle = ref('新增管理员')
const adminEditTarget = ref<Admin | null>(null)
const adminForm = ref({ username: '', name: '', phone: '', roleId: null as number | null })

const onAddAdmin = () => {
  adminDialogTitle.value = '新增管理员'
  adminEditTarget.value = null
  adminForm.value = { username: '', name: '', phone: '', roleId: null }
  adminDialogVisible.value = true
}

const onEditAdmin = (row: Admin) => {
  adminDialogTitle.value = '编辑管理员'
  adminEditTarget.value = row
  adminForm.value = { username: row.username, name: row.name, phone: row.phone, roleId: row.roleId }
  adminDialogVisible.value = true
}

const saveAdmin = async () => {
  if (!adminForm.value.username.trim() || !adminForm.value.name.trim()) {
    ElMessage.warning('请填写账号和姓名')
    return
  }
  if (!adminForm.value.roleId) {
    ElMessage.warning('请选择角色')
    return
  }
  if (adminEditTarget.value) {
    await systemApi.updateAdmin(adminEditTarget.value.id, adminForm.value)
  } else {
    await systemApi.createAdmin(adminForm.value)
  }
  await loadAdmins()
  adminDialogVisible.value = false
  ElMessage.success('保存成功')
}

const toggleAdmin = async (row: Admin) => {
  if (row.username === 'admin') {
    ElMessage.warning('超级管理员账号不可禁用')
    return
  }
  const next = row.status === '启用' ? '禁用' : '启用'
  await systemApi.adminStatus(row.id, next)
  row.status = next
  ElMessage.success(`账号已${next}`)
}

// 角色权限
const permDialogVisible = ref(false)
const permRole = ref<Role | null>(null)
const permChecked = ref<string[]>([])

const openPerm = (row: Role) => {
  permRole.value = row
  permChecked.value = row.permissions?.[0] === '全部权限' ? [...allPermissions] : [...(row.permissions || [])]
  permDialogVisible.value = true
}

const savePerm = async () => {
  if (permRole.value && permRole.value.code !== 'SUPER_ADMIN') {
    await systemApi.updateRole(permRole.value.id, { ...permRole.value, permissions: [...permChecked.value] })
    permRole.value.permissions = [...permChecked.value]
  }
  permDialogVisible.value = false
  ElMessage.success('权限配置已保存')
}

const deleteRole = (row: Role) => {
  if (row.code === 'SUPER_ADMIN') {
    ElMessage.warning('超级管理员角色不可删除')
    return
  }
  ElMessageBox.confirm(`确定删除角色「${row.name}」吗？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await systemApi.deleteRole(row.id)
      await loadRoles()
      ElMessage.success('删除成功')
    })
    .catch(() => {})
}

// 菜单
const toggleMenu = async (row: Record<string, any>) => {
  const next = row.status === '启用' ? '停用' : '启用'
  await systemApi.menuStatus(row.id, next)
  row.status = next
  ElMessage.success(`菜单「${row.name}」已${next}`)
}
</script>

<style scoped>
.tab-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  min-height: 24px;
}

.tab-tip {
  font-size: 13px;
  color: #909399;
}

.perm-tag {
  margin: 2px 6px 2px 0;
}

.op-link {
  margin-left: 10px;
}

.op-link.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.perm-group {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 4px;
}
</style>
