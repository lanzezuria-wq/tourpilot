<script setup>
defineProps({
  name: {
    type: String,
    required: true,
  },
  size: {
    type: Number,
    default: 20,
  },
})

const paths = {
  arrow: 'M4 12h16m-6-6 6 6-6 6',
  left: 'm14.5 6-6 6 6 6',
  right: 'm9.5 6 6 6-6 6',
  pin: 'M20 10c0 5-8 12-8 12S4 15 4 10a8 8 0 1 1 16 0ZM15 10a3 3 0 1 1-6 0 3 3 0 1 1 6 0Z',
  source: 'M4 6a8 3 0 1 0 16 0A8 3 0 1 0 4 6Zm0 0v12a8 3 0 0 0 16 0V6M4 12a8 3 0 0 0 16 0',
  close: 'm6 6 12 12M6 18 18 6',
  external: 'M7 17 18 6M7 6h11v11',
  search: 'M17.5 10.5a7 7 0 1 1-14 0 7 7 0 1 1 14 0ZM16 16l5 5',
  date: 'M6 5h12q3 0 3 3v10q0 3-3 3H6q-3 0-3-3V8q0-3 3-3ZM7 3v4m10-4v4M3 10h18',
  info: 'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0ZM12 11v5m0-9v.3',
  explore: 'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0ZM16.5 7.5l-3 6-6 3 3-6 6-3Z',
  assistant: 'M12 3Q13 11 21 12Q13 13 12 21Q11 13 3 12Q11 11 12 3ZM20 2V6M18 4H22',
  world: 'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0ZM2 12h20M12 2Q4 12 12 22Q20 12 12 2Z',
  china: 'M2 19 9 6l5 9 3-5 5 9ZM7 10l2 2 2-2M16 5h.1',
  routes: 'M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M5 7h14a3 3 0 0 1 3 3v8a3 3 0 0 1-3 3H5a3 3 0 0 1-3-3v-8a3 3 0 0 1 3-3ZM7 7v14M17 7v14',
  insights: 'M4 11h2v9H4zM11 4h2v16h-2zM18 8h2v12h-2z',
  reload: 'M21 4v6h-6M20 9a8.5 8.5 0 1 0 0 7',
}
</script>

<template>
  <svg
    :width="size"
    :height="size"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.8"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <path :d="paths[name]" />
  </svg>
</template>
