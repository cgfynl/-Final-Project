<template>
  <div class="panel">
    <div class="page-title">
      <h1>商品管理</h1>
      <el-button type="primary" @click="open()">新增商品</el-button>
    </div>
    <el-table :data="rows">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="商品名称" min-width="170" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column prop="stock" label="库存" width="90" />
      <el-table-column prop="sales" label="销量" width="90" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><el-tag :type="row.status === 'ON_SHELF' ? 'success' : 'info'">{{ row.status === 'ON_SHELF' ? '上架' : '下架' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="210">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-button link @click="status(row, row.status === 'ON_SHELF' ? 'OFF_SHELF' : 'ON_SHELF')">
            {{ row.status === 'ON_SHELF' ? '下架' : '上架' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="商品" width="720px">
      <el-form label-position="top">
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" style="width:100%;">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="图片地址"><el-input v-model="form.imageUrl" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-row :gutter="12">
          <el-col :span="8"><el-form-item label="价格"><el-input-number v-model="form.price" :precision="2" :min="0" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="销量"><el-input-number v-model="form.sales" :min="0" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="上架" value="ON_SHELF" />
            <el-option label="下架" value="OFF_SHELF" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { http } from '../../api/http'

const rows = ref<any[]>([])
const categories = ref<any[]>([])
const visible = ref(false)
const editingId = ref<number>()
const form = reactive({ categoryId: undefined as number | undefined, name: '', price: 0, stock: 0, sales: 0, imageUrl: '', description: '', status: 'ON_SHELF' })

async function load() {
  rows.value = await http.get('/admin/products')
  categories.value = await http.get('/admin/categories')
}
function open(row?: any) {
  editingId.value = row?.id
  Object.assign(form, {
    categoryId: row?.categoryId || categories.value[0]?.id,
    name: row?.name || '',
    price: Number(row?.price || 0),
    stock: row?.stock || 0,
    sales: row?.sales || 0,
    imageUrl: row?.imageUrl || '',
    description: row?.description || '',
    status: row?.status || 'ON_SHELF'
  })
  visible.value = true
}
async function save() {
  if (editingId.value) await http.put(`/admin/products/${editingId.value}`, form)
  else await http.post('/admin/products', form)
  visible.value = false
  await load()
}
async function status(row: any, next: string) {
  await http.put(`/admin/products/${row.id}/status`, { status: next })
  await load()
}
onMounted(load)
</script>
