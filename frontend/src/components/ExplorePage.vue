<script setup>
import { computed, ref, watch } from 'vue'
import { destinations } from '../data/destinations'
import Icon from './Icon.vue'
import SheetDialog from './SheetDialog.vue'

const props = defineProps({
  slug: String,
})

const detailsOpen = ref(false)
const active = computed(() => {
  const index = destinations.findIndex((city) => city.slug === props.slug)
  return Math.max(0, index)
})
const current = computed(() => destinations[active.value])

function linkTo(index) {
  const count = destinations.length
  const item = destinations[(index + count) % count]
  return '#/explore/' + item.slug
}

watch(current, () => {
  detailsOpen.value = false
})
</script>

<template>
  <main class="explorer">
    <img
      :key="current.slug"
      :src="current.image"
      :alt="current.alt"
      class="landscape"
      fetchpriority="high"
    />
    <div class="scenery wrap">
      <div class="intro" aria-live="polite" aria-atomic="true">
        <p class="location">
          <Icon name="pin" :size="18" />
          中国 · {{ current.province }}
          <span class="line"></span>
          {{ current.landscape }}
        </p>
        <h1>
          {{ current.name }}
          <i lang="en">{{ current.latin }}</i>
        </h1>
        <p class="tagline">{{ current.line }}</p>
        <button class="action" @click="detailsOpen = true">
          点击详情
          <Icon name="arrow" :size="19" />
        </button>
      </div>

      <div class="explore-footer">
        <div class="controls">
          <a class="circle" :href="linkTo(active - 1)" aria-label="上一个目的地">
            <Icon name="left" />
          </a>
          <a class="circle" :href="linkTo(active + 1)" aria-label="下一个目的地">
            <Icon name="right" />
          </a>
          <div class="counter" aria-hidden="true">
            <strong>{{ String(active + 1).padStart(2, '0') }}</strong>
            <div class="track">
              <span :style="{ width: ((active + 1) / destinations.length) * 100 + '%' }"></span>
            </div>
            {{ String(destinations.length).padStart(2, '0') }}
          </div>
        </div>

        <div class="thumbnails" role="group" aria-label="切换目的地">
          <a
            v-for="(city, index) in destinations"
            :key="city.slug"
            :href="linkTo(index)"
            :aria-current="index === active ? 'true' : undefined"
          >
            <img :src="city.image" alt="" />
            <span>{{ city.name }}</span>
          </a>
        </div>
      </div>
    </div>

    <SheetDialog
      v-if="detailsOpen"
      :title="current.name + '目的地详情'"
      @dismiss="detailsOpen = false"
    >
      <img :src="current.image" :alt="current.alt" class="detail-photo" />
      <div class="sheet-body">
        <h2>{{ current.name }}</h2>
        <p>{{ current.intro }}</p>
        <h3>值得一去</h3>
        <ul class="places">
          <li v-for="place in current.places" :key="place">
            <Icon name="pin" :size="16" />
            {{ place }}
          </li>
        </ul>
        <a class="action" :href="'#/insights/' + current.analysis">
          {{ current.insight }}
          <Icon name="arrow" :size="18" />
        </a>
      </div>
    </SheetDialog>
  </main>
</template>

<style scoped>
.explorer {
  position: relative;
  isolation: isolate;
  background: #15322e;
  color: white;
}

.landscape, .explorer::after {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  z-index: -2;
  object-fit: cover;
}

.landscape {
  animation: reveal 600ms ease-out;
}

