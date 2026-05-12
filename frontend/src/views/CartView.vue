<template>
  <section>
    <div class="page-title">
      <h1>购物车</h1>
      <strong>合计：￥{{ cart.totalAmount }}</strong>
    </div>
    <el-empty v-if="cart.items.length === 0" description="购物车还是空的" />
    <el-table v-else :data="cart.items" class="panel">
      <el-table-column label="商品">
        <template #default="{ row }">
          <div style="display:flex; align-items:center; gap:12px;">
            <img :src="row.imageUrl || fallbackImage" style="width:64px; height:48px; object-fit:cover; border-radius:6px;" @error="onImageError" />
            <span>{{ row.productName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="单价" width="120" />
      <el-table-column label="数量" width="180">
        <template #default="{ row }">
          <el-input-number :model-value="row.quantity" :min="1" :max="99" size="small" @change="(value:number) => cart.update(row.productId, value)" />
        </template>
      </el-table-column>
      <el-table-column prop="subtotal" label="小计" width="120" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button type="danger" link @click="cart.remove(row.productId)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="cart.items.length" style="display:flex; justify-content:flex-end; margin-top:16px;">
      <el-button type="primary" size="large" :loading="loading" @click="createOrder">生成订单</el-button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { http } from '../api/http'
import { useCartStore } from '../stores/cart'
import { fallbackImage, onImageError } from '../utils/image'

const cart = useCartStore()
const router = useRouter()
const loading = ref(false)

async function createOrder() {
  loading.value = true
  try {
    await http.post('/orders')
    await cart.fetchCart()
    ElMessage.success('订单已生成')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}

onMounted(cart.fetchCart)
</script>
