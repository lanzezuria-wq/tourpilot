<script setup>
import { computed, ref, watch } from 'vue'
import records from '../data/guangxi.json'
import { destinations } from '../data/destinations'
import { formatNumber, rankCities } from '../data/tourism'

const props = defineProps({
  city: String,
})

const years = [...new Set(records.map((record) => record.year))].sort((a, b) => b - a)
const selectedYear = ref(years[0])
const selectedCity = ref('南宁')
const metric = ref('visits')
const unit = computed(() => metric.value === 'visits' ? '万人次' : '亿元')
const ranking = computed(() => rankCities(records, selectedYear.value, metric.value))
const history = computed(() => {
  return records.filter((row) => row.city === selectedCity.value).sort((a, b) => b.year - a.year)
})

watch(() => props.city, (slug) => {
  const matched = destinations.find((item) => item.slug === slug && item.province === '广西')
  selectedCity.value = matched?.name || '南宁'
}, { immediate: true })
</script>

<template>
  <div class="report-tools">
    <div>
      <h2>广西 14 市年度对比</h2>
      <p class="caption">2010 至 2024 年 · 《广西统计年鉴》2018、2025 版</p>
    </div>
    <div class="annual-controls">
      <select v-model="selectedYear" class="select" aria-label="年鉴统计年份">
        <option v-for="year in years" :key="year" :value="year">{{ year }} 年</option>
      </select>
      <div class="switches" role="group" aria-label="排名指标">
        <button :aria-pressed="metric === 'visits'" @click="metric = 'visits'">游客人次</button>
        <button :aria-pressed="metric === 'spending'" @click="metric = 'spending'">游客花费</button>
      </div>
    </div>
  </div>
  <div class="reports">
    <section class="panel">
      <div class="panel-top">
        <h2>{{ selectedYear }} 年{{ metric === 'visits' ? '国内游客人次' : '国内游客花费' }}</h2>
        <span class="caption">{{ unit }}</span>
      </div>
      <button
        v-for="(row, index) in ranking"
        :key="row.city"
        class="rank city-row"
        :aria-pressed="selectedCity === row.city"
        @click="selectedCity = row.city"
      >
        <span class="position">{{ index + 1 }}</span>
        <span>{{ row.city }}</span>
        <span class="rail">
          <i :style="{ width: (row[metric] / ranking[0][metric]) * 100 + '%' }"></i>
        </span>
        <strong>{{ formatNumber(row[metric]) }}</strong>
      </button>
    </section>
    <section class="panel" aria-live="polite">
      <div class="panel-top">
        <h2>{{ selectedCity }}历年数据</h2>
        <span class="caption">点击城市切换</span>
      </div>
      <table>
        <thead>
          <tr>
            <th scope="col">年份</th>
            <th scope="col">人次<small>（万人次）</small></th>
            <th scope="col">花费<small>（亿元）</small></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in history" :key="row.year" :class="{ highlight: row.year === selectedYear }">
            <td>{{ row.year }}</td>
            <td>{{ formatNumber(row.visits) }}</td>
            <td>{{ formatNumber(row.spending) }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
  <p class="method caption">
    <strong>统计范围</strong>
    按各市接待国内游客人次或国内游客花费排序。两版年鉴的重叠年份只计一次。跨市出行可能在多个城市分别计数，各市之和不能用作全区游客总数。
  </p>
</template>

<style scoped>
.annual-controls {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.city-row {
  width: 100%;
  grid-template-columns: 22px 48px 1fr 86px;
  text-align: left;
  border-radius: 6px;
  padding: 6px 8px;
}

.position {
  font-size: 12px;
  color: var(--muted);
}

.city-row:hover, .city-row[aria-pressed="true"], .highlight {
  color: var(--primary);
  background: var(--mist);
}

.city-row[aria-pressed="true"] i {
  background: var(--primary);
}

table {
  width: 100%;
  text-align: right;
  font-size: 14px;
  border-spacing: 0;
}

th {
  color: var(--muted);
  font-size: 13px;
  font-weight: 500;
  padding-bottom: 12px;
}

small {
  font-size: 12px;
}

td {
  padding: 6px 3px;
  line-height: 1.4;
  border-top: 1px solid var(--line);
}

td:first-child, th:first-child {
  text-align: left;
  padding-left: 6px;
}

@media (min-width: 961px) and (max-height: 800px) {
  td {
    padding-block: 2px;
  }
}

@media (max-width: 540px) {
  .annual-controls {
    gap: 8px;
  }

  .select {
    padding-inline: 8px;
  }

  .city-row {
    grid-template-columns: 16px 42px 1fr 74px;
    padding-inline: 4px;
  }

  small {
    display: block;
  }
}
</style>
