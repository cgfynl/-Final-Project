<template>
  <section>
    <div class="page-title">
      <h1>我的订单</h1>
    </div>
    <el-empty v-if="orders.length === 0" description="暂无订单" />
    <el-collapse v-else>
      <el-collapse-item v-for="order in orders" :key="order.id" :name="order.id">
        <template #title>
          <span style="font-weight:700;">{{ order.orderNo }}</span>
          <span style="margin-left:16px;">￥{{ order.totalAmount }}</span>
          <el-tag style="margin-left:16px;" :type="order.status === 'PAID' ? 'success' : 'warning'">{{ order.status }}</el-tag>
        </template>
        <el-table :data="order.items">
          <el-table-column prop="productName" label="商品" />
          <el-table-column prop="price" label="价格" width="100" />
          <el-table-column prop="quantity" label="数量" width="90" />
          <el-table-column prop="subtotal" label="小计" width="110" />
        </el-table>
        <el-button v-if="order.status === 'UNPAID'" type="primary" style="margin-top:12px;" @click="pay(order.id)">模拟支付</el-button>
      </el-collapse-item>
    </el-collapse>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { http } from '../api/http'

const orders = ref<any[]>([])

async function load() {
  orders.value = await http.get('/orders')
}

async function pay(id: number) {
  await http.post(`/orders/${id}/pay`)
  ElMessage.success('支付成功')
  await load()
}

onMounted(load)
</script>
