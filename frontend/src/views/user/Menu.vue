<template>
  <div class="menu-container">
    <!-- 左侧分类栏 -->
    <div class="category-sidebar">
      <div class="table-info-card" v-if="currentTable">
        <span class="label">当前桌号</span>
        <span class="value">{{ currentTable }}</span>
      </div>
      
      <div class="category-header">
        <h3>分类</h3>
      </div>
      <div 
        v-for="category in categories" 
        :key="category.id"
        @click="selectedCategory = category.id"
        :class="{ active: selectedCategory === category.id }"
        class="category-item"
      >
        {{ category.name }}
      </div>
    </div>

    <!-- 右侧菜品区 -->
    <div class="menu-content">
      <div class="menu-header">
        <h1>{{ getCategoryName(selectedCategory) }}</h1>
        <span class="dish-count">共 {{ filteredDishes.length }} 道菜品</span>
      </div>

      <div class="dishes-grid">
        <div v-for="dish in filteredDishes" :key="dish.id" class="dish-card">
          <div class="dish-image">
            <img v-if="dish.image" :src="getImageUrl(dish.image)" :alt="dish.name" @error="handleImageError">
            <div class="no-image-placeholder" v-else>
              <span>🍽️</span>
            </div>
          </div>
          <div class="dish-info">
            <h3>{{ dish.name }}</h3>
            <p class="description">{{ dish.description }}</p>
            <div class="sales-tag">月售 {{ dish.sales || 0 }}</div>
            <div class="dish-footer">
              <span class="price">¥{{ dish.price }}</span>
              <button @click="addToCart(dish)" class="btn-add">
                <span>加入</span>
                <span class="plus">+</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="filteredDishes.length === 0" class="empty-state">
        <div class="empty-icon">🍽️</div>
        <p>该分类下暂无菜品</p>
      </div>
    </div>

    <!-- 提示消息 -->
    <transition name="toast">
      <div v-if="toast.visible" class="toast-message">
        {{ toast.message }}
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useUserStore } from '../../stores/userStore'
import { useCartStore } from '../../stores/cartStore'
import api from '../../api'

const userStore = useUserStore()
const cartStore = useCartStore()

const categories = ref([])
const dishes = ref([])
const selectedCategory = ref(null)

// Toast 状态
const toast = reactive({
  visible: false,
  message: ''
})

const showToast = (msg) => {
  toast.message = msg
  toast.visible = true
  setTimeout(() => {
    toast.visible = false
  }, 2000)
}

const filteredDishes = computed(() => {
  // 0: 全部
  if (selectedCategory.value === null || selectedCategory.value === 0) {
    return dishes.value
  }
  // 1: 热销推荐 (自动计算销量前8名)
  if (selectedCategory.value === 1) {
    return [...dishes.value].sort((a, b) => (b.sales || 0) - (a.sales || 0)).slice(0, 8)
  }
  // 其他分类
  return dishes.value.filter(d => d.categoryId === selectedCategory.value)
})

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const handleImageError = (e) => {
  e.target.style.display = 'none'
  e.target.parentNode.classList.add('load-error')
}

const getCategoryName = (id) => {
  if (!id || id === 0) return '全部菜品'
  const category = categories.value.find(c => c.id === id)
  return category ? category.name : '全部菜品'
}

