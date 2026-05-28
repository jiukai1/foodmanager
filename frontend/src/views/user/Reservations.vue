<template>
  <div class="reservations-container">
    <h1 class="page-title">我的预订</h1>
    
    <div class="content-grid">
      <!-- 左侧：新增预订表单 -->
      <div class="reservation-form-card">
        <h2>新增预订</h2>
        <p class="subtitle">提前预订，尽享美味时刻</p>
        
        <form @submit.prevent="submitReservation" class="custom-form">
          <div class="form-group">
            <label>选择餐桌</label>
            <div class="select-wrapper">
              <select v-model="form.tableId" required>
                <option value="">请选择合适的餐桌</option>
                <option v-for="table in availableTables" :key="table.id" :value="table.id">
                  {{ table.tableNumber }} ({{ table.capacity }}人桌)
                </option>
              </select>
              <span class="select-arrow">▼</span>
            </div>
          </div>

          <div class="form-group">
            <label>预订时间</label>
            <input v-model="form.reserveTime" type="datetime-local" required>
          </div>

          <button type="submit" class="btn-submit">
            <span>立即预订</span>
            <span class="icon">📅</span>
          </button>
        </form>
      </div>

      <!-- 右侧：预订记录列表 -->
      <div class="reservations-list-section">
        <h2 class="section-title">预订记录</h2>
        
        <div v-if="reservations.length > 0" class="reservations-grid">
          <div v-for="reservation in reservations" :key="reservation.id" class="reservation-card">
            <div class="card-header">
              <div class="table-badge">
                <span class="label">桌号</span>
                <span class="value">{{ getTableName(reservation.tableId) }}</span>
              </div>
              <span :class="['status-tag', getStatusClass(reservation.status)]">
                {{ getStatusText(reservation.status) }}
              </span>
            </div>
            
            <div class="card-body">
              <div class="info-row">
                <span class="icon">🕒</span>
                <span class="text">预订时间：{{ formatDate(reservation.reserveTime) }}</span>
              </div>
              <div class="info-row">
                <span class="icon">📝</span>
                <span class="text">提交于：{{ formatDate(reservation.createTime) }}</span>
              </div>
            </div>
            
            <div class="card-footer" v-if="reservation.status === 0">
              <button @click="cancelReservation(reservation.id)" class="btn-cancel">
                取消预订
              </button>
            </div>
          </div>
        </div>
        
        <div v-else class="empty-state">
          <div class="empty-icon">📅</div>
          <p>暂无预订记录</p>
          <p class="sub-text">快去预订您心仪的餐桌吧</p>
        </div>
      </div>
    </div>

    <!-- Toast 提示 -->
    <transition name="toast">
      <div v-if="toast.visible" class="toast-message">
        {{ toast.message }}
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive } from 'vue'
import { useUserStore } from '../../stores/userStore'
import api from '../../api'

const userStore = useUserStore()
const availableTables = ref([])
const reservations = ref([])
const timer = ref(null)
const form = ref({
  tableId: '',
  reserveTime: ''
})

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
  }, 3000)
}

const statusMap = {
  0: '待确认',
  1: '已确认',
  2: '已取消'
}

const getStatusText = (status) => statusMap[status] || '未知'

const getStatusClass = (status) => {
  const classes = {
    0: 'status-pending',
    1: 'status-confirmed',
    2: 'status-cancelled'
  }
  return classes[status] || ''
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const getTableName = (tableId) => {
  const table = availableTables.value.find(t => t.id === tableId)
  return table ? table.tableNumber : '未知'
}

const loadTables = async () => {
  try {
    const response = await api.get('/table/list')
    if (response.code === 200) {
      availableTables.value = response.data
    }
  } catch (error) {
    console.error('加载餐桌失败', error)
  }
}

const loadReservations = async () => {
  try {
    const response = await api.get(`/table/reservation/user/${userStore.user.id}`, {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.code === 200) {
      reservations.value = response.data.records
    }
  } catch (error) {
    console.error('加载预订失败', error)
  }
}

const submitReservation = async () => {
  try {
    const response = await api.post('/table/reservation/create', {
      userId: userStore.user.id,
      tableId: parseInt(form.value.tableId),
      reserveTime: form.value.reserveTime
    })
    if (response.code === 200) {
      showToast('预订成功，请等待确认 ✨')
      form.value = { tableId: '', reserveTime: '' }
      loadReservations()
    }
  } catch (error) {
    showToast('预订失败，请重试')
  }
}

const cancelReservation = async (reservationId) => {
  if (!confirm('确定要取消预订吗？')) return
  
  try {
    const response = await api.put(`/table/reservation/status/${reservationId}/2`)
    if (response.code === 200) {
      showToast('预订已取消')
      loadReservations()
    }
  } catch (error) {
    showToast('取消失败，请重试')
  }
}

onMounted(() => {
  loadTables()
  loadReservations()
  // 每5秒自动刷新预订状态
  timer.value = setInterval(() => {
    loadReservations()
  }, 5000)
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }
})
</script>

<style scoped>
.reservations-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.page-title {
  font-size: 32px;
  font-weight: 800;
  color: var(--text-dark);
  margin-bottom: 40px;
  position: relative;
  display: inline-block;
}

.page-title::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 0;
  width: 60px;
  height: 4px;
  background: var(--primary-color);
  border-radius: 2px;
}

