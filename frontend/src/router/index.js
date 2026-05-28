import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/userStore'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true, fullWidth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'dishes',
        name: 'DishManagement',
        component: () => import('../views/admin/DishManagement.vue')
      },
      {
        path: 'tables',
        name: 'TableManagement',
        component: () => import('../views/admin/TableManagement.vue')
      },
      {
        path: 'reservations',
        name: 'ReservationManagement',
        component: () => import('../views/admin/ReservationManagement.vue')
      },
      {
        path: 'orders',
        name: 'OrderManagement',
        component: () => import('../views/admin/OrderManagement.vue')
      },
      {
        path: 'materials',
        name: 'MaterialManagement',
        component: () => import('../views/admin/MaterialManagement.vue')
      }
    ]
  },
  {
    path: '/user',
    name: 'UserLayout',
    component: () => import('../views/user/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'UserHome',
        component: () => import('../views/Home.vue'),
        meta: { fullWidth: true }
      },
      {
        path: 'menu',
        name: 'Menu',
        component: () => import('../views/user/Menu.vue')
      },
      {
        path: 'cart',
        name: 'Cart',
        component: () => import('../views/user/Cart.vue')
      },
      {
        path: 'orders',
        name: 'UserOrders',
        component: () => import('../views/user/Orders.vue')
      },
      {
        path: 'reservations',
        name: 'UserReservations',
        component: () => import('../views/user/Reservations.vue')
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('../views/user/Profile.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth) {
    if (!userStore.user) {
      next('/login')
    } else if (to.meta.requiresAdmin && userStore.user.role !== 1) {
      // 管理员可以访问用户端，但普通用户不能访问管理员端
      next('/home')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
