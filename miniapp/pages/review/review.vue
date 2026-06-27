<template>
  <view class="review-page">
    <!-- ========== 导航栏 ========== -->
    <nav-header
      title="发布评价"
      :showBack="true"
      rightText="提交"
      @rightClick="submit"
    />

    <view class="review-body">
      <!-- ========== 订单摘要卡片 ========== -->
      <view class="review-card">
        <view class="review-card__summary">
          <view class="review-card__icon">
            <text>{{ categoryIcon }}</text>
          </view>
          <view class="review-card__info">
            <text class="review-card__title">{{ orderTitle }}</text>
            <text class="review-card__sub">{{ orderSub }}</text>
          </view>
        </view>
      </view>

      <!-- ========== 评分区域 ========== -->
      <view class="review-card">
        <text class="review-card__label">本次借用体验如何？</text>
        <view class="review-card__stars">
          <text
            v-for="n in 5"
            :key="n"
            class="review-card__star"
            :class="{ 'review-card__star--active': n <= score }"
            @click="setScore(n)"
          >⭐</text>
        </view>
        <text class="review-card__rating-text">{{ ratingLabel }}</text>
      </view>

      <!-- ========== 快捷标签 ========== -->
      <view class="review-card">
        <text class="review-card__label">快捷标签（可多选）</text>
        <view class="review-card__tags">
          <text
            v-for="tag in quickTags"
            :key="tag"
            class="review-card__tag"
            :class="{ 'review-card__tag--selected': selectedTags.includes(tag) }"
            @click="toggleTag(tag)"
          >{{ tag }}</text>
        </view>
      </view>

      <!-- ========== 详细评价 ========== -->
      <view class="review-card">
        <text class="review-card__label">详细评价</text>
        <textarea
          class="review-card__textarea"
          v-model="reviewText"
          placeholder="分享你的使用体验，帮助其他邻居参考..."
          :maxlength="-1"
        />
      </view>

      <!-- ========== 提交按钮 ========== -->
      <view class="review-submit-btn" @click="submit">
        <text>提交评价</text>
      </view>

      <!-- ========== 提示文字 ========== -->
      <text class="review-hint">提交评价后将为对方增加 +2 信用积分</text>

      <!-- 底部安全距离 -->
      <view class="review-safe-bottom" />
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import { commentApi } from '../../api/comment.js'
import { orderApi } from '../../api/order.js'
import { itemApi } from '../../api/item.js'
import { useUserStore } from '../../store/user.js'

const userStore = useUserStore()
const CATEGORY_ICON = { 1: '🔧', 2: '💻', 3: '⚽', 4: '🏕️', 5: '🏠' }

// ---- 订单信息 ----
const orderId = ref('')

// ---- 评分 ----
const score = ref(0)

const ratingLabels = ['', '非常差', '较差', '一般', '不错', '非常好']
const ratingLabel = computed(() => {
  return score.value > 0 ? ratingLabels[score.value] : ''
})

function setScore(n) {
  score.value = n
}

// ---- 快捷标签 ----
const quickTags = ['物品如实描述', '出借方友好', '交接方便', '按时完好归还', '物品干净整洁']
const selectedTags = ref([])

function toggleTag(tag) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx === -1) {
    selectedTags.value.push(tag)
  } else {
    selectedTags.value.splice(idx, 1)
  }
}

// ---- 详细评价文本 ----
const reviewText = ref('')

// ---- 订单摘要 ----
const orderTitle = ref('加载中...')
const orderSub = ref('')
const categoryIcon = ref('📦')

function formatDate(timeStr) {
  if (!timeStr) return ''
  const d = new Date(timeStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getMonth() + 1}/${d.getDate()}`
}

async function loadOrderInfo() {
  try {
    // 获取订单列表，找到对应订单
    const myRes = await orderApi.myOrders({ page: 1, size: 50 })
    const myList = myRes.data?.records || myRes.data || []
    const publishRes = await orderApi.myPublishOrders({ page: 1, size: 50 })
    const publishList = publishRes.data?.records || publishRes.data || []

    const allOrders = [...myList, ...publishList]
    const order = allOrders.find(o => String(o.id) === String(orderId.value))

    if (!order) return

    // 判断角色
    const userId = userStore.userInfo?.id
    const isBorrower = String(order.borrowerId) === String(userId)

    // 获取物品信息
    const itemRes = await itemApi.detail(order.itemId)
    const item = itemRes.data.item || {}

    orderTitle.value = item.title || `物品 #${order.itemId}`
    categoryIcon.value = CATEGORY_ICON[item.categoryId] || '📦'

    // 对方昵称：借受人看物主 → item.ownerNickname；物主看借受人 → 暂无接口，显示ID
    const otherName = isBorrower
      ? '借自 ' + (item.ownerNickname || `用户${order.ownerId}`)
      : '借给 ' + `用户${order.borrowerId}`
    orderSub.value = `${otherName} · ${formatDate(order.startTime)}–${formatDate(order.endTime)}`
  } catch (e) {
    console.error('加载订单信息失败:', e)
  }
}

