<template>
  <div class="table-management">
    <h1>餐桌管理</h1>
    
    <button @click="showAddForm = true" class="btn-add">+ 新增餐桌</button>

    <table class="tables-table">
      <thead>
        <tr>
          <th>餐桌号</th>
          <th>容纳人数</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="table in tables" :key="table.id">
          <td>{{ table.tableNumber }}</td>
          <td>{{ table.capacity }}人</td>
          <td>
            <span :class="['status-badge', getStatusClass(table.status)]">
              {{ getStatusText(table.status) }}
            </span>
          </td>
          <td>
            <button 
              v-if="table.status !== 0"
              @click="resetTableStatus(table)" 
              class="btn-reset"
              title="设为空闲"
            >
              清台
            </button>
            <button @click="deleteTable(table.id)" class="btn-delete">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="showAddForm" class="modal">
      <div class="modal-content">
        <button @click="showAddForm = false" class="close-btn">×</button>
        <h2>新增餐桌</h2>
        <form @submit.prevent="saveTable">
          <div class="form-group">
            <label>餐桌号</label>
            <input v-model="form.tableNumber" type="text" required>
          </div>
          <div class="form-group">
            <label>容纳人数</label>
            <input v-model.number="form.capacity" type="number" required>
          </div>
          <button type="submit" class="btn-submit">保存</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import api from '../../api'

const tables = ref([])
const showAddForm = ref(false)
const form = ref({
  tableNumber: '',
  capacity: 2
})
let timer = null

const statusMap = {
  0: '空闲',
  1: '占用',
  2: '预订'
}

const getStatusText = (status) => statusMap[status] || '未知'

const getStatusClass = (status) => {
  const classes = {
    0: 'status-available',
    1: 'status-occupied',
    2: 'status-reserved'
  }
  return classes[status] || ''
}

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

const saveTable = async () => {
  try {
    const response = await api.post('/table', form.value)
    if (response.code === 200) {
      // alert('保存成功')
      showAddForm.value = false
      form.value = { tableNumber: '', capacity: 2 }
      loadTables()
    }
  } catch (error) {
    alert('保存失败')
  }
}

const resetTableStatus = async (table) => {
  if (!confirm(`确定要将餐桌 ${table.tableNumber} 设为空闲吗？`)) return
  
  try {
    // 尝试直接更新餐桌信息，将状态设为0
    // 注意：如果后端有专门的状态接口，请替换此处 URL，例如 /table/status/{id}/0
    const data = { ...table, status: 0 }
    const response = await api.put('/table', data)
    
    if (response.code === 200) {
      // alert('操作成功')
      loadTables()
    }
  } catch (error) {
    console.error(error)
    alert('操作失败')
  }
}

const deleteTable = async (tableId) => {
  if (!confirm('确定要删除此餐桌吗？')) return

  try {
    const response = await api.delete(`/table/${tableId}`)
    if (response.code === 200) {
      alert('删除成功')
      loadTables()
    }
  } catch (error) {
    alert('删除失败')
  }
}

onMounted(() => {
  loadTables()
  // 每5秒自动刷新餐桌状态
  timer = setInterval(loadTables, 5000)
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped>
.table-management {
  padding: 20px;
}

.table-management h1 {
  color: #333;
  margin-bottom: 20px;
}

.btn-add {
  padding: 10px 20px;
  background-color: var(--primary-color);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  margin-bottom: 20px;
  transition: all 0.3s;
}

.btn-add:hover {
  background-color: var(--primary-dark);
}

.tables-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.tables-table th,
.tables-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.tables-table th {
  background-color: #f9fafb;
  font-weight: 600;
  color: #333;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-available {
  background-color: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-occupied {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.status-reserved {
  background-color: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.btn-delete, .btn-reset {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s;
  margin-right: 8px;
}

.btn-reset {
  background-color: var(--warning-color);
  color: white;
}

.btn-reset:hover {
  background-color: #fb8c00;
}

.btn-delete {
  background-color: #ef4444;
  color: white;
}

.btn-delete:hover {
  background-color: #dc2626;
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
  max-width: 400px;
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

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
}

.form-group input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.btn-submit {
  width: 100%;
  padding: 12px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
}

.btn-submit:hover {
  background-color: #764ba2;
}
</style>
