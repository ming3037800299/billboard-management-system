<script setup>
// 根组件：路由视图 + 全局 toast 提示宿主 + 全局确认弹窗
import { toasts } from './utils/toast'
import ConfirmHost from './components/ConfirmHost.vue'
</script>

<template>
  <router-view />
  <div class="toast-host">
    <div v-for="t in toasts" :key="t.id" class="toast" :class="{ 'toast-error': t.type === 'error' }">
      {{ t.message }}
    </div>
  </div>
  <ConfirmHost />
</template>
