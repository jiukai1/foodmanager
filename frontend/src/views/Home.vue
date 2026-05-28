<template>
  <div class="home-fullscreen">
    <!-- 背景轮播层 -->
    <div class="bg-layer">
      <div 
        v-for="(slide, index) in slides" 
        :key="index"
        class="bg-slide"
        :class="{ active: index === currentSlide }"
        :style="{ background: slide.bgColor }"
      ></div>
      <div class="bg-overlay"></div>
    </div>

    <!--主要内容区域 -->
    <div class="hero-content">
      <h1 class="brand-title">Food Manager</h1>
      <p class="brand-slogan">尊享美味 · 优雅生活</p>
      <p class="brand-desc">{{ slides[currentSlide].desc }}</p>
      
      <button class="cta-button" @click="handleStart">
        <span class="btn-text">
          {{ activeOrder ? `当前桌号：${activeOrder.tableNumber} - 继续点餐` : '开始点餐' }}
        </span>
        <span class="btn-icon">→</span>
      </button>
    </div>

    <!-- 用餐信息选择弹窗 -->
    <div v-if="showSelector" class="selector-overlay" @click.self="showSelector = false">
      <div class="selector-modal">
        <h2>开始您的用餐</h2>
        <p class="subtitle">请选择就餐人数和桌号</p>
        
        <div class="form-group">
          <label>就餐人数</label>
          <div class="count-selector">
            <button @click="personCount > 1 && personCount--" class="count-btn">-</button>
            <span class="count-value">{{ personCount }}</span>
            <button @click="personCount < 12 && personCount++" class="count-btn">+</button>
          </div>
        </div>

        <div class="form-group">
          <label>选择桌号</label>
          <select v-model="tableId" class="table-select">
            <option value="" disabled>请选择桌号</option>
            <option v-for="t in availableTables" :key="t.id" :value="t.id">
              {{ t.tableNumber }} ({{ t.capacity }}人桌)
            </option>
          </select>
          <div v-if="availableTables.length === 0" class="no-table-tip">
            当前暂无空闲桌位，请稍后
          </div>
        </div>

        <button class="confirm-btn" @click="confirmTable" :disabled="!tableId">
          确认并点餐
        </button>
      </div>
    </div>

    <!-- 轮播指示器 -->
    <div class="slide-indicators">
      <span 
        v-for="(_, index) in slides" 
        :key="index"
        class="indicator"
        :class="{ active: index === currentSlide }"
        @click="currentSlide = index"
      ></span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/userStore'
import api from '../api'

const router = useRouter()
const userStore = useUserStore()
const currentSlide = ref(0)
const autoPlayTimer = ref(null)

const showSelector = ref(false)
const personCount = ref(2)
const tableId = ref('') // 存储选中的 tableId
const tables = ref([]) // 存储从后端获取的桌位列表

// 活跃订单状态
const activeOrder = ref(null)

// 监听 showSelector，打开时加载桌位
watch(showSelector, (newVal) => {
  if (newVal) {
    loadTables()
  }
})

// 动态计算可用桌位：必须空闲(0)且容量足够
const availableTables = computed(() => {
  return tables.value
    .filter(t => t.status === 0 && t.capacity >= personCount.value)
    .sort((a, b) => a.capacity - b.capacity) // 按容量排序，推荐最合适的
})

const loadTables = async () => {
  try {
    const response = await api.get('/table/list')
    if (response.code === 200) {
      // 这里我们需要所有的桌子来匹配 tableId，不仅是空闲的
      // 但下拉选择只显示空闲的。我们可以存一份 fullList
      tables.value = response.data
    }
  } catch (error) {
    console.error('加载桌位失败', error)
  }
}

const checkActiveOrder = async () => {
  if (!userStore.user?.id) return

  try {
    // 获取最近的 20 条订单，以防止"加餐"的小订单先完成后掩盖了主订单的状态
    const response = await api.get(`/order/user/${userStore.user.id}`, {
      params: { pageNum: 1, pageSize: 20 }
    })
    
    if (response.code === 200 && response.data.records.length > 0) {
      // 在最近的订单中查找任意未结束的订单
      const active = response.data.records.find(order => [0, 1, 2, 3].includes(order.status))
      
      if (active && active.tableId) {
        // 确保有了 table 数据
        if (tables.value.length === 0) {
          await loadTables()
        }
        const table = tables.value.find(t => t.id === active.tableId)
        if (table) {
          activeOrder.value = {
            tableId: table.id,
            tableNumber: table.tableNumber,
            status: active.status
          }
          // 自动更新 session，方便直接点餐
          sessionStorage.setItem('dining_info', JSON.stringify({
            personCount: 0, // 加餐模式忽略人数
            tableId: table.id,
            tableNumber: table.tableNumber
          }))
        }
      }
    }
  } catch (error) {
    console.error('检查活跃订单失败', error)
  }
}

const handleStart = async () => {
  if (activeOrder.value) {
    router.push('/user/menu')
    return
  }
  // 已选过桌直接跳转，不允许重复选
  const savedInfo = sessionStorage.getItem('dining_info')
  if (savedInfo) {
    router.push('/user/menu')
    return
  }
  showSelector.value = true
}

