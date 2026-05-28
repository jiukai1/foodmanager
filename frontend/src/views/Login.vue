<template>
  <div class="login-page">
    <!-- 主内容区 -->
    <div class="login-container">
      <!-- 左侧品牌宣传区 -->
      <div class="brand-panel">
        <div class="brand-content">
          <!-- 图标 -->
          <div class="brand-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z" fill="currentColor"/>
            </svg>
          </div>
          
          <!-- 标题 -->
          <h1 class="brand-title">餐饮管理系统</h1>
          <p class="brand-subtitle">Food Manager</p>
          
          <!-- 描述 -->
          <p class="brand-description">
            尊享美味 · 优雅生活。为您提供最优质的餐饮管理服务，让美食触手可及。
          </p>
          
          <!-- 功能特点 -->
          <div class="feature-list">
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>智能选座服务</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>实时订单追踪</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>在线预订功能</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧登录表单区 -->
      <div class="form-panel">
        <div class="form-card">
          <div class="form-header">
            <h2>欢迎登录</h2>
            <p>Welcome Back</p>
          </div>
          
          <form @submit.prevent="handleSubmit" class="login-form">
            <div class="input-group">
              <div class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M12 11C14.2091 11 16 9.20914 16 7C16 4.79086 14.2091 3 12 3C9.79086 3 8 4.79086 8 7C8 9.20914 9.79086 11 12 11Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <input 
                type="text" 
                v-model="form.username" 
                placeholder="admin"
                required
              >
            </div>
            
            <div class="input-group">
              <div class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M7 11V7C7 5.67392 7.52678 4.40215 8.46447 3.46447C9.40215 2.52678 10.6739 2 12 2C13.3261 2 14.5979 2.52678 15.5355 3.46447C16.4732 4.40215 17 5.67392 17 7V11" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <input 
                type="password" 
                v-model="form.password" 
                placeholder="******"
                required
              >
            </div>
            
            <div class="error-message" v-if="errorMessage">
              {{ errorMessage }}
            </div>
            
            <button type="submit" class="btn-login" :disabled="loading">
              <span v-if="!loading">登录</span>
              <span v-else>登录中...</span>
            </button>
          </form>
          
          <div class="form-footer">
            <p>还没有账号？ <router-link to="/register" class="link">立即注册</router-link></p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/userStore'
import api from '../api'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const errorMessage = ref('')
const form = ref({
  username: '',
  password: ''
})

const handleSubmit = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const response = await api.post('/user/login', {
      username: form.value.username,
      password: form.value.password
    })
    
    if (response.code === 200) {
      userStore.setUser(response.data)
      if (response.data.role === 1) {
        router.push('/admin/dashboard')
      } else {
        router.push('/home')
      }
    } else {
      errorMessage.value = response.message || '登录失败'
    }
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '登录失败，请检查网络'
  } finally {
    loading.value = false
  }
}
</script>

<style>
:root {
  --primary-color: #AF7932;
  --primary-dark: #8B6128;
  --primary-light: #D4A35E;
}

.login-page {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  margin: 0;
  overflow: hidden;
  background: linear-gradient(135deg, #CA8D3E 0%, #A67332 100%);
}

/* 主容器 */
.login-container {
  display: flex;
  width: 100%;
  max-width: 900px;
  min-height: 500px;
  background: transparent;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}
</style>
<style scoped>

/* 左侧品牌面板 */
.brand-panel {
  flex: 1;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  padding: 60px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: white;
  position: relative;
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
}

.brand-icon {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.25);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 30px;
}

.brand-icon svg {
  width: 40px;
  height: 40px;
  color: white;
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 1px;
}

.brand-subtitle {
  font-size: 14px;
  margin: 0 0 20px;
  opacity: 0.9;
  font-weight: 400;
}

.brand-description {
  font-size: 13px;
  line-height: 1.8;
  margin: 0 auto 30px;
  opacity: 0.85;
  max-width: 280px;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.feature-icon {
  width: 20px;
  height: 20px;
  background: rgba(255, 255, 255, 0.25);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: bold;
}

/* 右侧表单面板 */
.form-panel {
  flex: 1;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 40px;
}

.form-card {
  width: 100%;
  max-width: 320px;
}

.form-header {
  text-align: center;
  margin-bottom: 35px;
}

.form-header h2 {
  font-size: 26px;
  font-weight: 700;
  color: #333;
  margin: 0 0 6px;
}

.form-header p {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  width: 18px;
  height: 18px;
  color: #999;
  z-index: 1;
}

.input-icon svg {
  width: 100%;
  height: 100%;
}

.input-group input {
  width: 100%;
  padding: 14px 16px 14px 44px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  color: #333;
  transition: all 0.3s;
  background: #fafafa;
}

.input-group input:focus {
  outline: none;
  border-color: var(--primary-color);
  background: white;
  box-shadow: 0 0 0 3px rgba(175, 121, 50, 0.1);
}

.input-group input::placeholder {
  color: #bbb;
}

.error-message {
  padding: 10px 14px;
  background: #fff5f5;
  color: #e53935;
  border-radius: 6px;
  font-size: 12px;
  border-left: 3px solid #e53935;
}

.btn-login {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 8px;
}

.btn-login:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(175, 121, 50, 0.4);
}

.btn-login:active {
  transform: translateY(0);
}

.btn-login:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.form-footer {
  text-align: center;
  margin-top: 25px;
  color: #666;
  font-size: 13px;
}

.form-footer p {
  margin: 0;
}

.link {
  color: var(--primary-color);
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s;
}

.link:hover {
  color: var(--primary-dark);
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    max-width: 400px;
  }
  
  .brand-panel {
    padding: 40px 30px;
  }
  
  .brand-title {
    font-size: 22px;
  }
  
  .brand-description {
    display: none;
  }
  
  .feature-list {
    display: none;
  }
  
  .form-panel {
    padding: 40px 30px;
  }
}

@media (max-width: 480px) {
  .login-page {
    padding: 10px;
  }
  
  .login-container {
    border-radius: 16px;
  }
  
  .brand-panel {
    padding: 30px 20px;
  }
  
  .form-panel {
    padding: 30px 20px;
  }
  
  .form-header h2 {
    font-size: 22px;
  }
}
</style>
