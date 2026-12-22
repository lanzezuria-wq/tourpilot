<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import Icon from './Icon.vue'

defineProps({
  title: {
    type: String,
    required: true,
  },
})
defineEmits(['dismiss'])

const sheet = ref(null)

onMounted(() => {
  sheet.value.showModal()
})

onBeforeUnmount(() => {
  sheet.value.close()
})
</script>

<template>
  <dialog
    ref="sheet"
    :aria-label="title"
    @cancel.prevent="$emit('dismiss')"
    @click.self="$emit('dismiss')"
  >
    <div class="sheet-content">
      <div class="sheet-toolbar">
        <button
          type="button"
          class="sheet-close circle"
          aria-label="关闭"
          autofocus
          @click="$emit('dismiss')"
        >
          <Icon name="close" />
        </button>
      </div>
      <slot />
    </div>
  </dialog>
</template>

<style scoped>
dialog {
  position: fixed;
  inset: 0;
  margin: auto;
  width: min(512px, 100% - 40px);
  max-width: 100%;
  max-height: calc(100dvh - 72px);
  padding: 0;
  border: 0;
  border-radius: 32px;
  background: var(--paper);
  color: var(--ink);
  box-shadow: 0 24px 90px #0003;
  overscroll-behavior: contain;
}

dialog[open] {
  animation: present 230ms cubic-bezier(0.22, 0.72, 0.26, 1);
}

dialog::backdrop {
  background: rgb(0 0 0 / 42%);
  backdrop-filter: blur(7px);
  -webkit-backdrop-filter: blur(7px);
}

.sheet-toolbar {
  position: sticky;
  z-index: 1;
  top: 0;
  display: flex;
  justify-content: end;
  height: 0;
  pointer-events: none;
}

.sheet-close {
  margin: 16px;
  color: var(--ink);
  background: var(--glass);
  pointer-events: auto;
}

@keyframes present {
  from {
    transform: translateY(14px) scale(0.98);
    opacity: 0;
  }
}

@keyframes rise {
  from {
    transform: translateY(80px);
    opacity: 0;
  }
}

@media (max-width: 600px) {
  dialog {
    inset: auto 0 0;
    width: 100%;
    max-height: calc(100dvh - var(--top) - 20px);
    margin: 0;
    border-radius: 28px 28px 0 0;
    padding-bottom: env(safe-area-inset-bottom);
  }

  dialog[open] {
    animation-name: rise;
  }
}

@media (prefers-reduced-transparency: reduce) {
  dialog::backdrop {
    backdrop-filter: none;
    -webkit-backdrop-filter: none;
  }
}
</style>
