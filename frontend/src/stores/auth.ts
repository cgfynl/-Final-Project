import { defineStore } from 'pinia'
import { http } from '../api/http'

export interface UserInfo {
  id: number
  username: string
  nickname: string
  role: 'ADMIN' | 'USER'
  status: string
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('mall_token') || '',
    user: JSON.parse(localStorage.getItem('mall_user') || 'null') as UserInfo | null
  }),
  getters: {
    isLogin: (state) => Boolean(state.token && state.user),
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async login(username: string, password: string) {
      const data = await http.post<any, { token: string; user: UserInfo }>('/auth/login', { username, password })
      this.token = data.token
      this.user = data.user
      localStorage.setItem('mall_token', data.token)
      localStorage.setItem('mall_user', JSON.stringify(data.user))
    },
    async register(username: string, password: string, nickname: string) {
      await http.post('/auth/register', { username, password, nickname })
      await this.login(username, password)
    },
    async fetchMe() {
      if (!this.token) return
      this.user = await http.get<any, UserInfo>('/auth/me')
      localStorage.setItem('mall_user', JSON.stringify(this.user))
    },
    async updateProfile(nickname?: string, password?: string) {
      const updatedUser = await http.put<any, UserInfo>('/auth/profile', { nickname, password })
      this.user = updatedUser
      localStorage.setItem('mall_user', JSON.stringify(updatedUser))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('mall_token')
      localStorage.removeItem('mall_user')
    }
  }
})
