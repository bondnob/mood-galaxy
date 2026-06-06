<template>
  <div class="galaxy-scene" ref="container">
    <div class="galaxy-overlay" v-if="selectedStar">
      <div class="star-detail glass-card" @click.stop>
        <div class="star-header">
          <span class="star-emoji">{{ moodEmojis[selectedStar.moodType] }}</span>
          <div>
            <h3>{{ moodNames[selectedStar.moodType] }}</h3>
            <span class="star-time">{{ selectedStar.createdAt }}</span>
          </div>
          <button class="close-btn" @click="selectedStar = null">&times;</button>
        </div>
        <div class="star-intensity">
          <span>强度</span>
          <div class="intensity-bar">
            <div class="intensity-fill" :style="{ width: selectedStar.intensity * 10 + '%', background: selectedStar.color }"></div>
          </div>
          <span>{{ selectedStar.intensity }}/10</span>
        </div>
        <p class="star-note" v-if="selectedStar.note">{{ selectedStar.note }}</p>
      </div>
    </div>

    <div class="galaxy-hint" v-if="!loading && stars.length === 0">
      <p>&#x1F30C; {{ emptyText }}</p>
      <p>{{ emptySubText }}</p>
    </div>

    <div class="galaxy-stats" v-if="stars.length > 0">
      <span>{{ stars.length }} 颗星</span>
    </div>

    <div class="galaxy-label" v-if="galaxyLabel">
      <span>{{ galaxyLabel }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'

// #12: Three.js 动态导入，不打入首屏包
let THREE, OrbitControls

const props = defineProps({
  stars: { type: Array, default: () => [] },
  interactive: { type: Boolean, default: true },
  galaxyLabel: { type: String, default: '' },
  emptyText: { type: String, default: '星系还是空的' },
  emptySubText: { type: String, default: '记录第一个情绪，点亮你的第一颗星' }
})

const emit = defineEmits(['starClick'])

const container = ref(null)
const loading = ref(true)
const selectedStar = ref(null)

const moodEmojis = {
  joy: '\u{1F31E}', love: '\u{1F496}', calm: '\u{1F30A}', sad: '\u{1F30D}',
  angry: '\u{1F525}', anxious: '\u{1F300}', surprise: '✨', hope: '⭐'
}
const moodNames = {
  joy: '喜悦', love: '爱', calm: '平静', sad: '悲伤',
  angry: '愤怒', anxious: '焦虑', surprise: '惊喜', hope: '希望'
}

let scene, camera, renderer, controls, animId
let starGroup, nebulaGroup, bgStars, starDust
let raycaster, mouse

async function init() {
  if (!container.value) return

  // #12: 动态加载 Three.js
  const threeModule = await import('three')
  THREE = threeModule
  const controlsModule = await import('three/addons/controls/OrbitControls.js')
  OrbitControls = controlsModule.OrbitControls

  const w = container.value.clientWidth
  const h = container.value.clientHeight

  // Scene
  scene = new THREE.Scene()
  scene.fog = new THREE.FogExp2(0x050816, 0.012)

  // Camera
  camera = new THREE.PerspectiveCamera(60, w / h, 0.1, 1000)
  camera.position.set(0, 8, 18)

  // Renderer
  renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  renderer.setSize(w, h)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.toneMapping = THREE.ACESFilmicToneMapping
  renderer.toneMappingExposure = 1.2
  container.value.appendChild(renderer.domElement)

  // Controls
  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.maxDistance = 40
  controls.minDistance = 5
  controls.autoRotate = true
  controls.autoRotateSpeed = 0.3

  // Raycaster
  raycaster = new THREE.Raycaster()
  mouse = new THREE.Vector2()
  raycaster.params.Points.threshold = 0.5

  // Groups
  starGroup = new THREE.Group()
  scene.add(starGroup)
  nebulaGroup = new THREE.Group()
  nebulaGroup.rotation.x = Math.PI * 0.1  // slight tilt for depth
  scene.add(nebulaGroup)

  createBackgroundStars()
  createDenseStarDust()
  createNebula()
  createGalaxyCore()

  // Events
  window.addEventListener('resize', onResize)
  if (props.interactive) {
    renderer.domElement.addEventListener('click', onClick)
    renderer.domElement.addEventListener('mousemove', onMouseMove)
  }

  loading.value = false
  buildStars()
  animate()
}

function createBackgroundStars() {
  const geometry = new THREE.BufferGeometry()
  const count = 2000
  const positions = new Float32Array(count * 3)
  const colors = new Float32Array(count * 3)
  for (let i = 0; i < count; i++) {
    const r = 50 + Math.random() * 100
    const theta = Math.random() * Math.PI * 2
    const phi = Math.random() * Math.PI
    positions[i * 3] = r * Math.sin(phi) * Math.cos(theta)
    positions[i * 3 + 1] = r * Math.sin(phi) * Math.sin(theta)
    positions[i * 3 + 2] = r * Math.cos(phi)
    const c = 0.5 + Math.random() * 0.5
    colors[i * 3] = c
    colors[i * 3 + 1] = c
    colors[i * 3 + 2] = c + Math.random() * 0.3
  }
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  geometry.setAttribute('color', new THREE.BufferAttribute(colors, 3))
  const material = new THREE.PointsMaterial({ size: 0.15, vertexColors: true, transparent: true, opacity: 0.8 })
  bgStars = new THREE.Points(geometry, material)
  scene.add(bgStars)
}

// 远景静态星尘层 — 纯均匀铺满全画布，不聚拢，做底色填充
function createDenseStarDust() {
  const DUST_COUNT = 12000          // 总粒子数，可调：增大则更密
  const INNER_R    = 8              // 最近距离
  const OUTER_R    = 120            // 最远距离
  const BASE_SIZE  = 0.045          // 基础点尺寸
  const SIZE_VAR    = 0.025         // 尺寸随机浮动 ±

  const geo = new THREE.BufferGeometry()
  const pos = new Float32Array(DUST_COUNT * 3)
  const col = new Float32Array(DUST_COUNT * 3)

  // 色板：极低饱和冷色，模拟真实深空背景星
  const palette = [
    [0.50, 0.52, 0.65],   // 冷灰蓝
    [0.45, 0.45, 0.58],   // 暗灰
    [0.55, 0.50, 0.60],   // 微紫灰
    [0.48, 0.55, 0.62],   // 暗青灰
    [0.60, 0.58, 0.55],   // 暖灰（少量亮点）
  ]

  for (let i = 0; i < DUST_COUNT; i++) {
    // 均匀球壳：r 在 [INNER_R, OUTER_R] 线性均匀
    const r     = INNER_R + Math.random() * (OUTER_R - INNER_R)
    // theta 均匀 [0, 2π]
    const theta = Math.random() * Math.PI * 2
    // phi 均匀球面（acos分布保证面积均匀）
    const phi   = Math.acos(2 * Math.random() - 1)

    pos[i * 3]     = r * Math.sin(phi) * Math.cos(theta)
    pos[i * 3 + 1] = r * Math.sin(phi) * Math.sin(theta)
    pos[i * 3 + 2] = r * Math.cos(phi)

    const c = palette[Math.floor(Math.random() * palette.length)]
    // 微小亮度浮动，避免完全一致
    const flicker = 0.85 + Math.random() * 0.15
    col[i * 3]     = c[0] * flicker
    col[i * 3 + 1] = c[1] * flicker
    col[i * 3 + 2] = c[2] * flicker
  }

  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3))
  geo.setAttribute('color',    new THREE.BufferAttribute(col, 3))

  const mat = new THREE.PointsMaterial({
    size: BASE_SIZE,
    vertexColors: true,
    transparent: true,
    opacity: 0.55,
    sizeAttenuation: true,
    depthWrite: false,
    blending: THREE.NormalBlending   // 不用 Additive，避免叠亮
  })

  starDust = new THREE.Points(geo, mat)
  starDust.frustumCulled = false     // 始终渲染，不被裁剪
  scene.add(starDust)
}

