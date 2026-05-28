<template>
  <div class="user-layout">
    <!-- 顶部导航栏 (首页不显示) -->
    <nav class="navbar glass-nav" v-if="!isHomePage">
      <div class="nav-container">
        <router-link to="/user" class="nav-brand">
          <h2>餐饮管理系统</h2>
        </router-link>

        <ul class="nav-menu">
          <li>
            <router-link to="/user" class="nav-link">
              首页
            </router-link>
          </li>
          <li>
            <router-link to="/user/menu" class="nav-link">
              菜单
            </router-link>
          </li>
          <li>
            <router-link to="/user/cart" class="nav-link">
              购物车
            </router-link>
          </li>
          <li>
            <router-link to="/user/orders" class="nav-link">
              订单
            </router-link>
          </li>
          <li>
            <router-link to="/user/reservations" class="nav-link">
              预订
            </router-link>
          </li>
        </ul>

        <div class="nav-right">
          <router-link to="/user/profile" class="nav-link profile-link">
            <span class="profile-avatar">{{ userStore.user?.nickname?.charAt(0) || 'U' }}</span>
            <span class="profile-name">{{ userStore.user?.nickname }}</span>
          </router-link>
          <button 
            v-if="userStore.user?.role === 1" 
            @click="switchToAdmin" 
            class="btn-switch"
            title="切换到管理端"
          >
            管理端
          </button>
          <button @click="handleLogout" class="btn-logout" title="退出登录">
            退出
          </button>
        </div>
      </div>
    </nav>

    <!-- 内容区域 -->
    <div class="content" :class="{ 'full-width': isFullWidth, 'no-nav': isHomePage }">
      <router-view></router-view>
    </div>
    
    <!-- 全局背景层 -->
    <div class="global-bg"></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../stores/userStore'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isFullWidth = computed(() => route.meta.fullWidth)
const isHomePage = computed(() => route.path === '/user')

const switchToAdmin = () => {
  router.push('/admin/dashboard')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  position: relative;
}

/* 全局背景层 */
.global-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFE0B2 100%);
  z-index: -1;
}

/* 玻璃拟态导航栏 */
.glass-nav {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.5);
  position: fixed; /* 固定在顶部 */
  top: 0;
  left: 0;
  width: 100%;
  z-index: 100;
  transition: all 0.3s ease;
}

.nav-container {
  max-width: 1800px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
  gap: 40px;
}

/* ... (其他导航样式保持不变) ... */
.nav-brand {
  text-decoration: none;
  color: inherit;
  flex-shrink: 0;
  transition: opacity 0.3s ease;
}

.nav-brand:hover {
  opacity: 0.8;
}

.nav-brand h2 {
  color: var(--primary-color);
  font-size: 20px;
  margin: 0;
  font-weight: 800;
  letter-spacing: 1px;
}

.nav-menu {
  display: flex;
  list-style: none;
  gap: 8px;
  margin: 0;
  padding: 0;
  flex: 1;
}

.nav-link {
  display: inline-block;
  padding: 8px 16px;
  color: var(--text-dark);
  text-decoration: none;
  font-weight: 500;
  font-size: 14px;
  border-radius: 20px;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.nav-link:hover {
  background-color: rgba(255, 107, 0, 0.1);
  color: var(--primary-color);
}

.nav-link.router-link-active {
  background-color: var(--primary-color);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 0, 0.3);
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.profile-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.profile-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
}

.profile-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-dark);
  max-width: 100px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.btn-switch {
  padding: 8px 16px;
  border-radius: 20px;
  border: 1px solid var(--primary-color);
  background-color: transparent;
  color: var(--primary-color);
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.btn-switch:hover {
  background-color: var(--primary-color);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 0, 0.2);
}

.btn-logout {
  padding: 8px 16px;
  border-radius: 20px;
  border: 1px solid rgba(220, 53, 69, 0.3);
  background-color: transparent;
  color: #dc3545;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.btn-logout:hover {
  background-color: #dc3545;
  color: white;
  box-shadow: 0 4px 12px rgba(220, 53, 69, 0.2);
}

.content {
  max-width: 1800px;
  margin: 0 auto;
  padding: 30px 24px;
  padding-top: 100px; /* 预留导航栏空间 70px + 30px */
  position: relative;
  z-index: 1;
}

.content.full-width {
  max-width: 100%;
  margin: 0;
  padding: 0;
}

.content.no-nav {
  padding-top: 0;
}

@media (max-width: 1024px) {
  /* ... (保持不变) ... */
  .nav-container {
    gap: 20px;
    padding: 0 16px;
  }
  
  .nav-menu {
    gap: 4px;
  }
}

@media (max-width: 768px) {
  /* ... (保持不变) ... */
  .nav-container {
    height: auto;
    padding: 12px 16px;
    flex-wrap: wrap;
    gap: 12px;
  }

  .nav-brand {
    width: 100%;
    margin-bottom: 8px;
  }

  .nav-menu {
    width: 100%;
    gap: 4px;
    flex-wrap: wrap;
  }
  
  .nav-right {
    width: 100%;
    justify-content: flex-end;
    margin-top: 8px;
  }

  .content {
    padding-top: 140px; /* 移动端导航栏更高 */
  }
  
  .content.full-width {
    padding-top: 0;
  }
}
</style>
