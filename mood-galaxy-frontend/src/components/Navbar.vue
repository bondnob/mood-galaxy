<template>
  <nav class="navbar" :class="{ scrolled: isScrolled }">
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
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isScrolled = ref(false)

function onScroll() {
  isScrolled.value = window.scrollY > 10
}

onMounted(() => window.addEventListener('scroll', onScroll, { passive: true }))
onUnmounted(() => window.removeEventListener('scroll', onScroll))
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
  background: rgba(10, 14, 39, 0.6);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid transparent;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.navbar.scrolled {
  background: rgba(10, 14, 39, 0.92);
  border-bottom-color: rgba(255, 255, 255, 0.06);
  box-shadow: 0 4px 30px rgba(0, 0, 0, 0.3);
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
  transition: transform var(--transition-fast);
}

.nav-brand:hover {
  transform: scale(1.02);
}

.brand-icon {
  font-size: 26px;
  animation: floatSlow 6s ease-in-out infinite;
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
  gap: 4px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 10px;
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 14px;
  position: relative;
  transition: all var(--transition-normal);
}

.nav-link::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 50%;
  width: 0;
  height: 2px;
  background: var(--nebula-purple);
  border-radius: 1px;
  transform: translateX(-50%);
  transition: width var(--transition-normal);
}

.nav-link:hover {
  color: var(--text-primary);
  background: rgba(255, 255, 255, 0.04);
}

.nav-link.active {
  color: var(--nebula-violet);
}

.nav-link.active::after {
  width: 20px;
}

.nav-user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 12px;
  transition: all var(--transition-normal);
}

.nav-user:hover {
  background: rgba(255, 255, 255, 0.04);
  transform: translateY(-1px);
}

.user-avatar {
  background: linear-gradient(135deg, var(--nebula-purple), var(--nebula-pink));
  color: white;
  font-weight: bold;
  transition: transform var(--transition-spring);
}

.nav-user:hover .user-avatar {
  transform: scale(1.1);
}

.user-name {
  font-size: 14px;
  color: var(--text-secondary);
}
</style>
