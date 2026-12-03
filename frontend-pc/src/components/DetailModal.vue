<script setup>
/**
 * 广告牌详情弹窗：
 *   - 图片画廊（主图 + 缩略图切换，支持键盘 ← → 翻图、Esc 关闭）
 *   - 完整参数表（空值行自动隐藏）、报价、描述
 *   - 底部操作按钮：地图定位 / 关闭
 */
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { fmtDateTime, fmtPrice, statusInfo } from '../utils/format'
import { toast } from '../utils/toast'

const props = defineProps({
  /** 广告牌视图对象 */
  item: { type: Object, required: true },
  /** 数据库维护模块配置的扩展字段元数据 */
  fields: { type: Array, default: () => [] },
})

const emit = defineEmits(['close', 'locate', 'consult'])

const images = computed(() => props.item.images || [])
const imageMeta = computed(() => props.item.imageMeta || [])
const activeIndex = ref(0)
const st = computed(() => statusInfo(props.item.status))

/** 状态说明：让访客一眼看懂“现在能不能租、下一步做什么”。 */
const statusNotice = computed(() => {
  switch (props.item.status) {
    case 'AVAILABLE':
      return { tone: 'ok', text: '当前可租赁，可预约投放。建议让 AI 结合位置和预算给出投放方案。' }
    case 'RESERVED':
      return { tone: 'warn', text: '该点位已被预定，暂不能重复预定；可让 AI 推荐同路段相似点位。' }
    case 'RENTED':
      return { tone: 'danger', text: '该点位已出租；可让 AI 推荐同路段或同价位仍可租的点位。' }
    case 'PAUSED':
      return { tone: 'muted', text: '该点位暂停出租；可稍后再来，或先咨询其他可租点位。' }
    default:
      return { tone: 'muted', text: '该点位状态待确认，可咨询运营人员。' }
  }
})

const consultLabel = computed(() =>
  props.item.status === 'AVAILABLE' ? '让 AI 评估这个点位' : '找相似的可租点位',
)

async function copyCode() {
  const code = props.item.code || ''
  if (!code) return
  try {
    await navigator.clipboard.writeText(code)
    toast('广告牌编号已复制')
  } catch (e) {
    const input = document.createElement('textarea')
    input.value = code
    document.body.appendChild(input)
    input.select()
    try {
      document.execCommand('copy')
      toast('广告牌编号已复制')
    } catch (err) {
      toast('复制失败，请手动复制编号', 'error')
    } finally {
      document.body.removeChild(input)
    }
  }
}

/** 当前主图对应的分类 / 封面信息（历史数据无元信息时不显示）。 */
const activeMeta = computed(() =>
  imageMeta.value.find((m) => m.url === images.value[activeIndex.value]) || null)

function metaOf(url) {
  return imageMeta.value.find((m) => m.url === url) || null
}

// 同组件切换到另一条广告牌 / 图片数量变化时重置画廊索引，避免越界显示空白
watch(() => props.item?.id, () => {
  activeIndex.value = 0
})
watch(images, (list) => {
  if (activeIndex.value >= list.length) activeIndex.value = 0
})

const hasCoord = computed(
  () => props.item.longitude != null && props.item.latitude != null,
)

/** 报价展示：未填写时显示"面议"。 */
const priceText = computed(() =>
  props.item.price == null ? '面议' : '¥' + fmtPrice(props.item.price),
)

/** 扩展字段展示值（仅展示有值且允许前台展示的字段）。 */
function extraFieldText(field, value) {
  if (value === null || value === undefined || value === '') return ''
  if (field.inputType === 'BOOLEAN') {
    const truthy = value === true || value === 1 || value === '1' || value === 'true'
    const falsy = value === false || value === 0 || value === '0' || value === 'false'
    if (truthy) return '是'
    if (falsy) return '否'
    return ''
  }
  if (field.inputType === 'DATETIME') return String(value).replace('T', ' ')
  return String(value)
}

const extraRows = computed(() => (props.fields || [])
  .map((field) => ({
    label: field.label,
    value: extraFieldText(field, props.item.extraValues?.[field.fieldName]),
    wide: field.inputType === 'TEXTAREA',
  }))
  .filter((row) => row.value !== ''))

/** 参数表数据（空值行由模板过滤掉）。 */
const rows = computed(() => {
  const it = props.item
  return [
    { label: '广告牌编号', value: it.code },
    { label: '租赁状态', value: st.value.label },
    { label: '所在公路', value: it.road },
    { label: '所属路段', value: it.section },
    { label: '详细位置', value: it.address, wide: true },
    {
      label: '经纬度坐标',
      value: hasCoord.value ? `${it.longitude}, ${it.latitude}` : '暂未标注坐标',
      wide: true,
      muted: !hasCoord.value,
    },
    { label: '尺寸规格', value: it.size },
    { label: '画面材质', value: it.material },
    { label: '可视面积', value: it.visibleArea },
    { label: '主要受众', value: it.audience },
    ...extraRows.value,
    { label: '计费周期', value: it.priceUnit },
    { label: '报价说明', value: it.priceNote, wide: true },
    { label: '创建时间', value: fmtDateTime(it.createdAt) },
    { label: '最近更新', value: fmtDateTime(it.updatedAt) },
  ].filter((r) => r.value !== null && r.value !== undefined && r.value !== '')
})

