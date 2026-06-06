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
      <p>&#x1F30C; 你的星系还是空的</p>
      <p>记录第一个情绪，点亮你的第一颗星</p>
    </div>

    <div class="galaxy-stats" v-if="stars.length > 0">
      <span>{{ stars.length }} 颗星</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/addons/controls/OrbitControls.js'

const props = defineProps({
  stars: { type: Array, default: () => [] },
  interactive: { type: Boolean, default: true }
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
let starGroup, nebulaParticles, bgStars
let raycaster, mouse

function init() {
  if (!container.value) return
  const w = container.value.clientWidth
  const h = container.value.clientHeight

  // Scene
  scene = new THREE.Scene()
  scene.fog = new THREE.FogExp2(0x050816, 0.02)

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

  createBackgroundStars()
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

function createNebula() {
  const geometry = new THREE.BufferGeometry()
  const count = 3000
  const positions = new Float32Array(count * 3)
  const colors = new Float32Array(count * 3)

  const nebulaColors = [
    new THREE.Color(0x6c5ce7),
    new THREE.Color(0xfd79a8),
    new THREE.Color(0x00cec9),
    new THREE.Color(0x0984e3)
  ]

  for (let i = 0; i < count; i++) {
    const r = 2 + Math.random() * 12
    const theta = Math.random() * Math.PI * 2
    const y = (Math.random() - 0.5) * 3
    positions[i * 3] = Math.cos(theta) * r + (Math.random() - 0.5) * 2
    positions[i * 3 + 1] = y
    positions[i * 3 + 2] = Math.sin(theta) * r + (Math.random() - 0.5) * 2

    const c = nebulaColors[Math.floor(Math.random() * nebulaColors.length)]
    colors[i * 3] = c.r
    colors[i * 3 + 1] = c.g
    colors[i * 3 + 2] = c.b
  }

  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  geometry.setAttribute('color', new THREE.BufferAttribute(colors, 3))
  const material = new THREE.PointsMaterial({
    size: 0.08, vertexColors: true, transparent: true, opacity: 0.3,
    blending: THREE.AdditiveBlending, depthWrite: false
  })
  nebulaParticles = new THREE.Points(geometry, material)
  scene.add(nebulaParticles)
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

  // Rotate nebula slowly
  if (nebulaParticles) {
    nebulaParticles.rotation.y += 0.0005
  }
  if (bgStars) {
    bgStars.rotation.y += 0.0001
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
  nextTick(() => init())
})

onUnmounted(() => {
  if (animId) cancelAnimationFrame(animId)
  window.removeEventListener('resize', onResize)
  if (renderer) {
    renderer.domElement.removeEventListener('click', onClick)
    renderer.domElement.removeEventListener('mousemove', onMouseMove)
    renderer.dispose()
  }
  if (controls) controls.dispose()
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
</style>
