import { defineStore } from 'pinia'
import { api } from '../api'

const TOKEN_KEY = 'token'
const USER_KEY = 'user'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null'),
  }),
  getters: {
    isAuthed: (state) => !!state.token,
    role: (state) => state.user?.role || '',
  },
  actions: {
    async login(payload) {
      const data = await api.login(payload)
      if (data.user?.role) {
        data.user.role = data.user.role.toUpperCase()
      }
      this.token = data.token
      this.user = data.user
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(data.user))
      return data
    },
    async register(payload) {
      const data = await api.register(payload)
      return data
    },
    async refreshUser() {
      const data = await api.getMe()
      this.user = data
      localStorage.setItem(USER_KEY, JSON.stringify(data))
      return data
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    },
  },
})
