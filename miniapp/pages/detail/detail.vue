<template>
  <view class="detail-page">
    <!-- 导航栏 -->
    <NavHeader
      title="物品详情"
      :showBack="true"
      :rightIcon="isFavorited ? '❤️' : '🤍'"
      @back="handleBack"
      @rightClick="toggleFavorite"
    />

    <!-- 加载中 -->
    <view v-if="loading" class="detail-page__loading">
      <text>加载中...</text>
    </view>

    <!-- 错误状态 -->
    <view v-else-if="error" class="detail-page__error">
      <text class="detail-page__error-icon">😵</text>
      <text class="detail-page__error-text">{{ error }}</text>
      <view class="detail-page__retry-btn" @click="fetchDetail">重新加载</view>
    </view>

    <!-- 内容 -->
    <template v-else-if="item">
      <!-- 图片区域 -->
      <view class="detail-page__image">
        <image
          v-if="item.imageUrl"
          :src="item.imageUrl"
          mode="aspectFill"
          class="detail-page__image-img"
        />
        <text v-else>{{ categoryEmoji }}</text>
      </view>

      <!-- 物品信息卡片 -->
      <view class="detail-page__card">
        <!-- 标题行 -->
        <view class="detail-page__title-row">
          <text class="detail-page__title">{{ item.title }}</text>
          <StatusBadge :status="item.status" type="item" />
        </view>

        <!-- 副标题 -->
        <text class="detail-page__sub">
          {{ item.categoryName }} · 发布于 {{ daysAgo }}
        </text>

        <!-- 三列统计 -->
        <view class="detail-page__stats">
          <view class="detail-page__stat">
            <text class="detail-page__stat-label">押金</text>
            <text class="detail-page__stat-value detail-page__stat-value--accent">¥{{ item.deposit }}</text>
          </view>
          <view class="detail-page__stat">
            <text class="detail-page__stat-label">借出次数</text>
            <text class="detail-page__stat-value">{{ item.borrowCount }}</text>
          </view>
          <view class="detail-page__stat">
            <text class="detail-page__stat-label">评价</text>
            <text class="detail-page__stat-value detail-page__stat-value--gold">⭐ {{ item.avgScore }}</text>
          </view>
        </view>

        <!-- 分割线 -->
        <view class="detail-page__divider"></view>

        <!-- 物主信息 -->
        <view class="detail-page__owner">
          <view class="detail-page__owner-avatar">{{ ownerInitial }}</view>
          <view class="detail-page__owner-info">
            <text class="detail-page__owner-name">{{ item.ownerNickname }}</text>
            <view class="detail-page__owner-meta">
              <text class="detail-page__owner-credit">信用 {{ item.ownerCredit }}</text>
              <text class="detail-page__owner-badge">信用良好</text>
            </view>
          </view>
        </view>

        <!-- 分割线 -->
        <view class="detail-page__divider"></view>

        <!-- 物品描述 -->
        <view class="detail-page__desc-section">
          <text class="detail-page__desc-label">物品描述</text>
          <text class="detail-page__desc-text">{{ item.description || '暂无描述' }}</text>
        </view>

        <!-- 标签 -->
        <view v-if="tags.length > 0" class="detail-page__tags">
          <view v-for="(tag, idx) in tags" :key="idx" class="detail-page__tag">
            {{ tag }}
          </view>
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="detail-page__actions">
        <view class="detail-page__btn detail-page__btn--primary" @click="handleApply">
          <text>📩 申请借用</text>
        </view>
        <view
          class="detail-page__btn detail-page__btn--outline"
          :class="{ 'detail-page__btn--favorited': isFavorited }"
          @click="toggleFavorite"
        >
          <text>{{ isFavorited ? '❤️ 已收藏' : '🤍 收藏物品' }}</text>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import StatusBadge from '../../components/status-badge.vue'
import { itemApi } from '../../api/item.js'
import { orderApi } from '../../api/order.js'
import { favoriteApi } from '../../api/favorite.js'
import { BASE_URL } from '../../api/request.js'

