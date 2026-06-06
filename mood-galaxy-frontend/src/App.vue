<template>
  <div id="app-container">
    <Navbar v-if="userStore.token" />
    <main :class="{ 'has-nav': userStore.token }">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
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
</style>
