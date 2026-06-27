<template>
  <view class="tab-bar">
    <view class="tab-bar__inner">
      <view
        v-for="(tab, index) in tabs"
        :key="tab.path"
        class="tab-bar__item"
        :class="{
          'tab-bar__item--active': currentIndex === index,
          'tab-bar__item--publish': index === 2
        }"
        @click="switchTab(tab, index)"
      >
        <view class="tab-bar__icon-wrap">
          <text class="tab-bar__icon">{{ tab.icon }}</text>
        </view>
        <text class="tab-bar__label">{{ tab.label }}</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentIndex: 0,
      tabs: [
        { path: '/pages/home/home',    icon: '🏠', label: '首页' },
        { path: '/pages/browse/browse', icon: '🔍', label: '浏览' },
        { path: '/pages/publish/publish', icon: '＋', label: '发布' },
        { path: '/pages/orders/orders',  icon: '📋', label: '借用' },
        { path: '/pages/mine/mine',     icon: '👤', label: '我的' }
      ]
    }
  },
  mounted() {
    this.updateCurrent()
  },
  methods: {
    updateCurrent() {
      try {
        const pages = getCurrentPages()
        if (pages.length > 0) {
          const route = '/' + pages[pages.length - 1].route
          const idx = this.tabs.findIndex(t => t.path === route)
          if (idx !== -1) this.currentIndex = idx
        }
      } catch (e) {}
    },
    switchTab(tab, index) {
      if (this.currentIndex === index) return
      uni.switchTab({ url: tab.path })
    }
  }
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.tab-bar {
  position: fixed;
  bottom: 20rpx;
  left: 20rpx;
  right: 20rpx;
  z-index: 999;
}

.tab-bar__inner {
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

.tab-bar__item {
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

.tab-bar__item--active {
  &::before {
    content: '';
    position: absolute;
    top: 4rpx;
    right: 4rpx;
    bottom: 4rpx;
    left: 4rpx;
    background: rgba(74, 144, 217, 0.1);
    border-radius: $radius-lg;
  }
}

/* 发布按钮：浮起 + 圆形渐变 */
.tab-bar__item--publish {
  position: relative;
  top: -32rpx;
}

.tab-bar__item--publish .tab-bar__icon-wrap {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #5b9de0 0%, #4a8ad5 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 40rpx rgba(74, 144, 217, 0.4);
}

.tab-bar__item--publish .tab-bar__icon {
  color: #fff;
  font-size: 40rpx;
  font-weight: 300;
  line-height: 1;
}

.tab-bar__icon-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.tab-bar__icon {
  font-size: 40rpx;
  line-height: 1;
}

.tab-bar__label {
  font-size: 18rpx;
  font-weight: 500;
  color: $text-tertiary;
  position: relative;
  z-index: 1;
  letter-spacing: -0.2rpx;
}

.tab-bar__item--active .tab-bar__label {
  color: $primary;
  font-weight: 600;
}
</style>