function createNebula() {
  const nebulaColors = [
    new THREE.Color(0x6c5ce7),
    new THREE.Color(0xfd79a8),
    new THREE.Color(0x00cec9),
    new THREE.Color(0x0984e3)
  ]

  // 旋臂数量和参数
  const ARM_COUNT = 3
  const ARM_SPREAD = 0.6

  // === 旋臂粒子 ===
  const armCount = 2500
  const armGeo = new THREE.BufferGeometry()
  const armPos = new Float32Array(armCount * 3)
  const armCol = new Float32Array(armCount * 3)

  for (let i = 0; i < armCount; i++) {
    const arm = Math.floor(Math.random() * ARM_COUNT)
    const baseAngle = (arm / ARM_COUNT) * Math.PI * 2
    const r = 1.5 + Math.pow(Math.random(), 0.5) * 14  // 更多粒子靠近中心
    const spiralAngle = baseAngle + r * 0.25  // 旋臂旋转角度
    const spread = (Math.random() - 0.5) * ARM_SPREAD * (1 + r * 0.1)
    const angle = spiralAngle + spread

    // 垂直方向：中心厚，边缘薄（类似真实星系盘面）
    const thickness = Math.max(0.3, 2.5 * (1 - r / 16))
    const y = (Math.random() - 0.5) * thickness * 2

    armPos[i * 3] = Math.cos(angle) * r
    armPos[i * 3 + 1] = y
    armPos[i * 3 + 2] = Math.sin(angle) * r

    const c = nebulaColors[Math.floor(Math.random() * nebulaColors.length)]
    armCol[i * 3] = c.r
    armCol[i * 3 + 1] = c.g
    armCol[i * 3 + 2] = c.b
  }

  armGeo.setAttribute('position', new THREE.BufferAttribute(armPos, 3))
  armGeo.setAttribute('color', new THREE.BufferAttribute(armCol, 3))
  const armMat = new THREE.PointsMaterial({
    size: 0.07, vertexColors: true, transparent: true, opacity: 0.35,
    blending: THREE.AdditiveBlending, depthWrite: false
  })
  nebulaGroup.add(new THREE.Points(armGeo, armMat))

  // === 弥散星云粒子（填补旋臂之间的空白，增加立体感）===
  const diffuseCount = 1500
  const diffGeo = new THREE.BufferGeometry()
  const diffPos = new Float32Array(diffuseCount * 3)
  const diffCol = new Float32Array(diffuseCount * 3)

  for (let i = 0; i < diffuseCount; i++) {
    const r = Math.pow(Math.random(), 0.6) * 13
    const theta = Math.random() * Math.PI * 2
    const y = (Math.random() - 0.5) * 4  // 比旋臂更厚，增加立体感

    diffPos[i * 3] = Math.cos(theta) * r + (Math.random() - 0.5) * 3
    diffPos[i * 3 + 1] = y
    diffPos[i * 3 + 2] = Math.sin(theta) * r + (Math.random() - 0.5) * 3

    const c = nebulaColors[Math.floor(Math.random() * nebulaColors.length)]
    diffCol[i * 3] = c.r * 0.6
    diffCol[i * 3 + 1] = c.g * 0.6
    diffCol[i * 3 + 2] = c.b * 0.6
  }

  diffGeo.setAttribute('position', new THREE.BufferAttribute(diffPos, 3))
  diffGeo.setAttribute('color', new THREE.BufferAttribute(diffCol, 3))
  const diffMat = new THREE.PointsMaterial({
    size: 0.05, vertexColors: true, transparent: true, opacity: 0.15,
    blending: THREE.AdditiveBlending, depthWrite: false
  })
  nebulaGroup.add(new THREE.Points(diffGeo, diffMat))
}

