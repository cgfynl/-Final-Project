<template>
  <el-container class="app-shell">
    <el-header class="topbar">
      <RouterLink class="brand" to="/">FinallyHome Mall</RouterLink>
      <nav class="nav">
        <RouterLink to="/products">商品</RouterLink>
        <RouterLink to="/cart">购物车</RouterLink>
        <RouterLink to="/orders">订单</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/admin">后台</RouterLink>
      </nav>
      <div class="account">
        <template v-if="auth.isLogin">
          <span>{{ auth.user?.nickname }}</span>
          <el-button size="small" @click="logout">退出</el-button>
        </template>
        <RouterLink v-else to="/login">登录</RouterLink>
      </div>
    </el-header>
    <el-main class="main">
      <RouterView />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/login')
}
</script>
