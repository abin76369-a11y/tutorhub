import { defineStore } from 'pinia'

// 认证状态：token/角色 持久化到 localStorage
export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('tutorhub_token') || '',
    nickname: localStorage.getItem('tutorhub_nickname') || '',
    role: localStorage.getItem('tutorhub_role') || ''
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN'
  },
  actions: {
    setAuth({ nickname, role, token }) {
      this.token = token
      this.nickname = nickname || ''
      this.role = role || ''
      localStorage.setItem('tutorhub_token', token)
      localStorage.setItem('tutorhub_role', this.role)
      if (nickname) localStorage.setItem('tutorhub_nickname', nickname)
    },
    logout() {
      this.token = ''
      this.nickname = ''
      this.role = ''
      localStorage.removeItem('tutorhub_token')
      localStorage.removeItem('tutorhub_nickname')
      localStorage.removeItem('tutorhub_role')
    }
  }
})
