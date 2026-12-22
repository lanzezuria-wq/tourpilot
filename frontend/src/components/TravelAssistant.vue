<script setup>
import { onUnmounted, ref } from 'vue'
import Icon from './Icon.vue'

const prompts = ['带爸妈去南京，三天怎么安排？', '京都有哪些适合散步的街区？', '北海两天，想看海也想逛老街。']
const message = ref('')
const answer = ref('')
const error = ref('')
const pending = ref(false)
const controller = new AbortController()

async function ask() {
  const question = message.value.trim()
  if (!question || pending.value) {
    return
  }
  pending.value = true
  answer.value = ''
  error.value = ''
  try {
    const response = await fetch('/api/ai/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: question }),
      signal: AbortSignal.any([controller.signal, AbortSignal.timeout(90000)]),
    })
    if (!response.ok) {
      throw new Error('请求失败')
    }
    const data = await response.json()
    if (typeof data?.answer !== 'string' || !data.answer.trim()) {
      throw new Error('回复为空')
    }
    answer.value = data.answer
  } catch (cause) {
    if (!controller.signal.aborted) {
      error.value = cause.name === 'TimeoutError'
        ? '等待超时，请稍后重试。'
        : '暂时无法获得回复，请检查本机后端和 Ollama 后重试。'
    }
  } finally {
    pending.value = false
  }
}

function reset() {
  error.value = ''
  answer.value = ''
}

onUnmounted(() => controller.abort())
</script>

<template>
  <main class="wrap page assistant">
    <img src="/cloud-angel.png" alt="" width="86" height="86" />
    <h1>这次，想去哪里？</h1>
    <p class="caption">本地单次问答 · 可咨询旅行灵感，暂不查询实时价格和团期。</p>
    <form @submit.prevent="ask">
      <textarea
        v-model="message"
        aria-label="旅行问题"
        placeholder="告诉我目的地、天数和你喜欢的玩法…"
        rows="3"
        maxlength="1000"
        :disabled="pending"
        @input="reset"
      ></textarea>
      <button class="action" :disabled="pending || !message.trim()">
        {{ pending ? '正在回答…' : '提问' }}
        <Icon name="arrow" />
      </button>
    </form>
    <p v-if="error" class="notice" role="alert">{{ error }}</p>
    <div v-if="answer" class="reply" role="status">{{ answer }}</div>
    <div v-if="!answer && !pending" class="ideas">
      <button
        v-for="prompt in prompts"
        :key="prompt"
        @click="message = prompt"
      >{{ prompt }}</button>
    </div>
  </main>
</template>

<style scoped>
.assistant {
  max-width: 740px;
  text-align: center;
}

img {
  margin: 3vh auto 14px;
}

h1 {
  margin-bottom: 12px;
  font-size: clamp(28px, 4vw, 48px);
}

form, .reply {
  margin: 28px auto;
  padding: 24px;
  border-radius: 26px;
  background: var(--paper);
  box-shadow: var(--glow);
  text-align: left;
}

textarea {
  width: 100%;
  resize: vertical;
  font: inherit;
  font-size: 17px;
  color: inherit;
  border: none;
  background: transparent;
}

.action {
  display: flex;
  margin: 12px 0 0 auto;
}

.action:disabled {
  opacity: 0.55;
  cursor: default;
}

.reply {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  line-height: 1.8;
}

.ideas {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
}

.ideas button {
  padding: 12px 16px;
  border-radius: 24px;
  background: var(--paper);
  color: var(--primary);
  font-size: 14px;
}

.ideas button:hover {
  background: var(--mist);
}
</style>
