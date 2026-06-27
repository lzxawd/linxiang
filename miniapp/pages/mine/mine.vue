<template>
  <view class="mine-page">
    <!-- ========== 加载中 ========== -->
    <view v-if="loading" class="mine-loading">
      <text class="mine-loading__text">加载中...</text>
    </view>

    <template v-else>
      <!-- ========== 1. 个人信息头部 ========== -->
      <view class="mine-header">
        <view class="mine-avatar">
          <text class="mine-avatar__char">{{ avatarChar }}</text>
        </view>
        <text class="mine-nickname">{{ userInfo.nickname || userInfo.nickName || '用户' }}</text>
        <text class="mine-community">阳光社区 3号楼</text>
        <view class="mine-badges">
          <text class="mine-badge mine-badge--purple">信用 {{ creditScore }}分</text>
          <text class="mine-badge mine-badge--blue">共享达人</text>
        </view>
      </view>

      <!-- ========== 2. 数据统计行 ========== -->
      <view class="mine-stats">
        <view class="mine-stats__item">
          <text class="mine-stats__num">{{ publishCount }}</text>
          <text class="mine-stats__label">我的发布</text>
        </view>
        <view class="mine-stats__divider"></view>
        <view class="mine-stats__item">
          <text class="mine-stats__num">{{ borrowCount }}</text>
          <text class="mine-stats__label">累计借用</text>
        </view>
        <view class="mine-stats__divider"></view>
        <view class="mine-stats__item">
          <text class="mine-stats__num">{{ creditScore }}</text>
          <text class="mine-stats__label">信用积分</text>
        </view>
      </view>

      <!-- ========== 3. 信用积分卡片 ========== -->
      <view class="mine-credit">
        <view class="mine-credit__header">
          <text class="mine-credit__label">⭐ 信用积分</text>
          <text class="mine-credit__link" @click="goCreditLog">查看明细 ›</text>
        </view>
        <text class="mine-credit__score">{{ creditScore }}</text>
        <view class="mine-credit__progress">
          <view class="mine-credit__progress-fill" :style="{ width: (creditScore / maxScore * 100) + '%' }"></view>
        </view>
        <text class="mine-credit__sub">超过 89% 的用户</text>
      </view>

      <!-- ========== 4. 菜单列表 ========== -->
      <view class="mine-menu">
        <view class="mine-menu__item" @click="goPage('/pages/favorites/favorites')">
          <text class="mine-menu__icon">❤️</text>
          <text class="mine-menu__text">我的收藏</text>
          <text class="mine-menu__arrow">›</text>
        </view>
        <view class="mine-menu__item" @click="goPage('/pages/my-reviews/my-reviews')">
          <text class="mine-menu__icon">📝</text>
          <text class="mine-menu__text">我的评价</text>
          <text class="mine-menu__arrow">›</text>
        </view>
        <view class="mine-menu__item" @click="goPage('/pages/change-password/change-password')">
          <text class="mine-menu__icon">🔒</text>
          <text class="mine-menu__text">修改密码</text>
          <text class="mine-menu__arrow">›</text>
        </view>
        <view class="mine-menu__item mine-menu__item--last" @click="goPage('/pages/edit-profile/edit-profile')">
          <text class="mine-menu__icon">⚙️</text>
          <text class="mine-menu__text">账号设置</text>
          <text class="mine-menu__arrow">›</text>
        </view>
      </view>

      <!-- ========== 5. 退出登录 ========== -->
      <view class="mine-logout">
        <button class="mine-logout__btn" @click="handleLogout">退出登录</button>
      </view>
    </template>

    <view class="mine-safe-bottom" />
    <BottomNav :current="4" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../store/user.js'
import { userApi } from '../../api/user.js'
import { itemApi } from '../../api/item.js'
import { orderApi } from '../../api/order.js'
import BottomNav from '../../components/bottom-nav.vue'

const userStore = useUserStore()

const loading = ref(true)
const maxScore = 100
const publishCount = ref(0)
const borrowCount = ref(0)

const userInfo = computed(() => userStore.userInfo || {})
const creditScore = computed(() => userInfo.value.creditScore || 0)

const avatarChar = computed(() => {
  const nick = userInfo.value.nickname || userInfo.value.nickName || ''
  return nick ? nick.charAt(0) : '👤'
})

onShow(async () => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }

  loading.value = true
  try {
    // 并行获取用户信息 + 发布数量 + 借用数量
    await Promise.all([
      userStore.getInfo(),
      itemApi.myPublish({ page: 1, size: 100 }).then(res => {
        const list = res.data || []
        publishCount.value = list.length
      }).catch(() => { publishCount.value = 0 }),
      orderApi.myOrders({ page: 1, size: 50 }).then(res => {
        const list = res.data?.records || []
        borrowCount.value = list.filter(o => o.status !== 4).length
      }).catch(() => { borrowCount.value = 0 })
    ])
  } catch (err) {
    // store 已处理 toast
  } finally {
    loading.value = false
  }
})

