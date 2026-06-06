<template>
  <div class="record-page">
    <div class="record-wrapper">
      <!-- Left: Mood Picker -->
      <div class="picker-section">
        <h2 class="section-title">此刻的心情</h2>
        <p class="section-desc">选择最符合你当前情绪的星星</p>

        <div class="mood-grid">
          <button v-for="(mood, idx) in moods" :key="mood.type"
                  :class="['mood-btn', { active: form.moodType === mood.type }]"
                  :style="{
                    animationDelay: idx * 0.06 + 's',
                    ...(form.moodType === mood.type ? { borderColor: mood.color, boxShadow: `0 0 24px ${mood.color}30, inset 0 0 20px ${mood.color}10` } : {})
                  }"
                  @click="selectMood(mood)">
            <span class="mood-emoji">{{ mood.emoji }}</span>
            <span class="mood-name">{{ mood.name }}</span>
            <span class="mood-glow" v-if="form.moodType === mood.type"
                  :style="{ background: `radial-gradient(circle, ${mood.color}30, transparent)` }"></span>
          </button>
        </div>

        <!-- Intensity slider -->
        <transition name="slide-up">
          <div class="intensity-section" v-if="form.moodType">
            <label class="intensity-label">
              情绪强度
              <span class="intensity-value" :style="{ color: selectedMoodColor }">{{ form.intensity }}</span>
            </label>
            <div class="intensity-slider-wrap">
              <input type="range" min="1" max="10" v-model.number="form.intensity"
                     class="intensity-slider" :style="{ '--track-color': selectedMoodColor }" />
              <div class="intensity-marks">
                <span v-for="i in 10" :key="i" :class="{ active: i <= form.intensity }"
                      :style="i <= form.intensity ? { background: selectedMoodColor, boxShadow: `0 0 6px ${selectedMoodColor}60` } : {}">
                </span>
              </div>
            </div>
            <div class="intensity-hint">
              <span>微弱</span>
              <span>强烈</span>
            </div>
          </div>
        </transition>
      </div>

      <!-- Right: Note -->
      <div class="note-section">
        <h2 class="section-title">情绪日记</h2>
        <p class="section-desc">写下此刻的想法（可选）</p>

        <textarea v-model="form.note" class="note-textarea"
                  placeholder="今天发生了什么？你的感受如何？&#10;&#10;把心情写下来，让它化作星空中永恒的光..."
                  rows="8"></textarea>

        <!-- Tags -->
        <div class="tags-section">
          <label>标签</label>
          <div class="tags-input">
            <transition-group name="scale">
              <span v-for="(tag, i) in form.tags" :key="tag" class="tag" @click="form.tags.splice(i, 1)">
                {{ tag }} &times;
              </span>
            </transition-group>
            <input v-model="tagInput" placeholder="输入标签后回车" @keydown.enter.prevent="addTag"
                   class="tag-input" />
          </div>
        </div>

        <!-- Submit -->
        <button class="submit-btn" :disabled="!form.moodType || submitting" @click="handleSubmit">
          <span class="btn-bg" :style="form.moodType ? { background: `linear-gradient(135deg, ${selectedMoodColor}, var(--nebula-purple))` } : {}"></span>
          <span class="btn-content" v-if="!submitting">&#x2728; 点亮星星</span>
          <span class="btn-content" v-else>
            <span class="loading-dots">正在点亮<span>.</span><span>.</span><span>.</span></span>
          </span>
        </button>
      </div>
    </div>

    <!-- Success animation with particles -->
    <transition name="fade">
      <div class="success-overlay" v-if="showSuccess" @click="showSuccess = false">
        <div class="particle-burst">
          <span v-for="i in 20" :key="i" class="particle"
                :style="particleStyle(i)"></span>
        </div>
        <div class="success-content">
          <div class="success-star-ring">
            <div class="success-star">&#x2B50;</div>
          </div>
          <h2>一颗新星诞生了！</h2>
          <p>它已加入你的 {{ userStore.userInfo?.galaxyName || '星系' }}</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useMoodStore } from '../stores/mood'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const moodStore = useMoodStore()
const userStore = useUserStore()

