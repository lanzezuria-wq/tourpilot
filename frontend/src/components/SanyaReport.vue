<script setup>
import { computed, ref } from 'vue'
import records from '../data/sanya.json'
import { formatMonth, formatNumber } from '../data/tourism'
import MonthChart from './MonthChart.vue'
import Icon from './Icon.vue'

const year = ref('2025')
const month = ref('05')
const rows = computed(() => records.filter((row) => row.month.startsWith(year.value)))
const selected = computed(() => year.value + '-' + month.value)
const current = computed(() => rows.value.find((row) => row.month === selected.value))
const comparison = computed(() => {
  return records.find((row) => row.month.endsWith('-' + month.value) && row.month !== selected.value)
})
</script>

<template>
  <div class="report-tools">
    <div>
      <h2>三亚过夜游客接待情况</h2>
      <p class="caption">2024 年 1 月至 2025 年 12 月 · 三亚市旅游和文化广电体育局</p>
    </div>
    <div class="switches" role="group" aria-label="选择统计年份">
      <button
        v-for="option in ['2024', '2025']"
        :key="option"
        :aria-pressed="option === year"
        @click="year = option"
      >
        {{ option }} 年
      </button>
    </div>
  </div>

  <div class="reports">
    <MonthChart
      :rows="rows"
      :selected="selected"
      unit="万人次"
      total-label="12 个月报合计"
      @select="month = $event.slice(5)"
    />
    <section class="panel" aria-live="polite">
      <div class="panel-top">
        <h2>{{ formatMonth(selected) }}</h2>
        <a class="text-action" :href="current.source" target="_blank" rel="noopener noreferrer">
          月报原文
          <Icon name="external" :size="15" />
        </a>
      </div>
      <dl>
        <div>
          <dt>过夜游客</dt>
          <dd>{{ formatNumber(current.visits) }} 万人次</dd>
        </div>
        <div>
          <dt>国内过夜游客</dt>
          <dd>{{ formatNumber(current.domestic) }} 万人次</dd>
        </div>
        <div>
          <dt>入境过夜游客</dt>
          <dd>{{ formatNumber(current.inbound) }} 万人次</dd>
        </div>
        <div>
          <dt>过夜游客总花费</dt>
          <dd>{{ formatNumber(current.spending) }} 亿元</dd>
        </div>
      </dl>
      <div class="comparison">
        <h3>同月对照</h3>
        <p class="caption">
          {{ formatMonth(comparison.month) }}接待过夜游客
          <strong>{{ formatNumber(comparison.visits) }} 万人次</strong>。
        </p>
        <a class="text-action" :href="comparison.source" target="_blank" rel="noopener noreferrer">
          查看该月原文
          <Icon name="external" :size="15" />
        </a>
      </div>
    </section>
  </div>

  <p class="method caption">
    <strong>统计范围</strong>
    仅含在三亚过夜的游客。月报数值保留两位小数，分项相加与总数可能略有差异。月报合计仅供对照，年度数据以年报为准。
  </p>
</template>

<style scoped>
dl div {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  flex-wrap: wrap;
  padding-block: 17px;
  font-size: 14px;
  border-bottom: 1px solid var(--line);
}

dt {
  color: var(--muted);
}

dd {
  font-weight: 600;
}

.comparison {
  border-radius: 14px;
  background: var(--mist);
  padding: 18px;
  margin-top: 26px;
}

h3 {
  font-size: 16px;
  margin-bottom: 6px;
}

.comparison .text-action {
  margin-top: 12px;
}
@media (min-width: 961px) and (max-height: 800px) {
  dl div {
    padding-block: 12px;
  }

  .comparison {
    margin-top: 18px;
    padding: 14px;
  }
}
</style>