function goPage(url) {
  uni.navigateTo({ url })
}

function goCreditLog() {
  uni.navigateTo({ url: '/pages/credit-log/credit-log' })
}

function handleLogout() {
  userStore.logout()
  uni.showToast({ title: '已退出登录', icon: 'success' })
  setTimeout(() => {
    uni.reLaunch({ url: '/pages/login/login' })
  }, 600)
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.mine-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 28rpx;
  box-sizing: border-box;
}

/* ===== 加载中 ===== */
.mine-loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 200rpx 0;
}

.mine-loading__text {
  font-size: 26rpx;
  color: $text-tertiary;
  font-family: $font-stack;
}

/* ===== 1. 个人信息头部 ===== */
.mine-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0 28rpx;
}

.mine-avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c3aed, #2563eb);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
}

.mine-avatar__char {
  font-size: 44rpx;
  font-weight: bold;
  color: #fff;
  line-height: 1;
}

.mine-nickname {
  font-size: 34rpx;
  font-weight: bold;
  color: $text-primary;
  margin-bottom: 8rpx;
}

.mine-community {
  font-size: 22rpx;
  color: $text-tertiary;
  margin-bottom: 16rpx;
}

.mine-badges {
  display: flex;
  gap: 16rpx;
}

.mine-badge {
  display: inline-flex;
  padding: 6rpx 16rpx;
  border-radius: 40rpx;
  font-size: 18rpx;
  line-height: 1.4;
}

.mine-badge--purple {
  background: $purple-light;
  color: $purple-text;
}

.mine-badge--blue {
  background: $primary-soft;
  color: $primary;
}

/* ===== 2. 数据统计行 ===== */
.mine-stats {
  display: flex;
  align-items: center;
  background: $glass-bg-card;
  border-radius: $radius-lg;
  padding: 28rpx 20rpx;
  margin-bottom: 24rpx;
  box-shadow: $glass-shadow-sm;
  border: 1px solid $glass-border-subtle;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.mine-stats__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.mine-stats__num {
  font-size: 36rpx;
  font-weight: bold;
  color: $text-primary;
  margin-bottom: 6rpx;
}

.mine-stats__label {
  font-size: 20rpx;
  color: $text-tertiary;
}

.mine-stats__divider {
  width: 1rpx;
  height: 48rpx;
  background: rgba(0, 0, 0, 0.08);
  flex-shrink: 0;
}

/* ===== 3. 信用积分卡片 ===== */
.mine-credit {
  background: linear-gradient(135deg, rgba(139, 120, 230, 0.08), rgba(74, 144, 217, 0.06));
  border: 1px solid rgba(139, 120, 230, 0.15);
  border-radius: $radius-lg;
  padding: 28rpx;
  margin-bottom: 24rpx;
}

.mine-credit__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.mine-credit__label {
  font-size: 24rpx;
  color: $text-secondary;
  font-weight: 500;
}

.mine-credit__link {
  font-size: 22rpx;
  color: $primary;
}

.mine-credit__score {
  font-size: 56rpx;
  font-weight: 800;
  color: $text-primary;
  line-height: 1.2;
  margin-bottom: 16rpx;
}

.mine-credit__progress {
  height: 8rpx;
  border-radius: 8rpx;
  background: rgba(0, 0, 0, 0.06);
  overflow: hidden;
  margin-bottom: 12rpx;
}

.mine-credit__progress-fill {
  height: 100%;
  border-radius: 8rpx;
  background: linear-gradient(90deg, #7c3aed, #a78bfa);
  transition: width $transition-smooth;
}

.mine-credit__sub {
  font-size: 20rpx;
  color: $text-tertiary;
}

/* ===== 4. 菜单列表 ===== */
.mine-menu {
  background: $glass-bg-card;
  border-radius: $radius-lg;
  box-shadow: $glass-shadow-sm;
  border: 1px solid $glass-border-subtle;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  margin-bottom: 36rpx;
  overflow: hidden;
}

.mine-menu__item {
  display: flex;
  align-items: center;
  padding: 24rpx 28rpx;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.mine-menu__item--last {
  border-bottom: none;
}

.mine-menu__icon {
  font-size: 32rpx;
  margin-right: 16rpx;
  line-height: 1;
}

.mine-menu__text {
  flex: 1;
  font-size: 28rpx;
  color: $text-primary;
}

.mine-menu__arrow {
  font-size: 28rpx;
  color: $text-quaternary;
}

/* ===== 5. 退出登录 ===== */
.mine-logout {
  display: flex;
  justify-content: center;
  padding: 20rpx 0 40rpx;
}

.mine-logout__btn {
  width: 100%;
  height: auto;
  padding: 24rpx;
  border-radius: $radius-xl;
  border: 1px solid $red-text;
  background: transparent;
  color: $red-text;
  font-size: 28rpx;
}

.mine-logout__btn::after {
  border: none;
}

.mine-safe-bottom {
  height: 160rpx;
}
</style>
