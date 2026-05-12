<template>
  <div class="panel">
    <div class="page-title">
      <h1>订单管理</h1>
    </div>
    <el-table :data="rows">
      <el-table-column prop="orderNo" label="订单号" min-width="190" />
      <el-table-column prop="totalAmount" label="金额" width="110" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><el-tag :type="row.status === 'PAID' ? 'success' : 'warning'">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column type="expand">
        <template #default="{ row }">
          <el-table :data="row.items">
            <el-table-column prop="productName" label="商品" />
            <el-table-column prop="price" label="价格" width="100" />
            <el-table-column prop="quantity" label="数量" width="90" />
            <el-table-column prop="subtotal" label="小计" width="110" />
          </el-table>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { http } from '../../api/http'

const rows = ref<any[]>([])
async function load() { rows.value = await http.get('/admin/orders') }
onMounted(load)
</script>
