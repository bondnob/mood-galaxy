<template>
  <div class="profile-page">
    <div class="profile-header glass-card">
      <div class="avatar-section">
        <div class="user-avatar">
          {{ userStore.userInfo?.nickname?.[0] || '?' }}
        </div>
        <div class="user-info">
          <h2>{{ userStore.userInfo?.nickname }}</h2>
          <p class="galaxy-label">&#x1F30C; {{ userStore.userInfo?.galaxyName }}</p>
          <p class="join-date">用户名: {{ userStore.userInfo?.username }}</p>
        </div>
      </div>
      <div class="header-actions">
        <div class="visibility-toggle glass-card" @click="toggleVisibility">
          <span class="vis-icon">{{ isPublic ? '\u{1F30D}' : '\u{1F512}' }}</span>
          <div class="vis-info">
            <span class="vis-label">{{ isPublic ? '公开星系' : '私密星系' }}</span>
            <span class="vis-desc">{{ isPublic ? '所有人可见' : '仅自己可见' }}</span>
          </div>
          <el-switch v-model="isPublic" @click.stop="toggleVisibility" />
        </div>
        <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <!-- Achievements -->
    <h2 class="section-title">成就殿堂</h2>
    <div class="achievements-grid" v-if="achievements.length > 0">
      <div v-for="a in achievements" :key="a.id"
           :class="['achievement-card', 'glass-card', { locked: !a.unlocked }]">
        <span class="ach-icon">{{ achIcons[a.icon] || '🏆' }}</span>
        <h4>{{ a.name }}</h4>
        <p>{{ a.description }}</p>
        <span class="ach-status" v-if="a.unlocked">已解锁</span>
        <span class="ach-status locked-text" v-else>未解锁</span>
      </div>
    </div>

    <!-- Galaxy mini view -->
    <h2 class="section-title">我的星系预览</h2>
    <div class="galaxy-preview">
      <GalaxyScene :stars="galaxyStars" :interactive="false" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useMoodStore } from '../stores/mood'
import { ElMessage } from 'element-plus'
import api from '../api/request'
import GalaxyScene from '../components/GalaxyScene.vue'

const router = useRouter()
const userStore = useUserStore()
const moodStore = useMoodStore()

const achievements = ref([])
const isPublic = ref(userStore.userInfo?.isPublic !== false)
const galaxyStars = computed(() => moodStore.galaxyData?.stars || [])

async function toggleVisibility() {
  try {
    const res = await api.put('/api/galaxy/visibility')
    isPublic.value = res.data.isPublic
    userStore.userInfo.isPublic = res.data.isPublic
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    ElMessage.success(isPublic.value ? '星系已设为公开' : '星系已设为私密')
  } catch (e) {}
}

const achIcons = {
  star: '\u{2B50}', galaxy: '\u{1F30C}', nebula: '\u{1F30C}', supernova: '\u{1F4A5}',
  comet: '☄️', rocket: '\u{1F680}', sun: '\u{1F31E}', moon: '\u{1F319}',
  polaris: '⭐', rainbow: '🌈'
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  try {
    const achRes = await api.get('/api/achievement')
    achievements.value = achRes.data || []
  } catch (e) {}

  try {
    await moodStore.fetchGalaxy()
  } catch (e) {}
})
</script>

<style scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 24px;
}

.profile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32px;
  margin-bottom: 40px;
}

.header-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
}

.visibility-toggle {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.visibility-toggle:hover {
  border-color: var(--nebula-purple);
}

.vis-icon { font-size: 24px; }

.vis-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.vis-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.vis-desc {
  font-size: 11px;
  color: var(--text-muted);
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--nebula-purple), var(--nebula-pink));
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
  font-weight: bold;
}

.user-info h2 {
  font-size: 22px;
  margin-bottom: 4px;
}

.galaxy-label {
  font-size: 14px;
  color: var(--nebula-purple);
  margin-bottom: 4px;
}

.join-date {
  font-size: 12px;
  color: var(--text-muted);
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 20px;
  color: var(--text-primary);
}

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 48px;
}

.achievement-card {
  padding: 20px;
  text-align: center;
  transition: all 0.3s;
}

.achievement-card.locked {
  opacity: 0.4;
  filter: grayscale(1);
}

.achievement-card:not(.locked):hover {
  transform: translateY(-2px);
  border-color: var(--star-gold);
}

.ach-icon {
  font-size: 36px;
  display: block;
  margin-bottom: 8px;
}

.achievement-card h4 {
  font-size: 14px;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.achievement-card p {
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 8px;
}

.ach-status {
  font-size: 11px;
  padding: 2px 12px;
  border-radius: 10px;
  background: rgba(255, 215, 0, 0.15);
  color: var(--star-gold);
}

.locked-text {
  background: rgba(255,255,255,0.05);
  color: var(--text-muted);
}

.galaxy-preview {
  height: 400px;
  border-radius: 16px;
  overflow: hidden;
}
</style>
