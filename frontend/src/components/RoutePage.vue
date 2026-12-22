<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { getBookableDepartures, getTourRoutes, queryFailureReason } from '../api/tourRoute'
import { domesticRoute, matchingDepartures, startingPrice, worldRoutes } from '../data/routeGuides'
import DepartureSheet from './DepartureSheet.vue'
import Icon from './Icon.vue'
import RouteSpotlight from './RouteSpotlight.vue'
import SheetDialog from './SheetDialog.vue'

const domestic = ref([])
const { world } = defineProps({
  world: Boolean,
})
const selectedRoute = ref(null)
const fromSpotlight = ref(false)
const helping = ref(false)
const loading = ref(true)
const error = ref('')
const query = ref('')
const days = ref(0)
const date = ref('')
const budget = ref(0)
const theme = ref('')
const controller = new AbortController()

const routes = computed(() => world ? worldRoutes : domestic.value)
const features = computed(() => {
  const scenic = routes.value.filter((route) => route.image)
  const featured = scenic.find((route) => route.destination === '南京')
  if (featured) {
    return [featured, ...scenic.filter((route) => route !== featured)]
  }
  return scenic
})
const themes = computed(() => {
  return [...new Set(routes.value.map((route) => route.theme).filter(Boolean))]
})
const durations = computed(() => {
  return [...new Set(routes.value.map((route) => route.days))].sort((a, b) => a - b)
})
const dates = computed(() => {
  const starts = domestic.value.flatMap((route) => route.departures.map((item) => item.startDate))
  return [...new Set(starts)].sort()
})
const pending = computed(() => !world && domestic.value.some((route) => route.pending))
const failures = computed(() => world ? [] : domestic.value.filter((route) => route.error))
const filtered = computed(() => query.value || days.value || date.value || budget.value || theme.value)

const results = computed(() => {
  const term = query.value.trim().toLowerCase()
  const matches = []
  for (const route of routes.value) {
    const text = [route.name, route.destination, route.region].join(' ').toLowerCase()
    if (!text.includes(term) || (days.value && route.days !== days.value)) {
      continue
    }
    if (theme.value && route.theme !== theme.value) {
      continue
    }
    const departures = matchingDepartures(route, date.value, budget.value)
    if ((date.value || budget.value) && !departures.length) {
      continue
    }
    matches.push({ route, departures })
  }
  return matches
})

function clearFilters() {
  days.value = 0
  query.value = ''
  date.value = ''
  budget.value = 0
  theme.value = ''
}

function choosePreset(choice) {
  clearFilters()
  theme.value = choice.theme || ''
  days.value = choice.days || 0
  budget.value = choice.budget || 0
  helping.value = false
}

async function loadDates(route) {
  route.pending = true
  route.error = ''
  try {
    route.departures = await getBookableDepartures(route.id, controller.signal)
  } catch (cause) {
    if (!controller.signal.aborted) {
      route.departures = []
      route.error = '暂时无法获取团期。' + queryFailureReason(cause)
    }
  } finally {
    route.pending = false
  }
}

async function loadRoutes() {
  loading.value = true
  error.value = ''
  try {
    const items = await getTourRoutes(controller.signal)
    domestic.value = items.map(domesticRoute)
    loadBatch(domestic.value)
  } catch (cause) {
    if (!controller.signal.aborted) {
      error.value = '线路加载失败。' + queryFailureReason(cause)
    }
  } finally {
    loading.value = false
  }
}

async function loadBatch(items) {
  for (const route of items) {
    route.pending = true
    route.error = ''
  }
  for (let i = 0; i < items.length && !controller.signal.aborted; i += 4) {
    await Promise.all(items.slice(i, i + 4).map(loadDates))
  }
}

function openRoute(route, featured = false) {
  fromSpotlight.value = featured
  selectedRoute.value = route
  if (!route.preview && !route.pending) {
    loadDates(route)
  }
}

onMounted(() => {
  if (!world) {
    loadRoutes()
  }
})
onUnmounted(() => {
  controller.abort()
})
</script>