const confirmTable = async () => {
  const selectedTable = tables.value.find(t => t.id === tableId.value)
  if (!selectedTable) return
  try {
    await api.put('/table', { ...selectedTable, status: 1 })
  } catch (error) {
    console.error('更新餐桌状态失败', error)
  }
  sessionStorage.setItem('dining_info', JSON.stringify({
    personCount: personCount.value,
    tableId: selectedTable.id,
    tableNumber: selectedTable.tableNumber
  }))
  showSelector.value = false
  router.push('/user/menu')
}

const slides = [
  {
    desc: '汇集各地美食，为您呈现最地道的味道',
    bgColor: 'linear-gradient(135deg, #FFB75E 0%, #ED8F03 100%)'
  },
  {
    desc: '舒适的就餐环境，享受美食的同时放松身心',
    bgColor: 'linear-gradient(135deg, #FF9966 0%, #FF5E62 100%)'
  },
  {
    desc: '在线预订餐桌，无需等待，享受优先服务',
    bgColor: 'linear-gradient(135deg, #F2994A 0%, #F2C94C 100%)'
  },
  {
    desc: '专业的服务团队，为您提供最好的用餐体验',
    bgColor: 'linear-gradient(135deg, #FF8008 0%, #FFC837 100%)'
  }
]

const startAutoPlay = () => {
  autoPlayTimer.value = setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % slides.length
  }, 5000)
}

onMounted(() => {
  startAutoPlay()
  checkActiveOrder()
})

onUnmounted(() => {
  if (autoPlayTimer.value) {
    clearInterval(autoPlayTimer.value)
  }
})
</script>

<style scoped>
.home-fullscreen {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
}

/* 背景层 */
.bg-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.bg-slide {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 1.5s ease-in-out;
}

.bg-slide.active {
  opacity: 1;
}

.bg-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.3); /* 深色遮罩增加文字可读性 */
  z-index: 1;
}

/* 主要内容区 */
.hero-content {
  position: relative;
  z-index: 10;
  text-align: center;
  padding: 0 20px;
  transform: translateY(-40px); /* 稍微向上偏移 */
}

.brand-title {
  font-size: 64px;
  font-weight: 800;
  letter-spacing: 4px;
  margin: 0;
  text-shadow: 0 4px 12px rgba(0,0,0,0.2);
  background: linear-gradient(to right, #fff, #e0e0e0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.brand-slogan {
  font-size: 24px;
  font-weight: 300;
  margin: 16px 0 8px;
  letter-spacing: 8px;
  opacity: 0.9;
}

.brand-desc {
  font-size: 16px;
  font-weight: 400;
  opacity: 0.8;
  margin-bottom: 48px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.cta-button {
  background: white;
  color: #333;
  border: none;
  padding: 16px 48px;
  border-radius: 50px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(0,0,0,0.2);
}

.cta-button:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 12px 28px rgba(0,0,0,0.3);
  background: #f8f9fa;
}

.btn-icon {
  font-size: 20px;
  transition: transform 0.3s ease;
}

.cta-button:hover .btn-icon {
  transform: translateX(4px);
}

/* 轮播指示器 */
.slide-indicators {
  position: absolute;
  bottom: 24px;
  z-index: 10;
  display: flex;
  gap: 12px;
}

.indicator {
  width: 40px;
  height: 3px;
  background: rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator.active {
  background: white;
  width: 60px;
}

/* 弹窗样式 */
.selector-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(8px);
  z-index: 100;
  display: flex;
  justify-content: center;
  align-items: center;
  animation: fadeIn 0.3s;
}

.selector-modal {
  background: rgba(255, 255, 255, 0.95);
  padding: 40px;
  border-radius: 24px;
  width: 400px;
  text-align: center;
  box-shadow: 0 20px 40px rgba(0,0,0,0.2);
  animation: slideUp 0.4s;
  color: #333;
}

.selector-modal h2 {
  margin: 0 0 10px;
  color: #333;
  font-size: 28px;
}

.subtitle {
  color: #666;
  margin-bottom: 30px;
}

.form-group {
  margin-bottom: 24px;
  text-align: left;
}

.form-group label {
  display: block;
  color: #333;
  font-weight: 600;
  margin-bottom: 12px;
  font-size: 14px;
}

.count-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  background: #f5f5f5;
  padding: 10px;
  border-radius: 12px;
}

.count-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  background: white;
  color: #333;
  font-size: 20px;
  cursor: pointer;
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.count-btn:active {
  transform: scale(0.9);
}

.count-value {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  min-width: 40px;
  text-align: center;
}

.table-select {
  width: 100%;
  padding: 12px;
  border: 2px solid #eee;
  border-radius: 12px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.3s;
  background: white;
}

.table-select:focus {
  border-color: #FFB75E;
}

.no-table-tip {
  color: #ff4d4f;
  font-size: 13px;
  margin-top: 8px;
  padding-left: 4px;
}

.confirm-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #FFB75E 0%, #ED8F03 100%);
  color: white;
  border: none;
  border-radius: 50px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 10px;
  transition: all 0.3s;
}

.confirm-btn:disabled {
  background: #ddd;
  cursor: not-allowed;
}

.confirm-btn:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(237, 143, 3, 0.3);
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 响应式适配 */
@media (max-width: 768px) {
  .brand-title {
    font-size: 40px;
  }
  
  .brand-slogan {
    font-size: 18px;
    letter-spacing: 4px;
  }

  .glass-nav {
    bottom: 80px;
    width: 90%;
    padding: 16px;
    justify-content: space-between;
    gap: 8px;
  }

  .nav-item {
    padding: 8px;
  }
  
  .nav-label {
    font-size: 11px;
  }
}
</style>
