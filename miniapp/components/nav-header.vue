<template>
  <view class="nav-header" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="nav-header__inner">
      <!-- 左侧：返回按钮 -->
      <view class="nav-header__left">
        <view v-if="showBack" class="nav-header__back" @click="handleBack">
          <text>← 返回</text>
        </view>
      </view>

      <!-- 中间：标题 -->
      <view class="nav-header__center">
        <text class="nav-header__title">{{ title }}</text>
      </view>

      <!-- 右侧：操作按钮 -->
      <view class="nav-header__right" @click="handleRightClick">
        <text v-if="rightIcon" class="nav-header__right-icon">{{ rightIcon }}</text>
        <text v-if="rightText" class="nav-header__right-text">{{ rightText }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  title: { type: String, required: true },
  showBack: { type: Boolean, default: false },
  rightText: { type: String, default: '' },
  rightIcon: { type: String, default: '' }
})

const emit = defineEmits(['back', 'rightClick'])

// 状态栏高度（使用新API替代已废弃的getSystemInfoSync）
const windowInfo = uni.getWindowInfo()
const statusBarHeight = ref(windowInfo.statusBarHeight || 20)

function handleBack() {
  emit('back')
  // 如果未阻止默认行为，则执行返回
  uni.navigateBack({ delta: 1 })
}

function handleRightClick() {
  emit('rightClick')
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.nav-header {
  position: sticky;
  top: 0;
  z-index: 20;
  left: 0;
  right: 0;
}

.nav-header__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 28rpx;
  background: $glass-bg-strong;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: $radius-xl;
  margin-bottom: 28rpx;
  box-shadow: $glass-shadow-sm;
  border: 1px solid $glass-border-subtle;
}

.nav-header__left,
.nav-header__right {
  min-width: 120rpx;
  display: flex;
  align-items: center;
}

.nav-header__right {
  justify-content: flex-end;
}

.nav-header__back {
  color: $text-secondary;
  font-size: 26rpx;
  font-weight: 500;
  padding: 8rpx 4rpx;
}

.nav-header__center {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.nav-header__title {
  font-weight: 700;
  font-size: 32rpx;
  color: $text-primary;
  font-family: $font-stack;
}

.nav-header__right-icon {
  font-size: 36rpx;
  color: $primary;
}

.nav-header__right-text {
  font-size: 26rpx;
  color: $primary;
  font-weight: 500;
}
</style>
