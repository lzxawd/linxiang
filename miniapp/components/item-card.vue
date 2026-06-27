<template>
  <view
    class="item-card"
    :class="[`item-card--${layout}`]"
    @click="handleClick"
  >
    <!-- 图片区域 -->
    <view class="item-card__image" :class="[`item-card__image--${layout}`]">
      <image
        v-if="item.imageUrl"
        :src="item.imageUrl"
        mode="aspectFill"
        class="item-card__image-img"
      />
      <text v-else class="item-card__image-emoji">📦</text>
    </view>

    <!-- 信息区域 -->
    <view class="item-card__body">
      <view class="item-card__title">{{ item.title || '未命名物品' }}</view>

      <view class="item-card__meta">
        <text class="item-card__category">{{ item.categoryIcon || '' }} {{ item.categoryName || '' }}</text>
        <text class="item-card__owner">{{ item.ownerNickname || '' }}</text>
      </view>

      <view class="item-card__bottom">
        <view class="item-card__deposit">
          <text class="item-card__deposit-prefix">押</text>
          <text class="item-card__deposit-value">{{ item.deposit || 0 }}</text>
        </view>
        <view class="item-card__status">
          <StatusBadge
            v-if="item.status !== undefined"
            :status="item.status"
            type="item"
          />
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import StatusBadge from './status-badge.vue'

const props = defineProps({
  item: {
    type: Object,
    required: true,
    default: () => ({
      id: 0,
      title: '',
      imageUrl: '',
      deposit: 0,
      status: 0,
      ownerNickname: '',
      categoryName: ''
    })
  },
  layout: { type: String, default: 'horizontal' }
})

const emit = defineEmits(['click'])

function handleClick() {
  emit('click', props.item)
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.item-card {
  background: $glass-bg-card;
  border-radius: $radius-lg;
  padding: 24rpx;
  overflow: hidden;
  border: 1px solid $glass-border-subtle;
  box-shadow: $glass-shadow-sm;
  transition: transform $transition-fast;

  &:active {
    transform: scale(0.97);
  }
}

/* 横排：最小宽度约束，允许横向滚动 */
.item-card--horizontal {
  min-width: 370rpx;
  flex-shrink: 0;
}

/* 网格：撑满宽度 */
.item-card--grid {
  width: 83%;
}

/* 图片 */
.item-card__image {
  border-radius: $radius-md;
  background: #e8ecf3;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.item-card__image--horizontal {
  height: 210rpx;
}

.item-card__image--grid {
  height: 180rpx;
}

.item-card__image-img {
  width: 100%;
  height: 100%;
}

.item-card__image-emoji {
  font-size: 64rpx;
  opacity: 0.4;
}

/* 内容 */
.item-card__body {
  margin-top: 18rpx;
}

.item-card__title {
  font-size: 26rpx;
  font-weight: 600;
  color: $text-primary;
  font-family: $font-stack;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.item-card__meta {
  display: flex;
  justify-content: space-between;
  font-size: 22rpx;
  color: $text-tertiary;
  margin-top: 10rpx;
}

.item-card__bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16rpx;
}

.item-card__deposit {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
}

.item-card__deposit-prefix {
  font-size: 20rpx;
  color: $accent;
  font-weight: 600;
  background: $accent-soft;
  border-radius: 6rpx;
  padding: 2rpx 8rpx;
  line-height: 1.6;
}

.item-card__deposit-value {
  font-weight: 700;
  color: $accent;
  font-size: 28rpx;
}
</style>
