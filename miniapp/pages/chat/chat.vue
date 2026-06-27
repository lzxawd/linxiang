<template>
  <view class="chat-page">
    <NavHeader
      :title="'💬 ' + otherNickname"
      :showBack="true"
    />

    <!-- 加载中 -->
    <view v-if="loading" class="chat-page__loading">
      <text>加载中...</text>
    </view>

    <!-- 聊天内容 -->
    <template v-else>
      <scroll-view
        class="chat-page__messages"
        scroll-y
        :scroll-into-view="'msg-' + messages.length"
        :scroll-with-animation="true"
        @scrolltolower="loadMore"
      >
        <view v-if="page > 1" class="chat-page__load-more" @click="loadMore">
          <text>加载更多…</text>
        </view>

        <view
          v-for="(msg, idx) in messages"
          :key="msg.id"
          :id="'msg-' + (idx + 1)"
          class="chat-page__msg"
          :class="{ 'chat-page__msg--self': msg.senderId === currentUserId }"
        >
          <view class="chat-page__msg-side">
            <view
              class="chat-page__msg-avatar"
              :class="{ 'chat-page__msg-avatar--self': msg.senderId === currentUserId }"
            >
              {{ msg.senderNickname ? msg.senderNickname.charAt(0) : '?' }}
            </view>
          </view>
          <view class="chat-page__msg-body">
            <view
              class="chat-page__msg-bubble"
              :class="{ 'chat-page__msg-bubble--self': msg.senderId === currentUserId }"
            >
              <text>{{ msg.content }}</text>
            </view>
            <text class="chat-page__msg-time">{{ formatTime(msg.createTime) }}</text>
          </view>
        </view>

        <!-- 空状态 -->
        <EmptyState
          v-if="messages.length === 0 && !loadingMore"
          icon="💬"
          text="暂无聊天记录"
          subText="发送第一条消息开始沟通"
        />
      </scroll-view>

      <!-- 底部输入区 -->
      <view class="chat-page__input-bar">
        <input
          class="chat-page__input"
          v-model="inputText"
          placeholder="输入消息..."
          placeholder-class="placeholder"
          confirm-type="send"
          @confirm="sendMessage"
        />
        <view class="chat-page__send-btn" @click="sendMessage">
          <text>发送</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import EmptyState from '../../components/empty-state.vue'
import { chatApi } from '../../api/chat.js'
import { useUserStore } from '../../store/user.js'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.userInfo?.id || userStore.userInfo?.userId || 0)

const orderId = ref(null)
const otherNickname = ref('对方')
const messages = ref([])
const inputText = ref('')
const loading = ref(true)
const loadingMore = ref(false)
const page = ref(1)
const hasMore = ref(true)

// 发送消息
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text) return
  if (!orderId.value) return

  try {
    await chatApi.send({ orderId: orderId.value, content: text })
    inputText.value = ''
    // 刷新最新消息
    page.value = 1
    const res = await chatApi.getMessages(orderId.value, { page: 1, size: 20 })
    messages.value = res.data || []
    hasMore.value = (res.data || []).length >= 20
    nextTick(() => scrollToBottom())
  } catch (e) {
    // request.js 已处理 toast
  }
}

// 加载更多历史消息
async function loadMore() {
  if (loadingMore.value || !hasMore.value) return
  loadingMore.value = true
  try {
    const nextPage = page.value + 1
    const res = await chatApi.getMessages(orderId.value, { page: nextPage, size: 20 })
    const list = res.data || []
    if (list.length > 0) {
      messages.value = [...list, ...messages.value]
      page.value = nextPage
    }
    if (list.length < 20) {
      hasMore.value = false
    }
  } catch (e) {
    // ignore
  } finally {
    loadingMore.value = false
  }
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const d = new Date(timeStr)
  if (isNaN(d.getTime())) return ''
  const pad = (n) => String(n).padStart(2, '0')
  const now = new Date()
  const isToday = d.toDateString() === now.toDateString()
  if (isToday) {
    return `${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
  return `${pad(d.getMonth() + 1)}/${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function scrollToBottom() {
  if (messages.value.length > 0) {
    const query = uni.createSelectorQuery()
    query.select('#msg-' + messages.value.length).boundingClientRect()
    query.select('.chat-page__messages').boundingClientRect()
    query.exec((rects) => {
      if (rects[0] && rects[1]) {
        uni.pageScrollTo({
          scrollTop: rects[0].top - rects[1].top + rects[1].height,
          duration: 0
        })
      }
    })
  }
}

onLoad((options) => {
  if (options.orderId) {
    orderId.value = Number(options.orderId)
    otherNickname.value = options.otherNickname || '对方'
  }

  // 加载聊天记录
  loading.value = true
  chatApi.getMessages(orderId.value, { page: 1, size: 20 })
    .then(res => {
      messages.value = res.data || []
      hasMore.value = (res.data || []).length >= 20
      return nextTick()
    })
    .then(() => {
      // 滚动到底部
      scrollToBottom()
    })
    .catch(() => {})
    .finally(() => { loading.value = false })
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: $page-bg;
}

.chat-page__loading {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  color: $text-tertiary;
  font-size: 28rpx;
}

/* ===== 消息列表 ===== */
.chat-page__messages {
  flex: 1;
  padding: 20rpx 28rpx;
  overflow-y: auto;
  overflow-x: hidden;
  box-sizing: border-box;
}

.chat-page__load-more {
  text-align: center;
  padding: 20rpx;
  font-size: 24rpx;
  color: $text-tertiary;
}

/* 单条消息 */
.chat-page__msg {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-bottom: 32rpx;
  width: 100%;
  box-sizing: border-box;
}

.chat-page__msg--self {
  flex-direction: row-reverse;
  padding-left: 60rpx;
}

.chat-page__msg:not(.chat-page__msg--self) {
  padding-right: 60rpx;
}

/* 头像 */
.chat-page__msg-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c3aed, #2563eb);
  color: #fff;
  font-size: 24rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.chat-page__msg-avatar--self {
  background: linear-gradient(135deg, #5b9de0, #4a8ad5);
}

/* 气泡 */
.chat-page__msg-body {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.chat-page__msg-bubble {
  padding: 20rpx 28rpx;
  border-radius: $radius-lg;
  font-size: 26rpx;
  line-height: 1.5;
  color: $text-primary;
  background: #fff;
  border: 1px solid $glass-border-subtle;
  word-break: break-word;
}

.chat-page__msg-bubble--self {
  background: $primary-soft;
  color: $text-primary;
  border-color: transparent;
}

.chat-page__msg-time {
  font-size: 20rpx;
  color: $text-quaternary;
  padding: 0 8rpx;
}

.chat-page__msg--self .chat-page__msg-body {
  align-items: flex-end;
}

/* ===== 底部输入 ===== */
.chat-page__input-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 28rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom, 0px));
  background: $glass-bg-strong;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-top: 1px solid $glass-border-subtle;
}

.chat-page__input {
  flex: 1;
  height: 72rpx;
  border-radius: 72rpx;
  border: 1px solid $glass-border-subtle;
  padding: 0 28rpx;
  font-size: 26rpx;
  background: #fff;
  color: $text-primary;
}

.chat-page__send-btn {
  height: 72rpx;
  padding: 0 36rpx;
  border-radius: 72rpx;
  background: $primary;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
</style>
