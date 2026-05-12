<template>
  <div v-if="product" class="panel" style="display:grid; grid-template-columns: minmax(260px, 420px) 1fr; gap: 28px;">
    <img class="detail-image" :src="product.imageUrl || fallbackImage" :alt="product.name" @error="onImageError" />
    <div>
      <h1>{{ product.name }}</h1>
      <p class="muted">{{ product.description }}</p>
      <p class="price">￥{{ product.price }}</p>
      <p>库存：{{ product.stock }}　销量：{{ product.sales }}</p>
      <el-input-number v-model="quantity" :min="1" :max="99" />
      <el-button type="primary" style="margin-left: 12px;" @click="addCart">加入购物车</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { http } from '../api/http'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import { fallbackImage, onImageError } from '../utils/image'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const cart = useCartStore()
const product = ref<any>()
const quantity = ref(1)

async function addCart() {
  if (!auth.isLogin) {
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  await cart.add(product.value.id, quantity.value)
  ElMessage.success('已加入购物车')
}

onMounted(async () => {
  product.value = await http.get(`/products/${route.params.id}`)
})
</script>