const loadCategories = async () => {
  try {
    const response = await api.get('/dish/category/list')
    if (response.code === 200) {
      // 添加"全部"分类
      categories.value = [{ id: 0, name: '全部菜品' }, ...response.data]
      if (categories.value.length > 0) {
        selectedCategory.value = 0 // 默认选中全部
      }
    }
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const loadDishes = async () => {
  try {
    const response = await api.get('/dish/page', {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.code === 200) {
      // 过滤上架菜品
      dishes.value = response.data.records.filter(d => d.status === 1)
    }
  } catch (error) {
    console.error('加载菜品失败', error)
  }
}

const addToCart = (dish) => {
  cartStore.addItem({
    dishId: dish.id,
    name: dish.name,
    price: dish.price,
    image: dish.image,
    quantity: 1
  })
  showToast('已加入购物车 🛒')
}

const currentTable = ref('')

onMounted(() => {
  const info = sessionStorage.getItem('dining_info')
  if (info) {
    try {
      const parsed = JSON.parse(info)
      if (parsed.tableNumber) {
        currentTable.value = parsed.tableNumber
      }
    } catch (e) {
      console.error(e)
    }
  }
  loadCategories()
  loadDishes()
})
</script>

<style scoped>
/* Toast 样式 */
.toast-message {
  position: fixed;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  background-color: rgba(0, 0, 0, 0.85);
  color: white;
  padding: 12px 30px;
  border-radius: 30px;
  z-index: 2000;
  font-size: 15px;
  font-weight: 500;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  gap: 8px;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translate(-50%, -20px);
}

.menu-container {
  display: flex;
  gap: 30px;
  width: 100%;
  align-items: flex-start;
}

/* 侧边栏样式 */
.category-sidebar {
  width: 220px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  padding: 24px 0;
  position: sticky;
  top: 90px; /* 适配悬浮导航的高度 */
  border: 1px solid rgba(255, 255, 255, 0.6);
}

.table-info-card {
  margin: 0 16px 16px;
  padding: 16px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  border-radius: 12px;
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4px 12px rgba(255, 107, 0, 0.2);
}

.table-info-card .label {
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 4px;
}

.table-info-card .value {
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 1px;
}

.category-header {
  padding: 0 24px 16px;
  margin-bottom: 8px;
  border-bottom: 1px solid rgba(0,0,0,0.05);
}

.category-header h3 {
  margin: 0;
  font-size: 18px;
  color: var(--text-dark);
  font-weight: 700;
}

.category-item {
  padding: 14px 24px;
  cursor: pointer;
  color: var(--text-light);
  transition: all 0.3s ease;
  font-weight: 500;
  display: flex;
  align-items: center;
  position: relative;
}

.category-item:hover {
  color: var(--primary-color);
  background-color: rgba(255, 107, 0, 0.04);
}

.category-item.active {
  color: var(--primary-color);
  background-color: rgba(255, 107, 0, 0.08);
  font-weight: 700;
}

.category-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background-color: var(--primary-color);
  border-top-right-radius: 4px;
  border-bottom-right-radius: 4px;
}

/* 右侧内容区 */
.menu-content {
  flex: 1;
  min-width: 0; /* 防止 grid 溢出 */
}

.menu-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 24px;
}

.menu-header h1 {
  color: var(--text-dark);
  margin: 0;
  font-size: 24px;
  font-weight: 700;
}

.dish-count {
  color: var(--text-light);
  font-size: 14px;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 24px;
}

/* 菜品卡片 */
.dish-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.5);
  display: flex;
  flex-direction: column;
}

.dish-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
  background: white;
}

.dish-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
  background-color: #f0f0f0;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dish-image.load-error::after {
  content: '暂无图片';
  color: #999;
  font-size: 14px;
}

.no-image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  background: #fafafa;
  color: #ddd;
}

.dish-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.dish-card:hover .dish-image img {
  transform: scale(1.05);
}

.dish-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.dish-info h3 {
  color: var(--text-dark);
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.4;
}

.description {
  color: var(--text-light);
  font-size: 13px;
  margin-bottom: 8px;
  line-height: 1.5;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.sales-tag {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
}

.dish-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.price {
  color: var(--primary-color);
  font-size: 20px;
  font-weight: 700;
}

.btn-add {
  padding: 8px 16px;
  background-color: var(--primary-color);
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 600;
  font-size: 13px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-add:hover {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(255, 107, 0, 0.3);
}

.empty-state {
  text-align: center;
  padding: 60px;
  color: var(--text-light);
  background: rgba(255, 255, 255, 0.5);
  border-radius: var(--radius-lg);
  margin-top: 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

@media (max-width: 768px) {
  .menu-container {
    flex-direction: column;
    gap: 20px;
  }

  .category-sidebar {
    width: 100%;
    position: relative;
    top: 0;
    white-space: nowrap;
    overflow-x: auto;
    display: flex;
    padding: 12px;
    border-bottom: none;
  }

  .category-header {
    display: none;
  }

  .category-item {
    padding: 8px 16px;
    border-radius: 20px;
    border-left: none;
    background: white;
    margin-right: 10px;
    flex-shrink: 0;
    box-shadow: 0 2px 6px rgba(0,0,0,0.05);
  }

  .category-item.active {
    background: var(--primary-color);
    color: white;
  }
  
  .category-item.active::before {
    display: none;
  }
  
  .dishes-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }
  
  .dish-image {
    height: 140px;
  }
  
  .btn-add {
    padding: 6px 12px;
    font-size: 12px;
  }
  
  .btn-add .plus {
    display: none;
  }
}
</style>
