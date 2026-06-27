<template>
  <view class="messages-page">
    <!-- 导航栏 -->
    <NavHeader
      title="🔔 消息通知"
      :showBack="true"
      rightText="全部已读"
      @rightClick="handleMarkAllAsRead"
    />

    <!-- 加载中 -->
    <view v-if="loading" class="messages-page__loading">
      <text>加载中...</text>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-else-if="!loading && messages.length === 0"
      icon="📭"
      text="暂无消息"
      subText="有新的消息会在这里显示"
    />

    <!-- 消息列表（可下拉刷新） -->
    <scroll-view
      v-else
      class="messages-page__list"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="handleRefresh"
    >
      <view
        v-for="msg in messages"
        :key="msg.id"
        class="messages-page__item"
        :class="{
          'messages-page__item--unread': msg.isRead === 0,
          'messages-page__item--read': msg.isRead === 1
        }"
        @click="handleItemClick(msg)"
      >
        <!-- 头部行：标题 + 时间 -->
        <view class="messages-page__item-header">
          <text
            class="messages-page__item-title"
            :class="{
              'messages-page__item-title--unread': msg.isRead === 0,
              'messages-page__item-title--read': msg.isRead === 1
            }"
          >
            [{{ typeLabel(msg.type) }}] {{ msg.title }}
          </text>
          <text class="messages-page__item-time">{{ formatTime(msg.createTime) }}</text>
        </view>

        <!-- 内容文本 -->
        <text class="messages-page__item-content">{{ msg.content }}</text>

        <!-- 借用申请（type=0）操作按钮 -->
        <view
          v-if="msg.type === 0"
          class="messages-page__item-actions"
          @click.stop
        >
          <!-- 未读 → 同意 / 拒绝 -->
          <template v-if="msg.isRead === 0">
            <view class="messages-page__btn-agree" @click="handleAgree(msg)">
              <text>同意</text>
            </view>
            <view class="messages-page__btn-reject" @click="handleReject(msg)">
              <text>拒绝</text>
            </view>
          </template>
          <!-- 已处理 → 联系对方 -->
          <template v-else>
            <view class="messages-page__btn-chat" @click="goChat(msg)">
              <text>💬 联系对方</text>
            </view>
          </template>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import EmptyState from '../../components/empty-state.vue'
import { messageApi } from '../../api/message.js'
import { orderApi } from '../../api/order.js'

// ---- 数据状态 ----
const messages = ref([])
const loading = ref(false)
const refreshing = ref(false)

// ---- 消息类型标签映射 ----
function typeLabel(type) {
  const map = {
    0: '借用申请',
    1: '申请结果',
    2: '归还提醒',
    3: '系统通知'
  }
  return map[type] || '消息'
}

// ---- 时间格式化 ----
function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  if (isNaN(date.getTime())) return timeStr
  const now = new Date()
  const diff = now - date
  const oneDay = 24 * 60 * 60 * 1000

  const pad = (n) => String(n).padStart(2, '0')
  const hh = pad(date.getHours())
  const mm = pad(date.getMinutes())

  if (diff < oneDay && now.getDate() === date.getDate()) {
    return hh + ':' + mm
  } else if (diff < 2 * oneDay) {
    return '昨天 ' + hh + ':' + mm
  } else if (now.getFullYear() === date.getFullYear()) {
    return pad(date.getMonth() + 1) + '-' + pad(date.getDate()) + ' ' + hh + ':' + mm
  } else {
    return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate())
  }
}

// ---- 获取消息列表 ----
async function fetchMessages() {
  loading.value = true
  try {
    const res = await messageApi.getList({ page: 1, size: 50 })
    const data = res.data || res
    messages.value = data.records || []
  } catch (e) {
    console.error('获取消息列表失败:', e)
  } finally {
    loading.value = false
  }
}

// ---- 下拉刷新 ----
async function handleRefresh() {
  refreshing.value = true
  try {
    const res = await messageApi.getList({ page: 1, size: 50 })
    const data = res.data || res
    messages.value = data.records || []
  } catch (e) {
    console.error('刷新消息列表失败:', e)
  } finally {
    refreshing.value = false
  }
}

