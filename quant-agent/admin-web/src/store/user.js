import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, logout, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const loginAction = async (loginForm) => {
    const res = await login(loginForm)
    token.value = res.token
    userInfo.value = res.user
    localStorage.setItem('token', res.token)
    return res
  }

  const logoutAction = async () => {
    await logout()
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const getUserInfoAction = async () => {
    const res = await getUserInfo()
    userInfo.value = res
    return res
  }

  return {
    token,
    userInfo,
    loginAction,
    logoutAction,
    getUserInfoAction
  }
})