.content-grid {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 40px;
  align-items: start;
}

/* 左侧表单卡片 */
.reservation-form-card {
  background: white;
  padding: 32px;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  position: sticky;
  top: 100px;
  border: 1px solid rgba(0,0,0,0.05);
}

.reservation-form-card h2 {
  margin: 0 0 8px;
  color: var(--text-dark);
  font-size: 24px;
}

.subtitle {
  color: var(--text-light);
  margin-bottom: 30px;
  font-size: 14px;
}

.custom-form .form-group {
  margin-bottom: 24px;
}

.custom-form label {
  display: block;
  margin-bottom: 8px;
  color: var(--text-dark);
  font-weight: 600;
  font-size: 14px;
}

.select-wrapper {
  position: relative;
}

.select-arrow {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-light);
  pointer-events: none;
  font-size: 12px;
}

.custom-form input,
.custom-form select {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-gray);
  border-radius: 12px;
  font-size: 15px;
  color: var(--text-dark);
  transition: all 0.3s ease;
  background: #f9f9f9;
}

.custom-form input:focus,
.custom-form select:focus {
  outline: none;
  border-color: var(--primary-color);
  background: white;
  box-shadow: 0 0 0 4px rgba(255, 159, 67, 0.1);
}

.custom-form select {
  appearance: none;
  cursor: pointer;
}

.btn-submit {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  color: white;
  border: none;
  border-radius: 50px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 10px;
}

.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 107, 0, 0.3);
}

/* 右侧列表 */
.section-title {
  font-size: 20px;
  color: var(--text-dark);
  margin-bottom: 24px;
  font-weight: 700;
}

.reservations-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.reservation-card {
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
  transition: all 0.3s ease;
  border: 1px solid rgba(0,0,0,0.05);
}

.reservation-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.card-header {
  padding: 16px 20px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-badge {
  display: flex;
  flex-direction: column;
}

.table-badge .label {
  font-size: 11px;
  color: var(--text-light);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.table-badge .value {
  font-size: 18px;
  font-weight: 800;
  color: var(--text-dark);
}

.status-tag {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-pending { background: #FFF3E0; color: #F57C00; }
.status-confirmed { background: #E8F5E9; color: #2E7D32; }
.status-cancelled { background: #FFEBEE; color: #C62828; }

.card-body {
  padding: 20px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  color: var(--text-light);
  font-size: 14px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.card-footer {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  text-align: right;
}

.btn-cancel {
  padding: 8px 20px;
  background: white;
  border: 1px solid #ff6b6b;
  color: #ff6b6b;
  border-radius: 20px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel:hover {
  background: #ff6b6b;
  color: white;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 0;
  background: white;
  border-radius: var(--radius-lg);
  border: 1px dashed var(--border-gray);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 16px;
  color: var(--text-dark);
  margin-bottom: 8px;
}

.sub-text {
  font-size: 14px;
  color: var(--text-light) !important;
}

/* Toast 样式 */
.toast-message {
  position: fixed;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 12px 30px;
  border-radius: 30px;
  z-index: 2000;
  backdrop-filter: blur(4px);
  box-shadow: 0 4px 20px rgba(0,0,0,0.2);
}

.toast-enter-active, .toast-leave-active {
  transition: all 0.3s ease;
}
.toast-enter-from, .toast-leave-to {
  opacity: 0;
  transform: translate(-50%, -20px);
}

@media (max-width: 850px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .reservation-form-card {
    position: static;
  }
}
</style>
