<script setup>
import { computed } from 'vue'
import { matchingDepartures } from '../data/routeGuides'
import Icon from './Icon.vue'
import SheetDialog from './SheetDialog.vue'

const props = defineProps({
  route: {
    type: Object,
    required: true,
  },
  date: String,
  budget: Number,
})
defineEmits(['dismiss', 'retry'])

const departures = computed(() => {
  return matchingDepartures(props.route, props.date, props.budget)
})

function inclusiveDays(item) {
  const milliseconds = Date.parse(item.endDate) - Date.parse(item.startDate)
  return milliseconds / 86400000 + 1
}
</script>

<template>
  <SheetDialog :title="route.name + (route.preview ? '参考行程' : '团期')" @dismiss="$emit('dismiss')">
    <img v-if="route.image" :src="route.image" :alt="route.destination + '风景'" />
    <div class="sheet-body" :class="{ plain: !route.image }">
      <h2>{{ route.name }}</h2>
      <p v-if="route.preview">{{ route.region }} · {{ route.days }} 天 · 暂未开团</p>
      <p v-else>{{ route.destination }} · 线路标注 {{ route.days }} 天 · 演示数据</p>
      <template v-if="!route.preview">
        <h3>{{ date || budget ? '符合筛选条件的团期' : '可报名团期' }}</h3>
        <div v-if="route.pending" class="empty-state" role="status">正在查询团期…</div>
        <div v-else-if="route.error" class="empty-state" role="alert">
          {{ route.error }}
          <button class="text-action" @click="$emit('retry')">重新查询</button>
        </div>
        <div v-else-if="!departures.length" class="empty-state" role="status">
          <Icon name="date" :size="28" />
          {{ date || budget ? '暂无符合筛选条件的团期' : '暂无可报名团期' }}
        </div>
        <article v-for="item in departures" v-else :key="item.id">
          <div class="date">
            <Icon name="date" :size="18" />
            {{ item.startDate }} 至 {{ item.endDate }}
          </div>
          <div class="price">
            <strong>¥{{ item.price.toFixed(2) }}</strong>
            <span>团期容量 {{ item.capacity }} 人</span>
          </div>
          <div v-if="inclusiveDays(item) !== route.days" class="notice">
            <Icon name="info" :size="17" />
            <span>首尾日期共 {{ inclusiveDays(item) }} 天，与线路标注的 {{ route.days }} 天不一致，请向旅行社核实。</span>
          </div>
        </article>
        <p v-if="departures.length" class="explanation">
          团期容量是计划接待总人数。当前接口未提供剩余名额。
        </p>
      </template>
      <section v-if="route.plan">
        <h3>参考行程</h3>
        <div v-for="(stop, i) in route.plan" :key="i" class="stop">
          <span>第 {{ i + 1 }} 天</span>
          <p>{{ stop }}</p>
        </div>
      </section>
    </div>
  </SheetDialog>
</template>

<style scoped>
.stop {
  display: grid;
  grid-template-columns: 68px 1fr;
  padding-block: 12px;
  border-top: 1px solid var(--line);
  line-height: 1.7;
}

.stop span {
  color: var(--primary);
  font-weight: 600;
}

img {
  width: 100%;
  height: clamp(180px, 30vh, 285px);
  object-fit: cover;
}

.plain {
  padding-top: 80px;
}

h2, .sheet-body p {
  overflow-wrap: anywhere;
}

h3 {
  margin-top: 30px;
}

article {
  border: 1px solid var(--line);
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 12px;
}

.date, .price {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.date {
  font-size: 15px;
  font-weight: 550;
}

.price {
  justify-content: space-between;
  margin-top: 16px;
  color: var(--muted);
  font-size: 14px;
}

strong {
  color: var(--primary);
  font-size: 24px;
}

.notice {
  margin-top: 18px;
}

.explanation {
  font-size: 13px;
}
</style>
