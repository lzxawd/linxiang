<template>
  <view class="edit-profile-page">
    <nav-header title="⚙️ 编辑资料" :showBack="true" />

    <!-- 头像区域 -->
    <view class="avatar-section">
      <view class="avatar-circle" @click="handleChooseAvatar">
        <image
          v-if="avatarPreview"
          class="avatar-image"
          :src="avatarPreview"
          mode="aspectFill"
        />
        <text v-else class="avatar-char">{{ avatarChar }}</text>
      </view>
      <text class="avatar-change-text" @click="handleChooseAvatar">更换头像</text>
    </view>

    <!-- 表单 -->
    <view class="form-card">
      <view class="form-item">
        <text class="form-label">昵称</text>
        <input
          class="form-input"
          v-model="nickname"
          placeholder="请输入昵称"
          placeholder-class="placeholder"
        />
      </view>

      <view class="form-item" style="margin-bottom: 0">
        <text class="form-label">手机号</text>
        <input
          class="form-input"
          v-model="phone"
          type="number"
          placeholder="请输入手机号"
          placeholder-class="placeholder"
        />
      </view>
    </view>

    <button
      class="submit-btn"
      :disabled="submitting"
      @click="handleSubmit"
    >
      {{ submitting ? '保存中...' : '保存修改' }}
    </button>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../store/user.js'
import { userApi } from '../../api/user.js'
import { itemApi } from '../../api/item.js'
import NavHeader from '../../components/nav-header.vue'

const userStore = useUserStore()

const nickname = ref('')
const phone = ref('')
const avatarPath = ref('')
const avatarPreview = ref('')
const submitting = ref(false)

const avatarChar = computed(() => {
  const nick = nickname.value || ''
  return nick ? nick.charAt(0) : '👤'
})

onMounted(() => {
  const info = userStore.userInfo || {}
  nickname.value = info.nickname || info.nickName || ''
  phone.value = info.phone || ''
  avatarPreview.value = info.avatar || ''
})

function handleChooseAvatar() {
  uni.chooseImage({
    count: 1,
    success(res) {
      const filePath = res.tempFilePaths[0]
      avatarPath.value = filePath
      avatarPreview.value = filePath
    }
  })
}

async function handleSubmit() {
  if (!nickname.value.trim()) {
    uni.showToast({ title: '请输入昵称', icon: 'none' })
    return
  }
  if (!phone.value.trim()) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    let imageUrl = userStore.userInfo?.avatar || ''
    if (avatarPath.value) {
      const uploadRes = await itemApi.upload(avatarPath.value)
      imageUrl = uploadRes.data?.url || uploadRes.url || uploadRes.data || ''
    }

    await userApi.updateInfo({
      nickname: nickname.value.trim(),
      avatar: imageUrl,
      phone: phone.value.trim()
    })

    await userStore.getInfo()
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 800)
  } catch (err) {
    uni.showToast({ title: err.message || '保存失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.edit-profile-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 28rpx;
  box-sizing: border-box;
}

/* ---- 头像区域 ---- */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0 28rpx;
}

.avatar-circle {
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c3aed, #2563eb);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
}

.avatar-char {
  font-size: 44rpx;
  font-weight: bold;
  color: #fff;
  line-height: 1;
}

.avatar-change-text {
  font-size: 24rpx;
  color: $primary;
}

/* ---- 表单 ---- */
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
  box-shadow: 0 6rpx 22rpx rgba(74, 144, 217, 0.35);
}

.submit-btn[disabled] {
  opacity: 0.7;
}

.submit-btn::after {
  border: none;
}
</style>