const submitting = ref(false)
const showSuccess = ref(false)
const tagInput = ref('')
const lastSelectedColor = ref('#FFD700')

const moods = [
  { type: 'joy', name: '喜悦', emoji: '\u{1F31E}', color: '#FFD700' },
  { type: 'love', name: '爱', emoji: '\u{1F496}', color: '#FF69B4' },
  { type: 'calm', name: '平静', emoji: '\u{1F30A}', color: '#00CED1' },
  { type: 'sad', name: '悲伤', emoji: '\u{1F30D}', color: '#4169E1' },
  { type: 'angry', name: '愤怒', emoji: '\u{1F525}', color: '#FF4500' },
  { type: 'anxious', name: '焦虑', emoji: '\u{1F300}', color: '#9370DB' },
  { type: 'surprise', name: '惊喜', emoji: '✨', color: '#00FF7F' },
  { type: 'hope', name: '希望', emoji: '⭐', color: '#FFFFF0' }
]

const form = reactive({
  moodType: '',
  intensity: 5,
  note: '',
  tags: []
})

const selectedMoodColor = computed(() => {
  const mood = moods.find(m => m.type === form.moodType)
  return mood ? mood.color : '#6c5ce7'
})

function selectMood(mood) {
  form.moodType = mood.type
  lastSelectedColor.value = mood.color
}

function addTag() {
  const tag = tagInput.value.trim()
  if (tag && !form.tags.includes(tag) && form.tags.length < 5) {
    form.tags.push(tag)
    tagInput.value = ''
  }
}

function particleStyle(i) {
  const angle = (i / 20) * 360
  const distance = 80 + Math.random() * 120
  const size = 3 + Math.random() * 6
  const delay = Math.random() * 0.3
  const color = lastSelectedColor.value
  return {
    '--angle': angle + 'deg',
    '--distance': distance + 'px',
    width: size + 'px',
    height: size + 'px',
    background: color,
    boxShadow: `0 0 ${size * 2}px ${color}`,
    animationDelay: delay + 's'
  }
}

async function handleSubmit() {
  if (!form.moodType) {
    ElMessage.warning('请先选择一种情绪')
    return
  }
  submitting.value = true
  try {
    await moodStore.createMood({
      moodType: form.moodType,
      intensity: form.intensity,
      note: form.note,
      tags: form.tags
    })
    showSuccess.value = true
    form.moodType = ''
    form.intensity = 5
    form.note = ''
    form.tags = []
    setTimeout(() => { showSuccess.value = false }, 3000)
  } catch (e) {
    // handled
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.record-page {
  min-height: calc(100vh - 64px);
  padding: 40px 24px;
  background: radial-gradient(ellipse at 50% 0%, rgba(108,92,231,0.08) 0%, transparent 50%);
}

.record-wrapper {
  max-width: 900px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  animation: fadeIn 0.5s ease;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, var(--text-primary), var(--nebula-purple));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: slideUp 0.5s ease both;
}

.section-desc {
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 28px;
  animation: slideUp 0.5s 0.05s ease both;
}

/* Mood Grid */
.mood-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 32px;
}

.mood-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 8px;
  background: var(--glass-bg);
  border: 2px solid var(--glass-border);
  border-radius: var(--radius-lg);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  animation: slideUp 0.4s ease both;
}

.mood-btn:hover {
  background: var(--glass-hover);
  transform: translateY(-3px);
  border-color: rgba(255, 255, 255, 0.15);
}

.mood-btn:active {
  transform: translateY(0) scale(0.96);
}

.mood-btn.active {
  background: rgba(108, 92, 231, 0.1);
  color: var(--text-primary);
  transform: translateY(-2px);
}

