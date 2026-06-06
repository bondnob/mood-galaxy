<template>
  <nav class="navbar glass-card">
    <div class="nav-brand" @click="router.push('/')">
      <span class="brand-icon">&#x1F30C;</span>
      <span class="brand-text">情绪星系</span>
    </div>
    <div class="nav-links">
      <router-link to="/" class="nav-link" :class="{ active: route.path === '/' }">
        <el-icon><Star /></el-icon>
        <span>星系</span>
      </router-link>
      <router-link to="/record" class="nav-link" :class="{ active: route.path === '/record' }">
        <el-icon><Plus /></el-icon>
        <span>记录</span>
      </router-link>
      <router-link to="/timeline" class="nav-link" :class="{ active: route.path === '/timeline' }">
        <el-icon><Clock /></el-icon>
        <span>时间线</span>
      </router-link>
      <router-link to="/statistics" class="nav-link" :class="{ active: route.path === '/statistics' }">
        <el-icon><DataLine /></el-icon>
        <span>统计</span>
      </router-link>
      <router-link to="/explore" class="nav-link" :class="{ active: route.path === '/explore' }">
        <el-icon><Compass /></el-icon>
        <span>探索</span>
      </router-link>
    </div>
    <div class="nav-user" @click="router.push('/profile')">
      <el-avatar :size="32" class="user-avatar">
        {{ userStore.userInfo?.nickname?.[0] || '?' }}
      </el-avatar>
      <span class="user-name">{{ userStore.userInfo?.nickname }}</span>
    </div>
  </nav>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  z-index: 1000;
  border-radius: 0;
  border-top: none;
  border-left: none;
  border-right: none;
  background: rgba(10, 14, 39, 0.85);
  backdrop-filter: blur(30px);
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.brand-icon {
  font-size: 28px;
}

.brand-text {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, var(--star-gold), var(--nebula-pink));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-links {
  display: flex;
  gap: 8px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 12px;
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.nav-link:hover, .nav-link.active {
  color: var(--text-primary);
  background: var(--glass-bg);
}

.nav-link.active {
  background: rgba(108, 92, 231, 0.2);
  color: var(--nebula-purple);
}

.nav-user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 12px;
  transition: background 0.3s;
}

.nav-user:hover {
  background: var(--glass-bg);
}

.user-avatar {
  background: linear-gradient(135deg, var(--nebula-purple), var(--nebula-pink));
  color: white;
  font-weight: bold;
}

.user-name {
  font-size: 14px;
  color: var(--text-secondary);
}
</style>
