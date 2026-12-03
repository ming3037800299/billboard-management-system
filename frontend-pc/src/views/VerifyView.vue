<script setup>
/**
 * 公开合同验真页：/verify/:code
 * 通过合同验真码查询合同要素，不展示合同文件与签署令牌。
 */
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api'

const route = useRoute()
const code = computed(() => String(route.params.code || '').toUpperCase())
const loading = ref(true)
const result = ref(null)
const error = ref('')

function money(value) {
  if (value == null || value === '') return '—'
  const n = Number(value)
  return Number.isNaN(n)
    ? String(value)
    : '¥' + n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function date(value) {
  return value ? String(value).slice(0, 10) : '—'
}

function time(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    result.value = await api.contractVerify(code.value)
  } catch (e) {
    error.value = e.message || '验真查询失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="verify-page">
    <header class="verify-top">
      <div class="verify-brand">
        <span class="verify-logo">牌</span>
        <div>
          <strong>公路广告牌租赁定位系统</strong>
          <span>合同验真 · 电子签署存证</span>
        </div>
      </div>
      <a href="/" class="verify-home">返回首页</a>
    </header>

    <main class="verify-main">
      <div v-if="loading" class="verify-state">正在查询合同验真信息…</div>
      <div v-else-if="error" class="verify-state error">{{ error }}</div>

      <section v-else class="verify-card">
        <div class="verify-head">
          <div>
            <h1>合同验真</h1>
            <p>验真码：<code>{{ code }}</code></p>
          </div>
          <span class="verify-badge" :class="result?.valid ? 'ok' : 'bad'">
            {{ result?.valid ? '验真通过' : '验真失败' }}
          </span>
        </div>

        <div v-if="!result?.valid" class="verify-invalid">
          <strong>{{ result?.message || '未找到该验真码对应的合同' }}</strong>
          <p>请核对验真码是否完整，或联系合同甲方确认。</p>
        </div>

        <template v-else>
          <div class="verify-grid">
            <div><span>合同编号</span><strong>{{ result.contractNo }}</strong></div>
            <div><span>合同状态</span><strong>{{ result.statusLabel }}</strong></div>
            <div><span>广告牌</span><strong>{{ result.billboardName || '—' }}</strong></div>
            <div><span>广告牌编号</span><strong>{{ result.billboardCode || '—' }}</strong></div>
            <div><span>承租方</span><strong>{{ result.tenantName || '—' }}</strong></div>
            <div><span>合同金额</span><strong>{{ money(result.totalAmount) }}</strong></div>
            <div><span>投放期限</span><strong>{{ date(result.startDate) }} 至 {{ date(result.endDate) }}</strong></div>
            <div><span>签署人</span><strong>{{ result.signerName || '—' }}</strong></div>
            <div><span>签署时间</span><strong>{{ time(result.signedAt) }}</strong></div>
            <div><span>存证更新时间</span><strong>{{ time(result.updatedAt) }}</strong></div>
          </div>
          <p class="verify-note">
            本页仅展示合同要素，用于核验合同编号与签署状态；合同正文请通过甲方提供的合同文件查看。
          </p>
        </template>
      </section>
    </main>
  </div>
</template>

<style scoped>
.verify-page { min-height: 100vh; background: #f3f6fa; color: #1f2937; }
.verify-top {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  background: #0f2742;
  color: #fff;
}
.verify-brand { display: flex; align-items: center; gap: 10px; }
.verify-logo {
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  border-radius: 6px;
  background: linear-gradient(135deg, #2d6cdf, #5aa0ff);
  font-weight: 700;
}
.verify-brand strong { display: block; font-size: 14px; }
.verify-brand span { display: block; font-size: 11px; color: #9fb6d1; margin-top: 2px; }
.verify-home { color: #cfe0f5; font-size: 13px; text-decoration: none; }
.verify-home:hover { color: #fff; }
.verify-main { max-width: 860px; margin: 42px auto; padding: 0 18px; }
.verify-card {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow: 0 10px 30px rgba(15, 39, 66, 0.06);
  padding: 28px 30px 24px;
}
.verify-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; }
.verify-head h1 { margin: 0; font-size: 22px; }
.verify-head p { margin: 8px 0 0; color: #64748b; font-size: 13px; }
.verify-head code { color: #1d4ed8; font-weight: 600; }
.verify-badge { padding: 6px 12px; border-radius: 999px; font-size: 13px; font-weight: 600; }
.verify-badge.ok { background: #e8f7ee; color: #15803d; border: 1px solid #b7e4c7; }
.verify-badge.bad { background: #fdecec; color: #b91c1c; border: 1px solid #f5c2c2; }
.verify-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px 24px;
  margin-top: 24px;
}
.verify-grid div { border-bottom: 1px dashed #e5eaf1; padding-bottom: 10px; }
.verify-grid span { display: block; color: #7a8899; font-size: 12px; margin-bottom: 3px; }
.verify-grid strong { font-size: 13.5px; font-weight: 500; }
.verify-note { margin: 20px 0 0; color: #8a97a8; font-size: 12px; line-height: 1.7; }
.verify-invalid { margin-top: 24px; padding: 18px; background: #fff7f7; border: 1px solid #f6d5d5; border-radius: 6px; }
.verify-invalid strong { color: #b91c1c; }
.verify-invalid p { margin: 8px 0 0; color: #8a5a5a; font-size: 12.5px; }
.verify-state { padding: 60px 20px; text-align: center; color: #64748b; }
.verify-state.error { color: #b91c1c; }
@media (max-width: 640px) {
  .verify-grid { grid-template-columns: 1fr; }
  .verify-card { padding: 22px 18px; }
  .verify-top { padding: 0 16px; }
}
</style>
