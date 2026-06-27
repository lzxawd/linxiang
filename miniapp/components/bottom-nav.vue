<template>
  <view class="bottom-nav">
    <view class="bottom-nav__inner">
      <view
        v-for="(tab, idx) in tabs"
        :key="idx"
        class="bottom-nav__item"
        :class="{
          'bottom-nav__item--active': current === idx,
          'bottom-nav__item--publish': idx === 2
        }"
        @click="switchTab(tab, idx)"
      >
        <view class="bottom-nav__icon-wrap">
          <text class="bottom-nav__icon">{{ tab.icon }}</text>
        </view>
        <text class="bottom-nav__label">{{ tab.label }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  current: { type: Number, default: 0 }
})

const tabs = [
  { path: '/pages/home/home',    icon: '🏠', label: '首页' },
  { path: '/pages/browse/browse', icon: '🔍', label: '浏览' },
  { path: '/pages/publish/publish', icon: '＋', label: '发布' },
  { path: '/pages/orders/orders',  icon: '📋', label: '借用' },
  { path: '/pages/mine/mine',     icon: '👤', label: '我的' }
]

function switchTab(tab, idx) {
  if (props.current === idx) return
  uni.reLaunch({ url: tab.path })
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.bottom-nav {
  position: fixed;
  bottom: 20rpx;
  left: 20rpx;
  right: 20rpx;
  z-index: 999;
}

.bottom-nav__inner {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 12rpx 8rpx;
  background: $glass-bg-strong;
  backdrop-filter: blur(24px) saturate(200%);
  -webkit-backdrop-filter: blur(24px) saturate(200%);
  border: 1px solid $glass-border;
  border-radius: 56rpx;
  box-shadow: $glass-shadow-lg;
}

.bottom-nav__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
  padding: 10rpx 24rpx;
  border-radius: $radius-lg;
  position: relative;
  transition: all 0.2s;
  min-width: 100rpx;
}

.bottom-nav__item--active::before {
  content: '';
  position: absolute;
  top: 4rpx;
  right: 4rpx;
  bottom: 4rpx;
  left: 4rpx;
  background: rgba(74, 144, 217, 0.1);
  border-radius: $radius-lg;
}

.bottom-nav__item--publish {
  position: relative;
  top: -32rpx;
}

.bottom-nav__item--publish .bottom-nav__icon-wrap {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #5b9de0, #4a8ad5);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 40rpx rgba(74, 144, 217, 0.4);
}

.bottom-nav__item--publish .bottom-nav__icon {
  color: #fff;
  font-size: 40rpx;
  font-weight: 300;
}

.bottom-nav__icon {
  font-size: 40rpx;
  line-height: 1;
}

.bottom-nav__label {
  font-size: 18rpx;
  font-weight: 500;
  color: $text-tertiary;
  position: relative;
  z-index: 1;
}

.bottom-nav__item--active .bottom-nav__label {
  color: $primary;
  font-weight: 600;
}
</style>
