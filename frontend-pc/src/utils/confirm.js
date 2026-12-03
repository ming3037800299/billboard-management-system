/**
 * 全局确认弹窗：用 Promise 方式替代 window.confirm，
 * 让危险操作（删除 / 作废 / 结束合同）保持统一的视觉与可读性。
 *
 *   const ok = await confirm({ title: '删除广告牌', message: '...', danger: true })
 */
import { reactive } from 'vue'

export const confirmState = reactive({
  open: false,
  title: '请确认',
  message: '',
  confirmText: '确定',
  cancelText: '取消',
  danger: false,
  _resolve: null,
})

function settle(value) {
  const resolve = confirmState._resolve
  confirmState._resolve = null
  confirmState.open = false
  if (resolve) resolve(value)
}

/** 打开确认弹窗，返回 true=确认，false=取消。 */
export function confirm(options = {}) {
  if (typeof options === 'string') options = { message: options }
  // 前一个确认框未关闭时按取消处理，避免 Promise 悬空
  if (confirmState._resolve) settle(false)
  confirmState.title = options.title || '请确认'
  confirmState.message = options.message || ''
  confirmState.confirmText = options.confirmText || '确定'
  confirmState.cancelText = options.cancelText || '取消'
  confirmState.danger = !!options.danger
  confirmState.open = true
  return new Promise((resolve) => {
    confirmState._resolve = resolve
  })
}

export function acceptConfirm() {
  settle(true)
}

export function cancelConfirm() {
  settle(false)
}
