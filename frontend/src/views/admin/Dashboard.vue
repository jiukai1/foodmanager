<template>
  <div class="dashboard">
    <h1>仪表板</h1>
    
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <h3>营收统计</h3>
          <p class="stat-value">¥{{ totalRevenue }}</p>
          <p class="stat-label">近7天</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <h3>订单数量</h3>
          <p class="stat-value">{{ totalOrders }}</p>
          <p class="stat-label">今日</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🍜</div>
        <div class="stat-content">
          <h3>菜品数量</h3>
          <p class="stat-value">{{ totalDishes }}</p>
          <p class="stat-label">在售</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🪑</div>
        <div class="stat-content">
          <h3>餐桌状态</h3>
          <p class="stat-value">{{ availableTables }}/{{ totalTables }}</p>
          <p class="stat-label">空闲</p>
        </div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <h2>营收趋势</h2>
        <div class="chart-container" ref="revenueChartEl"></div>
      </div>
      <div class="chart-card">
        <h2>热销菜品</h2>
        <div class="ranking-list">
          <div v-for="(dish, index) in topDishes" :key="dish.dishId" class="ranking-item">
            <div class="rank-badge" :class="{ 'top-3': index < 3 }">{{ index + 1 }}</div>
            <div class="rank-info">
              <div class="rank-header">
                <span class="dish-name">{{ dish.dishName }}</span>
                <span class="dish-count">{{ dish.salesQuantity }} 份</span>
              </div>
              <div class="progress-bar-bg">
                <div class="progress-bar" :style="{ width: getPercentage(dish.salesQuantity) + '%' }"></div>
              </div>
            </div>
          </div>
          <div v-if="topDishes.length === 0" class="empty-state">
            暂无销售数据
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, onUnmounted } from 'vue'
import api from '../../api'
import * as echarts from 'echarts'

const revenueData = ref([])
const topDishes = ref([])
const totalDishes = ref(0)
const totalTables = ref(0)
const availableTables = ref(0)
const revenueChartEl = ref(null)
let chartInstance = null

const totalRevenue = computed(() => {
  return revenueData.value.reduce((sum, item) => sum + parseFloat(item.amount || 0), 0).toFixed(2)
})

const totalOrders = computed(() => {
  return revenueData.value.length
})

const getPercentage = (value) => {
  if (topDishes.value.length === 0) return 0
  const max = topDishes.value[0].salesQuantity
  return (value / max) * 100
}

const initChart = () => {
  if (!revenueChartEl.value) return
  
  chartInstance = echarts.init(revenueChartEl.value)
  
  const dates = revenueData.value.map(item => item.date)
  const amounts = revenueData.value.map(item => item.amount)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br />营收: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: {
        lineStyle: {
          color: '#999'
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#eee'
        }
      }
    },
    series: [
      {
        name: '营收',
        type: 'line',
        smooth: true,
        itemStyle: {
          color: '#ff9f43'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            {
              offset: 0,
              color: 'rgba(255, 159, 67, 0.5)'
            },
            {
              offset: 1,
              color: 'rgba(255, 159, 67, 0.05)'
            }
          ])
        },
        data: amounts,
        animationDuration: 2000
      }
    ]
  }
  
  chartInstance.setOption(option)
}

const loadRevenueStats = async () => {
  try {
    const response = await api.get('/stats/revenue', { params: { days: 7 } })
    if (response.code === 200) {
      revenueData.value = response.data
      nextTick(() => {
        initChart()
      })
    }
  } catch (error) {
    console.error('加载营收数据失败', error)
  }
}

const loadTopDishes = async () => {
  try {
    const response = await api.get('/stats/top-dishes', { params: { limit: 10 } })
    if (response.code === 200) {
      topDishes.value = response.data
    }
  } catch (error) {
    console.error('加载热销菜品失败', error)
  }
}

const loadDishStats = async () => {
  try {
    const response = await api.get('/dish/page', { params: { pageNum: 1, pageSize: 100 } })
    if (response.code === 200) {
      totalDishes.value = response.data.records.filter(d => d.status === 1).length
    }
  } catch (error) {
    console.error('加载菜品统计失败', error)
  }
}

const loadTableStats = async () => {
  try {
    const response = await api.get('/table/list')
    if (response.code === 200) {
      totalTables.value = response.data.length
      availableTables.value = response.data.filter(t => t.status === 0).length
    }
  } catch (error) {
    console.error('加载餐桌统计失败', error)
  }
}

const handleResize = () => {
  chartInstance?.resize()
}

onMounted(() => {
  loadRevenueStats()
  loadTopDishes()
  loadDishStats()
  loadTableStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.dashboard h1 {
  display: none;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: 24px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-gray);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, var(--primary-color), var(--primary-light));
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-4px);
}

.stat-icon {
  font-size: 40px;
  flex-shrink: 0;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-light);
  border-radius: 12px;
}

.stat-content {
  flex: 1;
}

.stat-content h3 {
  color: var(--text-light);
  font-size: 13px;
  margin-bottom: 8px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  color: var(--primary-color);
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 6px;
  line-height: 1;
}

.stat-label {
  color: var(--text-light);
  font-size: 12px;
}

.charts-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 20px;
  align-items: start;
}

.chart-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: 24px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-gray);
  transition: all 0.3s ease;
  height: 100%;
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-card:hover {
  box-shadow: var(--shadow-md);
}

.chart-card h2 {
  color: var(--text-dark);
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: 700;
}

.chart-container {
  flex: 1;
  width: 100%;
  min-height: 300px;
}

/* Ranking List Styles */
.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rank-badge {
  width: 24px;
  height: 24px;
  background-color: var(--bg-light);
  color: var(--text-light);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.rank-badge.top-3 {
  background-color: var(--primary-color);
  color: white;
}

.rank-info {
  flex: 1;
}

.rank-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 14px;
}

.dish-name {
  font-weight: 500;
  color: var(--text-dark);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 180px;
}

.dish-count {
  color: var(--text-light);
  font-size: 12px;
}

.progress-bar-bg {
  height: 6px;
  background-color: var(--bg-light);
  border-radius: 3px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--primary-light));
  border-radius: 3px;
  transition: width 1s ease;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
  color: var(--text-light);
  font-size: 14px;
}

@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    min-height: auto;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .chart-container {
    min-height: 250px;
  }
}
</style>
