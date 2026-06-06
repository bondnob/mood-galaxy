<template>
  <div class="record-page">
    <div class="record-wrapper">
      <!-- Left: Mood Picker -->
      <div class="picker-section">
        <h2 class="section-title">此刻的心情</h2>
        <p class="section-desc">选择最符合你当前情绪的星星</p>

        <div class="mood-grid">
          <button v-for="mood in moods" :key="mood.type"
                  :class="['mood-btn', { active: form.moodType === mood.type }]"
                  :style="form.moodType === mood.type ? { borderColor: mood.color, boxShadow: `0 0 20px ${mood.color}40` } : {}"
                  @click="form.moodType = mood.type">
            <span class="mood-emoji">{{ mood.emoji }}</span>
            <span class="mood-name">{{ mood.name }}</span>
          </button>
        </div>

        <!-- Intensity slider -->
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
                    :style="i <= form.intensity ? { background: selectedMoodColor } : {}">
              </span>
            </div>
          </div>
        </div>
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
            <span v-for="(tag, i) in form.tags" :key="i" class="tag" @click="form.tags.splice(i, 1)">
              {{ tag }} &times;
            </span>
            <input v-model="tagInput" placeholder="输入标签后回车" @keydown.enter.prevent="addTag"
                   class="tag-input" />
          </div>
        </div>

        <!-- Submit -->
        <el-button type="primary" size="large" :loading="submitting" :disabled="!form.moodType"
                   class="submit-btn" @click="handleSubmit">
          <span v-if="!submitting">&#x2728; 点亮星星</span>
          <span v-else>正在点亮...</span>
        </el-button>
      </div>
    </div>

    <!-- Success animation -->
    <transition name="fade">
      <div class="success-overlay" v-if="showSuccess" @click="showSuccess = false">
        <div class="success-content">
          <div class="success-star">&#x2B50;</div>
          <h2>一颗新星诞生了！</h2>
          <p>它已加入你的{{ userStore.userInfo?.galaxyName || '星系' }}</p>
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

function addTag() {
  const tag = tagInput.value.trim()
  if (tag && !form.tags.includes(tag) && form.tags.length < 5) {
    form.tags.push(tag)
    tagInput.value = ''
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
    setTimeout(() => { showSuccess.value = false }, 2500)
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
  background: radial-gradient(ellipse at 50% 0%, rgba(108,92,231,0.1) 0%, transparent 60%);
}

.record-wrapper {
  max-width: 900px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, var(--text-primary), var(--nebula-purple));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.section-desc {
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 28px;
}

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
  padding: 16px 8px;
  background: var(--glass-bg);
  border: 2px solid var(--glass-border);
  border-radius: 16px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s;
}

.mood-btn:hover {
  background: var(--glass-hover);
  transform: translateY(-2px);
}

.mood-btn.active {
  background: rgba(108, 92, 231, 0.15);
  color: var(--text-primary);
}

.mood-emoji { font-size: 28px; }
.mood-name { font-size: 13px; }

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
  font-size: 28px;
  font-weight: 800;
}

.intensity-slider-wrap { position: relative; }

.intensity-slider {
  width: 100%;
  height: 8px;
  -webkit-appearance: none;
  appearance: none;
  background: rgba(255,255,255,0.1);
  border-radius: 4px;
  outline: none;
}

.intensity-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--track-color, var(--nebula-purple));
  cursor: pointer;
  box-shadow: 0 0 12px var(--track-color, var(--nebula-purple));
}

.intensity-marks {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  padding: 0 2px;
}

.intensity-marks span {
  width: 20px;
  height: 4px;
  background: rgba(255,255,255,0.08);
  border-radius: 2px;
}

.note-textarea {
  width: 100%;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  border-radius: 16px;
  padding: 20px;
  color: var(--text-primary);
  font-size: 15px;
  line-height: 1.8;
  resize: vertical;
  outline: none;
  font-family: inherit;
  transition: border-color 0.3s;
}

.note-textarea:focus {
  border-color: var(--nebula-purple);
}

.note-textarea::placeholder {
  color: var(--text-muted);
}

.tags-section {
  margin-top: 20px;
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
  border-radius: 12px;
  min-height: 44px;
  align-items: center;
}

.tag {
  padding: 4px 12px;
  background: rgba(108,92,231,0.2);
  border-radius: 20px;
  font-size: 13px;
  color: var(--nebula-purple);
  cursor: pointer;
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

.submit-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  border-radius: 16px;
  margin-top: 24px;
  background: linear-gradient(135deg, var(--nebula-purple), #8b5cf6) !important;
  border: none !important;
}

.submit-btn:disabled {
  opacity: 0.5;
}

/* Success overlay */
.success-overlay {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.5);
  backdrop-filter: blur(8px);
  z-index: 100;
}

.success-content {
  text-align: center;
  animation: slideUp 0.4s ease;
}

.success-star {
  font-size: 80px;
  margin-bottom: 16px;
  animation: float 2s ease-in-out infinite;
}

.success-content h2 {
  font-size: 24px;
  margin-bottom: 8px;
  color: var(--star-gold);
}

.success-content p {
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .record-wrapper {
    grid-template-columns: 1fr;
    gap: 24px;
  }
  .mood-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>
