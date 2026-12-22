<script setup>
import { computed } from 'vue'
import Icon from './Icon.vue'
import BeihaiReport from './BeihaiReport.vue'
import GuangxiReport from './GuangxiReport.vue'
import SanyaReport from './SanyaReport.vue'
import './insights.css'

const props = defineProps({
  dataset: String,
  city: String,
})
defineEmits(['sources'])

const tabs = {
  beihai: '北海客源',
  guangxi: '广西各市',
  sanya: '三亚过夜游客',
}
const active = computed(() => {
  return Object.hasOwn(tabs, props.dataset) ? props.dataset : 'beihai'
})
</script>

<template>
  <main class="insights wrap page">
    <div class="page-heading">
      <h1>客流分析</h1>
      <div class="datasets" role="group" aria-label="选择客流数据">
        <a
          v-for="(label, key) in tabs"
          :key="key"
          :href="'#/insights/' + key"
          :aria-current="active === key ? 'page' : undefined"
        >
          {{ label }}
        </a>
      </div>
    </div>
    <BeihaiReport v-if="active === 'beihai'" />
    <GuangxiReport v-else-if="active === 'guangxi'" :city="city" />
    <SanyaReport v-else />
    <footer>
      <span>统计资料与旅行社演示库独立存放。</span>
      <button class="text-action" @click="$emit('sources')">
        来源与统计口径
        <Icon name="right" :size="15" />
      </button>
    </footer>
  </main>
</template>
