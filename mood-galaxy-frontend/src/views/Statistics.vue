<template>
  <div class="stats-page">
    <h1 class="page-title">情绪统计</h1>
    <p class="page-desc">用数据洞察你的内心宇宙</p>

    <!-- Summary cards -->
    <div class="summary-cards" v-if="stats">
      <div v-for="(card, idx) in summaryCards" :key="card.label"
           class="summary-card glass-card"
           :style="{ animationDelay: idx * 0.1 + 's' }">
        <span class="card-icon">{{ card.icon }}</span>
        <span class="card-value">{{ card.value }}</span>
        <span class="card-label">{{ card.label }}</span>
        <div class="card-shine"></div>
      </div>
    </div>

    <!-- Charts -->
    <div class="charts-grid" v-if="stats">
      <div class="chart-card glass-card" style="animation: slideUp 0.5s 0.4s ease both;">
        <h3>情绪分布</h3>
        <v-chart :option="distributionChart" autoresize style="height: 300px;" />
      </div>
      <div class="chart-card glass-card" style="animation: slideUp 0.5s 0.5s ease both;">
        <h3>情绪强度对比</h3>
        <v-chart :option="intensityChart" autoresize style="height: 300px;" />
      </div>
      <div class="chart-card glass-card full-width" v-if="stats.dailyTrend && stats.dailyTrend.length > 0"
           style="animation: slideUp 0.5s 0.6s ease both;">
        <h3>30天情绪趋势</h3>
        <v-chart :option="trendChart" autoresize style="height: 300px;" />
      </div>
    </div>

    <div class="empty-state" v-if="stats && stats.totalRecords === 0">
      <span class="empty-icon">&#x1F4CA;</span>
      <p>还没有数据，去记录你的情绪吧</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { useMoodStore } from '../stores/mood'

use([CanvasRenderer, PieChart, BarChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const moodStore = useMoodStore()
const stats = ref(null)

const moodEmojis = {
  joy: '\u{1F31E}', love: '\u{1F496}', calm: '\u{1F30A}', sad: '\u{1F30D}',
  angry: '\u{1F525}', anxious: '\u{1F300}', surprise: '✨', hope: '⭐'
}
const moodNames = {
  joy: '喜悦', love: '爱', calm: '平静', sad: '悲伤',
  angry: '愤怒', anxious: '焦虑', surprise: '惊喜', hope: '希望'
}
const moodColors = {
  joy: '#FFD700', love: '#FF69B4', calm: '#00CED1', sad: '#4169E1',
  angry: '#FF4500', anxious: '#9370DB', surprise: '#00FF7F', hope: '#FFFFF0'
}

const summaryCards = computed(() => {
  if (!stats.value) return []
  return [
    { icon: '\u{2B50}', value: stats.value.totalRecords, label: '总记录数' },
    { icon: '\u{1F525}', value: stats.value.streakDays, label: '连续打卡天数' },
    { icon: moodEmojis[stats.value.mostFrequentMood] || '✨', value: moodNames[stats.value.mostFrequentMood] || '-', label: '最常见情绪' },
    { icon: '\u{1F30C}', value: Object.keys(stats.value.moodDistribution || {}).length, label: '情绪种类数' }
  ]
})

const distributionChart = computed(() => {
  if (!stats.value?.moodDistribution) return {}
  const data = Object.entries(stats.value.moodDistribution).map(([key, val]) => ({
    name: moodNames[key] || key,
    value: val,
    itemStyle: { color: moodColors[key] || '#6c5ce7' }
  }))
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{
      type: 'pie', radius: ['40%', '70%'],
      label: { color: '#a0a0c0' },
      data
    }]
  }
})

const intensityChart = computed(() => {
  if (!stats.value?.averageIntensity) return {}
  const entries = Object.entries(stats.value.averageIntensity)
  return {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: entries.map(([k]) => moodNames[k] || k),
      axisLabel: { color: '#a0a0c0' }
    },
    yAxis: {
      type: 'value', max: 10,
      axisLabel: { color: '#a0a0c0' },
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
    },
    series: [{
      type: 'bar',
      data: entries.map(([k, v]) => ({
        value: v.toFixed(1),
        itemStyle: { color: moodColors[k] || '#6c5ce7', borderRadius: [8, 8, 0, 0] }
      })),
      barWidth: '50%'
    }]
  }
})

const trendChart = computed(() => {
  if (!stats.value?.dailyTrend) return {}
  const trend = stats.value.dailyTrend
  return {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: trend.map(t => t.date?.substring(5) || ''),
      axisLabel: { color: '#a0a0c0', rotate: 45 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#a0a0c0' },
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
    },
    series: [{
      type: 'line',
      data: trend.map(t => t.avgIntensity?.toFixed(1) || 0),
      smooth: true,
      lineStyle: { color: '#6c5ce7', width: 3 },
      areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [
        { offset: 0, color: 'rgba(108,92,231,0.3)' },
        { offset: 1, color: 'rgba(108,92,231,0)' }
      ]}},
      itemStyle: { color: '#6c5ce7' }
    }]
  }
})

onMounted(async () => {
  try {
    stats.value = await moodStore.fetchStatistics()
  } catch (e) {}
})
</script>

<style scoped>
.stats-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, var(--text-primary), var(--nebula-pink));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: slideUp 0.5s ease both;
}

.page-desc {
  color: var(--text-muted);
  font-size: 14px;
  margin-bottom: 32px;
  animation: slideUp 0.5s 0.05s ease both;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 32px;
}

.summary-card {
  padding: 24px;
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 8px;
  position: relative;
  overflow: hidden;
  animation: slideUp 0.5s ease both;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.summary-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(108, 92, 231, 0.15);
}

.card-icon { font-size: 28px; }
.card-value { font-size: 24px; font-weight: 800; color: var(--text-primary); }
.card-label { font-size: 12px; color: var(--text-muted); }

.card-shine {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(45deg, transparent 30%, rgba(255,255,255,0.04) 50%, transparent 70%);
  transform: rotate(30deg);
  transition: all 0.6s;
  pointer-events: none;
}

.summary-card:hover .card-shine {
  transform: rotate(30deg) translateX(50%);
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-card {
  padding: 24px;
  transition: all 0.3s;
}

.chart-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.chart-card h3 {
  font-size: 16px;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.chart-card.full-width {
  grid-column: 1 / -1;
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

@media (max-width: 768px) {
  .summary-cards { grid-template-columns: repeat(2, 1fr); }
  .charts-grid { grid-template-columns: 1fr; }
}
</style>
