<template>
  <div id="app">
    <router-view></router-view>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './stores/userStore'

const userStore = useUserStore()

onMounted(() => {
  userStore.loadFromStorage()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

:root {
  --primary-color: #AF7932;
  --primary-dark: #8B6128;
  --primary-light: #D4A35E;
  --secondary-color: #D4A35E;
  --success-color: #81C784;
  --warning-color: #FFB74D;
  --danger-color: #E57373;
  --info-color: #64B5F6;
  --light-gray: #FAFAFA;
  --border-gray: #EEEEEE;
  --text-dark: #424242;
  --text-light: #9E9E9E;
  --bg-light: #F5F0E8;
  --white: #ffffff;
  
  --shadow-sm: 0 2px 8px rgba(255, 159, 67, 0.1);
  --shadow-md: 0 4px 12px rgba(255, 159, 67, 0.15);
  --shadow-lg: 0 8px 24px rgba(255, 159, 67, 0.2);
  --radius-sm: 4px;
  --radius-md: 8px;
  --radius-lg: 12px;
}

html, body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: var(--light-gray);
  color: var(--text-dark);
  line-height: 1.6;
  margin: 0;
  padding: 0;
}

#app {
  min-height: 100vh;
}

/* 登录和注册页面全屏背景 */
body:has(.login-page),
body:has(.register-page) {
  background-color: transparent;
  margin: 0;
  padding: 0;
}

body:has(.login-page) #app,
body:has(.register-page) #app {
  background-color: transparent;
}

/* 全局按钮样式 */
button {
  font-family: inherit;
  cursor: pointer;
  transition: all 0.3s ease;
}

/* 全局输入框样式 */
input, select, textarea {
  font-family: inherit;
  font-size: 14px;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: var(--light-gray);
}

::-webkit-scrollbar-thumb {
  background: #cbd5e0;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a0aec0;
}
</style>
