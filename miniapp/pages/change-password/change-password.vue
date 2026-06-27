<template>
  <view class="change-password-page">
    <nav-header title="🔒 修改密码" :showBack="true" />

    <view class="form-card">
      <view class="form-item">
        <text class="form-label">旧密码</text>
        <input
          class="form-input"
          v-model="oldPassword"
          type="password"
          placeholder="请输入旧密码"
          placeholder-class="placeholder"
        />
      </view>

      <view class="form-item">
        <text class="form-label">新密码</text>
        <input
          class="form-input"
          v-model="newPassword"
          type="password"
          placeholder="请输入新密码"
          placeholder-class="placeholder"
        />
      </view>

      <view class="form-item" style="margin-bottom: 0">
        <text class="form-label">确认新密码</text>
        <input
          class="form-input"
          v-model="confirmPassword"
          type="password"
          placeholder="请再次输入新密码"
          placeholder-class="placeholder"
        />
      </view>
    </view>

    <button
      class="submit-btn"
      :disabled="submitting"
      @click="handleSubmit"
    >
      {{ submitting ? '修改中...' : '确认修改' }}
    </button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { userApi } from '../../api/user.js'
import NavHeader from '../../components/nav-header.vue'

const oldPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const submitting = ref(false)

async function handleSubmit() {
  if (!oldPassword.value.trim()) {
    uni.showToast({ title: '请输入旧密码', icon: 'none' })
    return
  }
  if (!newPassword.value.trim()) {
    uni.showToast({ title: '请输入新密码', icon: 'none' })
    return
  }
  if (!confirmPassword.value.trim()) {
    uni.showToast({ title: '请确认新密码', icon: 'none' })
    return
  }
  if (newPassword.value.trim() !== confirmPassword.value.trim()) {
    uni.showToast({ title: '两次输入的新密码不一致', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    await userApi.updatePassword({
      oldPassword: oldPassword.value.trim(),
      newPassword: newPassword.value.trim()
    })
    uni.showToast({ title: '修改成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 800)
  } catch (err) {
    uni.showToast({ title: err.message || '修改失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.change-password-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 28rpx;
  box-sizing: border-box;
}

.form-card {
  background: $glass-bg;
  backdrop-filter: blur(20rpx);
  -webkit-backdrop-filter: blur(20rpx);
  border-radius: $radius-md;
  border: 1px solid rgba(0, 0, 0, 0.1);
  padding: 28rpx;
  margin-bottom: 40rpx;
  box-sizing: border-box;
}

.form-item {
  margin-bottom: 20rpx;
}

.form-label {
  display: block;
  font-size: 26rpx;
  color: $text-primary;
  font-weight: 500;
  margin-bottom: 12rpx;
}

.form-input {
  width: 100%;
  padding: 22rpx 28rpx;
  border-radius: $radius-md;
  border: 1px solid rgba(0, 0, 0, 0.1);
  background: $glass-bg;
  font-size: 26rpx;
  color: $text-primary;
  box-sizing: border-box;
  height: auto;
  line-height: 1.4;
}

.placeholder {
  color: $text-quaternary;
  font-size: 26rpx;
}

.submit-btn {
  width: 100%;
  height: auto;
  padding: 26rpx;
  border-radius: $radius-xl;
  border: none;
  background: linear-gradient(135deg, #5b9de0, #4a8ad5);
  color: #fff;
  font-size: 30rpx;
  font-weight: 600;
  box-shadow: 0 6rpx 22rpx rgba(74, 144, 217, 0.35);
}

.submit-btn[disabled] {
  opacity: 0.7;
}

.submit-btn::after {
  border: none;
}
</style>
