import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const role = ref(localStorage.getItem('role') || '')

  const isCustomer = computed(() => role.value === 'CUSTOMER')
  const isSales = computed(() => role.value === 'SALES')

  function setLoginInfo(newToken, newUsername, newRole) {
    token.value = newToken
    username.value = newUsername
    role.value = newRole
    localStorage.setItem('token', newToken)
    localStorage.setItem('username', newUsername)
    localStorage.setItem('role', newRole)
  }

  function logout() {
    token.value = ''
    username.value = ''
    role.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
  }

  return { token, username, role, isCustomer, isSales, setLoginInfo, logout }
})
