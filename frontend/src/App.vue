<template>
  <el-container class="app-shell">
    <el-header class="topbar">
      <RouterLink class="brand" to="/">归家商城</RouterLink>
      <nav class="nav">
        <RouterLink to="/products">商品</RouterLink>
        <RouterLink to="/cart">购物车</RouterLink>
        <RouterLink to="/orders">订单</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/admin">后台</RouterLink>
      </nav>
      <div class="account">
        <template v-if="auth.isLogin">
          <el-dropdown trigger="click">
            <span class="user-nickname-dropdown">
              👤 {{ auth.user?.nickname }} <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <RouterLink v-else to="/login" class="login-link">登录</RouterLink>
      </div>
    </el-header>
    <el-main class="main">
      <RouterView />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/login')
}

onMounted(() => {
  if (auth.token) {
    auth.fetchMe().catch(() => {
      auth.logout()
    })
  }
})
</script>

<style scoped>
.user-nickname-dropdown {
  cursor: pointer;
  font-weight: 700;
  color: #4a5568;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: color 0.2s ease;
}

.user-nickname-dropdown:hover {
  color: var(--pdd-red);
}

.login-link {
  font-weight: 700;
  color: var(--pdd-red);
}
</style>
