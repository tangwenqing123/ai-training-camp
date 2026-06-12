import { defineStore } from 'pinia'
import api from '@/api'

interface User {
  id: number
  username: string
  email: string
  avatar?: string
  points: number
  level: number
}

interface AuthState {
  user: User | null
  token: string | null
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    user: null,
    token: localStorage.getItem('token')
  }),

  getters: {
    isAuthenticated: (state) => !!state.token
  },

  actions: {
    async login(username: string, password: string) {
      const response = await api.post('/auth/login', { username, password })
      if (response.code === 200) {
        this.token = response.data.token
        this.user = {
          id: response.data.userId,
          username: response.data.username,
          email: response.data.email,
          points: response.data.points,
          level: response.data.level
        }
        localStorage.setItem('token', response.data.token)
        return true
      }
      return false
    },

    async register(username: string, email: string, password: string) {
      const response = await api.post('/auth/register', { username, email, password })
      return response.code === 200
    },

    async fetchCurrentUser() {
      if (!this.token) return
      try {
        const response = await api.get('/auth/me')
        if (response.code === 200) {
          this.user = response.data
        }
      } catch (error) {
        this.logout()
      }
    },

    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem('token')
    }
  }
})