.explorer::after {
  z-index: -1;
  content: '';
  background:
    linear-gradient(180deg, rgb(7 24 33 / 63%), transparent 27%, transparent 45%, #04151482 100%),
    linear-gradient(60deg, #071c21a6, transparent 58%);
}

.scenery {
  min-height: 100vh;
  min-height: 100svh;
  padding-block: calc(var(--header) + var(--top) + 48px) max(var(--bottom), 6.3vh);
  display: flex;
  flex-direction: column;
  justify-content: end;
  gap: clamp(56px, 11.5vh, 140px);
}

.location {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 15px;
  letter-spacing: 2px;
  font-weight: 500;
}

.line {
  width: 32px;
  height: 1px;
  margin: 0 4px;
  background: #ffffffb8;
}

h1 {
  font-weight: 700;
  font-size: clamp(80px, 7.6vw, 128px);
  line-height: 1.2;
  letter-spacing: -0.045em;
  margin: 12px 0 14px -0.045em;
  display: flex;
  align-items: baseline;
  gap: clamp(16px, 2vw, 34px);
}

h1 i {
  font-size: 0.43em;
  font-style: normal;
  font-weight: 500;
  letter-spacing: -0.035em;
  color: #ffffffed;
}

.tagline {
  font-size: clamp(16px, 1.28vw, 21px);
  letter-spacing: 0.015em;
  line-height: 1.8;
  text-shadow: 0 1px 8px #0d241c73;
}

.intro .action {
  color: #1d1d1f;
  background: #fff;
  min-height: 50px;
  gap: 18px;
  padding-inline: 26px;
  margin-top: 30px;
}

.intro .action:hover {
  background: #eeeef1;
}

.explore-footer, .controls, .counter, .thumbnails {
  display: flex;
  align-items: center;
}

.explore-footer {
  justify-content: space-between;
  gap: 32px;
}

.controls {
  gap: 12px;
}

.counter {
  font-size: 13px;
  font-weight: 500;
  color: #ffffffcf;
  font-variant-numeric: tabular-nums;
  margin-left: 18px;
  gap: 14px;
}

.counter strong {
  font-size: 17px;
  color: white;
}

.track {
  width: clamp(72px, 7vw, 140px);
  background: #ffffff59;
}

.track span {
  display: block;
  height: 2px;
  background: white;
  transition: width 300ms;
}

.thumbnails {
  gap: clamp(12px, 1.3vw, 22px);
}

.thumbnails a {
  width: clamp(88px, 8.5vw, 142px);
  aspect-ratio: 1.4;
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  outline-offset: 4px;
  transition: transform 200ms;
}

.thumbnails a:hover {
  transform: translateY(-4px);
}

.thumbnails a[aria-current] {
  outline: 2px solid white;
  box-shadow: 0 0 0 5px #0003;
}

.thumbnails a:focus-visible {
  outline: 3px solid #ffac52;
}

.thumbnails img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnails span {
  position: absolute;
  inset: 0;
  display: grid;
  align-items: end;
  background: linear-gradient(transparent 22%, #081e26a6);
  padding: 0 0 10px 13px;
  font-size: 14px;
  font-weight: 550;
  letter-spacing: 2px;
}

.detail-photo {
  width: 100%;
  height: clamp(210px, 34vh, 325px);
  object-fit: cover;
}

.sheet-body h3 {
  margin-top: 30px;
}

.places {
  display: flex;
  flex-wrap: wrap;
  list-style: none;
  padding: 0;
  gap: 12px;
  margin-bottom: 30px;
}

.places li {
  padding: 8px 12px;
  border-radius: 8px;
  background: var(--mist);
  color: var(--ink);
  font-size: 14px;
}

@keyframes reveal {
  from {
    opacity: 0.5;
  }
}

@media (max-width: 800px) {
  .explore-footer {
    flex-direction: column;
    align-items: start;
    gap: 22px;
  }

  .controls {
    width: 100%;
  }

  .counter {
    margin-left: auto;
  }

  .thumbnails {
    width: 100%;
    gap: 14px;
  }

  .thumbnails a {
    flex: 1;
    width: auto;
  }

  .scenery {
    gap: clamp(18px, 5vh, 44px);
    padding-block: calc(var(--header) + var(--top) + 24px) var(--bottom);
  }
}

@media (max-width: 740px) {
  .thumbnails a {
    max-height: 100px;
  }

  .thumbnails a[aria-current] {
    outline-offset: 3px;
  }
}

@media (max-width: 540px) {
  .explorer::after {
    background: linear-gradient(180deg, #0a1c27a6, transparent 33%, #04151494 87%);
  }

  h1 {
    font-size: 17vw;
  }

  h1 i {
    font-size: 0.45em;
  }

  .location {
    font-size: 13px;
  }

  .tagline {
    letter-spacing: 0;
    font-size: 15px;
  }

  .thumbnails a {
    aspect-ratio: 1.12;
  }

  .thumbnails span {
    padding: 0 0 7px 9px;
    font-size: 13px;
  }

  .intro .action {
    margin-top: 22px;
    min-height: 46px;
  }
}
@media (max-width: 540px) and (max-height: 680px) {
  .scenery {
    gap: 18px;
  }

  h1 {
    margin-block: 6px;
    font-size: 52px;
  }

  .intro .action {
    margin-top: 12px;
  }

  .explore-footer {
    gap: 14px;
  }
}
</style>