function createGalaxyCore() {
  const geometry = new THREE.SphereGeometry(0.8, 32, 32)
  const material = new THREE.MeshBasicMaterial({
    color: 0xffffff, transparent: true, opacity: 0.15
  })
  const core = new THREE.Mesh(geometry, material)
  scene.add(core)

  // Glow
  const glowGeo = new THREE.SphereGeometry(1.5, 32, 32)
  const glowMat = new THREE.MeshBasicMaterial({
    color: 0x6c5ce7, transparent: true, opacity: 0.08
  })
  const glow = new THREE.Mesh(glowGeo, glowMat)
  scene.add(glow)
}

function buildStars() {
  // Clear old stars
  while (starGroup.children.length) {
    const child = starGroup.children[0]
    if (child.geometry) child.geometry.dispose()
    if (child.material) child.material.dispose()
    starGroup.remove(child)
  }

  props.stars.forEach((star, index) => {
    const color = new THREE.Color(star.color || '#ffffff')
    const size = (star.size || 1) * 0.3

    // Star body
    const geometry = new THREE.SphereGeometry(size, 16, 16)
    const material = new THREE.MeshBasicMaterial({
      color, transparent: true, opacity: 0.9
    })
    const mesh = new THREE.Mesh(geometry, material)
    mesh.position.set(star.x || 0, star.y || 0, star.z || 0)
    mesh.userData = { ...star, index }
    starGroup.add(mesh)

    // Glow effect
    const glowGeo = new THREE.SphereGeometry(size * 2.5, 16, 16)
    const glowMat = new THREE.MeshBasicMaterial({
      color, transparent: true, opacity: 0.15, blending: THREE.AdditiveBlending, depthWrite: false
    })
    const glowMesh = new THREE.Mesh(glowGeo, glowMat)
    glowMesh.position.copy(mesh.position)
    starGroup.add(glowMesh)

    // Point light for each star
    const light = new THREE.PointLight(color, 0.5, 5)
    light.position.copy(mesh.position)
    starGroup.add(light)
  })
}

