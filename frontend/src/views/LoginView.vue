<template>
  <div class="panel" style="max-width: 460px; margin: 40px auto;">
    <div class="page-title">
      <h1>{{ isRegister ? '注册账号' : '登录商城' }}</h1>
    </div>
    <el-form label-position="top" @submit.prevent>
      <el-form-item v-if="isRegister" label="昵称">
        <el-input v-model="nickname" placeholder="请输入昵称" />
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="username" placeholder="admin 或 user" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="password" type="password" show-password placeholder="admin123 或 user123" />
      </el-form-item>
      <el-button type="primary" style="width: 100%;" :loading="loading" @click="submit">
        {{ isRegister ? '注册并登录' : '登录' }}
      </el-button>
      <el-button link style="width: 100%; margin: 12px 0 0;" @click="isRegister = !isRegister">
        {{ isRegister ? '已有账号，去登录' : '没有账号，去注册' }}
      </el-button>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const isRegister = ref(false)
const loading = ref(false)
const username = ref('user')
const password = ref('user123')
const nickname = ref('新用户')

async function submit() {
  loading.value = true
  try {
    if (isRegister.value) {
      await auth.register(username.value, password.value, nickname.value)
    } else {
      await auth.login(username.value, password.value)
    }
    router.push((route.query.redirect as string) || '/')
  } finally {
    loading.value = false
  }
}
</script>
