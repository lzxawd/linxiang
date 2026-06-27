<template>
  <view class="search-bar" @click="handleClick">
    <!-- 搜索图标 -->
    <text class="search-bar__icon">🔍</text>

    <!-- 输入框 / 占位文字 -->
    <view class="search-bar__input-wrap">
      <input
        v-if="showInput"
        ref="inputRef"
        class="search-bar__input"
        :value="modelValue"
        :placeholder="placeholder"
        placeholder-style="color: #b0b0b8;"
        confirm-type="search"
        @input="onInput"
        @confirm="onConfirm"
      />
      <text v-else class="search-bar__placeholder">{{ placeholder }}</text>
    </view>

    <!-- 搜索确认按钮（输入模式） -->
    <text
      v-if="showInput"
      class="search-bar__confirm"
      @click.stop="onConfirm"
    >搜索</text>
  </view>
</template>

<script setup>
import { ref, nextTick } from 'vue'

const props = defineProps({
  placeholder: { type: String, default: '搜索闲置好物...' },
  modelValue: { type: String, default: '' },
  showInput: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'search', 'click'])

const inputRef = ref(null)

// 暴露 focus 方法供父组件调用
function focus() {
  nextTick(() => {
    // uni-app 中 input 组件通过 ref 获取焦点
    if (inputRef.value) {
      // 兼容处理：部分 uni-app 实现需要这样调用
      try {
        inputRef.value.focus()
      } catch (e) {
        // 忽略
      }
    }
  })
}

defineExpose({ focus })

function handleClick() {
  if (!props.showInput) {
    emit('click')
  }
}

function onInput(e) {
  const val = e.detail.value || e.target.value || ''
  emit('update:modelValue', val)
}

function onConfirm() {
  emit('search', props.modelValue)
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.search-bar {
  display: flex;
  align-items: center;
  gap: 20rpx;
  background: $glass-bg;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid $glass-border-subtle;
  border-radius: 56rpx;
  padding: 22rpx 32rpx;
  box-shadow: $glass-shadow-sm;
  color: $text-tertiary;
  font-size: 26rpx;
  cursor: pointer;
}

.search-bar__icon {
  font-size: 32rpx;
  flex-shrink: 0;
  line-height: 1;
}

.search-bar__input-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  min-width: 0;
}

.search-bar__input {
  flex: 1;
  font-size: 26rpx;
  color: $text-primary;
  height: 40rpx;
  line-height: 40rpx;
}

.search-bar__placeholder {
  color: $text-quaternary;
  font-size: 26rpx;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.search-bar__confirm {
  font-size: 26rpx;
  color: $primary;
  font-weight: 600;
  flex-shrink: 0;
  padding-left: 8rpx;
}
</style>
