<script setup>
/**
 * 流程步骤条：用于预定 → 合同 → 签署 → 归档 → 完成的状态可视化。
 * steps: [{ key, label }]；current: 当前所处步骤索引；state: normal|cancelled|void。
 */
const props = defineProps({
  steps: { type: Array, required: true },
  current: { type: Number, default: 0 },
  state: { type: String, default: 'normal' },
  compact: { type: Boolean, default: false },
  terminalLabel: { type: String, default: '' },
})

function stepClass(index) {
  // current < 0 表示只作为流程示意，不标出当前步骤
  const current = props.current < 0
    ? -1
    : Math.max(0, Math.min(props.current, props.steps.length - 1))
  return {
    'is-done': index < current,
    'is-current': index === current,
    'is-terminal': index === current && props.state !== 'normal',
  }
}
</script>

<template>
  <div class="flow-steps" :class="{ 'is-compact': compact, ['state-' + state]: state !== 'normal' }">
    <div
      v-for="(step, index) in steps"
      :key="step.key"
      class="flow-step"
      :class="stepClass(index)"
    >
      <span class="flow-dot" aria-hidden="true">
        <svg v-if="index < current" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
          <path d="M5 12.5l4.5 4.5L19 7" />
        </svg>
        <svg v-else-if="index === current && state !== 'normal'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round">
          <path d="M7 7l10 10M17 7L7 17" />
        </svg>
        <span v-else>{{ index + 1 }}</span>
      </span>
      <span class="flow-label">{{ step.label }}</span>
      <span v-if="index < steps.length - 1" class="flow-line" aria-hidden="true"></span>
    </div>
    <span v-if="terminalLabel" class="flow-terminal">{{ terminalLabel }}</span>
  </div>
</template>

<style scoped>
.flow-steps {
  display: flex;
  align-items: flex-start;
  gap: 0;
  width: 100%;
  padding: 2px 0;
}
.flow-step {
  position: relative;
  flex: 1 1 0;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.flow-dot {
  position: relative;
  z-index: 1;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 1.5px solid var(--border, #dcdfe6);
  background: #fff;
  color: var(--text-3, #8b95a5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  transition: all 0.16s ease;
}
.flow-dot svg { width: 14px; height: 14px; }
.flow-label {
  margin-top: 7px;
  font-size: 12px;
  color: var(--text-3, #8b95a5);
  line-height: 1.35;
  white-space: nowrap;
}
.flow-line {
  position: absolute;
  top: 13px;
  left: calc(50% + 15px);
  width: calc(100% - 30px);
  height: 1.5px;
  background: var(--border-light, #eceff3);
}
.flow-step.is-done .flow-dot {
  background: var(--primary, #1a5fb4);
  border-color: var(--primary, #1a5fb4);
  color: #fff;
}
.flow-step.is-done .flow-line {
  background: var(--primary-border, #b8d1ea);
}
.flow-step.is-current .flow-dot {
  border-color: var(--primary, #1a5fb4);
  color: var(--primary, #1a5fb4);
  background: var(--primary-light, #eaf2fb);
  box-shadow: 0 0 0 4px rgba(26, 95, 180, 0.1);
}
.flow-step.is-current .flow-label {
  color: var(--primary, #1a5fb4);
  font-weight: 600;
}
.flow-step.is-terminal .flow-dot {
  border-color: var(--red, #c0392b);
  color: #fff;
  background: var(--red, #c0392b);
  box-shadow: 0 0 0 4px rgba(192, 57, 43, 0.1);
}
.flow-step.is-terminal .flow-label {
  color: var(--red, #c0392b);
  font-weight: 600;
}
.flow-terminal {
  display: none;
}

/* 紧凑模式：表格/列表里使用，只留小圆点，当前步骤文字外显 */
.flow-steps.is-compact {
  align-items: center;
  gap: 4px;
  width: auto;
}
.is-compact .flow-step {
  flex: 0 0 auto;
  flex-direction: row;
  gap: 0;
}
.is-compact .flow-dot {
  width: 18px;
  height: 18px;
  font-size: 10px;
  border-width: 1px;
}
.is-compact .flow-dot svg { width: 10px; height: 10px; }
.is-compact .flow-label {
  display: none;
}
.is-compact .flow-line {
  position: static;
  width: 14px;
  height: 1.5px;
  margin: 0 2px;
}
.is-compact .flow-step.is-current .flow-label {
  display: inline;
  margin: 0 0 0 5px;
  font-size: 11px;
  white-space: nowrap;
}
</style>
