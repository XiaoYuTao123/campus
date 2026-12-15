import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export const useUserStore = defineStore('user', () => {
    const token = ref(sessionStorage.getItem('token') || '')
    const user = ref(JSON.parse(sessionStorage.getItem('user') || 'null'))

    const login = async (account, password) => {
        const res = await request.post('/auth/login', { account, password })
        token.value = res.data.token
        user.value = res.data.user
        sessionStorage.setItem('token', res.data.token)
        sessionStorage.setItem('user', JSON.stringify(res.data.user))
        return res
    }

    const register = async (data) => {
        return await request.post('/auth/register', data)
    }

    const smsLogin = async (phone, code) => {
        const res = await request.post('/auth/login/sms', { phone, code })
        token.value = res.data.token
        user.value = res.data.user
        sessionStorage.setItem('token', res.data.token)
        sessionStorage.setItem('user', JSON.stringify(res.data.user))
        return res
    }

    const logout = () => {
        token.value = ''
        user.value = null
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('user')
    }

    const fetchProfile = async () => {
        const res = await request.get('/user/profile')
        user.value = res.data
        sessionStorage.setItem('user', JSON.stringify(res.data))
    }

    return { token, user, login, register, smsLogin, logout, fetchProfile }
})
