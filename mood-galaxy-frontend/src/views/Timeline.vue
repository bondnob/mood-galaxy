<template>
  <div class="timeline-page">
    <h1 class="page-title">情绪时间线</h1>
    <p class="page-desc">回顾你的星光轨迹</p>

    <div class="timeline-container" v-if="moods.length > 0">
      <div class="timeline-line"></div>
      <div v-for="(mood, i) in moods" :key="mood.id" class="timeline-item"
           :class="{ left: i % 2 === 0, right: i % 2 !== 0 }">
        <div class="timeline-dot" :style="{ background: mood.color, boxShadow: `0 0 12px ${mood.color}` }">
          <span>{{ moodEmojis[mood.moodType] }}</span>
        </div>
        <div class="timeline-card glass-card">
          <div class="card-header">
            <span class="card-mood" :style="{ color: mood.color }">{{ moodNames[mood.moodType] }}</span>
            <span class="card-date">{{ formatDate(mood.createdAt) }}</span>
          </div>
          <div class="card-intensity">
            <div class="mini-bar">
              <div class="mini-fill" :style="{ width: mood.intensity * 10 + '%', background: mood.color }"></div>
            </div>
            <span>{{ mood.intensity }}</span>
          </div>
          <p class="card-note" v-if="mood.note">{{ mood.note }}</p>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else>
      <span class="empty-icon">&#x1F30C;</span>
      <p>时间线还没有记录</p>
      <router-link to="/record" class="empty-link">去记录第一颗星</router-link>
    </div>

    <div class="load-more" v-if="hasMore">
      <el-button @click="loadMore" :loading="loading">加载更多</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useMoodStore } from '../stores/mood'

const moodStore = useMoodStore()
const moods = ref([])
const page = ref(1)
const hasMore = ref(true)
const loading = ref(false)

const moodEmojis = {
  joy: '\u{1F31E}', love: '\u{1F496}', calm: '\u{1F30A}', sad: '\u{1F30D}',
  angry: '\u{1F525}', anxious: '\u{1F300}', surprise: '✨', hope: '⭐'
}
const moodNames = {
  joy: '喜悦', love: '爱', calm: '平静', sad: '悲伤',
  angry: '愤怒', anxious: '焦虑', surprise: '惊喜', hope: '希望'
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

async function loadMoods() {
  loading.value = true
  try {
    const data = await moodStore.fetchMoodList(page.value, 10)
    moods.value.push(...data.records)
    hasMore.value = page.value < data.pages
  } catch (e) {} finally {
    loading.value = false
  }
}

function loadMore() {
  page.value++
  loadMoods()
}

onMounted(() => loadMoods())
</script>

<style scoped>
.timeline-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, var(--text-primary), var(--aurora-green));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-desc {
  color: var(--text-muted);
  font-size: 14px;
  margin-bottom: 48px;
}

.timeline-container {
  position: relative;
  padding: 20px 0;
}

.timeline-line {
  position: absolute;
  left: 50%;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(to bottom, var(--nebula-purple), var(--aurora-green), var(--nebula-pink));
  transform: translateX(-50%);
}

.timeline-item {
  position: relative;
  display: flex;
  align-items: flex-start;
  margin-bottom: 40px;
  width: 50%;
}

.timeline-item.left {
  padding-right: 40px;
  justify-content: flex-end;
}

.timeline-item.right {
  margin-left: 50%;
  padding-left: 40px;
}

.timeline-dot {
  position: absolute;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  z-index: 5;
}

.timeline-item.left .timeline-dot {
  right: -18px;
}

.timeline-item.right .timeline-dot {
  left: -18px;
}

.timeline-card {
  padding: 20px;
  max-width: 320px;
  width: 100%;
  animation: slideUp 0.5s ease;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.card-mood {
  font-weight: 700;
  font-size: 15px;
}

.card-date {
  font-size: 12px;
  color: var(--text-muted);
}

.card-intensity {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 12px;
  color: var(--text-muted);
}

.mini-bar {
  flex: 1;
  height: 4px;
  background: rgba(255,255,255,0.1);
  border-radius: 2px;
  overflow: hidden;
}

.mini-fill {
  height: 100%;
  border-radius: 2px;
}

.card-note {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: var(--text-muted);
}

.empty-icon { font-size: 60px; display: block; margin-bottom: 16px; }
.empty-link {
  color: var(--nebula-purple);
  text-decoration: none;
  margin-top: 12px;
  display: inline-block;
}

.load-more {
  text-align: center;
  margin-top: 32px;
}

@media (max-width: 768px) {
  .timeline-line { left: 20px; }
  .timeline-item, .timeline-item.left, .timeline-item.right {
    width: 100%;
    margin-left: 0;
    padding-left: 56px;
    padding-right: 0;
    justify-content: flex-start;
  }
  .timeline-item.left .timeline-dot,
  .timeline-item.right .timeline-dot {
    left: 2px;
    right: auto;
  }
}
</style>
