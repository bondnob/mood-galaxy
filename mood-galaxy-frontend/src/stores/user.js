import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../api/request'

function safeParse(str) {
  try {
    return JSON.parse(str)
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(safeParse(localStorage.getItem('userInfo')))

  async function login(username, password) {
    const res = await api.post('/api/auth/login', { username, password })
    token.value = res.data.token
    userInfo.value = res.data.user
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.user))
    return res
  }

  async function register(username, password, nickname) {
    const res = await api.post('/api/auth/register', { username, password, nickname })
    token.value = res.data.token
    userInfo.value = res.data.user
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.user))
    return res
  }

  async function updateProfile(data) {
    const res = await api.put('/api/auth/me', data)
    userInfo.value = res.data
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    return res
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, login, register, updateProfile, logout }
})
