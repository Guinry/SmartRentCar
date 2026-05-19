import { defineStore } from 'pinia'
import { apiGet, apiPost } from '../api/http'
import type { AuthResponse, Role, User } from '../api/types'

interface LoginPayload {
  username: string
  password: string
}

interface RegisterPayload extends LoginPayload {
  nickname: string
  phone?: string
  email?: string
  role?: Role
  companyName?: string
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null') as User | null
  }),
  getters: {
    isAuthed: (state) => Boolean(state.token),
    role: (state) => state.user?.role
  },
  actions: {
    persist(auth: AuthResponse) {
      this.token = auth.token
      this.user = auth.user
      localStorage.setItem('token', auth.token)
      localStorage.setItem('user', JSON.stringify(auth.user))
    },
    async login(payload: LoginPayload) {
      const auth = await apiPost<AuthResponse>('/auth/login', payload)
      this.persist(auth)
    },
    async register(payload: RegisterPayload) {
      const auth = await apiPost<AuthResponse>('/auth/register', payload)
      this.persist(auth)
    },
    async fetchMe() {
      if (!this.token) return
      this.user = await apiGet<User>('/auth/me')
      localStorage.setItem('user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})

