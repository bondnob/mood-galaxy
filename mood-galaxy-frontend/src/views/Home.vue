<template>
  <div class="home-page">
    <!-- Mode toggle -->
    <div class="mode-toggle glass-card">
      <button :class="{ active: mode === 'my' }" @click="switchMode('my')">
        <span>&#x1F31F;</span> 我的星系
      </button>
      <button :class="{ active: mode === 'public' }" @click="switchMode('public')">
        <span>&#x1F30C;</span> 公共星系
      </button>
    </div>

    <div class="galaxy-container">
      <GalaxyScene :stars="displayStars"
                   :galaxyLabel="mode === 'my' ? '我的星系' : '公共星系 - 所有人的心情'"
                   :emptyText="mode === 'my' ? '你的星系还是空的' : '公共星系还没有记录'"
                   :emptySubText="mode === 'my' ? '记录第一个情绪，点亮你的第一颗星' : '等待第一位星系旅人'"
      />
    </div>

    <div class="home-actions" v-if="mode === 'my'">
      <button class="record-btn" @click="router.push('/record')">
        <span class="btn-icon">+</span>
        <span>记录此刻心情</span>
      </button>
    </div>

    <div class="quick-stats glass-card" v-if="displayData">
      <div class="stat-item">
        <span class="stat-value">{{ displayData.totalStars }}</span>
        <span class="stat-label">颗星星</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-value">{{ Object.keys(displayData.moodDistribution || {}).length }}</span>
        <span class="stat-label">种情绪</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-value">{{ mode === 'my' ? galaxyName : '大家的宇宙' }}</span>
        <span class="stat-label">{{ mode === 'my' ? '星系名称' : '共享空间' }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMoodStore } from '../stores/mood'
import { useUserStore } from '../stores/user'
import api from '../api/request'
import GalaxyScene from '../components/GalaxyScene.vue'

const router = useRouter()
const moodStore = useMoodStore()
const userStore = useUserStore()

const mode = ref('my')
const myGalaxyData = ref(null)
const publicGalaxyData = ref(null)

const galaxyName = computed(() => userStore.userInfo?.galaxyName || '我的星系')

const displayData = computed(() =>
  mode.value === 'my' ? myGalaxyData.value : publicGalaxyData.value
)

const displayStars = computed(() => displayData.value?.stars || [])

async function switchMode(newMode) {
  mode.value = newMode
  if (newMode === 'public' && !publicGalaxyData.value) {
    try {
      const res = await api.get('/api/galaxy/public')
      publicGalaxyData.value = res.data
    } catch (e) {
      console.error('Failed to load public galaxy', e)
    }
  }
}

onMounted(async () => {
  try {
    myGalaxyData.value = await moodStore.fetchGalaxy()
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

/* Mode toggle */
.mode-toggle {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 20;
  display: flex;
  padding: 4px;
  gap: 4px;
}

.mode-toggle button {
  padding: 8px 20px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  font-size: 13px;
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}

.mode-toggle button:hover {
  color: var(--text-primary);
}

.mode-toggle button.active {
  background: rgba(108, 92, 231, 0.25);
  color: var(--nebula-purple);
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
