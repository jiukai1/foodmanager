<template>
  <div class="order-management">
    <h1>订单管理</h1>

    <table class="orders-table">
      <thead>
        <tr>
          <th>订单ID</th>
          <th>用户ID</th>
          <th>金额</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="order in orders" :key="order.id">
          <td>{{ order.id }}</td>
          <td>{{ order.userId }}</td>
          <td>¥{{ order.totalAmount }}</td>
          <td>
            <span :class="['status-badge', getStatusClass(order.status)]">
              {{ getStatusText(order.status) }}
            </span>
          </td>
          <td>
            <button @click="viewOrder(order.id)" class="btn-view">查看</button>
            <button 
              v-if="order.status < 4"
              @click="updateOrderStatus(order.id, order.status + 1)" 
              class="btn-update"
            >
              下一步
            </button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 订单详情模态框 -->
    <div v-if="showDetail" class="modal" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <button @click="showDetail = false" class="close-btn">×</button>
        <h2>订单详情</h2>
        <div v-if="selectedOrder" class="detail-info">
          <p><strong>订单号：</strong>{{ selectedOrder.id }}</p>
          <p><strong>用户ID：</strong>{{ selectedOrder.userId }}</p>
          <p><strong>状态：</strong>{{ getStatusText(selectedOrder.status) }}</p>
          <p><strong>下单时间：</strong>{{ selectedOrder.createTime }}</p>
          <p><strong>支付时间：</strong>{{ selectedOrder.payTime || '未支付' }}</p>
          <p><strong>订单金额：</strong><span class="amount">¥{{ selectedOrder.totalAmount }}</span></p>

          <h3>订单明细</h3>
          <table class="detail-table">
            <thead>
              <tr>
                <th>菜品</th>
                <th>数量</th>
                <th>单价</th>
                <th>小计</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="detail in selectedOrder.details" :key="detail.id">
                <td>{{ detail.dishName }}</td>
                <td>{{ detail.quantity }}</td>
                <td>¥{{ detail.price }}</td>
                <td>¥{{ (detail.price * detail.quantity).toFixed(2) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import api from '../../api'

const orders = ref([])
const timer = ref(null)
const showDetail = ref(false)
const selectedOrder = ref(null)

const statusMap = {
  0: '待支付',
  1: '待制作',
  2: '制作中',
  3: '已出餐',
  4: '已完成',
  5: '已取消'
}

const getStatusText = (status) => statusMap[status] || '未知'

const getStatusClass = (status) => {
  const classes = {
    0: 'status-pending',
    1: 'status-preparing',
    2: 'status-cooking',
    3: 'status-ready',
    4: 'status-completed',
    5: 'status-cancelled'
  }
  return classes[status] || ''
}

const loadOrders = async () => {
  try {
    const response = await api.get('/order/page', {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.code === 200) {
      orders.value = response.data.records
    }
  } catch (error) {
    console.error('加载订单失败', error)
  }
}

const viewOrder = async (orderId) => {
  try {
    const response = await api.get(`/order/${orderId}`)
    if (response.code === 200) {
      selectedOrder.value = response.data
      showDetail.value = true
    }
  } catch (error) {
    alert('加载订单详情失败')
  }
}

const updateOrderStatus = async (orderId, newStatus) => {
  try {
    const response = await api.put(`/order/status/${orderId}/${newStatus}`)
    if (response.code === 200) {
      alert('订单状态已更新')
      loadOrders()
    }
  } catch (error) {
    alert('更新失败')
  }
}

onMounted(() => {
  loadOrders()
  // 每5秒自动刷新订单列表
  timer.value = setInterval(() => {
    loadOrders()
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
.order-management {
  padding: 20px;
}

.order-management h1 {
  color: #333;
  margin-bottom: 20px;
}

.orders-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.orders-table th,
.orders-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.orders-table th {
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

.status-preparing,
.status-cooking {
  background-color: #cfe2ff;
  color: #084298;
}

.status-ready,
.status-completed {
  background-color: #d1e7dd;
  color: #0f5132;
}

.status-cancelled {
  background-color: #f8d7da;
  color: #842029;
}

.btn-view,
.btn-update {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
}

.btn-view {
  background-color: #667eea;
  color: white;
}

.btn-view:hover {
  background-color: #764ba2;
}

.btn-update {
  background-color: #28a745;
  color: white;
}

.btn-update:hover {
  background-color: #218838;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  padding: 30px;
  border-radius: 8px;
  max-width: 600px;
  width: 90%;
  max-height: 80vh;
  overflow-y: auto;
  position: relative;
}

.close-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  background: none;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #999;
}

.modal-content h2 {
  margin-bottom: 20px;
  color: #333;
}

.detail-info p {
  margin-bottom: 10px;
  color: #666;
}

.amount {
  color: #667eea;
  font-weight: bold;
  font-size: 18px;
}

.detail-info h3 {
  margin: 20px 0 10px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.detail-table {
  width: 100%;
  border-collapse: collapse;
  margin: 15px 0;
}

.detail-table th,
.detail-table td {
  padding: 10px;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

.detail-table th {
  background-color: #f5f5f5;
  font-weight: 600;
}
</style>
