<template>
  <div id="app-container">
    <transition name="slide-down">
      <Navbar v-if="userStore.token" />
    </transition>
    <main :class="{ 'has-nav': userStore.token }">
      <router-view v-slot="{ Component, route }">
        <transition :name="route.meta.transition || 'slide-up'" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { useUserStore } from './stores/user'
import Navbar from './components/Navbar.vue'

const userStore = useUserStore()
</script>

<style scoped>
#app-container {
  min-height: 100vh;
}

main.has-nav {
  padding-top: 64px;
}

.slide-down-enter-active {
  transition: all 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}
.slide-down-leave-active {
  transition: all 0.2s ease;
}
.slide-down-enter-from {
  opacity: 0; transform: translateY(-100%);
}
.slide-down-leave-to {
  opacity: 0; transform: translateY(-100%);
}

.slide-up-enter-active {
  transition: all 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}
.slide-up-leave-active {
  transition: all 0.2s ease;
}
.slide-up-enter-from {
  opacity: 0; transform: translateY(20px);
}
.slide-up-leave-to {
  opacity: 0; transform: translateY(-10px);
}
</style>
