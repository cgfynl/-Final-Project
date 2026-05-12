<template>
  <section class="hero">
    <div>
      <h1>OneStop Box</h1>
      <el-button type="primary" size="large" @click="$router.push('/products')">浏览商品</el-button>
    </div>
    <img src="https://images.unsplash.com/photo-1556742502-ec7c0e9f34b1?w=1200" alt="mall" />
  </section>
  <ProductListView compact />
</template>

<script setup lang="ts">
import ProductListView from './ProductListView.vue'
</script>
