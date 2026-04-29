<template>
  <div class="app">
    <nav class="nav-bar">
      <div class="nav-brand">优惠券系统</div>
      <div class="nav-links">
        <router-link to="/" class="nav-link">优惠券列表</router-link>
        <router-link to="/my-coupons" class="nav-link">我的优惠券</router-link>
        <router-link to="/order" class="nav-link">模拟下单</router-link>
        <router-link to="/manage" class="nav-link">管理后台</router-link>
      </div>
      <div class="user-select">
        <label>当前用户：</label>
        <select v-model="currentUser" @change="changeUser">
          <option value="user1">user1 (等级1)</option>
          <option value="user2">user2 (等级2)</option>
          <option value="user3">user3 (等级3)</option>
        </select>
      </div>
    </nav>
    <main class="main-content">
      <router-view :key="routeKey" />
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const currentUser = ref(localStorage.getItem('currentUser') || 'user1')
const routeKey = ref(0)

const changeUser = () => {
  localStorage.setItem('currentUser', currentUser.value)
  routeKey.value++
}
</script>

<style>
.app {
  min-height: 100vh;
}

.nav-bar {
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.nav-brand {
  font-size: 1.25rem;
  font-weight: 600;
  margin-right: 40px;
}

.nav-links {
  display: flex;
  gap: 20px;
  flex: 1;
}

.nav-link {
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-link:hover,
.nav-link.router-link-active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.user-select {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-select label {
  font-size: 14px;
}

.user-select select {
  padding: 6px 12px;
  border-radius: 4px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  color: #333;
  cursor: pointer;
}

.main-content {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}
</style>