/** 键盘翻图（仅在多图时生效）。 */
function step(delta) {
  const len = images.value.length
  if (len < 2) return
  activeIndex.value = (activeIndex.value + delta + len) % len
}

function onKeydown(e) {
  if (e.key === 'Escape') {
    emit('close')
  } else if (e.key === 'ArrowLeft') {
    step(-1)
  } else if (e.key === 'ArrowRight') {
    step(1)
  }
}

onMounted(() => window.addEventListener('keydown', onKeydown))
onUnmounted(() => window.removeEventListener('keydown', onKeydown))
</script>

<template>
  <div class="modal" role="dialog" aria-modal="true" :aria-label="item.name">
    <div class="modal-mask" @click="emit('close')"></div>
    <div class="modal-card">
      <div class="modal-head">
        <span class="modal-head-title">广告牌详情</span>
        <button class="modal-close" type="button" title="关闭" @click="emit('close')">×</button>
      </div>

      <div class="modal-body">
        <!-- 图片画廊 -->
        <div
          class="detail-gallery"
          :style="images.length > 1 ? null : { gridTemplateColumns: '1fr' }"
        >
          <div class="detail-main-img">
            <img v-if="images.length" :src="images[activeIndex]" :alt="item.name">
            <div v-else class="detail-img-empty">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="4" width="18" height="11" rx="1" />
                <path d="M8 20l2-5M16 20l-2-5M6 20h4M14 20h4" />
              </svg>
              <span>暂无实拍图</span>
            </div>
            <span class="badge" :class="st.cls">{{ st.label }}</span>
            <span v-if="activeMeta" class="detail-img-cat">
              {{ activeMeta.categoryLabel }}<template v-if="activeMeta.cover"> · 封面</template>
            </span>
          </div>

          <div v-if="images.length > 1" class="detail-thumbs">
            <div
              v-for="(img, i) in images"
              :key="img + i"
              class="detail-thumb"
              :class="{ active: i === activeIndex }"
              :title="metaOf(img) ? metaOf(img).categoryLabel + (metaOf(img).cover ? '（封面）' : '') : '第 ' + (i + 1) + ' 张'"
              @click="activeIndex = i"
            >
              <img :src="img" :alt="item.name + ' 图片 ' + (i + 1)">
              <span v-if="metaOf(img) && metaOf(img).cover" class="detail-thumb-cover">封</span>
            </div>
          </div>
        </div>

        <!-- 标题 + 报价 -->
        <div class="detail-head">
          <div>
            <div class="detail-title">{{ item.name }}</div>
            <div class="detail-code">
              编号：{{ item.code }}
              <button class="detail-copy-btn" type="button" @click="copyCode">复制</button>
            </div>
          </div>
          <div class="detail-price">
            <span class="price-num">{{ priceText }}</span>
            <span class="price-unit">{{ item.priceUnit || '' }}</span>
          </div>
        </div>

        <!-- 状态说明：能租 / 不能租，以及下一步建议 -->
        <div class="detail-status-notice" :class="'tone-' + statusNotice.tone">
          <span class="notice-dot" aria-hidden="true"></span>
          <span>{{ statusNotice.text }}</span>
        </div>

        <!-- 参数表 -->
        <div class="detail-info">
          <div
            v-for="r in rows"
            :key="r.label"
            class="info-item"
            :class="{ wide: r.wide }"
          >
            <div class="info-label">{{ r.label }}</div>
            <div class="info-value" :class="{ muted: r.muted }">{{ r.value }}</div>
          </div>
        </div>

        <!-- 描述 -->
        <div v-if="item.description" class="detail-desc">{{ item.description }}</div>
      </div>

      <!-- 操作 -->
      <div class="detail-actions">
        <button class="btn btn-ghost" type="button" @click="emit('close')">关闭</button>
        <button
          class="btn btn-ghost"
          type="button"
          :disabled="!hasCoord"
          :title="hasCoord ? '在地图中查看位置' : '该广告牌暂未标注坐标'"
          @click="emit('locate', item)"
        >在地图中查看位置</button>
        <button
          class="btn btn-primary"
          type="button"
          @click="emit('consult', item)"
        >{{ consultLabel }}</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.detail-copy-btn {
  margin-left: 8px;
  height: 20px;
  padding: 0 7px;
  border: 1px solid var(--border);
  border-radius: 10px;
  background: #fff;
  color: var(--text-3);
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
}
.detail-copy-btn:hover {
  border-color: var(--primary-border);
  color: var(--primary);
}
.detail-status-notice {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin: 12px 0 2px;
  padding: 10px 12px;
  border-radius: 5px;
  background: #f5f8fb;
  border: 1px solid var(--border-light);
  color: var(--text-2);
  font-size: 12.5px;
  line-height: 1.65;
}
.detail-status-notice.tone-ok {
  background: #f1faf4;
  border-color: #cfe9d9;
  color: #1f7a45;
}
.detail-status-notice.tone-warn {
  background: #fff9ef;
  border-color: #ecd9b5;
  color: #91600f;
}
.detail-status-notice.tone-danger {
  background: #fdf3f2;
  border-color: #efc9c5;
  color: #a93226;
}
.detail-status-notice.tone-muted {
  background: #f6f7f9;
  border-color: #e3e7ec;
  color: #5c6675;
}
.notice-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
  margin-top: 7px;
  flex: 0 0 auto;
}
.detail-actions { flex-wrap: wrap; }
</style>
