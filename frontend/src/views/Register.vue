<template>
  <div class="register-page">
    <!-- 主内容区 -->
    <div class="register-container">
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
          <h1 class="brand-title">加入我们</h1>
          <p class="brand-subtitle">Food Manager</p>
          
          <!-- 描述 -->
          <p class="brand-description">
            注册成为会员，尊享美味·优雅生活。开启您的美食之旅，体验最优质的餐饮服务。
          </p>
          
          <!-- 会员权益 -->
          <div class="feature-list">
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>智能选座服务</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>在线预订特权</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>订单实时追踪</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧注册表单区 -->
      <div class="form-panel">
        <div class="form-card">
          <div class="form-header">
            <h2>用户注册</h2>
            <p>Create Account</p>
          </div>
          
          <form @submit.prevent="handleRegister" class="register-form">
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
                placeholder="请输入用户名"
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
                placeholder="请输入密码"
                required
              >
            </div>
            
            <div class="input-group">
              <div class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M12 11C14.2091 11 16 9.20914 16 7C16 4.79086 14.2091 3 12 3C9.79086 3 8 4.79086 8 7C8 9.20914 9.79086 11 12 11Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <input 
                type="text" 
                v-model="form.nickname" 
                placeholder="请输入昵称"
                required
              >
            </div>
            
            <div class="input-group">
              <div class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M22 16.92V19.92C22.0011 20.1985 21.9441 20.4742 21.8325 20.7294C21.7209 20.9845 21.5573 21.2136 21.3521 21.4019C21.1469 21.5901 20.9046 21.7335 20.6408 21.8227C20.3769 21.9119 20.0974 21.9451 19.82 21.92C16.7428 21.5856 13.787 20.5341 11.19 18.85C8.77383 17.3147 6.72534 15.2662 5.19 12.85C3.49998 10.2412 2.44824 7.27101 2.12 4.18C2.09501 3.90347 2.12788 3.62476 2.21649 3.36162C2.30511 3.09849 2.44756 2.85669 2.63477 2.65162C2.82198 2.44655 3.04981 2.28271 3.30379 2.17052C3.55778 2.05833 3.83234 2.00026 4.11 2H7.11C7.59531 1.99522 8.06579 2.16708 8.43376 2.48353C8.80173 2.79999 9.04208 3.23945 9.11 3.72C9.23662 4.68007 9.47145 5.62273 9.81 6.53C9.94455 6.88792 9.97366 7.27691 9.8939 7.65088C9.81413 8.02485 9.62886 8.36811 9.36 8.64L8.09 9.91C9.51356 12.4135 11.5865 14.4864 14.09 15.91L15.36 14.64C15.6319 14.3711 15.9752 14.1859 16.3491 14.1061C16.7231 14.0263 17.1121 14.0555 17.47 14.19C18.3773 14.5286 19.3199 14.7634 20.28 14.89C20.7658 14.9585 21.2094 15.2032 21.5265 15.5775C21.8437 15.9518 22.0122 16.4296 22 16.92Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <input 
                type="tel" 
                v-model="form.phone" 
                placeholder="请输入电话号码"
                required
              >
            </div>
            
            <div class="error-message" v-if="errorMessage">
              {{ errorMessage }}
            </div>
            
            <div class="success-message" v-if="successMessage">
              {{ successMessage }}
            </div>
            
            <button type="submit" class="btn-register" :disabled="loading">
              <span v-if="!loading">立即注册</span>
              <span v-else>注册中...</span>
            </button>
          </form>
          
          <div class="form-footer">
            <p>已有账号？ <router-link to="/login" class="link">立即登录</router-link></p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()

const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const form = ref({
  username: '',
  password: '',
  nickname: '',
  phone: ''
})

const handleRegister = async () => {
  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await api.post('/user/register', form.value)
    
    if (response.code === 200) {
      successMessage.value = '注册成功，即将跳转到登录页面...'
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      errorMessage.value = response.message || '注册失败'
    }
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '注册失败，请检查网络'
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

.register-page {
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
.register-container {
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
  margin-bottom: 30px;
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

.register-form {
  display: flex;
  flex-direction: column;
  gap: 14px;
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
  padding: 12px 16px 12px 44px;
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

.success-message {
  padding: 10px 14px;
  background: #f0fff4;
  color: #38a169;
  border-radius: 6px;
  font-size: 12px;
  border-left: 3px solid #38a169;
}

.btn-register {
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

.btn-register:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(175, 121, 50, 0.4);
}

.btn-register:active {
  transform: translateY(0);
}

.btn-register:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.form-footer {
  text-align: center;
  margin-top: 20px;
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
  .register-container {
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
  .register-page {
    padding: 10px;
  }
  
  .register-container {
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
