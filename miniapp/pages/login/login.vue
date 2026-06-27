<template>
  <view class="login-page">
    <!-- Logo 区域 -->
    <view class="logo-section">
      <view class="logo-box">🏡</view>
      <text class="app-title">邻享</text>
      <text class="app-subtitle">社区闲置资源共享平台</text>
    </view>

    <!-- 登录模式 -->
    <view v-if="mode === 'login'" class="form-section">
      <view class="input-card">
        <text class="input-label">账号</text>
        <input
          class="input-field"
          v-model="username"
          placeholder="请输入账号"
          placeholder-class="placeholder"
        />
      </view>
      <view class="input-card">
        <text class="input-label">密码</text>
        <input
          class="input-field"
          v-model="password"
          type="password"
          placeholder="请输入密码"
          placeholder-class="placeholder"
        />
      </view>

      <button
        class="submit-btn"
        :disabled="loading"
        @click="handleLogin"
      >
        {{ loading ? '登录中...' : '账号密码登录' }}
      </button>

      <!-- 分割线 -->
      <view class="divider">
        <view class="divider-line"></view>
        <text class="divider-text">或</text>
        <view class="divider-line"></view>
      </view>

      <!-- 微信登录按钮 -->
      <button class="wechat-btn" @click="handleWechatLogin">
        <text class="wechat-icon">💬</text>
        <text>微信一键登录</text>
      </button>

      <view class="toggle-text">
        <text class="toggle-label">还没有账号？</text>
        <text class="toggle-link" @click="switchMode('register')">立即注册</text>
      </view>
    </view>

    <!-- 注册模式 -->
    <view v-else class="form-section">
      <view class="input-card">
        <text class="input-label">账号</text>
        <input
          class="input-field"
          v-model="username"
          placeholder="请输入账号"
          placeholder-class="placeholder"
        />
      </view>
      <view class="input-card">
        <text class="input-label">密码</text>
        <input
          class="input-field"
          v-model="password"
          type="password"
          placeholder="请输入密码"
          placeholder-class="placeholder"
        />
      </view>
      <view class="input-card">
        <text class="input-label">昵称</text>
        <input
          class="input-field"
          v-model="nickname"
          placeholder="请输入昵称"
          placeholder-class="placeholder"
        />
      </view>
      <view class="input-card">
        <text class="input-label">手机号</text>
        <input
          class="input-field"
          v-model="phone"
          type="number"
          placeholder="请输入手机号"
          placeholder-class="placeholder"
        />
      </view>

      <button
        class="submit-btn"
        :disabled="loading"
        @click="handleRegister"
      >
        {{ loading ? '注册中...' : '注册' }}
      </button>

      <view class="toggle-text">
        <text class="toggle-label">已有账号？</text>
        <text class="toggle-link" @click="switchMode('login')">返回登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const mode = ref('login')
const loading = ref(false)
const username = ref('')
const password = ref('')
const nickname = ref('')
const phone = ref('')

onMounted(() => {
  if (userStore.isLogin) {
    uni.reLaunch({ url: '/pages/home/home' })
  }
})

function switchMode(target) {
  mode.value = target
  username.value = ''
  password.value = ''
  nickname.value = ''
  phone.value = ''
  loading.value = false
}

async function handleLogin() {
  if (!username.value.trim()) {
    uni.showToast({ title: '请输入账号', icon: 'none' })
    return
  }
  if (!password.value.trim()) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }

  loading.value = true
  try {
    await userStore.login(username.value.trim(), password.value.trim())
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/home/home' })
    }, 800)
  } catch (err) {
    // store 已处理 toast
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!username.value.trim()) {
    uni.showToast({ title: '请输入账号', icon: 'none' })
    return
  }
  if (!password.value.trim()) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }
  if (!nickname.value.trim()) {
    uni.showToast({ title: '请输入昵称', icon: 'none' })
    return
  }
  if (!phone.value.trim()) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return
  }

  loading.value = true
  try {
    await userStore.register({
      username: username.value.trim(),
      password: password.value.trim(),
      nickname: nickname.value.trim(),
      phone: phone.value.trim()
    })
    // 注册成功后自动登录
    await userStore.login(username.value.trim(), password.value.trim())
    uni.showToast({ title: '注册成功', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/home/home' })
    }, 800)
  } catch (err) {
    // store 已处理 toast
  } finally {
    loading.value = false
  }
}

function handleWechatLogin() {
  uni.showToast({ title: '微信登录暂未开通', icon: 'none' })
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.login-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 0 28rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;
  padding-bottom: 60rpx;
  box-sizing: border-box;
}

/* ---- Logo 区域 ---- */
.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 60rpx;
}

.logo-box {
  width: 112rpx;
  height: 112rpx;
  border-radius: $radius-lg;
  background: linear-gradient(135deg, #5b9de0, #4a8ad5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 6rpx 22rpx rgba(74, 144, 217, 0.35);
}

.app-title {
  font-size: 40rpx;
  font-weight: bold;
  color: $text-primary;
  margin-bottom: 12rpx;
}

.app-subtitle {
  font-size: 22rpx;
  color: $text-tertiary;
}

/* ---- 表单区域 ---- */
.form-section {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.input-card {
  width: 100%;
  background: $glass-bg;
  backdrop-filter: blur(20rpx);
  -webkit-backdrop-filter: blur(20rpx);
  border-radius: $radius-md;
  border: 1px solid rgba(0, 0, 0, 0.1);
  padding: 22rpx 28rpx;
  margin-bottom: 24rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
}

.input-label {
  font-size: 26rpx;
  color: $text-primary;
  font-weight: 500;
  margin-right: 16rpx;
  white-space: nowrap;
}

.input-field {
  flex: 1;
  font-size: 26rpx;
  color: $text-primary;
  height: 40rpx;
  line-height: 40rpx;
}

.placeholder {
  color: $text-quaternary;
  font-size: 26rpx;
}

/* ---- 提交按钮 ---- */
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
  margin-top: 12rpx;
  box-shadow: 0 6rpx 22rpx rgba(74, 144, 217, 0.35);
}

.submit-btn[disabled] {
  opacity: 0.7;
}

.submit-btn::after {
  border: none;
}

/* ---- 分割线 ---- */
.divider {
  width: 100%;
  display: flex;
  align-items: center;
  margin: 36rpx 0;
}

.divider-line {
  flex: 1;
  height: 1rpx;
  background: rgba(0, 0, 0, 0.1);
}

.divider-text {
  font-size: 24rpx;
  color: $text-tertiary;
  padding: 0 24rpx;
}

/* ---- 微信登录按钮 ---- */
.wechat-btn {
  width: 100%;
  height: auto;
  padding: 24rpx;
  border-radius: $radius-xl;
  border: none;
  background: rgba(7, 193, 96, 0.12);
  color: $text-primary;
  font-size: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.wechat-btn::after {
  border: none;
}

.wechat-icon {
  margin-right: 12rpx;
  font-size: 32rpx;
}

/* ---- 底部切换 ---- */
.toggle-text {
  margin-top: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.toggle-label {
  font-size: 24rpx;
  color: $text-tertiary;
}

.toggle-link {
  font-size: 24rpx;
  color: $primary;
  font-weight: 600;
}
</style>