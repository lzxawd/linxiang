<template>
  <view class="publish-page">
    <nav-header
      title="发布物品"
      :showBack="true"
      rightText="提交"
      @back="() => uni.navigateBack()"
      @rightClick="submit"
    />

    <!-- 图片上传区域 -->
    <view v-if="!imagePreviewUrl" class="upload-area" @click="chooseImage">
      <text class="upload-icon">📷</text>
      <text class="upload-text">点击上传物品图片</text>
      <text class="upload-hint">最多 9 张</text>
    </view>
    <view v-else class="image-preview" @click="chooseImage">
      <image class="preview-img" :src="imagePreviewUrl" mode="aspectFill" />
    </view>

    <!-- 表单区域 -->
    <view class="form-group">
      <text class="form-label">物品名称 *</text>
      <input
        class="form-input"
        v-model="title"
        placeholder="请输入物品名称"
        placeholder-class="placeholder"
      />
    </view>

    <view class="form-group">
      <text class="form-label">物品分类 *</text>
      <picker mode="selector" :range="categories" range-key="name" @change="onCategoryChange">
        <view class="form-input form-picker" :class="{ 'picker-placeholder': !selectedCategoryName }">
          {{ selectedCategoryName || '请选择物品分类' }}
        </view>
      </picker>
    </view>

    <view class="form-group">
      <text class="form-label">押金金额</text>
      <input
        class="form-input"
        v-model="deposit"
        type="digit"
        placeholder="0.00（留空代表免押）"
        placeholder-class="placeholder"
      />
    </view>

    <view class="form-group">
      <text class="form-label">物品描述</text>
      <textarea
        class="form-textarea"
        v-model="description"
        placeholder="描述物品状况、使用须知..."
        placeholder-class="placeholder"
      />
    </view>

    <!-- 提示区域 -->
    <view class="tips-box">
      <text class="tips-title">💡 发布须知</text>
      <text class="tips-desc">发布后将由管理员审核，通过后即可展示。请如实描述物品状况。</text>
    </view>

    <view class="publish-safe-bottom" />
    <BottomNav :current="2" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import navHeader from '../../components/nav-header.vue'
import BottomNav from '../../components/bottom-nav.vue'
import { itemApi } from '../../api/item.js'
import { BASE_URL } from '../../api/request.js'

const imageUrl = ref('')
const imagePreviewUrl = ref('') // 用于预览的完整URL
const title = ref('')
const deposit = ref('')
const description = ref('')
const categoryId = ref(null)
const selectedCategoryName = ref('')

const categories = [
  { id: 1, name: '🔧 工具设备' },
  { id: 2, name: '💻 电子产品' },
  { id: 3, name: '⚽ 运动器材' },
  { id: 4, name: '🏕️ 露营装备' },
  { id: 5, name: '🏠 生活用品' }
]

function onCategoryChange(e) {
  const index = e.detail.value
  categoryId.value = categories[index].id
  selectedCategoryName.value = categories[index].name
}

async function chooseImage() {
  try {
    const res = await uni.chooseImage({ count: 1 })
    const tempFilePath = res.tempFilePaths[0]
    uni.showLoading({ title: '上传中...' })
    const uploadRes = await itemApi.upload(tempFilePath)
    uni.hideLoading()
    const url = uploadRes.data
    imageUrl.value = url
    // 相对路径补全为完整URL用于预览
    imagePreviewUrl.value = url && url.startsWith('/') ? BASE_URL + url : url
  } catch (err) {
    uni.hideLoading()
  }
}

function resetForm() {
  imageUrl.value = ''
  imagePreviewUrl.value = ''
  title.value = ''
  deposit.value = ''
  description.value = ''
  categoryId.value = null
  selectedCategoryName.value = ''
}

async function submit() {
  if (!title.value.trim()) {
    uni.showToast({ title: '请输入物品名称', icon: 'none' })
    return
  }
  if (!categoryId.value) {
    uni.showToast({ title: '请选择物品分类', icon: 'none' })
    return
  }

  try {
    uni.showLoading({ title: '提交中...' })
    await itemApi.publish({
      title: title.value.trim(),
      categoryId: categoryId.value,
      description: description.value.trim(),
      imageUrl: imageUrl.value,
      deposit: deposit.value || '0'
    })
    uni.hideLoading()
    resetForm()
    uni.showToast({ title: '提交成功，等待审核', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/home/home' })
    }, 800)
  } catch (err) {
    uni.hideLoading()
  }
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.publish-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 28rpx;
  box-sizing: border-box;
}

/* ---- 图片上传区域 ---- */
.upload-area {
  height: 200rpx;
  border-radius: $radius-lg;
  border: 4rpx dashed rgba(0, 0, 0, 0.12);
  background: $glass-bg-light;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.upload-icon {
  font-size: 56rpx;
  margin-bottom: 8rpx;
}

.upload-text {
  font-size: 24rpx;
  color: $text-secondary;
}

.upload-hint {
  font-size: 20rpx;
  color: $text-quaternary;
  margin-top: 4rpx;
}

.image-preview {
  margin-bottom: 24rpx;
  border-radius: $radius-lg;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 400rpx;
  display: block;
  border-radius: $radius-lg;
}

/* ---- 表单 ---- */
.form-group {
  margin-bottom: 24rpx;
}

.form-label {
  font-size: 24rpx;
  color: $text-secondary;
  margin-bottom: 12rpx;
  display: block;
}

.form-input {
  padding: 22rpx 28rpx;
  border-radius: $radius-md;
  border: 1px solid rgba(0, 0, 0, 0.1);
  background: $glass-bg;
  font-size: 26rpx;
  color: $text-primary;
  height: auto;
}

.form-picker {
  color: $text-primary;
}

.picker-placeholder {
  color: $text-quaternary;
}

.form-textarea {
  padding: 22rpx 28rpx;
  border-radius: $radius-md;
  border: 1px solid rgba(0, 0, 0, 0.1);
  background: $glass-bg;
  font-size: 26rpx;
  color: $text-primary;
  min-height: 140rpx;
  width: 100%;
  box-sizing: border-box;
}

.placeholder {
  color: $text-quaternary;
  font-size: 26rpx;
}

/* ---- 提示区域 ---- */
.tips-box {
  background: $primary-soft;
  border-radius: $radius-md;
  padding: 20rpx 24rpx;
  display: flex;
  flex-direction: column;
}

.tips-title {
  font-size: 22rpx;
  color: $primary;
  font-weight: 600;
  margin-bottom: 8rpx;
}

.tips-desc {
  font-size: 20rpx;
  color: $text-tertiary;
  line-height: 1.4;
}

.publish-safe-bottom {
  height: 160rpx;
}
</style>
