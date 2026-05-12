<template>
  <section class="admin-layout">
    <nav class="admin-nav panel">
      <RouterLink to="/admin">概览</RouterLink>
      <RouterLink to="/admin/products">商品管理</RouterLink>
      <RouterLink to="/admin/categories">分类管理</RouterLink>
      <RouterLink to="/admin/users">用户管理</RouterLink>
      <RouterLink to="/admin/orders">订单管理</RouterLink>
    </nav>
    <RouterView />
  </section>
</template>

<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>
