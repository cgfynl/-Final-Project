<template>
  <div class="panel">
    <div class="page-title">
      <h1>用户管理</h1>
    </div>
    <el-table :data="rows">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="role" label="角色" width="110" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="row.role !== 'ADMIN'" link type="primary" @click="toggle(row)">
            {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { http } from '../../api/http'

const rows = ref<any[]>([])
async function load() { rows.value = await http.get('/admin/users') }
async function toggle(row: any) {
  await http.put(`/admin/users/${row.id}/status`, { status: row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE' })
  await load()
}
onMounted(load)
</script>
