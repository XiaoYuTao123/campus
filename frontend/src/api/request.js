import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 30000,
})

request.interceptors.request.use(config => {
    const token = sessionStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
})

request.interceptors.response.use(
    res => {
        if (res.data.code !== 200) {
            ElMessage.error(res.data.message || '请求失败')
            return Promise.reject(res.data)
        }
        return res.data
    },
    err => {
        const data = err?.response?.data
        if (err?.response?.status === 403) {
            sessionStorage.removeItem('token')
            sessionStorage.removeItem('user')
            ElMessage.error(data?.message || '账户已被禁用或无权访问')
            setTimeout(() => { window.location.href = '/login' }, 1000)
        } else if (err?.response?.status === 401) {
            sessionStorage.removeItem('token')
            sessionStorage.removeItem('user')
            ElMessage.error('登录已过期，请重新登录')
            setTimeout(() => { window.location.href = '/login' }, 1000)
        } else if (data?.message) {
            ElMessage.error(data.message)
        } else if (err.code === 'ECONNABORTED') {
            ElMessage.error('请求超时')
        } else if (!err.response) {
            ElMessage.error('网络连接失败，请检查后端是否启动')
        } else {
            ElMessage.error(err.response.status === 500 ? '服务器内部错误' : '请求失败')
        }
        return Promise.reject(err)
    }
)

export default request