// 分类 emoji 映射
const emojiMap = {
  '工具': '🔧',
  '电子': '💻',
  '运动': '⚽',
  '露营': '🏕️',
  '生活': '🏠'
}

const item = ref(null)
const loading = ref(true)
const error = ref('')
const isFavorited = ref(false)
const itemId = ref(null)

// 分类图标
const categoryEmoji = computed(() => {
  if (!item.value) return '📦'
  return item.value.categoryIcon || emojiMap[item.value.categoryName] || '📦'
})

// 物主头像首字母
const ownerInitial = computed(() => {
  if (!item.value || !item.value.ownerNickname) return '?'
  return item.value.ownerNickname.charAt(0)
})

// 天数差
const daysAgo = computed(() => {
  if (!item.value || !item.value.createTime) return '未知'
  const createDate = new Date(item.value.createTime)
  const now = new Date()
  const diff = Math.floor((now - createDate) / (1000 * 60 * 60 * 24))
  if (diff <= 0) return '今天'
  if (diff === 1) return '1天前'
  return `${diff}天前`
})

// 标签（从描述中提取，按逗号或换行分割）
const tags = computed(() => {
  if (!item.value || !item.value.description) return []
  const desc = item.value.description
  // 尝试按中文逗号、英文逗号、换行分割
  const parts = desc.split(/[,，\n]/).map(t => t.trim()).filter(t => t.length > 0 && t.length < 10)
  return parts.slice(0, 5)
})

function handleBack() {
  // nav-header 内部已处理 navigateBack，这里做兜底
}

