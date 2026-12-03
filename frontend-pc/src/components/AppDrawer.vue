<script setup>
/**
 * 右侧抽屉：用于“查看某条记录 + 就地操作”的场景，保留列表上下文。
 * 顶部/底部固定，主体滚动；支持 Esc、遮罩点击关闭。
 */
import { onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' },
  width: { type: String, default: '560px' },
  closeOnBackdrop: { type: Boolean, default: true },
})
const emit = defineEmits(['close'])

function close() {
  emit('close')
}

function onKeydown(e) {
  if (!props.open || e.key !== 'Escape') return
  // 抽屉上层还有确认框 / 表单弹窗时，先让上层处理 Esc，避免连抽屉一起关掉
  if (document.querySelector('.confirm-root, .cw-overlay, .modal, .cw-preview-overlay')) return
  e.preventDefault()
  close()
}

watch(
  () => props.open,
  (open) => {
    document.body.classList.toggle('app-drawer-open', open)
  },
  { immediate: true },
)

onMounted(() => window.addEventListener('keydown', onKeydown))
onUnmounted(() => {
  window.removeEventListener('keydown', onKeydown)
  document.body.classList.remove('app-drawer-open')
})
</script>

<template>
  <Teleport to="body">
    <Transition name="app-drawer">
      <div v-if="open" class="app-drawer-root">
        <div
          class="app-drawer-mask"
          aria-hidden="true"
          @click="closeOnBackdrop && close()"
        ></div>
        <aside class="app-drawer" :style="{ width }" role="dialog" aria-modal="true" :aria-label="title">
          <header class="app-drawer-head">
            <div class="app-drawer-title-wrap">
              <h3 class="app-drawer-title">
                <slot name="title">{{ title }}</slot>
              </h3>
              <p v-if="subtitle" class="app-drawer-sub">{{ subtitle }}</p>
            </div>
            <div class="app-drawer-head-actions">
              <slot name="header-actions"></slot>
              <button class="app-drawer-close" type="button" aria-label="关闭" @click="close">×</button>
            </div>
          </header>
          <div class="app-drawer-body">
            <slot></slot>
          </div>
          <footer v-if="$slots.footer" class="app-drawer-foot">
            <slot name="footer"></slot>
          </footer>
        </aside>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.app-drawer-root {
  position: fixed;
  inset: 0;
  z-index: 1500;
  display: flex;
  justify-content: flex-end;
}
.app-drawer-mask {
  position: absolute;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  backdrop-filter: blur(1px);
}
.app-drawer {
  position: relative;
  max-width: 92vw;
  height: 100%;
  background: #fff;
  box-shadow: -18px 0 50px rgba(10, 22, 40, 0.22);
  display: flex;
  flex-direction: column;
  animation: drawer-in 0.22s cubic-bezier(0.2, 0.8, 0.2, 1);
}
@keyframes drawer-in {
  from { transform: translateX(28px); opacity: 0.6; }
  to { transform: translateX(0); opacity: 1; }
}
.app-drawer-head {
  flex: 0 0 auto;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  padding: 18px 22px;
  border-bottom: 1px solid var(--border-light, #eceff3);
  background: #fff;
}
.app-drawer-title-wrap { min-width: 0; }
.app-drawer-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--text, #1f2329);
  line-height: 1.4;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.app-drawer-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-3, #8b95a5);
  line-height: 1.55;
}
.app-drawer-head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 0 0 auto;
}
.app-drawer-close {
  width: 30px;
  height: 30px;
  border: none;
  border-radius: 4px;
  background: transparent;
  color: var(--text-3, #8b95a5);
  font-size: 22px;
  line-height: 1;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.app-drawer-close:hover {
  background: #eef2f6;
  color: var(--text, #1f2329);
}
.app-drawer-body {
  flex: 1 1 auto;
  overflow-y: auto;
  padding: 20px 22px 26px;
  background: #fff;
}
.app-drawer-foot {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  padding: 12px 22px;
  border-top: 1px solid var(--border-light, #eceff3);
  background: #fbfcfd;
}
.app-drawer-foot :deep(.drawer-foot-left) {
  margin-right: auto;
}
:global(body.app-drawer-open) {
  overflow: hidden;
}
.app-drawer-enter-active,
.app-drawer-leave-active {
  transition: opacity 0.18s ease;
}
.app-drawer-enter-from,
.app-drawer-leave-to {
  opacity: 0;
}
@media (max-width: 700px) {
  .app-drawer {
    width: 100% !important;
    max-width: 100vw;
  }
  .app-drawer-head { padding: 14px 16px; }
  .app-drawer-body { padding: 16px; }
}
</style>