<template>
  <main class="wrap trips" aria-label="跟团线路">
    <RouteSpotlight
      :routes="features"
      :world="world"
      @open="openRoute($event, true)"
    />

    <div v-if="!world && loading" class="empty-state" role="status">正在加载线路…</div>
    <div v-else-if="!world && error" class="empty-state" role="alert">
      <p>{{ error }}</p>
      <button class="text-action" @click="loadRoutes">
        <Icon name="reload" :size="16" />
        重新加载
      </button>
    </div>
    <div v-else-if="!routes.length" class="empty-state" role="status">暂无线路</div>
    <template v-else>
      <div class="filters" :class="{ raised: features.length, world }" role="search" aria-label="筛选线路">
        <label>
          <Icon name="search" />
          <span>目的地</span>
          <input
            v-model="query"
            type="search"
            :placeholder="world ? '搜索国家或城市' : '搜索城市或线路'"
            aria-label="搜索城市或线路"
            maxlength="100"
          />
        </label>
        <label v-if="!world">
          <Icon name="date" />
          <span>出发日期</span>
          <select v-model="date" aria-label="出发日期">
            <option value="">不限日期</option>
            <option v-if="date && !dates.includes(date)" :value="date">{{ date }}</option>
            <option v-for="start in dates" :key="start" :value="start">{{ start }}</option>
          </select>
        </label>
        <label>
          <Icon name="routes" />
          <span>行程天数</span>
          <select v-model="days" aria-label="行程天数">
            <option :value="0">全部天数</option>
            <option v-for="day in durations" :key="day" :value="day">{{ day }} 天</option>
          </select>
        </label>
        <label v-if="!world">
          <b aria-hidden="true">¥</b>
          <span>预算上限</span>
          <select v-model="budget" aria-label="预算上限">
            <option :value="0">不限预算</option>
            <option v-for="limit in [200, 500, 1000, 1500, 3000]" :key="limit" :value="limit">
              ¥{{ limit }} 以内
            </option>
          </select>
        </label>
      </div>

      <div class="browse">
        <div class="toolbar">
          <div class="themes" role="group" aria-label="旅行主题">
            <button :aria-pressed="!theme" @click="theme = ''">全部推荐</button>
            <button v-for="item in themes" :key="item" :aria-pressed="theme === item" @click="theme = item">
              {{ item }}
            </button>
          </div>
          <button class="helper" @click="helping = true">
            <img src="/cloud-angel.png" width="36" height="36" alt="" />
            帮我选团
          </button>
        </div>
        <div class="summary">
          <span role="status">
            {{ world ? '海外参考行程 · 暂未开团' : '国内线路 · 演示数据' }} · 共 {{ results.length }} 条
          </span>
          <button v-if="filtered" class="text-action" @click="clearFilters">清除筛选</button>
        </div>
      </div>
      <div v-if="failures.length" class="notice" role="alert">
        <span>{{ failures.length }} 条线路的团期未能加载，日期与预算筛选结果可能不全。</span>
        <button class="text-action" @click="loadBatch(failures)">重新查询</button>
      </div>
      <div v-if="!results.length" class="empty-state" role="status">
        <p>{{ pending ? '正在查询团期…' : '没有符合条件的线路' }}</p>
        <button v-if="!pending" class="text-action" @click="clearFilters">查看全部线路</button>
      </div>
      <div v-else class="route-grid">
        <button
          v-for="{ route, departures } in results"
          :key="route.id"
          class="trip"
          :aria-label="route.name + (world ? '，查看参考行程' : '，查看团期')"
          @click="openRoute(route)"
        >
          <span class="cover">
            <img v-if="route.image" :src="route.image" alt="" loading="lazy" />
            <Icon v-else name="pin" :size="44" />
            <span>{{ route.days }} 天</span>
          </span>
          <span class="description">
            <small>{{ [route.region, route.destination].filter(Boolean).join(' · ') }}</small>
            <strong>{{ route.name }}</strong>
            <span class="status">
              <span v-if="world">查看参考行程</span>
              <span v-else-if="route.pending">正在查询团期…</span>
              <span v-else-if="route.error">团期查询失败</span>
              <span v-else-if="departures.length">{{ startingPrice(departures) }} 起</span>
              <span v-else>暂无可报名团期</span>
              <Icon name="arrow" :size="19" />
            </span>
          </span>
        </button>
      </div>
    </template>

    <DepartureSheet
      v-if="selectedRoute"
      :route="selectedRoute"
      :date="fromSpotlight ? '' : date"
      :budget="fromSpotlight ? 0 : budget"
      @retry="loadDates(selectedRoute)"
      @dismiss="selectedRoute = null"
    />
    <SheetDialog v-if="helping" title="帮我选团" @dismiss="helping = false">
      <div class="sheet-body presets">
        <img src="/cloud-angel.png" width="58" height="58" alt="" />
        <h2>这次想怎么玩？</h2>
        <p>选择一项，替换当前筛选条件。只在本地筛选。</p>
        <button v-if="durations.includes(2)" @click="choosePreset({ days: 2 })">我有两天时间</button>
        <button v-if="!world" @click="choosePreset({ budget: 500 })">预算在 500 元以内</button>
        <button v-for="item in themes" :key="item" @click="choosePreset({ theme: item })">
          我喜欢{{ item }}
        </button>
        <button @click="choosePreset({})">看看全部线路</button>
      </div>
    </SheetDialog>
  </main>
</template>

<style scoped src="./routes.css"></style>
