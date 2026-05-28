<template>
  <div class="profile-container">
    <h1>个人中心</h1>
    
    <div class="profile-card">
      <div class="profile-header">
        <div class="avatar">
          <img v-if="user.avatar" :src="user.avatar" :alt="user.nickname">
          <div v-else class="avatar-placeholder">{{ user.nickname?.charAt(0) || 'U' }}</div>
        </div>
        <div class="user-info">
          <h2>{{ user.nickname }}</h2>
          <p>{{ user.username }}</p>
        </div>
      </div>

      <form @submit.prevent="updateProfile" class="profile-form">
        <div class="form-group">
          <label>昵称</label>
          <input v-model="form.nickname" type="text" required>
        </div>
        <div class="form-group">
          <label>电话</label>
          <input v-model="form.phone" type="tel" required>
        </div>
        <div class="form-group">
          <label>新密码（不修改可留空）</label>
          <input v-model="form.newPassword" type="password">
        </div>
        <div class="form-group">
          <label>头像</label>
          <input type="file" @change="handleAvatarUpload" accept="image/*">
        </div>
        <button type="submit" class="btn-save">保存修改</button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/userStore'
import api from '../../api'

const userStore = useUserStore()
const user = ref(userStore.user || {})
const form = ref({
  nickname: user.value.nickname || '',
  phone: user.value.phone || '',
  newPassword: ''
})

const handleAvatarUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await api.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (response.code === 200) {
      form.value.avatar = response.data
      alert('头像上传成功')
    }
  } catch (error) {
    alert('头像上传失败')
  }
}

const updateProfile = async () => {
  try {
    const updateData = {
      id: user.value.id,
      nickname: form.value.nickname,
      phone: form.value.phone,
      avatar: form.value.avatar || user.value.avatar
    }
    
    if (form.value.newPassword) {
      updateData.password = form.value.newPassword
    }

    const response = await api.put('/user/update', updateData)
    if (response.code === 200) {
      user.value = { ...user.value, ...updateData }
      userStore.setUser(user.value)
      alert('个人信息更新成功')
    }
  } catch (error) {
    alert('更新失败，请重试')
  }
}

onMounted(() => {
  form.value = {
    nickname: user.value.nickname || '',
    phone: user.value.phone || '',
    newPassword: '',
    avatar: user.value.avatar || ''
  }
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-container h1 {
  color: #333;
  margin-bottom: 30px;
}

.profile-card {
  background: white;
  border-radius: 8px;
  padding: 30px;
  max-width: 600px;
}

.profile-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 20px;
  background-color: #f0f0f0;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 32px;
  font-weight: bold;
}

.user-info h2 {
  color: #333;
  margin-bottom: 5px;
}

.user-info p {
  color: #999;
  font-size: 14px;
}

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  margin-bottom: 8px;
  font-weight: 600;
  color: #333;
}

.form-group input {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.btn-save {
  padding: 12px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.btn-save:hover {
  background-color: #764ba2;
}
</style>
