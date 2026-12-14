<template>
  <router-view />
  <GlobalShoppingCart v-if="authStore.isAuthenticated" />
  <GlobalAiAssistant v-if="authStore.isAuthenticated" />
</template>

<script setup lang="ts">
import GlobalAiAssistant from '@/components/global/GlobalAiAssistant.vue'
import GlobalShoppingCart from '@/components/global/GlobalShoppingCart.vue'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()
</script>

<style>
html,
body,
#app {
  height: 100%;
  width: 100%;
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
