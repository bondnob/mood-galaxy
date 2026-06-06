<template>
  <div class="explore-page">
    <h1 class="page-title">探索星系</h1>
    <p class="page-desc">发现其他人的宇宙，感受不同的情绪星系</p>

    <div class="galaxy-grid" v-if="galaxies.length > 0">
      <div v-for="(galaxy, idx) in galaxies" :key="galaxy.id"
           class="galaxy-card glass-card"
           :style="{ animationDelay: idx * 0.08 + 's' }"
           @click="viewGalaxy(galaxy)">
        <div class="card-orbit">
          <div class="orbit-ring"></div>
        </div>
        <div class="card-avatar">
          <span>{{ galaxy.nickname?.[0] || '?' }}</span>
        </div>
        <h3 class="card-name">{{ galaxy.galaxyName || galaxy.nickname + '的星系' }}</h3>
        <p class="card-user">{{ galaxy.nickname }}</p>
        <button class="visit-btn">探索星系 →</button>
      </div>
    </div>

    <div class="empty-state" v-else-if="!loading">
      <span class="empty-icon">&#x1F6F8;</span>
      <p>还没有公开的星系</p>
    </div>

    <!-- Galaxy viewer modal -->
    <el-dialog v-model="showViewer" :title="viewingGalaxy?.galaxyName || '星系'" width="80%" destroy-on-close
               top="5vh" class="galaxy-dialog">
      <GalaxyScene :stars="viewerStars" :interactive="true" style="height: 60vh;" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api/request'
import GalaxyScene from '../components/GalaxyScene.vue'

const galaxies = ref([])
const loading = ref(true)
const showViewer = ref(false)
const viewingGalaxy = ref(null)
const viewerStars = ref([])

async function loadGalaxies() {
  loading.value = true
  try {
    const res = await api.get('/api/explore/public')
    galaxies.value = res.data.records || []
  } catch (e) {} finally {
    loading.value = false
  }
}

async function viewGalaxy(galaxy) {
  viewingGalaxy.value = galaxy
  showViewer.value = true
  try {
    const res = await api.get(`/api/galaxy/${galaxy.id}`)
    viewerStars.value = res.data.stars || []
  } catch (e) {
    viewerStars.value = []
  }
}

onMounted(() => loadGalaxies())
</script>

<style scoped>
.explore-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, var(--text-primary), var(--aurora-blue));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: slideUp 0.5s ease both;
}

.page-desc {
  color: var(--text-muted);
  font-size: 14px;
  margin-bottom: 40px;
  animation: slideUp 0.5s 0.05s ease both;
}

.galaxy-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.galaxy-card {
  padding: 32px 28px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  animation: slideUp 0.5s ease both;
}

.galaxy-card:hover {
  transform: translateY(-6px);
  border-color: rgba(108, 92, 231, 0.4);
  box-shadow: 0 12px 40px rgba(108, 92, 231, 0.15);
}

.galaxy-card:active {
  transform: translateY(-2px) scale(0.98);
}

/* Orbit decoration */
.card-orbit {
  position: absolute;
  top: -40px;
  right: -40px;
  width: 120px;
  height: 120px;
  pointer-events: none;
}

.orbit-ring {
  width: 100%;
  height: 100%;
  border: 1px solid rgba(108, 92, 231, 0.08);
  border-radius: 50%;
  animation: orbitSpin 20s linear infinite;
  position: relative;
}

.orbit-ring::after {
  content: '';
  position: absolute;
  top: 0;
  left: 50%;
  width: 4px;
  height: 4px;
  background: var(--nebula-purple);
  border-radius: 50%;
  box-shadow: 0 0 8px var(--nebula-purple);
  transform: translateX(-50%);
}

.card-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--nebula-purple), var(--nebula-pink));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 24px;
  color: white;
  font-weight: bold;
  transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: 0 4px 20px rgba(108, 92, 231, 0.3);
}

.galaxy-card:hover .card-avatar {
  transform: scale(1.1) rotate(5deg);
}

.card-name {
  font-size: 16px;
  color: var(--text-primary);
  margin-bottom: 4px;
  transition: color 0.3s;
}

.galaxy-card:hover .card-name {
  color: var(--nebula-violet);
}

.card-user {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 16px;
}

.visit-btn {
  padding: 8px 24px;
  background: rgba(108, 92, 231, 0.1);
  border: 1px solid rgba(108, 92, 231, 0.2);
  border-radius: 20px;
  color: var(--nebula-purple);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.25s;
}

.visit-btn:hover {
  background: rgba(108, 92, 231, 0.25);
  transform: translateX(4px);
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: var(--text-muted);
  animation: fadeIn 0.8s ease;
}
.empty-icon {
  font-size: 60px;
  display: block;
  margin-bottom: 16px;
  animation: floatSlow 4s ease-in-out infinite;
}

:deep(.el-dialog) {
  background: var(--space-dark) !important;
}
</style>