// ---- 点击消息项 → 标记已读 ----
async function handleItemClick(msg) {
  if (msg.isRead === 0) {
    try {
      await messageApi.markAsRead(msg.id)
      msg.isRead = 1
    } catch (e) {
      console.error('标记已读失败:', e)
    }
  }
}

// ---- 全部标记已读 ----
async function handleMarkAllAsRead() {
  try {
    await messageApi.markAllAsRead()
    messages.value.forEach((m) => {
      m.isRead = 1
    })
    uni.showToast({ title: '已全部已读', icon: 'none' })
  } catch (e) {
    console.error('全部已读失败:', e)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

// ---- 同意借用申请 ----
async function handleAgree(msg) {
  try {
    uni.showLoading({ title: '处理中...' })
    await orderApi.agree(msg.relatedId)
    uni.hideLoading()
    uni.showToast({ title: '已同意', icon: 'success' })
    // 标记为已读
    try { await messageApi.markAsRead(msg.id); msg.isRead = 1 } catch (e) { /* ignore */ }
    // 刷新列表
    fetchMessages()
  } catch (e) {
    uni.hideLoading()
  }
}

// ---- 拒绝借用申请 ----
async function handleReject(msg) {
  try {
    uni.showLoading({ title: '处理中...' })
    await orderApi.reject(msg.relatedId)
    uni.hideLoading()
    uni.showToast({ title: '已拒绝', icon: 'success' })
    // 标记为已读
    try { await messageApi.markAsRead(msg.id); msg.isRead = 1 } catch (e) { /* ignore */ }
    // 刷新列表
    fetchMessages()
  } catch (e) {
    uni.hideLoading()
  }
}

// ---- 进入聊天页 ----
function goChat(msg) {
  uni.navigateTo({ url: `/pages/chat/chat?orderId=${msg.relatedId}` })
}

// ---- 生命周期：页面显示时拉取数据 ----
onShow(() => {
  fetchMessages()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.messages-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 28rpx;
}

/* ===== 加载中 ===== */
.messages-page__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
  color: $text-tertiary;
  font-size: 26rpx;
}

/* ===== 列表容器 ===== */
.messages-page__list {
  height: calc(100vh - 180rpx);
}

/* ===== 消息项 ===== */
.messages-page__item {
  padding: 20rpx 24rpx;
  margin-bottom: 12rpx;
}

.messages-page__item--unread {
  background: rgba(74, 144, 217, 0.04);
  border-left: 4rpx solid $primary;
  border-radius: 0 $radius-md $radius-md 0;
}

.messages-page__item--read {
  background: rgba(0, 0, 0, 0.02);
  border-radius: $radius-md;
}

/* ===== 消息头部行 ===== */
.messages-page__item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8rpx;
}

.messages-page__item-title--unread {
  font-weight: bold;
  font-size: 24rpx;
  color: $text-primary;
  flex: 1;
}

.messages-page__item-title--read {
  font-size: 22rpx;
  color: $text-tertiary;
  flex: 1;
}

.messages-page__item-time {
  font-size: 20rpx;
  color: $text-quaternary;
  flex-shrink: 0;
  margin-left: 16rpx;
}

/* ===== 内容文本 ===== */
.messages-page__item-content {
  font-size: 22rpx;
  color: $text-secondary;
  line-height: 1.4;
}

/* ===== 操作按钮 ===== */
.messages-page__item-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
  justify-content: flex-end;
}

.messages-page__btn-agree {
  padding: 10rpx 28rpx;
  border-radius: 100rpx;
  background: $primary;
  font-size: 22rpx;
  color: #fff;
  font-weight: 500;
}

.messages-page__btn-reject {
  padding: 10rpx 28rpx;
  border-radius: 100rpx;
  border: 1px solid $text-quaternary;
  background: transparent;
  font-size: 22rpx;
  color: $text-tertiary;
  font-weight: 500;
}

.messages-page__btn-chat {
  padding: 10rpx 28rpx;
  border-radius: 100rpx;
  background: rgba(74, 144, 217, 0.1);
  font-size: 22rpx;
  color: $primary;
  font-weight: 500;
  border: 1px solid rgba(74, 144, 217, 0.3);
}
</style>
