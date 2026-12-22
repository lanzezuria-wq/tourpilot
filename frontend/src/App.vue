<script setup>
import { computed, onUnmounted, ref, watch } from 'vue'
import Icon from './components/Icon.vue'
import ExplorePage from './components/ExplorePage.vue'
import TravelAssistant from './components/TravelAssistant.vue'
import RoutePage from './components/RoutePage.vue'
import InsightsPage from './components/InsightsPage.vue'
import SourceSheet from './components/SourceSheet.vue'

const pages = {
  explore: '目的地',
  assistant: '旅行助手',
  china: 'Roam China',
  world: 'Roam the World',
  insights: '客流分析',
}

const shortLabels = {
  explore: '目的地',
  assistant: '助手',
  china: 'China',
  world: 'World',
  insights: '客流',
}

const hash = ref(window.location.hash)
const sourcesOpen = ref(false)
const segments = computed(() => hash.value.split('/'))
const page = computed(() => {
  const section = segments.value[1]
  if (section === 'routes') {
    return 'china'
  }
  return Object.hasOwn(pages, section) ? section : 'explore'
})

function syncPage() {
  hash.value = window.location.hash
  sourcesOpen.value = false
  window.scrollTo(0, 0)
}

watch(page, (current) => {
  document.title = '天堂旅行团 tourpilot · ' + pages[current]
}, { immediate: true })

window.addEventListener('hashchange', syncPage)
onUnmounted(() => {
  window.removeEventListener('hashchange', syncPage)
})
</script>

<template>
  <header class="site-header" :class="{ overlay: page === 'explore' }">
    <div class="header-inner wrap">
      <a class="brand" href="#/explore" aria-label="天堂旅行团 tourpilot · 目的地首页">
        <img class="brand-mascot" src="/cloud-angel.png" alt="" width="40" height="40" />
        <span class="brand-name">
          天堂旅行团
          <small lang="en">tourpilot</small>
        </span>
      </a>
      <nav aria-label="主导航">
        <a
          v-for="(label, key) in pages"
          :key="key"
          :href="'#/' + key"
          :aria-label="label"
          :aria-current="page === key ? 'page' : undefined"
        >
          <Icon :name="key" :size="20" />
          <span class="full-label">{{ label }}</span>
          <span class="short-label">{{ shortLabels[key] }}</span>
        </a>
      </nav>
      <button class="source-toggle" aria-label="数据来源" @click="sourcesOpen = true">
        <Icon name="source" :size="17" />
        <span>数据来源</span>
      </button>
    </div>
  </header>

  <ExplorePage v-if="page === 'explore'" :slug="segments[2]" />
  <TravelAssistant v-else-if="page === 'assistant'" />
  <RoutePage
    v-else-if="page === 'china' || page === 'world'"
    :key="page"
    :world="page === 'world'"
  />
  <InsightsPage
    v-else
    :dataset="segments[2]"
    :city="segments[3]"
    @sources="sourcesOpen = true"
  />
  <SourceSheet v-if="sourcesOpen" @dismiss="sourcesOpen = false" />
</template>
