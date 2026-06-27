<template>
  <view
    class="banner-carousel"
    @touchstart="onTouchStart"
    @touchend="onTouchEnd"
  >
    <!-- 轮播内容 -->
    <view
      v-for="(slide, idx) in items"
      :key="idx"
      class="banner-carousel__slide"
      :class="[
        `banner-carousel__slide--bg${slide.bgClass || 1}`,
        { 'banner-carousel__slide--active': idx === currentIndex }
      ]"
      @click="handleSlideClick(slide)"
    >
      <view class="banner-carousel__content">
        <view v-if="slide.tag" class="banner-carousel__tag">{{ slide.tag }}</view>
        <view class="banner-carousel__title">{{ slide.title }}</view>
        <view v-if="slide.subtitle" class="banner-carousel__subtitle">{{ slide.subtitle }}</view>
      </view>
      <text v-if="slide.emoji" class="banner-carousel__emoji">{{ slide.emoji }}</text>
    </view>

    <!-- 指示点 -->
    <view v-if="items.length > 1" class="banner-carousel__dots">
      <view
        v-for="(_, idx) in items"
        :key="idx"
        class="banner-carousel__dot"
        :class="{ 'banner-carousel__dot--active': idx === currentIndex }"
        @click.stop="goTo(idx)"
      />
    </view>
  </view>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'

const props = defineProps({
  items: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['click'])

const currentIndex = ref(0)
let timer = null
let touchStartX = 0
let touchStartY = 0

// 自动播放
function startAutoPlay() {
  stopAutoPlay()
  if (props.items.length <= 1) return
  timer = setInterval(() => {
    currentIndex.value = (currentIndex.value + 1) % props.items.length
  }, 3500)
}

function stopAutoPlay() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function goTo(idx) {
  currentIndex.value = idx
}

function onTouchStart(e) {
  stopAutoPlay()
  const touch = e.touches[0] || e.changedTouches[0]
  touchStartX = touch.clientX
  touchStartY = touch.clientY
}

function onTouchEnd(e) {
  const touch = e.touches[0] || e.changedTouches[0]
  const dx = touch.clientX - touchStartX
  const dy = touch.clientY - touchStartY

  // 仅水平滑动超过 40px 且水平位移大于垂直位移时触发
  if (Math.abs(dx) > 40 && Math.abs(dx) > Math.abs(dy)) {
    if (dx > 0) {
      // 右滑 → 上一张
      currentIndex.value = currentIndex.value === 0
        ? props.items.length - 1
        : currentIndex.value - 1
    } else {
      // 左滑 → 下一张
      currentIndex.value = (currentIndex.value + 1) % props.items.length
    }
  }

  // 恢复自动播放
  startAutoPlay()
}

function handleSlideClick(slide) {
  emit('click', slide)
}

watch(() => props.items, () => {
  currentIndex.value = 0
  startAutoPlay()
}, { immediate: false })

onMounted(() => {
  startAutoPlay()
})

onBeforeUnmount(() => {
  stopAutoPlay()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.banner-carousel {
  position: relative;
  border-radius: $radius-lg;
  overflow: hidden;
  height: 280rpx;
  margin-bottom: 32rpx;
  box-shadow: $glass-shadow-lg;
  background: $glass-bg;
  border: 1px solid $glass-border-subtle;
}

/* 幻灯片 */
.banner-carousel__slide {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  padding: 40rpx 48rpx;
  opacity: 0;
  transition: opacity 0.45s ease;
  pointer-events: none;
}

.banner-carousel__slide--active {
  opacity: 1;
  pointer-events: auto;
}

/* 背景渐变 */
.banner-carousel__slide--bg1 {
  background: linear-gradient(135deg, #e8f4fd, #dceafe, #f0e6fa);
}

.banner-carousel__slide--bg2 {
  background: linear-gradient(135deg, #fef3e8, #fde8d8, #fdf0e0);
}

.banner-carousel__slide--bg3 {
  background: linear-gradient(135deg, #e6f7f0, #d8f2e6, #e8f5ed);
}

/* 内容 */
.banner-carousel__content {
  flex: 1;
}

.banner-carousel__tag {
  display: inline-block;
  font-size: 20rpx;
  color: $primary;
  background: $primary-soft;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  font-weight: 600;
  margin-bottom: 12rpx;
}

.banner-carousel__title {
  font-size: 34rpx;
  font-weight: 700;
  color: $text-primary;
  font-family: $font-stack;
  line-height: 1.3;
}

.banner-carousel__subtitle {
  font-size: 22rpx;
  color: $text-secondary;
  margin-top: 8rpx;
  line-height: 1.4;
}

.banner-carousel__emoji {
  font-size: 80rpx;
  flex-shrink: 0;
  margin-left: 24rpx;
  opacity: 0.9;
}

/* 指示点 */
.banner-carousel__dots {
  position: absolute;
  bottom: 18rpx;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.banner-carousel__dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.15);
  transition: all 0.35s ease;
}

.banner-carousel__dot--active {
  width: 52rpx;
  border-radius: 20rpx;
  background: rgba(0, 0, 0, 0.35);
}
</style>
