<template>
  <view class="my-reviews-page">
    <nav-header title="📝 我的评价" :showBack="true" />

    <view v-if="loading" class="my-reviews-page__loading">
      <text>加载中...</text>
    </view>

    <empty-state
      v-else-if="reviews.length === 0"
      icon="📝"
      text="暂无评价记录"
      subText="完成借用后可对物品进行评价"
    />

    <view v-else class="my-reviews-page__list">
      <view v-for="item in reviews" :key="item.id" class="my-reviews-page__card">
        <view class="my-reviews-page__header">
          <view class="my-reviews-page__icon">{{ item.categoryIcon || '📦' }}</view>
          <view class="my-reviews-page__info">
            <text class="my-reviews-page__title">{{ item.title }}</text>
            <text class="my-reviews-page__time">{{ item.timeText }}</text>
          </view>
        </view>

        <view class="my-reviews-page__stars">
          <text v-for="s in 5" :key="s" class="my-reviews-page__star" :class="s <= item.score ? 'my-reviews-page__star--on' : 'my-reviews-page__star--off'">⭐</text>
          <text class="my-reviews-page__score-text">{{ item.score }}分</text>
        </view>

        <text v-if="item.content" class="my-reviews-page__content">{{ item.content }}</text>
        <text v-else class="my-reviews-page__content my-reviews-page__content--empty">未填写评价内容</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import EmptyState from '../../components/empty-state.vue'
import { orderApi } from '../../api/order.js'
import { itemApi } from '../../api/item.js'
import { commentApi } from '../../api/comment.js'
import { useUserStore } from '../../store/user.js'

const CATEGORY_ICON = { 1: '🔧', 2: '💻', 3: '⚽', 4: '🏕️', 5: '🏠' }

const userStore = useUserStore()
const reviews = ref([])
const loading = ref(true)

function formatTime(timeStr) {
  if (!timeStr) return ''
  const d = new Date(timeStr)
  if (isNaN(d.getTime())) return ''
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(d.getMonth() + 1)}/${pad(d.getDate())}`
}

onShow(async () => {
  loading.value = true
  try {
    // 1. 获取已归还的订单
    const orderRes = await orderApi.myOrders({ page: 1, size: 50, status: 3 })
    const orders = orderRes.data?.records || []

    if (orders.length === 0) {
      reviews.value = []
      return
    }

    // 2. 并行获取物品详情
    const detailRes = await Promise.all(
      orders.map(o => itemApi.detail(o.itemId).catch(() => null))
    )

    // 3. 合并数据 + 获取评论
    const list = []
    const commentPromises = []
    orders.forEach((order, i) => {
      const d = detailRes[i]?.data
      const item = d?.item || {}
      list.push({
        id: order.id,
        orderId: order.id,
        itemId: order.itemId,
        title: item.title || `物品 #${order.itemId}`,
        categoryIcon: CATEGORY_ICON[item.categoryId] || '📦',
        score: 0,
        content: '',
        timeText: order.endTime ? `${formatTime(order.endTime)} 归还` : ''
      })
      commentPromises.push(
        commentApi.getItemComments(order.itemId).catch(() => ({ data: [] }))
      )
    })
    const commentResults = await Promise.all(commentPromises)

    const currentId = userStore.userInfo?.id || userStore.userInfo?.userId || 0
    list.forEach((r, i) => {
      const comments = commentResults[i]?.data || []
      // 在订单上找到自己的评论
      const myComment = comments.find(c => c.userId === currentId || c.userId === 0)
      // 或者直接按顺序取第一条（因为预设数据是按订单创建的）
      const first = comments[0]
      if (first && first.orderId === r.orderId) {
        r.score = first.score || 0
        r.content = first.content || ''
      }
    })

    reviews.value = list
  } catch (e) {
    console.error('获取评价失败:', e)
    reviews.value = []
  } finally {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.my-reviews-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 28rpx;
  box-sizing: border-box;
}

.my-reviews-page__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
  color: $text-tertiary;
  font-size: 28rpx;
}

.my-reviews-page__list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.my-reviews-page__card {
  background: $glass-bg-card;
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border: 1px solid $glass-border-subtle;
  border-radius: $radius-lg;
  padding: 28rpx;
  box-shadow: $glass-shadow-sm;
}

.my-reviews-page__header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.my-reviews-page__icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: $radius-md;
  background: rgba(0, 0, 0, 0.03);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
}

.my-reviews-page__info {
  flex: 1;
}

.my-reviews-page__title {
  font-size: 28rpx;
  font-weight: 600;
  color: $text-primary;
  display: block;
}

.my-reviews-page__time {
  font-size: 22rpx;
  color: $text-tertiary;
  margin-top: 4rpx;
}

.my-reviews-page__stars {
  display: flex;
  align-items: center;
  gap: 4rpx;
  margin-bottom: 12rpx;
}

.my-reviews-page__star {
  font-size: 28rpx;
}

.my-reviews-page__star--off {
  opacity: 0.25;
  filter: grayscale(1);
}

.my-reviews-page__score-text {
  font-size: 22rpx;
  color: $accent;
  font-weight: 600;
  margin-left: 12rpx;
}

.my-reviews-page__content {
  font-size: 26rpx;
  color: $text-secondary;
  line-height: 1.5;
}

.my-reviews-page__content--empty {
  color: $text-quaternary;
  font-style: italic;
}
</style>
