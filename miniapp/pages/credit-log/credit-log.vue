<template>
  <view class="credit-log-page">
    <!-- 导航栏 -->
    <NavHeader
      title="⭐ 信用积分明细"
      :showBack="true"
    />

    <!-- 加载中 -->
    <view v-if="loading" class="credit-log-page__loading">
      <text>加载中...</text>
    </view>

    <template v-else>
      <!-- 当前信用积分卡片 -->
      <view class="credit-log-page__score-card">
        <text class="credit-log-page__score-label">我的信用</text>
        <text class="credit-log-page__score-value">{{ currentScore }}</text>
        <text class="credit-log-page__score-sub">信用积分</text>
      </view>

      <!-- 空状态 -->
      <EmptyState
        v-if="logs.length === 0"
        icon="📋"
        text="暂无积分记录"
        subText="借用、归还等操作会产生积分变动"
      />

      <!-- 积分日志列表 -->
      <view v-else class="credit-log-page__list">
        <view
          v-for="log in logs"
          :key="log.id"
          class="credit-log-page__item"
        >
          <!-- 左侧：积分变化值 -->
          <text
            class="credit-log-page__item-score"
            :class="{
              'credit-log-page__item-score--positive': log.changeScore > 0,
              'credit-log-page__item-score--negative': log.changeScore < 0
            }"
          >
            {{ log.changeScore > 0 ? '+' : '' }}{{ log.changeScore }}
          </text>

          <!-- 中间：变动原因 -->
          <text class="credit-log-page__item-reason">{{ log.reason || '积分变动' }}</text>

          <!-- 右侧：时间 -->
          <text class="credit-log-page__item-time">{{ formatTime(log.createTime) }}</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import EmptyState from '../../components/empty-state.vue'
import { userApi } from '../../api/user.js'

const logs = ref([])
const currentScore = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const [creditRes, infoRes] = await Promise.all([
      userApi.getCreditLogs(),
      userApi.getInfo()
    ])
    logs.value = creditRes.data || []
    currentScore.value = (infoRes.data && infoRes.data.creditScore) || 0
  } catch (e) {
    console.error('获取信用积分数据失败:', e)
  } finally {
    loading.value = false
  }
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  if (isNaN(date.getTime())) return timeStr
  const pad = (n) => String(n).padStart(2, '0')
  const M = pad(date.getMonth() + 1)
  const D = pad(date.getDate())
  const h = pad(date.getHours())
  const m = pad(date.getMinutes())
  return `${M}-${D} ${h}:${m}`
}

onShow(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.credit-log-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 28rpx;
}

.credit-log-page__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
  color: $text-tertiary;
  font-size: 26rpx;
}

/* ===== 积分卡片 ===== */
.credit-log-page__score-card {
  background: $glass-bg-card;
  border-radius: $radius-xl;
  padding: 40rpx 28rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  border: 1px solid $glass-border-subtle;
  box-shadow: $glass-shadow-sm;
  margin-bottom: 28rpx;
}

.credit-log-page__score-label {
  font-size: 24rpx;
  color: $text-tertiary;
  margin-bottom: 8rpx;
}

.credit-log-page__score-value {
  font-size: 56rpx;
  font-weight: 800;
  color: $primary;
  font-family: $font-stack;
  line-height: 1.2;
}

.credit-log-page__score-sub {
  font-size: 22rpx;
  color: $text-quaternary;
  margin-top: 6rpx;
}

/* ===== 日志列表 ===== */
.credit-log-page__list {
  background: $glass-bg-card;
  border-radius: $radius-xl;
  border: 1px solid $glass-border-subtle;
  box-shadow: $glass-shadow-sm;
  overflow: hidden;
}

.credit-log-page__item {
  display: flex;
  align-items: center;
  padding: 28rpx 28rpx;
  border-bottom: 1rpx solid $glass-border-subtle;

  &:last-child {
    border-bottom: none;
  }
}

.credit-log-page__item-score {
  font-size: 28rpx;
  font-weight: 700;
  min-width: 80rpx;
  flex-shrink: 0;
}

.credit-log-page__item-score--positive {
  color: $success;
}

.credit-log-page__item-score--negative {
  color: $red-text;
}

.credit-log-page__item-reason {
  flex: 1;
  font-size: 24rpx;
  color: $text-secondary;
  margin: 0 20rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.credit-log-page__item-time {
  font-size: 22rpx;
  color: $text-quaternary;
  flex-shrink: 0;
}
</style>
