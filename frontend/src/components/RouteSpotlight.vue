<script setup>
import { computed, ref, watch } from 'vue'
import { startingPrice } from '../data/routeGuides'
import Icon from './Icon.vue'

const props = defineProps({
  world: Boolean,
  routes: {
    type: Array,
    required: true,
  },
})
defineEmits(['open'])

const index = ref(0)
const route = computed(() => props.routes[index.value])

watch(() => props.routes, () => {
  index.value = 0
})

function move(step) {
  index.value = (index.value + step + props.routes.length) % props.routes.length
}
</script>

<template>
  <section v-if="route" class="spotlight" aria-label="精选跟团线路">
    <img
      v-if="route?.image"
      :key="route.id"
      :src="route.image"
      :class="{ canal: route.destination === '南京' }"
      alt=""
      fetchpriority="high"
    />
    <div class="feature">
      <div aria-live="polite" class="copy">
        <p>
          <Icon name="pin" :size="17" />
          {{ [route.region, route.destination, route.days + ' 天'].filter(Boolean).join(' · ') }}
        </p>
        <h1>{{ route.name }}</h1>
        <div class="offer">
          <button class="action" @click="$emit('open', route)">
            查看行程
            <Icon name="arrow" :size="18" />
          </button>
          <span v-if="world">参考行程 · 暂未开团</span>
          <span v-else-if="route.pending">正在查询团期…</span>
          <span v-else-if="route.error">团期待核实</span>
          <span v-else-if="route.departures.length">
            <strong>{{ startingPrice(route.departures) }}</strong> 起 · 演示价
          </span>
          <span v-else>暂无可报名团期</span>
        </div>
      </div>
      <div v-if="routes.length > 1" class="pager">
        <span>{{ index + 1 }} / {{ routes.length }}</span>
        <button class="circle" aria-label="上一条精选线路" @click="move(-1)">
          <Icon name="left" />
        </button>
        <button class="circle" aria-label="下一条精选线路" @click="move(1)">
          <Icon name="right" />
        </button>
      </div>
    </div>
  </section>
</template>

<style scoped>
.spotlight {
  --inset: clamp(30px, 4vw, 68px);
  position: relative;
  isolation: isolate;
  overflow: hidden;
  border-radius: 32px;
  background: #22435c;
  color: white;
  padding: 32px var(--inset) 86px;
  min-height: clamp(390px, 32vw, 500px);
  display: flex;
  flex-direction: column;
  justify-content: end;
}


.spotlight img, .spotlight::before {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 50% 56%;
  z-index: -2;
  animation: reveal 450ms ease-out;
}

.spotlight img.canal {
  object-position: 50% 76%;
}

.spotlight::before {
  content: '';
  z-index: -1;
  background: linear-gradient(90deg, #03142794, transparent 77%),
    linear-gradient(0deg, #091425ab, transparent 72%);
}

@keyframes reveal {
  from {
    opacity: 0.65;
    transform: scale(1.025);
  }
}

.pager, .feature, .offer, p {
  display: flex;
  align-items: center;
  gap: 8px;
}

.circle {
  border-radius: 32px;
  background: #0817286e;
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  box-shadow: inset 0 0 0 1px #ffffff52;
}



.action, .circle:hover {
  background: white;
  color: #191a1d;
}

.action:hover {
  background: #ebf4ff;
}

.feature {
  align-items: end;
  justify-content: space-between;
}

.copy {
  min-width: 0;
  overflow-wrap: anywhere;
}

h1 {
  font-size: clamp(38px, 4.4vw, 72px);
  line-height: 1.18;
  letter-spacing: -0.035em;
  font-weight: 650;
  margin: 12px 0 26px;
}

.offer {
  flex-wrap: wrap;
  gap: 20px;
  font-size: 14px;
}

strong {
  font-size: 24px;
  letter-spacing: -0.03em;
}

.pager span {
  text-shadow: 0 1px 4px #001326;
  margin-right: 8px;
  font-size: 14px;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

@media (max-width: 740px) {
  .spotlight {
    --inset: 20px;
    padding: 18px var(--inset) 60px;
    min-height: 380px;
    border-radius: 24px;
    gap: 28px;
  }




  .feature {
    flex-direction: column-reverse;
    align-items: stretch;
    gap: 18px;
  }

  .pager {
    justify-content: end;
  }

  .pager span {
    padding: 4px 9px;
    margin-right: 0;
    border-radius: 18px;
    background: #08172885;
  }

  h1 {
    font-size: clamp(26px, 8vw, 40px);
    margin-bottom: 18px;
  }

  .offer {
    gap: 12px;
    font-size: 13px;
  }

  .action {
    padding-inline: 16px;
    font-size: 14px;
    min-height: 44px;
  }

  strong {
    font-size: 19px;
  }
}

@media (prefers-reduced-transparency: reduce) {
  .circle:not(:hover), .pager span {
    background: #192c42;
  }
}
</style>
