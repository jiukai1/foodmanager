<template>
  <div class="dish-management">
    <h1>菜品管理</h1>
    
    <div class="toolbar">
      <button @click="showAddForm = true" class="btn-add">+ 新增菜品</button>
      <div class="category-filter">
        <select v-model="selectedCategory" @change="loadDishes">
          <option value="">全部分类</option>
          <option v-for="cat in categories" :key="cat.id" :value="cat.id">
            {{ cat.name }}
          </option>
        </select>
      </div>
    </div>

    <table class="dishes-table">
      <thead>
        <tr>
          <th width="80">图片</th>
          <th>菜品名称</th>
          <th>分类</th>
          <th>价格</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="dish in dishes" :key="dish.id">
          <td>
            <div class="img-wrapper">
              <img 
                v-if="dish.image" 
                :key="dish.image" 
                :src="getImageUrl(dish.image)" 
                class="dish-thumb" 
                alt="菜品图片" 
                @error="handleImageError"
              >
              <div class="no-image-text" v-else>无图</div>
            </div>
          </td>
          <td>{{ dish.name }}</td>
          <td>{{ dish.categoryName }}</td>
          <td>¥{{ dish.price }}</td>
          <td>
            <button 
              @click="toggleDishStatus(dish.id, dish.status)"
              :class="['status-btn', dish.status === 1 ? 'active' : 'inactive']"
            >
              {{ dish.status === 1 ? '在售' : '停售' }}
            </button>
          </td>
          <td>
            <button @click="editDish(dish)" class="btn-edit">编辑</button>
            <button @click="deleteDish(dish.id)" class="btn-delete">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增/编辑表单 -->
    <div v-if="showAddForm" class="modal">
      <div class="modal-content">
        <button @click="showAddForm = false" class="close-btn">×</button>
        <h2>{{ editingDish ? '编辑菜品' : '新增菜品' }}</h2>
        <form @submit.prevent="saveDish">
          <div class="form-group">
            <label>菜品名称</label>
            <input v-model="form.name" type="text" required>
          </div>
          <div class="form-group">
            <label>分类</label>
            <select v-model="form.categoryId" required>
              <option value="">请选择分类</option>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                {{ cat.name }}
              </option>
            </select>
          </div>
          <div class="form-group">
            <label>价格</label>
            <input v-model.number="form.price" type="number" step="0.01" required>
          </div>
          <div class="form-group">
            <label>描述</label>
            <textarea v-model="form.description"></textarea>
          </div>
          <div class="form-group">
            <label>图片</label>
            <input type="file" @change="handleImageUpload" accept="image/*">
            <div v-if="form.image" class="image-preview">
              <img 
                :key="form.image" 
                :src="getImageUrl(form.image)" 
                alt="预览" 
                @error="handleImageError"
              >
            </div>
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

const dishes = ref([])
const categories = ref([])
const selectedCategory = ref('')
const showAddForm = ref(false)
const editingDish = ref(null)
const form = ref({
  name: '',
  categoryId: '',
  price: 0,
  description: '',
  image: ''
})

const loadCategories = async () => {
  try {
    const response = await api.get('/dish/category/list')
    if (response.code === 200) {
      categories.value = response.data
    }
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const loadDishes = async () => {
  try {
    const response = await api.get('/dish/page', {
      params: {
        pageNum: 1,
        pageSize: 100,
        categoryId: selectedCategory.value || null
      }
    })
    if (response.code === 200) {
      dishes.value = response.data.records
    }
  } catch (error) {
    console.error('加载菜品失败', error)
  }
}

// 获取完整的图片URL
const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  // 假设后端运行在 localhost:8080，如果您的后端端口不同，请修改这里
  return `http://localhost:8080${url}`
}

const handleImageUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await api.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (response.code === 200) {
      form.value.image = response.data
      console.log('图片上传成功，URL:', response.data)
    }
  } catch (error) {
    console.error('图片上传失败', error)
    alert('图片上传失败')
  }
}

const handleImageError = (e) => {
  // 使用一个透明像素或默认图标，或者直接隐藏图片显示文字
  e.target.style.display = 'none'
  e.target.parentNode.classList.add('load-error')
}

const editDish = (dish) => {
  editingDish.value = dish
  form.value = { ...dish }
  showAddForm.value = true
}

const saveDish = async () => {
  try {
    const url = editingDish.value ? '/dish' : '/dish'
    const method = editingDish.value ? 'put' : 'post'
    const data = {
      ...form.value,
      categoryId: parseInt(form.value.categoryId)
    }
    if (editingDish.value) {
      data.id = editingDish.value.id
    }

    const response = method === 'post' 
      ? await api.post(url, data)
      : await api.put(url, data)

    if (response.code === 200) {
      // alert('保存成功')
      showAddForm.value = false
      editingDish.value = null
      form.value = { name: '', categoryId: '', price: 0, description: '', image: '' }
      
      // 修复：保存后重置分类筛选，防止因筛选导致看不到新菜品
      selectedCategory.value = ''
      
      loadDishes()
    }
  } catch (error) {
    console.error(error)
    alert('保存失败')
  }
}

const toggleDishStatus = async (dishId, currentStatus) => {
  try {
    const newStatus = currentStatus === 1 ? 0 : 1
    const response = await api.put(`/dish/status/${dishId}/${newStatus}`)
    if (response.code === 200) {
      loadDishes()
    }
  } catch (error) {
    alert('状态更新失败')
  }
}

const deleteDish = async (dishId) => {
  if (!confirm('确定要删除此菜品吗？')) return

  try {
    const response = await api.delete(`/dish/${dishId}`)
    if (response.code === 200) {
      alert('删除成功')
      loadDishes()
    }
  } catch (error) {
    alert('删除失败')
  }
}

onMounted(() => {
  loadCategories()
  loadDishes()
})
</script>

<style scoped>
.dish-management {
  padding: 20px;
}

.dish-management h1 {
  color: #333;
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  gap: 15px;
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
  transition: all 0.3s;
}

.btn-add:hover {
  background-color: var(--primary-dark);
}

.category-filter select {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.dishes-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.dishes-table th,
.dishes-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
  vertical-align: middle;
}

.dish-thumb {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #eee;
}

.no-image-text {
  width: 50px;
  height: 50px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
  border-radius: 4px;
}

.img-wrapper {
  width: 50px;
  height: 50px;
}

.img-wrapper.load-error::after {
  content: '加载失败';
  display: flex;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 10px;
  border-radius: 4px;
}

.dishes-table th {
  background-color: #f9fafb;
  font-weight: 600;
  color: #333;
}

.status-btn {
  padding: 4px 12px;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
}

.status-btn.active {
  background-color: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-btn.inactive {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-edit,
.btn-delete {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
  transition: all 0.3s;
}

.btn-edit {
  background-color: var(--primary-color);
  color: white;
}

.btn-edit:hover {
  background-color: var(--primary-dark);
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
  max-width: 500px;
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

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #333;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-group textarea {
  resize: vertical;
  min-height: 100px;
}

.image-preview {
  margin-top: 10px;
  width: 100px;
  height: 100px;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.btn-submit {
  width: 100%;
  padding: 12px;
  background-color: var(--primary-color);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-submit:hover {
  background-color: var(--primary-dark);
}
</style>