// ---- 提交评价 ----
async function submit() {
  if (score.value === 0) {
    uni.showToast({ title: '请先评分', icon: 'none' })
    return
  }

  const content = selectedTags.value.join(', ') + '\n' + reviewText.value

  try {
    await commentApi.add({
      orderId: orderId.value,
      score: score.value,
      content
    })
    uni.showToast({ title: '评价已提交', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack({ delta: 1 })
    }, 1200)
  } catch (e) {
    // error handled by request interceptor
  }
}

// ---- 生命周期 ----
onLoad((options) => {
  if (options.orderId) {
    orderId.value = options.orderId
    loadOrderInfo()
  }
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.review-page {
  min-height: 100vh;
  background: #f5f5f7;
}

.review-body {
  padding: 0 28rpx;
}

/* ===== 玻璃卡片 ===== */
.review-card {
  background: $glass-bg-strong;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: $radius-lg;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 1px solid $glass-border-subtle;
  box-shadow: $glass-shadow-sm;
}

/* ===== 订单摘要 ===== */
.review-card__summary {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.review-card__icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: $radius-md;
  background: rgba(0, 0, 0, 0.03);
  border: 2rpx solid $glass-border-subtle;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  text {
    font-size: 40rpx;
  }
}

.review-card__info {
  flex: 1;
  min-width: 0;
}

.review-card__title {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: $text-primary;
  font-family: $font-stack;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.review-card__sub {
  display: block;
  font-size: 22rpx;
  color: $text-tertiary;
  margin-top: 4rpx;
}

/* ===== 标签文字 ===== */
.review-card__label {
  display: block;
  font-size: 22rpx;
  color: $text-tertiary;
  margin-bottom: 20rpx;
}

/* ===== 星星评分 ===== */
.review-card__stars {
  display: flex;
  justify-content: center;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.review-card__star {
  font-size: 60rpx;
  color: #d1d1d6;
  transition: all $transition-fast;
}

.review-card__star--active {
  color: #fbbf24;
}

.review-card__rating-text {
  display: block;
  text-align: center;
  font-size: 24rpx;
  color: $text-secondary;
  font-weight: 500;
}

/* ===== 快捷标签 ===== */
.review-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.review-card__tag {
  padding: 10rpx 20rpx;
  border-radius: 40rpx;
  border: 1px solid rgba(0, 0, 0, 0.08);
  background: rgba(0, 0, 0, 0.02);
  color: $text-tertiary;
  font-size: 20rpx;
  transition: all $transition-fast;
}

.review-card__tag--selected {
  background: $primary-soft;
  color: $primary;
  border-color: rgba(74, 144, 217, 0.25);
  font-weight: 600;
}

/* ===== 文本域 ===== */
.review-card__textarea {
  width: 100%;
  min-height: 120rpx;
  padding: 20rpx;
  border-radius: $radius-md;
  background: rgba(0, 0, 0, 0.02);
  border: 1px solid $glass-border-subtle;
  font-size: 26rpx;
  color: $text-primary;
  font-family: $font-stack;
  box-sizing: border-box;
}

/* ===== 提交按钮 ===== */
.review-submit-btn {
  margin-top: 28rpx;
  padding: 24rpx 0;
  border-radius: $radius-xl;
  background: linear-gradient(135deg, $primary, $primary-dark);
  box-shadow: 0 8rpx 24rpx rgba($primary, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;

  text {
    font-size: 30rpx;
    font-weight: 700;
    color: #ffffff;
    font-family: $font-stack;
  }
}

/* ===== 提示文字 ===== */
.review-hint {
  display: block;
  text-align: center;
  font-size: 20rpx;
  color: $text-tertiary;
  margin-top: 20rpx;
}

/* ===== 底部安全距离 ===== */
.review-safe-bottom {
  height: 60rpx;
}
</style>
