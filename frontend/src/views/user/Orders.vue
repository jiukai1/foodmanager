<template>
  <div class="orders-container">
    <h1>我的订单</h1>
    
    <div v-if="orders.length > 0" class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-id">订单号：{{ order.id }}</span>
          <span :class="['order-status', getStatusClass(order.status)]">
            {{ getStatusText(order.status) }}
          </span>
        </div>
        <div class="order-body">
          <p><strong>下单时间：</strong>{{ order.createTime }}</p>
          <p><strong>订单金额：</strong><span class="amount">¥{{ order.totalAmount }}</span></p>
        </div>
        <div class="order-footer">
          <button @click="viewDetail(order.id)" class="btn-detail">查看详情</button>
          <button 
            v-if="order.status === 0" 
            @click="payOrder(order.id)" 
            class="btn-pay"
          >
            支付
          </button>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <p>暂无订单</p>
      <router-link to="/user/menu" class="btn-shop">去购物</router-link>
    </div>

    <!-- 订单详情模态框 -->
    <div v-if="showDetail" class="modal">
      <div class="modal-content">
        <button @click="showDetail = false" class="close-btn">×</button>
        <h2>订单详情</h2>
        <div v-if="selectedOrder" class="detail-info">
          <p><strong>订单号：</strong>{{ selectedOrder.id }}</p>
          <p><strong>状态：</strong>{{ getStatusText(selectedOrder.status) }}</p>
          <p><strong>下单时间：</strong>{{ selectedOrder.createTime }}</p>
          <p><strong>支付时间：</strong>{{ selectedOrder.payTime || '未支付' }}</p>
          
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
          <p class="total"><strong>合计：</strong>¥{{ selectedOrder.totalAmount }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../../stores/userStore'
import api from '../../api'

const userStore = useUserStore()
const orders = ref([])
const showDetail = ref(false)
const selectedOrder = ref(null)
const timer = ref(null)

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
    const response = await api.get(`/order/user/${userStore.user.id}`, {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.code === 200) {
      orders.value = response.data.records
    }
  } catch (error) {
    console.error('加载订单失败', error)
  }
}

const viewDetail = async (orderId) => {
  try {
    const response = await api.get(`/order/${orderId}`)
    if (response.code === 200) {
      selectedOrder.value = response.data
      showDetail.value = true
    }
  } catch (error) {
    console.error('加载订单详情失败', error)
  }
}

const payOrder = async (orderId) => {
  try {
    const response = await api.post(`/order/pay/${orderId}`)
    if (response.code === 200) {
      alert('支付成功')
      loadOrders()
    }
  } catch (error) {
    alert('支付失败')
  }
}

onMounted(() => {
  loadOrders()
  // 每5秒自动刷新订单状态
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
.orders-container {
  padding: 20px;
}

.orders-container h1 {
  color: #333;
  margin-bottom: 20px;
}

.orders-list {
  display: grid;
  gap: 15px;
}

.order-card {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  transition: box-shadow 0.3s;
}

.order-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}

.order-id {
  font-weight: 600;
  color: #333;
}

.order-status {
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

.status-ready {
  background-color: #d1e7dd;
  color: #0f5132;
}

.status-completed {
  background-color: #d1e7dd;
  color: #0f5132;
}

.status-cancelled {
  background-color: #f8d7da;
  color: #842029;
}

.order-body {
  padding: 15px;
}

.order-body p {
  margin-bottom: 8px;
  color: #666;
}

.amount {
  color: #667eea;
  font-weight: bold;
  font-size: 18px;
}

.order-footer {
  display: flex;
  gap: 10px;
  padding: 15px;
  border-top: 1px solid #eee;
}

.btn-detail,
.btn-pay {
  flex: 1;
  padding: 8px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background-color 0.3s;
}

.btn-detail {
  background-color: #e9ecef;
  color: #333;
}

.btn-detail:hover {
  background-color: #dee2e6;
}

.btn-pay {
  background-color: #667eea;
  color: white;
}

.btn-pay:hover {
  background-color: #764ba2;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #999;
}

.btn-shop {
  display: inline-block;
  margin-top: 20px;
  padding: 10px 20px;
  background-color: #667eea;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-weight: 600;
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

.detail-info {
  margin-bottom: 20px;
}

.detail-info p {
  margin-bottom: 10px;
  color: #666;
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

.total {
  text-align: right;
  font-size: 18px;
  color: #667eea;
  font-weight: bold;
}
</style>
