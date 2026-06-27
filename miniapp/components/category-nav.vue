<template>
  <view class="category-nav">
    <view
      v-for="category in displayCategories"
      :key="category.id"
      class="category-nav__item"
      @click="handleSelect(category)"
    >
      <view class="category-nav__icon-wrap">
        <text class="category-nav__icon">{{ category.icon }}</text>
      </view>
      <text class="category-nav__label">{{ category.name }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const DEFAULT_CATEGORIES = [
  { id: 1, name: '工具设备', icon: '🔧' },
  { id: 2, name: '电子产品', icon: '💻' },
  { id: 3, name: '运动器材', icon: '⚽' },
  { id: 4, name: '露营装备', icon: '🏕️' },
  { id: 5, name: '生活用品', icon: '🏠' }
]

const props = defineProps({
  categories: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['select'])

const displayCategories = computed(() => {
  if (props.categories && props.categories.length > 0) {
    return props.categories
  }
  return DEFAULT_CATEGORIES
})

function handleSelect(category) {
  emit('select', category.id)
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.category-nav {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16rpx;
  margin-bottom: 32rpx;
}

.category-nav__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 8rpx 0;
}

.category-nav__icon-wrap {
  width: 92rpx;
  height: 92rpx;
  border-radius: $radius-md;
  background: $glass-bg;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid $glass-border-subtle;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 44rpx;
  box-shadow: $glass-shadow-sm;
  transition: transform $transition-fast;

  .category-nav__item:active & {
    transform: scale(0.92);
  }
}

.category-nav__icon {
  line-height: 1;
}

.category-nav__label {
  font-size: 20rpx;
  color: $text-secondary;
  font-weight: 500;
  white-space: nowrap;
}
</style>
