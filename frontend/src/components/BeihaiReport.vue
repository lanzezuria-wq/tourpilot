<script setup>
import { computed, ref } from 'vue'
import { beihaiSeries, formatMonth, formatNumber } from '../data/tourism'
import MonthChart from './MonthChart.vue'

// 附件仅在本机使用，干净检出时其余页面仍能运行。
const local = import.meta.glob('../data/beihai.local.json', {
  eager: true,
  import: 'default',
})
const source = local['../data/beihai.local.json']
const fixedOnly = ref(false)
const selected = ref('2026-02')
const rows = computed(() => beihaiSeries(source || {}, fixedOnly.value))
const current = computed(() => rows.value.find((row) => row.month === selected.value))
</script>

<template>
  <div v-if="!current" class="empty-state" role="status">
    <p>北海附件尚未载入。可先查看广西各市或三亚过夜游客。</p>
    <p class="caption">本机可按项目说明运行 prepare-beihai.py 导入已核对的附件。</p>
  </div>
  <template v-else>
    <div class="report-tools">
      <div>
        <h2>北海客源地分布</h2>
        <p class="caption">2025 年 7 月至 2026 年 6 月 · 北海市旅游文体局</p>
      </div>
      <div class="switches" role="group" aria-label="客源地范围">
        <button :aria-pressed="!fixedOnly" @click="fixedOnly = false">每月所列 10 地</button>
        <button :aria-pressed="fixedOnly" @click="fixedOnly = true">固定 4 地</button>
      </div>
    </div>
    <div class="reports">
      <MonthChart
        :rows="rows"
        :selected="selected"
        unit="万人天"
        total-label="所选范围合计"
        @select="selected = $event"
      />

      <section class="panel" aria-live="polite">
        <div class="panel-top">
          <h2>{{ formatMonth(selected) }}</h2>
          <span class="total">{{ formatNumber(current.visits) }} 万人天</span>
        </div>
        <div class="rank origin muted">
          <span>客源地</span>
          <span>当月占比</span>
          <span>万人天</span>
        </div>
        <div v-for="item in current.origins" :key="item.name" class="rank origin">
          <span>{{ item.name }}</span>
          <span class="bar-value">
            <span class="rail">
              <i :style="{ width: item.share + '%' }"></i>
            </span>
            {{ item.share.toFixed(1) }}%
          </span>
          <strong>{{ formatNumber(item.visits) }}</strong>
        </div>
      </section>
    </div>
    <p class="method caption">
      <strong>{{ fixedOnly ? '固定 4 地' : '每月所列 10 地' }}</strong>
      {{ fixedOnly
        ? '仅比较连续出现的广东、江苏、四川和湖南，方便观察同一组地区的月度变化。'
        : '每月所列客源地会变化。合计只覆盖当月列出的地区，未列出的地区没有补零。' }}
      万人天衡量停留规模，不能直接当作全市游客人次。
    </p>
  </template>
</template>

<style scoped>
.origin {
  grid-template-columns: 48px minmax(72px, 1fr) 64px;
}

.bar-value {
  display: grid;
  align-items: center;
  grid-template-columns: 1fr 48px;
  font-size: 13px;
  text-align: right;
  gap: 6px;
  color: var(--muted);
}

.muted + .origin i {
  background: var(--primary);
}
</style>