function animate() {
  animId = requestAnimationFrame(animate)

  // Rotate layers at different speeds for parallax depth
  if (nebulaGroup) {
    nebulaGroup.rotation.y += 0.0004
  }
  if (bgStars) {
    bgStars.rotation.y += 0.0001
  }
  // 星尘层：近乎静止，仅极微漂移制造景深感
  if (starDust) {
    starDust.rotation.y += 0.00002
  }

  // Pulse star glows
  const time = Date.now() * 0.001
  starGroup.children.forEach((child, i) => {
    if (child.isMesh && child.material.opacity < 0.5) {
      child.material.opacity = 0.1 + Math.sin(time * 2 + i) * 0.05
    }
  })

  controls.update()
  renderer.render(scene, camera)
}

function onClick(event) {
  if (!container.value) return
  const rect = renderer.domElement.getBoundingClientRect()
  mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
  mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1

  raycaster.setFromCamera(mouse, camera)
  const meshes = starGroup.children.filter(c => c.isMesh && c.userData.moodType)
  const intersects = raycaster.intersectObjects(meshes)

  if (intersects.length > 0) {
    const star = intersects[0].object.userData
    selectedStar.value = star
    emit('starClick', star)
  }
}

function onMouseMove(event) {
  if (!container.value) return
  const rect = renderer.domElement.getBoundingClientRect()
  mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
  mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1

  raycaster.setFromCamera(mouse, camera)
  const meshes = starGroup.children.filter(c => c.isMesh && c.userData.moodType)
  const intersects = raycaster.intersectObjects(meshes)
  renderer.domElement.style.cursor = intersects.length > 0 ? 'pointer' : 'default'
}

