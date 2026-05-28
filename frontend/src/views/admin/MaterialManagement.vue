<template>
  <div class="material-management">
    <h1>库存管理</h1>
    
    <button @click="showAddForm = true" class="btn-add">+ 新增原料</button>

    <table class="materials-table">
      <thead>
        <tr>
          <th>原料名称</th>
          <th>单位</th>
          <th>库存量</th>
          <th>过期日期</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="material in materials" :key="material.id" :class="{ warning: isExpiringSoon(material.expireDate) }">
          <td>{{ material.name }}</td>
          <td>{{ material.unit }}</td>
          <td>
            <input 
              type="number" 
              v-model.number="material.quantity" 
              @change="updateMaterial(material)"
              class="quantity-input"
            >
          </td>
          <td>{{ material.expireDate }}</td>
          <td>
            <span v-if="isExpiringSoon(material.expireDate)" class="status-warning">即将过期</span>
            <span v-else class="status-normal">正常</span>
          </td>
          <td>
            <button @click="deleteMaterial(material.id)" class="btn-delete">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="showAddForm" class="modal">
      <div class="modal-content">
        <button @click="showAddForm = false" class="close-btn">×</button>
        <h2>新增原料</h2>
        <form @submit.prevent="saveMaterial">
          <div class="form-group">
            <label>原料名称</label>
            <input v-model="form.name" type="text" required>
          </div>
          <div class="form-group">
            <label>单位</label>
            <input v-model="form.unit" type="text" required>
          </div>
          <div class="form-group">
            <label>库存量</label>
            <input v-model.number="form.quantity" type="number" step="0.01" required>
          </div>
          <div class="form-group">
            <label>过期日期</label>
            <input v-model="form.expireDate" type="date" required>
          </div>
          <button type="submit" class="btn-submit">保存</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const materials = ref([])
const showAddForm = ref(false)
const form = ref({
  name: '',
  unit: '',
  quantity: 0,
  expireDate: ''
})

const isExpiringSoon = (expireDate) => {
  if (!expireDate) return false
  const today = new Date()
  const expire = new Date(expireDate)
  const daysLeft = Math.floor((expire - today) / (1000 * 60 * 60 * 24))
  return daysLeft <= 7 && daysLeft >= 0
}

const loadMaterials = async () => {
  try {
    const response = await api.get('/material/page', {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.code === 200) {
      materials.value = response.data.records
    }
  } catch (error) {
    console.error('加载原料失败', error)
  }
}

const saveMaterial = async () => {
  try {
    const response = await api.post('/material', form.value)
    if (response.code === 200) {
      alert('保存成功')
      showAddForm.value = false
      form.value = { name: '', unit: '', quantity: 0, expireDate: '' }
      loadMaterials()
    }
  } catch (error) {
    alert('保存失败')
  }
}

const updateMaterial = async (material) => {
  try {
    const response = await api.put('/material', material)
    if (response.code === 200) {
      alert('更新成功')
    }
  } catch (error) {
    alert('更新失败')
  }
}

const deleteMaterial = async (materialId) => {
  if (!confirm('确定要删除此原料吗？')) return

  try {
    const response = await api.delete(`/material/${materialId}`)
    if (response.code === 200) {
      alert('删除成功')
      loadMaterials()
    }
  } catch (error) {
    alert('删除失败')
  }
}

onMounted(() => {
  loadMaterials()
})
</script>

<style scoped>
.material-management {
  padding: 20px;
}

.material-management h1 {
  color: #333;
  margin-bottom: 20px;
}

.btn-add {
  padding: 10px 20px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  margin-bottom: 20px;
}

.btn-add:hover {
  background-color: #764ba2;
}

.materials-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.materials-table th,
.materials-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.materials-table th {
  background-color: #f5f5f5;
  font-weight: 600;
}

.materials-table tr.warning {
  background-color: #fff3cd;
}

.quantity-input {
  width: 80px;
  padding: 6px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.status-warning {
  color: #ff6b6b;
  font-weight: 600;
}

.status-normal {
  color: #28a745;
  font-weight: 600;
}

.btn-delete {
  padding: 6px 12px;
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.btn-delete:hover {
  background-color: #ff5252;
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
