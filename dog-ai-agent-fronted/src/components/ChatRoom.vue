<template>
  <div class="chat-container">
    <div class="chat-history" ref="historyRef">
      <div v-for="(m, idx) in messages" :key="idx" :class="['message-wrapper', m.role]">
        <div :class="['avatar', m.role]">
          {{ m.role === 'user' ? '我' : (props.mode === 'travel' ? '旅' : '智') }}
        </div>
        <div :class="['bubble', m.role]">{{ m.content }}</div>
      </div>
    </div>
    <div class="chat-input">
      <textarea v-model="input" placeholder="输入你的问题，按 Enter 发送（Shift+Enter 换行）" @keydown.enter.exact.prevent="send" @keydown.enter.shift.stop></textarea>
      <button :disabled="sending" @click="send">{{ sending ? '发送中…' : '发送' }}</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onBeforeUnmount } from 'vue';

interface Message { role: 'user' | 'ai'; content: string }

const props = defineProps<{ mode: 'travel' | 'manus' }>();

const input = ref('');
const sending = ref(false);
const messages = ref<Message[]>([]);
const historyRef = ref<HTMLDivElement | null>(null);

// 简单 chatId 生成（进入页面生成一次）
const chatId = ref<string>('');
function generateChatId() {
  const t = Date.now().toString(36);
  const r = Math.random().toString(36).slice(2, 8);
  return `chat_${t}_${r}`;
}

onMounted(() => {
  chatId.value = generateChatId();
});

watch(messages, () => {
  // 滚动到底部
  requestAnimationFrame(() => {
    const el = historyRef.value;
    if (el) el.scrollTop = el.scrollHeight;
  });
}, { deep: true });

let currentEventSource: EventSource | null = null;
let streamTimeout: NodeJS.Timeout | null = null;

function closeStream() {
  if (currentEventSource) {
    currentEventSource.close();
    currentEventSource = null;
  }
  if (streamTimeout) {
    clearTimeout(streamTimeout);
    streamTimeout = null;
  }
}

onBeforeUnmount(() => {
  closeStream();
});

async function send() {
  const text = input.value.trim();
  if (!text || sending.value) return;
  sending.value = true;
  messages.value.push({ role: 'user', content: text });
  input.value = '';

  // 先推入一个空的 AI 消息用于流式追加
  const aiMessage: Message = { role: 'ai', content: '' };
  messages.value.push(aiMessage);

  try {
    if (props.mode === 'travel') {
      // SSE via EventSource - 旅游规划助手
      const url = `/api/ai/travel_app/chat/sse?message=${encodeURIComponent(text)}&chatId=${encodeURIComponent(chatId.value)}`;
      closeStream();
      currentEventSource = new EventSource(url, { withCredentials: false });
      
      currentEventSource.onmessage = (e) => {
        // 流式追加内容，实现打字机效果
        if (e.data && e.data !== '[DONE]' && e.data !== 'data: [DONE]') {
          aiMessage.content += e.data;
        }
        // 检查是否是结束标记
        if (e.data === '[DONE]' || e.data === 'data: [DONE]') {
          closeStream();
          sending.value = false;
        }
      };
      
      currentEventSource.onerror = (error) => {
        console.log('SSE connection error:', error);
        closeStream();
        sending.value = false;
        // 如果连接错误且没有内容，显示错误信息
        if (!aiMessage.content.trim()) {
          aiMessage.content = '[连接错误] 无法连接到服务器，请检查后端服务是否启动。';
        }
      };
      
      currentEventSource.onopen = () => {
        console.log('SSE connection opened');
      };
      
      // 设置超时兜底
      streamTimeout = setTimeout(() => {
        if (currentEventSource) {
          console.log('SSE timeout, closing connection');
          closeStream();
          sending.value = false;
        }
      }, 60000);
      
    } else {
      // Manus AI 智能体
      const url = `/api/ai/manus/chat?message=${encodeURIComponent(text)}`;
      closeStream();
      currentEventSource = new EventSource(url, { withCredentials: false });
      
      currentEventSource.onmessage = (e) => {
        // 流式追加内容，实现打字机效果
        if (e.data && e.data !== '[DONE]' && e.data !== 'data: [DONE]') {
          // 超级智能体每次接收消息后添加换行
          aiMessage.content += e.data + '\n';
        }
        // 检查是否是结束标记
        if (e.data === '[DONE]' || e.data === 'data: [DONE]') {
          closeStream();
          sending.value = false;
        }
      };
      
      currentEventSource.onerror = (error) => {
        console.log('SSE connection error:', error);
        closeStream();
        sending.value = false;
        // 如果连接错误且没有内容，显示错误信息
        if (!aiMessage.content.trim()) {
          aiMessage.content = '[连接错误] 无法连接到服务器，请检查后端服务是否启动。';
        }
      };
      
      currentEventSource.onopen = () => {
        console.log('SSE connection opened');
      };
      
      // 设置超时兜底
      streamTimeout = setTimeout(() => {
        if (currentEventSource) {
          console.log('SSE timeout, closing connection');
          closeStream();
          sending.value = false;
        }
      }, 60000);
    }
  } catch (err) {
    console.error('Send error:', err);
    sending.value = false;
    aiMessage.content = '[错误] 发送失败，请稍后重试。';
  }
}
</script>

<style scoped>
</style>