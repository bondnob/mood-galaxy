<template>
  <div class="home-page">
    <div class="galaxy-container">
      <GalaxyScene :stars="galaxyStars" />
    </div>

    <div class="home-actions">
      <button class="record-btn" @click="router.push('/record')">
        <span class="btn-icon">+</span>
        <span>记录此刻心情</span>
      </button>
    </div>

    <div class="quick-stats glass-card" v-if="galaxyData">
      <div class="stat-item">
        <span class="stat-value">{{ galaxyData.totalStars }}</span>
        <span class="stat-label">颗星星</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-value">{{ Object.keys(galaxyData.moodDistribution || {}).length }}</span>
        <span class="stat-label">种情绪</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-value">{{ galaxyName }}</span>
        <span class="stat-label">星系名称</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMoodStore } from '../stores/mood'
import { useUserStore } from '../stores/user'
import GalaxyScene from '../components/GalaxyScene.vue'

const router = useRouter()
const moodStore = useMoodStore()
const userStore = useUserStore()

const galaxyData = ref(null)
const galaxyName = computed(() => userStore.userInfo?.galaxyName || '我的星系')
const galaxyStars = computed(() => galaxyData.value?.stars || [])

onMounted(async () => {
  try {
    galaxyData.value = await moodStore.fetchGalaxy()
  } catch (e) {
    console.error('Failed to load galaxy', e)
  }
})
</script>

<style scoped>
.home-page {
  height: calc(100vh - 64px);
  display: flex;
  flex-direction: column;
  position: relative;
}

.galaxy-container {
  flex: 1;
  min-height: 0;
}

.home-actions {
  position: absolute;
  bottom: 100px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 20;
}

.record-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 32px;
  background: linear-gradient(135deg, var(--nebula-purple), #8b5cf6);
  border: none;
  border-radius: 50px;
  color: white;
  font-size: 16px;
  cursor: pointer;
  box-shadow: 0 4px 24px rgba(108, 92, 231, 0.4);
  transition: all 0.3s;
  animation: float 3s ease-in-out infinite;
}

.record-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 32px rgba(108, 92, 231, 0.6);
}

.btn-icon {
  width: 28px;
  height: 28px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.quick-stats {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 12px 32px;
  z-index: 20;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 11px;
  color: var(--text-muted);
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: var(--glass-border);
}
</style>