// #7: 递归释放 Three.js 对象的 GPU 资源
function disposeObject(obj) {
  if (!obj) return
  if (obj.geometry) obj.geometry.dispose()
  if (obj.material) {
    if (Array.isArray(obj.material)) {
      obj.material.forEach(m => m.dispose())
    } else {
      obj.material.dispose()
    }
  }
  if (obj.children) {
    [...obj.children].forEach(child => disposeObject(child))
  }
}

function onResize() {
  if (!container.value) return
  const w = container.value.clientWidth
  const h = container.value.clientHeight
  camera.aspect = w / h
  camera.updateProjectionMatrix()
  renderer.setSize(w, h)
}

watch(() => props.stars, () => {
  buildStars()
}, { deep: true })

onMounted(() => {
  nextTick(() => init().catch(e => console.error('Galaxy init failed:', e)))
})

onUnmounted(() => {
  if (animId) cancelAnimationFrame(animId)
  window.removeEventListener('resize', onResize)
  // #7: 释放所有 Three.js 对象的 GPU 资源
  disposeObject(starGroup)
  disposeObject(nebulaGroup)
  disposeObject(bgStars)
  disposeObject(starDust)
  if (scene) {
    scene.traverse(obj => {
      if (obj.geometry) obj.geometry.dispose()
      if (obj.material) {
        if (Array.isArray(obj.material)) obj.material.forEach(m => m.dispose())
        else obj.material.dispose()
      }
    })
  }
  if (renderer) {
    renderer.domElement.removeEventListener('click', onClick)
    renderer.domElement.removeEventListener('mousemove', onMouseMove)
    renderer.dispose()
    // 移除 canvas DOM
    if (renderer.domElement.parentElement) {
      renderer.domElement.parentElement.removeChild(renderer.domElement)
    }
  }
  if (controls) controls.dispose()
  scene = null; camera = null; renderer = null
  starGroup = null; nebulaGroup = null; bgStars = null; starDust = null
})
</script>

<style scoped>
.galaxy-scene {
  width: 100%;
  height: 100%;
  position: relative;
  min-height: 400px;
  background: radial-gradient(ellipse at center, #0d1137 0%, #050816 70%);
  border-radius: 16px;
  overflow: hidden;
}

.galaxy-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  background: rgba(0,0,0,0.3);
  backdrop-filter: blur(4px);
  cursor: pointer;
}

.star-detail {
  padding: 24px;
  width: 320px;
  cursor: default;
  animation: slideUp 0.3s ease;
}

.star-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.star-header h3 {
  color: var(--text-primary);
  font-size: 16px;
  margin-bottom: 2px;
}

.star-time {
  font-size: 12px;
  color: var(--text-muted);
}

.star-emoji {
  font-size: 32px;
}

.close-btn {
  margin-left: auto;
  background: none;
  border: none;
  color: var(--text-muted);
  font-size: 24px;
  cursor: pointer;
}

.star-intensity {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 13px;
  color: var(--text-secondary);
}

.intensity-bar {
  flex: 1;
  height: 6px;
  background: rgba(255,255,255,0.1);
  border-radius: 3px;
  overflow: hidden;
}

.intensity-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s;
}

.star-note {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  padding: 12px;
  background: rgba(255,255,255,0.03);
  border-radius: 8px;
}

.galaxy-hint {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: var(--text-muted);
  z-index: 5;
}

.galaxy-hint p:first-child {
  font-size: 24px;
  margin-bottom: 8px;
}

.galaxy-stats {
  position: absolute;
  bottom: 16px;
  right: 16px;
  font-size: 12px;
  color: var(--text-muted);
  background: rgba(0,0,0,0.3);
  padding: 4px 12px;
  border-radius: 8px;
  z-index: 5;
}

.galaxy-label {
  position: absolute;
  top: 16px;
  left: 16px;
  font-size: 13px;
  color: var(--text-secondary);
  background: rgba(0,0,0,0.3);
  padding: 6px 16px;
  border-radius: 8px;
  z-index: 5;
  display: flex;
  align-items: center;
  gap: 6px;
}
</style>
