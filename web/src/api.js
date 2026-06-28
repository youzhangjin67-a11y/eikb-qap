import axios from 'axios'

export const api = axios.create({
  baseURL: '/api',
  timeout: 60000
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('eikb_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('eikb_token')
      localStorage.removeItem('eikb_user')
      window.dispatchEvent(new Event('eikb-auth-expired'))
    }
    return Promise.reject(error)
  }
)
