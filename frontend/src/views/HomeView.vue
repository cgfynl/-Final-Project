<template>
  <section class="hero">
    <div>
      <h1>FinallyHome Mall</h1>
      <p>一个用于 Web 框架技术期末展示的前后端分离商城，包含商品浏览、购物车、订单支付模拟和后台管理。</p>
      <el-button type="primary" size="large" @click="$router.push('/products')">浏览商品</el-button>
    </div>
    <img src="https://images.unsplash.com/photo-1556742502-ec7c0e9f34b1?w=1200" alt="mall" />
  </section>
  <ProductListView compact />
</template>

<script setup lang="ts">
import ProductListView from './ProductListView.vue'
</script>
