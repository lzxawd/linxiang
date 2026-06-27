<template>
  <view class="empty-state">
    <text class="empty-state__icon">{{ icon }}</text>
    <text class="empty-state__text">{{ text }}</text>
    <text v-if="subText" class="empty-state__sub-text">{{ subText }}</text>
  </view>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '📭' },
  text: { type: String, default: '暂无数据' },
  subText: { type: String, default: '' }
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-state__icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
  opacity: 0.5;
  line-height: 1;
}

.empty-state__text {
  font-size: 28rpx;
  color: $text-tertiary;
  font-family: $font-stack;
}

.empty-state__sub-text {
  font-size: 24rpx;
  color: $text-quaternary;
  margin-top: 8rpx;
}
</style>
