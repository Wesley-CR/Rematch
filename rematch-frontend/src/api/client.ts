import axios from 'axios'

const client = axios.create({
  baseURL: '',
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

client.interceptors.response.use(
  (res) => res,
  (err) => {
    const url: string = err.config?.url ?? ''
    const skipRedirect =
      url.includes('/api/auth/login') ||
      url.includes('/api/auth/logout') ||
      url.includes('/api/auth/me')
    if (err.response?.status === 401 && !skipRedirect) {
      window.location.href = '/login'
    }
    const backendMessage = err.response?.data?.error
    if (backendMessage) {
      err.message = backendMessage
    }
    return Promise.reject(err)
  },
)

export default client
