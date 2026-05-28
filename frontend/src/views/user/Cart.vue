<template>
  <div class="cart-container">
    <h1>购物车</h1>
    
    <div v-if="cartStore.items.length > 0" class="cart-content">
      <table class="cart-table">
        <thead>
          <tr>
            <th>菜品</th>
            <th>单价</th>
            <th>数量</th>
            <th>小计</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in cartStore.items" :key="item.dishId">
            <td>{{ item.name }}</td>
            <td>¥{{ item.price }}</td>
            <td>
              <input 
                type="number" 
                v-model.number="item.quantity" 
                min="1"
                @change="updateQuantity(item)"
                class="quantity-input"
              >
            </td>
            <td>¥{{ (item.price * item.quantity).toFixed(2) }}</td>
            <td>
              <button @click="removeItem(item.dishId)" class="btn-remove">删除</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="cart-summary">
        <div class="summary-item">
          <span>商品总数：</span>
          <span>{{ totalItems }}</span>
        </div>
        <div class="summary-item">
          <span>合计：</span>
          <span class="total-price">¥{{ cartStore.getTotalPrice().toFixed(2) }}</span>
        </div>
      </div>

      <div class="checkout-section">
        <div class="form-group">
          <label>选择餐桌</label>
          <select v-model="selectedTableId" required>
            <option value="">请选择餐桌</option>
            <option v-for="table in tables" :key="table.id" :value="table.id"
              :disabled="table.status !== 0 && table.id != selectedTableId">
              {{ table.tableNumber }} ({{ table.capacity }}人)
              {{ table.status !== 0 && table.id != selectedTableId ? '[已占用]' : '' }}
            </option>
          </select>
        </div>
        <button @click="handleCheckout" class="btn-checkout">结算</button>
        <button @click="handleClear" class="btn-clear">清空购物车</button>
      </div>
    </div>

    <div v-else class="empty-cart">
      <p>购物车为空</p>
      <router-link to="/user/menu" class="btn-continue">继续购物</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/userStore'
import { useCartStore } from '../../stores/cartStore'
import api from '../../api'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const tables = ref([])
const selectedTableId = ref('')

const totalItems = computed(() => {
  return cartStore.items.reduce((sum, item) => sum + item.quantity, 0)
})

const loadTables = async () => {
  try {
    const response = await api.get('/table/list')
    if (response.code === 200) {
      tables.value = response.data
    }
  } catch (error) {
    console.error('加载餐桌失败', error)
  }
}

const loadDiningInfo = () => {
  const savedInfo = sessionStorage.getItem('dining_info')
  if (savedInfo) {
    try {
      const info = JSON.parse(savedInfo)
      if (info.tableId) {
        selectedTableId.value = info.tableId
      }
    } catch (e) {
      console.error('读取用餐信息失败', e)
    }
  }
}

watch(selectedTableId, async (newVal) => {
  if (!newVal) return
  try {
    console.log('selectedTableId changed:', newVal, typeof newVal)
    console.log('tables:', tables.value.map(t => ({ id: t.id, type: typeof t.id })))
    const table = tables.value.find(t => t.id == newVal)
    console.log('matched table:', table)
    if (table) {
      const res = await api.put('/table', { ...table, status: 1 })
      console.log('update result:', res)
      table.status = 1
    } else {
      console.error('未找到匹配餐桌')
    }
  } catch (error) {
    console.error('更新餐桌状态失败', error)
  }
})

const updateQuantity = (item) => {
  if (item.quantity < 1) {
    item.quantity = 1
  }
}

const removeItem = (dishId) => {
  cartStore.removeItem(dishId)
}

const handleClear = () => {
  if (confirm('确定要清空购物车吗？')) {
    cartStore.clearCart()
  }
}

const handleCheckout = async () => {
  if (cartStore.items.length === 0) {
    alert('购物车为空，请先添加菜品')
    return
  }

  if (!selectedTableId.value) {
    alert('请选择餐桌')
    return
  }

  try {
    for (const item of cartStore.items) {
      await api.post('/order/cart/add', {
        userId: userStore.user.id,
        dishId: item.dishId,
        quantity: item.quantity
      })
    }

    const response = await api.post('/order/submit', {
      userId: userStore.user.id,
      tableId: selectedTableId.value
    })
    
    if (response.code === 200) {
      alert('订单已生成，请前往支付')
      cartStore.clearCart()
      router.push('/user/orders')
    }
  } catch (error) {
    console.error('下单失败', error)
    alert('下单失败，请重试')
  }
}

onMounted(async () => {
  await loadTables()
  loadDiningInfo()
})
</script>

<style scoped>
.cart-container {
  padding: 24px;
  background: white;
  border-radius: var(--radius-lg);
}

.cart-container h1 {
  color: var(--text-dark);
  margin-bottom: 24px;
  font-size: 24px;
  font-weight: 700;
}

.cart-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 24px;
}

.cart-table th,
.cart-table td {
  padding: 14px;
  text-align: left;
  border-bottom: 1px solid var(--border-gray);
}

.cart-table th {
  background-color: var(--light-gray);
  font-weight: 600;
  color: var(--text-dark);
  font-size: 14px;
}

.cart-table td {
  color: var(--text-dark);
  font-size: 14px;
}

.quantity-input {
  width: 70px;
  padding: 8px;
  border: 1px solid var(--border-gray);
  border-radius: var(--radius-md);
  font-size: 14px;
  transition: all 0.3s ease;
}

.quantity-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.btn-remove {
  padding: 6px 12px;
  background-color: #dc3545;
  color: white;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-remove:hover {
  background-color: #c82333;
  box-shadow: 0 2px 8px rgba(220, 53, 69, 0.2);
}

.cart-summary {
  background: linear-gradient(135deg, var(--light-gray) 0%, #ffffff 100%);
  padding: 20px;
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
  border: 1px solid var(--border-gray);
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 15px;
  color: var(--text-dark);
}

.summary-item:last-child {
  margin-bottom: 0;
  border-top: 1px solid var(--border-gray);
  padding-top: 12px;
}

.total-price {
  color: var(--primary-color);
  font-size: 28px;
  font-weight: 700;
}

.checkout-section {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.form-group {
  flex: 1;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: var(--text-dark);
  font-size: 14px;
}

.form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--border-gray);
  border-radius: var(--radius-md);
  font-size: 14px;
  background-color: white;
  color: var(--text-dark);
  transition: all 0.3s ease;
  cursor: pointer;
}

.form-group select:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.btn-checkout,
.btn-clear {
  padding: 10px 20px;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-weight: 600;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-checkout {
  background-color: var(--primary-color);
  color: white;
}

.btn-checkout:hover {
  background-color: var(--primary-dark);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-clear {
  background-color: var(--border-gray);
  color: var(--text-dark);
}

.btn-clear:hover {
  background-color: #ddd;
}

.empty-cart {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-light);
}

.empty-cart p {
  font-size: 16px;
  margin-bottom: 20px;
}

.btn-continue {
  display: inline-block;
  padding: 10px 24px;
  background-color: var(--primary-color);
  color: white;
  text-decoration: none;
  border-radius: var(--radius-md);
  font-weight: 600;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-continue:hover {
  background-color: var(--primary-dark);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}
</style>
