<script setup>
import { computed } from 'vue'
import { formatMonth, formatNumber, sumVisits } from '../data/tourism'

const props = defineProps({
  rows: {
    type: Array,
    required: true,
  },
  selected: {
    type: String,
    required: true,
  },
  unit: {
    type: String,
    required: true,
  },
  totalLabel: {
    type: String,
    required: true,
  },
})
defineEmits(['select'])

const sorted = computed(() => [...props.rows].sort((a, b) => a.visits - b.visits))
const peak = computed(() => sorted.value.at(-1))
const low = computed(() => sorted.value[0])
const ceiling = computed(() => Math.max(100, Math.ceil(peak.value.visits / 100) * 100))
const ticks = computed(() => Array.from({ length: 5 }, (_, i) => ceiling.value * (4 - i) / 4))
</script>

<template>
  <section class="panel trend">
    <dl class="metrics">
      <div>
        <dt>{{ totalLabel }}</dt>
        <dd>{{ formatNumber(sumVisits(rows)) }}<small>{{ unit }}</small></dd>
      </div>
      <div>
        <dt>最高月 · {{ peak.month }}</dt>
        <dd>{{ formatNumber(peak.visits) }}</dd>
      </div>
      <div>
        <dt>最低月 · {{ low.month }}</dt>
        <dd>{{ formatNumber(low.visits) }}</dd>
      </div>
    </dl>

    <div class="panel-top">
      <h2>月度趋势</h2>
      <span class="caption">单位 · {{ unit }}</span>
    </div>
    <div class="graph" role="group" aria-label="选择月份查看明细">
      <div class="axis" aria-hidden="true">
        <div v-for="tick in ticks" :key="tick">
          <span>{{ tick }}</span>
        </div>
      </div>
      <button
        v-for="row in rows"
        :key="row.month"
        :aria-label="formatMonth(row.month) + '，' + formatNumber(row.visits) + unit"
        :aria-pressed="row.month === selected"
        @click="$emit('select', row.month)"
      >
        <span
          class="column"
          :style="{ height: (row.visits / ceiling) * 100 + '%' }"
        >
          <strong class="value">{{ formatNumber(row.visits) }}</strong>
        </span>
        <span class="label">
          {{ Number(row.month.slice(5)) }}月
          <small v-if="row === rows[0] || row.month.endsWith('-01')">
            {{ row.month.slice(0, 4) }}
          </small>
        </span>
      </button>
    </div>
    <p class="caption chart-help">点击月份查看明细</p>
    <label class="month-picker">
      查看明细
      <select class="select" :value="selected" @change="$emit('select', $event.target.value)">
        <option v-for="row in rows" :key="row.month" :value="row.month">
          {{ formatMonth(row.month) }}
        </option>
      </select>
    </label>
  </section>
</template>

<style scoped>
.metrics {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 18px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--line);
  margin-bottom: 22px;
}

dt {
  font-size: 13px;
  color: var(--muted);
  line-height: 1.7;
}

dd {
  margin-top: 4px;
  font-size: clamp(24px, 2vw, 32px);
  font-weight: 600;
  letter-spacing: -0.7px;
}

.metrics div:first-child dd {
  color: var(--primary);
}

dd small {
  font-size: 12px;
  margin-left: 5px;
  font-weight: 400;
  color: var(--muted);
}

.graph {
  height: clamp(190px, 28vh, 300px);
  display: flex;
  align-items: stretch;
  margin: 44px 0 60px 36px;
  position: relative;
  font-size: 12px;
}

.axis {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.axis div {
  height: 0;
  border-top: 1px dashed var(--line);
  position: relative;
}

.axis span {
  position: absolute;
  top: -10px;
  right: calc(100% + 12px);
  color: var(--muted);
}

.graph button {
  flex: 1;
  display: flex;
  align-items: end;
  justify-content: center;
  min-width: 0;
  position: relative;
}

.column {
  width: min(59%, 40px);
  position: relative;
  background: var(--bar);
  border-radius: 6px 6px 0 0;
  transition: height 280ms ease, background 180ms;
}

.graph button[aria-pressed="true"] .column {
  background: var(--primary);
}

.graph button:hover .column {
  background: var(--primary);
}

.label, .value {
  position: absolute;
  white-space: nowrap;
  left: 50%;
  transform: translateX(-50%);
  line-height: 1.6;
}

.label {
  top: calc(100% + 9px);
  color: var(--muted);
}

.label small {
  font-size: 11px;
  display: block;
}

.value {
  display: none;
  bottom: calc(100% + 6px);
  padding: 3px 7px;
  border-radius: 6px;
  background: var(--ink);
  color: var(--paper);
  font-weight: 550;
  z-index: 1;
}

[aria-pressed="true"] .label {
  font-weight: 650;
  color: var(--primary);
}

[aria-pressed="true"] .value,
.graph button:is(:hover, :focus-visible) .value {
  display: block;
}

.graph:has(button:is(:hover, :focus-visible)) button:not(:hover, :focus-visible) .value {
  display: none;
}

@media (min-width: 961px) and (max-height: 800px) {
  .metrics {
    padding-bottom: 14px;
    margin-bottom: 14px;
  }

  dd {
    font-size: 25px;
  }

  .graph {
    height: 26vh;
    margin-block: 33px 49px;
  }
}

@media (max-width: 650px) {
  .metrics {
    gap: 14px;
    justify-content: start;
  }

  .metrics div:first-child {
    width: 100%;
  }

  .metrics div:not(:first-child) {
    flex: 1;
  }

  dt {
    font-size: 12px;
  }

  dd {
    font-size: 21px;
  }

  .graph {
    font-size: 10px;
    margin-left: 23px;
    margin-right: 4px;
  }

  .axis span {
    right: calc(100% + 5px);
    top: -8px;
  }

  .column {
    border-radius: 3px 3px 0 0;
  }

  .label small {
    font-size: 9px;
  }

  .graph button:last-child .value {
    left: auto;
    right: -12px;
    transform: none;
  }
}
.month-picker {
  display: none;
}

@media (pointer: coarse), (max-width: 740px) {
  .month-picker {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 8px;
    color: var(--muted);
    font-size: 14px;
  }

  .chart-help {
    display: none;
  }
}
</style>
