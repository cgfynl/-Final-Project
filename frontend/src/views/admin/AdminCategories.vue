<template>
  <div class="panel">
    <div class="page-title">
      <h1>分类管理</h1>
      <el-button type="primary" @click="open()">新增分类</el-button>
    </div>
    <el-table :data="rows">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="分类">
      <el-form label-position="top">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { http } from '../../api/http'

const rows = ref<any[]>([])
const visible = ref(false)
const editingId = ref<number>()
const form = reactive({ name: '', sortOrder: 0, enabled: true })

async function load() { rows.value = await http.get('/admin/categories') }
function open(row?: any) {
  editingId.value = row?.id
  form.name = row?.name || ''
  form.sortOrder = row?.sortOrder || 0
  form.enabled = row?.enabled ?? true
  visible.value = true
}
async function save() {
  if (editingId.value) await http.put(`/admin/categories/${editingId.value}`, form)
  else await http.post('/admin/categories', form)
  visible.value = false
  await load()
}
async function remove(id: number) {
  await http.delete(`/admin/categories/${id}`)
  await load()
}
onMounted(load)
</script>