// 获取详情
async function fetchDetail() {
  if (!itemId.value) return
  loading.value = true
  error.value = ''
  try {
    // 并行请求：详情 + 收藏列表
    const [detailRes, favRes] = await Promise.all([
      itemApi.detail(itemId.value),
      favoriteApi.getList().catch(() => ({ data: [] }))
    ])

    const data = detailRes.data
    // 合并嵌套数据
    item.value = {
      ...data.item,
      ownerNickname: data.ownerNickname || '未知用户',
      categoryName: data.categoryName || '未知分类',
      borrowCount: data.borrowCount || 0,
      avgScore: data.avgScore || '--',
      ownerCredit: data.ownerCredit || 100
    }
    // 补全图片URL
    if (item.value.imageUrl && item.value.imageUrl.startsWith('/')) {
      item.value.imageUrl = BASE_URL + item.value.imageUrl
    }

    // 检查当前物品是否在收藏列表中
    const favList = favRes.data || []
    isFavorited.value = favList.some(f => f.itemId === Number(itemId.value))
  } catch (err) {
    error.value = err.message || '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 申请借用
async function handleApply() {
  try {
    await orderApi.apply(itemId.value)
    uni.showToast({ title: '借用申请已提交', icon: 'success' })
  } catch (err) {
    // request.js 已处理 toast
  }
}

// 收藏/取消收藏
async function toggleFavorite() {
  try {
    if (isFavorited.value) {
      await favoriteApi.remove(itemId.value)
      isFavorited.value = false
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    } else {
      await favoriteApi.add(itemId.value)
      isFavorited.value = true
      uni.showToast({ title: '收藏成功', icon: 'success' })
    }
  } catch (err) {
    // request.js 已处理 toast
  }
}

onLoad((options) => {
  if (options && options.id) {
    itemId.value = options.id
    fetchDetail()
  } else {
    loading.value = false
    error.value = '缺少物品ID'
  }
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.detail-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 28rpx;
  padding-bottom: 60rpx;
  box-sizing: border-box;
}

/* ---- 加载 & 错误 ---- */
.detail-page__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
  color: $text-tertiary;
  font-size: 28rpx;
}

.detail-page__error {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
}

.detail-page__error-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.detail-page__error-text {
  font-size: 26rpx;
  color: $text-tertiary;
  margin-bottom: 32rpx;
}

.detail-page__retry-btn {
  padding: 16rpx 48rpx;
  border-radius: 100rpx;
  background: $primary-soft;
  color: $primary;
  font-size: 26rpx;
  font-weight: 500;
}

/* ---- 图片区域 ---- */
.detail-page__image {
  height: 280rpx;
  border-radius: $radius-lg;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 120rpx;
  border: 1px solid $glass-border-subtle;
  background: $glass-bg;
  margin-bottom: 28rpx;
  overflow: hidden;
}

.detail-page__image-img {
  width: 100%;
  height: 100%;
}

/* ---- 玻璃卡片 ---- */
.detail-page__card {
  background: $glass-bg;
  border-radius: $radius-lg;
  border: 1px solid $glass-border-subtle;
  box-shadow: $glass-shadow;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  padding: 28rpx;
  margin-bottom: 32rpx;
}

/* ---- 标题行 ---- */
.detail-page__title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.detail-page__title {
  font-size: 36rpx;
  font-weight: 700;
  color: $text-primary;
  flex: 1;
  margin-right: 16rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-page__sub {
  font-size: 22rpx;
  color: $text-tertiary;
  display: block;
  margin-bottom: 24rpx;
}

/* ---- 三列统计 ---- */
.detail-page__stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 24rpx;
}

.detail-page__stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}

.detail-page__stat-label {
  font-size: 20rpx;
  color: $text-tertiary;
}

.detail-page__stat-value {
  font-size: 28rpx;
  font-weight: 700;
  color: $text-primary;

  &--accent {
    color: $accent;
  }

  &--gold {
    color: #d4a240;
  }
}

/* ---- 分割线 ---- */
.detail-page__divider {
  height: 1rpx;
  background: rgba(0, 0, 0, 0.06);
  margin: 24rpx 0;
}

/* ---- 物主信息 ---- */
.detail-page__owner {
  display: flex;
  align-items: center;
}

.detail-page__owner-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: $radius-round;
  background: linear-gradient(135deg, $primary-light, $primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
  color: #fff;
  font-weight: 600;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.detail-page__owner-info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.detail-page__owner-name {
  font-size: 26rpx;
  font-weight: 700;
  color: $text-primary;
}

.detail-page__owner-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.detail-page__owner-credit {
  font-size: 22rpx;
  color: $success;
  font-weight: 600;
}

.detail-page__owner-badge {
  font-size: 18rpx;
  color: $success;
  background: $success-soft;
  padding: 2rpx 10rpx;
  border-radius: 8rpx;
}

/* ---- 物品描述 ---- */
.detail-page__desc-section {
  margin-bottom: 16rpx;
}

.detail-page__desc-label {
  font-size: 24rpx;
  font-weight: 600;
  color: $text-secondary;
  display: block;
  margin-bottom: 12rpx;
}

.detail-page__desc-text {
  font-size: 26rpx;
  color: $text-primary;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}

/* ---- 标签 ---- */
.detail-page__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.detail-page__tag {
  font-size: 20rpx;
  color: $primary;
  background: $primary-soft;
  padding: 6rpx 16rpx;
  border-radius: 100rpx;
}

/* ---- 操作按钮 ---- */
.detail-page__actions {
  display: flex;
  gap: 20rpx;
  padding: 0 0 40rpx 0;
}

.detail-page__btn {
  flex: 1;
  height: 88rpx;
  border-radius: $radius-xl;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 600;
  transition: all $transition-fast;

  &--primary {
    background: linear-gradient(135deg, #5b9de0, #4a8ad5);
    color: #fff;
    box-shadow: 0 6rpx 22rpx rgba(74, 144, 217, 0.35);
  }

  &--outline {
    background: $glass-bg-strong;
    color: $text-secondary;
    border: 1px solid rgba(0, 0, 0, 0.1);
  }

  &--favorited {
    color: $red-text;
    border-color: rgba(217, 74, 61, 0.25);
    background: $red-soft;
  }
}
</style>
