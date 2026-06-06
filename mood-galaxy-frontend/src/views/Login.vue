<template>
  <div class="login-page">
    <!-- Animated star background -->
    <div class="stars-container">
      <div v-for="i in 100" :key="i" class="star" :style="randomStarStyle()"></div>
    </div>

    <!-- Shooting stars -->
    <div v-for="i in 5" :key="'shoot-'+i" class="shooting-star" :style="randomShootingStyle()"></div>

    <div class="login-wrapper">
      <!-- Left: Branding -->
      <div class="brand-section">
        <div class="brand-galaxy">&#x1F30C;</div>
        <h1 class="brand-title">情绪星系</h1>
        <p class="brand-subtitle">Mood Galaxy</p>
        <p class="brand-desc">将每一天的心情化作星辰<br/>在宇宙中留下属于你的轨迹</p>
        <div class="brand-stars">
          <span style="color: #FFD700;">&#x2B50;</span>
          <span style="color: #FF69B4;">&#x2B50;</span>
          <span style="color: #00CED1;">&#x2B50;</span>
          <span style="color: #9370DB;">&#x2B50;</span>
          <span style="color: #00FF7F;">&#x2B50;</span>
        </div>
      </div>

      <!-- Right: Form -->
      <div class="form-section glass-card">
        <div class="form-tabs">
          <button :class="{ active: isLogin }" @click="isLogin = true">登录</button>
          <button :class="{ active: !isLogin }" @click="isLogin = false">注册</button>
        </div>

        <form @submit.prevent="handleSubmit" class="login-form" aria-label="登录注册表单">
          <div class="form-group">
            <label for="login-username">用户名</label>
            <el-input id="login-username" v-model="form.username" placeholder="请输入用户名" size="large"
                      prefix-icon="User" aria-required="true" autocomplete="username" />
          </div>

          <div class="form-group" v-if="!isLogin">
            <label for="login-nickname">昵称</label>
            <el-input id="login-nickname" v-model="form.nickname" placeholder="给自己起个宇宙名字" size="large"
                      prefix-icon="UserFilled" autocomplete="nickname" />
          </div>

          <div class="form-group">
            <label for="login-password">密码</label>
            <el-input id="login-password" v-model="form.password" type="password" placeholder="请输入密码" size="large"
                      prefix-icon="Lock" show-password aria-required="true" autocomplete="current-password" />
          </div>

          <el-button type="primary" size="large" native-type="submit" :loading="loading" class="submit-btn">
            {{ isLogin ? '进入星系' : '创建星系' }}
          </el-button>
        </form>

        <p class="form-hint">
          {{ isLogin ? '还没有账号？' : '已有账号？' }}
          <a href="#" @click.prevent="isLogin = !isLogin">{{ isLogin ? '立即注册' : '去登录' }}</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const isLogin = ref(true)
const loading = ref(false)
const form = reactive({ username: '', password: '', nickname: '' })

async function handleSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  loading.value = true
  try {
    if (isLogin.value) {
      await userStore.login(form.username, form.password)
    } else {
      await userStore.register(form.username, form.password, form.nickname)
    }
    ElMessage.success(isLogin.value ? '欢迎回到你的星系！' : '星系创建成功！')
    router.push('/')
  } catch (e) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

function randomStarStyle() {
  return {
    left: Math.random() * 100 + '%',
    top: Math.random() * 100 + '%',
    width: Math.random() * 3 + 1 + 'px',
    height: Math.random() * 3 + 1 + 'px',
    animationDelay: Math.random() * 3 + 's',
    animationDuration: Math.random() * 2 + 2 + 's'
  }
}

function randomShootingStyle() {
  return {
    left: Math.random() * 100 + '%',
    top: Math.random() * 40 + '%',
    animationDelay: Math.random() * 6 + 's',
    animationDuration: Math.random() * 1 + 1 + 's'
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(ellipse at 30% 50%, #1a1040 0%, #0a0e27 50%, #050816 100%);
  position: relative;
  overflow: hidden;
}

/* Stars */
.stars-container {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.star {
  position: absolute;
  background: white;
  border-radius: 50%;
  animation: twinkle infinite ease-in-out;
}

/* Shooting stars */
.shooting-star {
  position: absolute;
  width: 120px;
  height: 2px;
  background: linear-gradient(to right, rgba(255,255,255,0), rgba(255,255,255,0.8));
  border-radius: 1px;
  animation: shoot linear infinite;
  opacity: 0;
}

@keyframes shoot {
  0% { transform: translateX(0) translateY(0); opacity: 0; }
  5% { opacity: 1; }
  70% { opacity: 1; }
  100% { transform: translateX(400px) translateY(200px); opacity: 0; }
}

.login-wrapper {
  display: flex;
  gap: 60px;
  align-items: center;
  z-index: 10;
  padding: 20px;
  max-width: 900px;
  width: 100%;
}

.brand-section {
  flex: 1;
  text-align: center;
}

.brand-galaxy {
  font-size: 80px;
  margin-bottom: 16px;
  animation: float 4s ease-in-out infinite;
}

.brand-title {
  font-size: 42px;
  font-weight: 800;
  background: linear-gradient(135deg, #FFD700, #FF69B4, #00CED1);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.brand-subtitle {
  font-size: 18px;
  color: var(--text-muted);
  letter-spacing: 4px;
  margin-bottom: 24px;
}

.brand-desc {
  font-size: 15px;
  color: var(--text-secondary);
  line-height: 2;
  margin-bottom: 24px;
}

.brand-stars {
  font-size: 24px;
  display: flex;
  justify-content: center;
  gap: 16px;
}

.brand-stars span {
  animation: float 3s ease-in-out infinite;
}
.brand-stars span:nth-child(2) { animation-delay: 0.3s; }
.brand-stars span:nth-child(3) { animation-delay: 0.6s; }
.brand-stars span:nth-child(4) { animation-delay: 0.9s; }
.brand-stars span:nth-child(5) { animation-delay: 1.2s; }

.form-section {
  width: 380px;
  padding: 40px;
  animation: slideUp 0.6s ease-out;
}

.form-tabs {
  display: flex;
  gap: 0;
  margin-bottom: 32px;
  background: rgba(255,255,255,0.03);
  border-radius: 12px;
  padding: 4px;
}

.form-tabs button {
  flex: 1;
  padding: 10px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  font-size: 15px;
  cursor: pointer;
  border-radius: 10px;
  transition: all 0.3s;
}

.form-tabs button.active {
  background: var(--nebula-purple);
  color: white;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 12px;
  margin-top: 8px;
  background: linear-gradient(135deg, var(--nebula-purple), #8b5cf6) !important;
  border: none !important;
}

.form-hint {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: var(--text-muted);
}

.form-hint a {
  color: var(--nebula-purple);
  text-decoration: none;
}

@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    gap: 30px;
  }
  .form-section {
    width: 100%;
    max-width: 380px;
  }
  .brand-galaxy { font-size: 50px; }
  .brand-title { font-size: 28px; }
}
</style>
