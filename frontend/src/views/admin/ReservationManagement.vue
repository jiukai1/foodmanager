<template>
  <div class="reservation-management">
    <h1>预订管理</h1>

    <table class="reservations-table">
      <thead>
        <tr>
          <th>预订ID</th>
          <th>用户ID</th>
          <th>餐桌</th>
          <th>预订时间</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="reservation in reservations" :key="reservation.id">
          <td>{{ reservation.id }}</td>
          <td>{{ reservation.userId }}</td>
          <td>{{ reservation.tableId }}</td>
          <td>{{ formatDate(reservation.reserveTime) }}</td>
          <td>
            <span :class="['status-badge', getStatusClass(reservation.status)]">
              {{ getStatusText(reservation.status) }}
            </span>
          </td>
          <td>
            <button 
              v-if="reservation.status === 0"
              @click="confirmReservation(reservation.id)" 
              class="btn-confirm"
            >
              确认
            </button>
            <button 
              v-if="reservation.status !== 2"
              @click="cancelReservation(reservation.id)" 
              class="btn-cancel"
            >
              取消
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const reservations = ref([])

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

const loadReservations = async () => {
  try {
    const response = await api.get('/table/reservation/page', {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.code === 200) {
      reservations.value = response.data.records
    }
  } catch (error) {
    console.error('加载预订失败', error)
  }
}

const confirmReservation = async (reservationId) => {
  try {
    const response = await api.put(`/table/reservation/status/${reservationId}/1`)
    if (response.code === 200) {
      alert('预订已确认')
      loadReservations()
    }
  } catch (error) {
    alert('操作失败')
  }
}

const cancelReservation = async (reservationId) => {
  if (!confirm('确定要取消此预订吗？')) return

  try {
    const response = await api.put(`/table/reservation/status/${reservationId}/2`)
    if (response.code === 200) {
      alert('预订已取消')
      loadReservations()
    }
  } catch (error) {
    alert('操作失败')
  }
}

onMounted(() => {
  loadReservations()
})
</script>

<style scoped>
.reservation-management {
  padding: 20px;
}

.reservation-management h1 {
  color: #333;
  margin-bottom: 20px;
}

.reservations-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.reservations-table th,
.reservations-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.reservations-table th {
  background-color: #f5f5f5;
  font-weight: 600;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-pending {
  background-color: #fff3cd;
  color: #856404;
}

.status-confirmed {
  background-color: #d1e7dd;
  color: #0f5132;
}

.status-cancelled {
  background-color: #f8d7da;
  color: #842029;
}

.btn-confirm,
.btn-cancel {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
}

.btn-confirm {
  background-color: #667eea;
  color: white;
}

.btn-confirm:hover {
  background-color: #764ba2;
}

.btn-cancel {
  background-color: #ff6b6b;
  color: white;
}

.btn-cancel:hover {
  background-color: #ff5252;
}
</style>
