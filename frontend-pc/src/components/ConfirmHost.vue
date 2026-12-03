<script setup>
/**
 * 全局确认弹窗宿主：由 utils/confirm.js 的 confirm() 驱动，
 * 挂在 App.vue 根部，页面里无需重复引入弹窗组件。
 */
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { acceptConfirm, cancelConfirm, confirmState } from '../utils/confirm'

const confirmButton = ref(null)

function onKeydown(e) {
  if (!confirmState.open) return
  if (e.key === 'Escape') {
    e.preventDefault()
    cancelConfirm()
  } else if (e.key === 'Enter') {
    e.preventDefault()
    acceptConfirm()
  }
}

watch(
  () => confirmState.open,
  async (open) => {
    if (open) {
      await nextTick()
      confirmButton.value?.focus()
    }
  },
)

onMounted(() => window.addEventListener('keydown', onKeydown))
onUnmounted(() => window.removeEventListener('keydown', onKeydown))
</script>

<template>
  <Teleport to="body">
    <Transition name="confirm-fade">
      <div v-if="confirmState.open" class="confirm-root">
        <div class="confirm-mask" @click="cancelConfirm"></div>
        <div
          class="confirm-dialog"
          role="alertdialog"
          aria-modal="true"
          :aria-label="confirmState.title"
        >
          <div class="confirm-icon" :class="{ 'is-danger': confirmState.danger }" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path v-if="confirmState.danger" d="M12 3l9 16H3z" />
              <template v-else>
                <circle cx="12" cy="12" r="9" />
                <path d="M12 7.5v5M12 16.5h.01" />
              </template>
              <path v-if="confirmState.danger" d="M12 9v5M12 17.2h.01" />
            </svg>
          </div>
          <div class="confirm-main">
            <h3>{{ confirmState.title }}</h3>
            <p v-if="confirmState.message" class="confirm-message">{{ confirmState.message }}</p>
          </div>
          <footer class="confirm-actions">
            <button class="btn btn-ghost" type="button" @click="cancelConfirm">
              {{ confirmState.cancelText }}
            </button>
            <button
              ref="confirmButton"
              class="btn"
              :class="confirmState.danger ? 'btn-danger-solid' : 'btn-primary'"
              type="button"
              @click="acceptConfirm"
            >
              {{ confirmState.confirmText }}
            </button>
          </footer>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.confirm-root {
  position: fixed;
  inset: 0;
  z-index: 4000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.confirm-mask {
  position: absolute;
  inset: 0;
  background: rgba(15, 23, 42, 0.46);
}
.confirm-dialog {
  position: relative;
  width: min(460px, 100%);
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 22px 60px rgba(10, 22, 40, 0.32);
  padding: 22px 24px 18px;
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 4px 14px;
}
.confirm-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--primary-light, #eaf2fb);
  color: var(--primary, #1a5fb4);
  margin-top: 2px;
}
.confirm-icon.is-danger {
  background: #fdf1f0;
  color: var(--red, #c0392b);
}
.confirm-icon svg {
  width: 20px;
  height: 20px;
}
.confirm-main h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text, #1f2329);
  line-height: 1.45;
}
.confirm-message {
  margin-top: 6px;
  font-size: 13px;
  color: var(--text-2, #5c6675);
  line-height: 1.7;
  white-space: pre-line;
}
.confirm-actions {
  grid-column: 1 / -1;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 18px;
}
.btn-danger-solid {
  background: var(--red, #c0392b);
  border-color: var(--red, #c0392b);
  color: #fff;
}
.btn-danger-solid:hover {
  background: #a93226;
  border-color: #a93226;
}
.confirm-fade-enter-active,
.confirm-fade-leave-active {
  transition: opacity 0.16s ease;
}
.confirm-fade-enter-active .confirm-dialog,
.confirm-fade-leave-active .confirm-dialog {
  transition: transform 0.18s ease, opacity 0.18s ease;
}
.confirm-fade-enter-from,
.confirm-fade-leave-to {
  opacity: 0;
}
.confirm-fade-enter-from .confirm-dialog,
.confirm-fade-leave-to .confirm-dialog {
  transform: translateY(6px) scale(0.98);
  opacity: 0;
}
</style>
