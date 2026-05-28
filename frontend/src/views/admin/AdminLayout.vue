<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2>管理系统</h2>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section">
          <div class="nav-section-title">主菜单</div>
          <router-link to="/admin/dashboard" class="nav-item">
            仪表板
          </router-link>
        </div>

        <div class="nav-section">
          <div class="nav-section-title">业务管理</div>
          <router-link to="/admin/dishes" class="nav-item">
            菜品管理
          </router-link>
          <router-link to="/admin/tables" class="nav-item">
            餐桌管理
          </router-link>
          <router-link to="/admin/reservations" class="nav-item">
            预订管理
          </router-link>
          <router-link to="/admin/orders" class="nav-item">
            订单管理
          </router-link>
        </div>

        <div class="nav-section">
          <div class="nav-section-title">其他</div>
          <router-link to="/admin/materials" class="nav-item">
            库存管理
          </router-link>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="user-card">
          <div class="user-avatar">{{ userStore.user?.nickname?.charAt(0) || 'A' }}</div>
          <div class="user-details">
            <p class="user-name">{{ userStore.user?.nickname }}</p>
            <p class="user-role">管理员</p>
          </div>
        </div>
        <button @click="handleLogout" class="btn-logout">
          退出登录
        </button>
      </div>
    </aside>

    <main class="main-content">
      <header class="top-bar">
        <div class="breadcrumb">
          <span>{{ currentPageTitle }}</span>
        </div>
        <button @click="switchToUser" class="btn-switch-user" title="切换到用户端">
          用户端
        </button>
      </header>

      <div class="content">
        <router-view></router-view>
      </div>
    </main>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../stores/userStore'
import { computed } from 'vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const currentPageTitle = computed(() => {
  const titles = {
    'AdminDashboard': '仪表板',
    'DishManagement': '菜品管理',
    'TableManagement': '餐桌管理',
    'ReservationManagement': '预订管理',
    'OrderManagement': '订单管理',
    'MaterialManagement': '库存管理'
  }
  return titles[route.name] || '管理系统'
})

const switchToUser = () => {
  router.push('/user/menu')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background-color: var(--light-gray);
}

.sidebar {
  width: 280px;
  background: white;
  color: var(--text-dark);
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  overflow-y: auto;
  box-shadow: var(--shadow-lg);
  z-index: 100;
  border-right: 1px solid var(--border-gray);
}

.sidebar-header {
  padding: 28px 20px;
  border-bottom: 1px solid var(--border-gray);
}

.sidebar-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--primary-color);
}

.sidebar-nav {
  flex: 1;
  padding: 20px 0;
  overflow-y: auto;
}

.nav-section {
  margin-bottom: 20px;
}

.nav-section-title {
  padding: 0 20px;
  font-size: 12px;
  font-weight: 700;
  color: var(--text-dark);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 10px;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: var(--text-dark);
  text-decoration: none;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
  border-radius: var(--radius-md);
  margin: 0 10px 4px 10px;
}

.nav-item:hover {
  background-color: var(--bg-light);
  color: var(--primary-color);
  transform: translateX(4px);
}

.nav-item.router-link-active {
  background-color: var(--primary-light);
  color: var(--primary-color);
  font-weight: 600;
}

.nav-icon {
  margin-right: 12px;
  width: 20px;
  text-align: center;
  font-size: 16px;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--border-gray);
  background: var(--bg-light);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background-color: white;
  border-radius: var(--radius-md);
  margin-bottom: 15px;
  border: 1px solid var(--border-gray);
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 16px;
  flex-shrink: 0;
}

.user-details {
  flex: 1;
  min-width: 0;
}

.user-name {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  margin: 0;
  font-size: 12px;
  opacity: 0.7;
}

.btn-logout {
  width: 100%;
  padding: 10px;
  background-color: rgba(220, 53, 69, 0.8);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
}

.btn-logout:hover {
  background-color: #dc3545;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(220, 53, 69, 0.3);
}

.main-content {
  flex: 1;
  margin-left: 280px;
  display: flex;
  flex-direction: column;
}

.top-bar {
  background-color: white;
  padding: 16px 24px;
  box-shadow: var(--shadow-sm);
  border-bottom: 1px solid var(--border-gray);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.breadcrumb {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-dark);
}

.btn-switch-user {
  padding: 8px 16px;
  border-radius: var(--radius-md);
  border: 1px solid var(--primary-color);
  background-color: white;
  color: var(--primary-color);
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-switch-user:hover {
  background-color: var(--primary-color);
  color: white;
}

.content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* 滚动条美化 */
.sidebar::-webkit-scrollbar,
.content::-webkit-scrollbar {
  width: 6px;
}

.sidebar::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
}

.sidebar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.sidebar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

@media (max-width: 1024px) {
  .sidebar {
    width: 240px;
  }

  .main-content {
    margin-left: 240px;
  }

  .sidebar-header {
    padding: 20px 15px;
  }

  .nav-item {
    padding: 10px 15px;
    margin: 0 5px;
  }
}

@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: -280px;
    transition: left 0.3s ease;
    width: 280px;
  }

  .sidebar.open {
    left: 0;
  }

  .main-content {
    margin-left: 0;
  }

  .content {
    padding: 16px;
  }

  .top-bar {
    padding: 12px 16px;
  }
}
</style>