.mood-emoji {
  font-size: 28px;
  transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.mood-btn:hover .mood-emoji { transform: scale(1.15); }
.mood-btn.active .mood-emoji { transform: scale(1.2); }

.mood-name { font-size: 13px; z-index: 1; }

.mood-glow {
  position: absolute;
  inset: -20px;
  z-index: 0;
  animation: pulse 2s ease-in-out infinite;
}

/* Intensity */
.intensity-section { margin-top: 8px; }

.intensity-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.intensity-value {
  font-size: 32px;
  font-weight: 800;
  transition: color 0.3s;
}

.intensity-slider-wrap { position: relative; }

.intensity-slider {
  width: 100%;
  height: 8px;
  -webkit-appearance: none;
  appearance: none;
  background: rgba(255,255,255,0.08);
  border-radius: 4px;
  outline: none;
  transition: background 0.3s;
}

.intensity-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: var(--track-color, var(--nebula-purple));
  cursor: pointer;
  box-shadow: 0 0 16px var(--track-color, var(--nebula-purple));
  transition: transform 0.2s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.intensity-slider::-webkit-slider-thumb:hover {
  transform: scale(1.2);
}

.intensity-slider::-webkit-slider-thumb:active {
  transform: scale(1.1);
}

.intensity-marks {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  padding: 0 2px;
}

.intensity-marks span {
  width: 20px;
  height: 4px;
  background: rgba(255,255,255,0.06);
  border-radius: 2px;
  transition: all 0.2s;
}

.intensity-hint {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 6px;
}

/* Note */
.note-textarea {
  width: 100%;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-lg);
  padding: 20px;
  color: var(--text-primary);
  font-size: 15px;
  line-height: 1.8;
  resize: vertical;
  outline: none;
  font-family: inherit;
  transition: all var(--transition-normal);
  animation: slideUp 0.5s 0.1s ease both;
}

.note-textarea:focus {
  border-color: var(--nebula-purple);
  box-shadow: 0 0 0 3px rgba(108, 92, 231, 0.12);
}

.note-textarea::placeholder { color: var(--text-muted); }

/* Tags */
.tags-section {
  margin-top: 20px;
  animation: slideUp 0.5s 0.15s ease both;
}

.tags-section label {
  display: block;
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.tags-input {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-md);
  min-height: 44px;
  align-items: center;
  transition: border-color var(--transition-normal);
}

.tags-input:focus-within {
  border-color: var(--nebula-purple);
}

.tag {
  padding: 4px 12px;
  background: rgba(108,92,231,0.15);
  border-radius: 20px;
  font-size: 13px;
  color: var(--nebula-violet);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.tag:hover {
  background: rgba(108,92,231,0.25);
  transform: scale(1.05);
}

.tag-input {
  flex: 1;
  min-width: 80px;
  background: none;
  border: none;
  color: var(--text-primary);
  outline: none;
  font-size: 13px;
}

.tag-input::placeholder { color: var(--text-muted); }

/* Submit Button */
.submit-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  border-radius: var(--radius-lg);
  margin-top: 24px;
  border: none;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  color: white;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: slideUp 0.5s 0.2s ease both;
}

.btn-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, var(--nebula-purple), var(--nebula-violet));
  transition: all 0.4s;
}

.btn-content {
  position: relative;
  z-index: 1;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(108, 92, 231, 0.4);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0) scale(0.98);
}

.submit-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.loading-dots span {
  animation: pulse 1.4s infinite;
}
.loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-dots span:nth-child(3) { animation-delay: 0.4s; }

/* Success overlay */
.success-overlay {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(12px);
  z-index: 100;
}

.particle-burst {
  position: absolute;
  top: 50%;
  left: 50%;
}

.particle {
  position: absolute;
  border-radius: 50%;
  animation: particleFly 1s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes particleFly {
  0% {
    transform: translate(0, 0) scale(1);
    opacity: 1;
  }
  100% {
    transform: translate(
      calc(cos(var(--angle)) * var(--distance)),
      calc(sin(var(--angle)) * var(--distance))
    ) scale(0);
    opacity: 0;
  }
}

.success-content {
  text-align: center;
  animation: bounceIn 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
  position: relative;
  z-index: 2;
}

.success-star-ring {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.success-star-ring::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 2px solid rgba(255, 215, 0, 0.3);
  animation: glowPulse 2s ease-in-out infinite;
}

.success-star {
  font-size: 64px;
  animation: floatSlow 3s ease-in-out infinite;
}

.success-content h2 {
  font-size: 24px;
  margin-bottom: 8px;
  color: var(--star-gold);
}

.success-content p {
  color: var(--text-secondary);
  font-size: 14px;
}

@media (max-width: 768px) {
  .record-wrapper {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
</style>
