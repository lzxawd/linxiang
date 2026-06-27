<template>
  <view class="home-page">
    <!-- ========== 自定义导航栏 ========== -->
    <view class="home-header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="home-header__inner">
        <!-- 左侧：绿点 + 社区名称 -->
        <view class="home-header__left">
          <view class="home-header__dot" />
          <text class="home-header__title">阳光花园社区</text>
        </view>
        <!-- 右侧：铃铛 + 头像 -->
        <view class="home-header__right" :style="{ paddingRight: menuRight + 'px' }">
          <text class="home-header__bell" @click="goMessages">🔔</text>
          <view class="home-header__avatar" @click="goMine">
            <text class="home-header__avatar-text">{{ avatarChar }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="home-body">
      <!-- ========== 搜索栏 ========== -->
      <SearchBar placeholder="搜索闲置好物..." @click="goSearch" />

      <!-- ========== 横幅轮播 ========== -->
      <BannerCarousel :items="bannerItems" @click="handleBannerClick" />

      <!-- ========== 分类导航 ========== -->
      <CategoryNav @select="handleCategorySelect" />

      <!-- ========== 加载中 ========== -->
      <view v-if="itemStore.loading" class="home-loading">
        <text class="home-loading__text">加载中...</text>
      </view>

      <!-- ========== 内容区域（非加载中） ========== -->
      <template v-else>
        <!-- 热门推荐 -->
        <view class="home-section">
          <view class="home-section__header">
            <text class="home-section__title">🔥 热门推荐</text>
            <text class="home-section__more" @click="goBrowse">更多 ›</text>
          </view>
          <scroll-view scroll-x class="home-section__scroll" v-if="hotItems.length > 0">
            <view class="home-section__scroll-inner">
              <ItemCard
                v-for="item in hotItems"
                :key="item.id"
                :item="item"
                layout="horizontal"
                @click="handleItemClick"
              />
            </view>
          </scroll-view>
          <EmptyState
            v-else
            icon="📭"
            text="暂无热门推荐"
            subText="快去发布第一个物品吧"
          />
        </view>

        <!-- 最新发布 -->
        <view class="home-section">
          <view class="home-section__header">
            <text class="home-section__title">🆕 最新发布</text>
            <text class="home-section__more" @click="goBrowse">更多 ›</text>
          </view>
          <scroll-view scroll-x class="home-section__scroll" v-if="newItems.length > 0">
            <view class="home-section__scroll-inner">
              <ItemCard
                v-for="item in newItems"
                :key="item.id"
                :item="item"
                layout="horizontal"
                @click="handleItemClick"
              />
            </view>
          </scroll-view>
          <EmptyState
            v-else
            icon="📦"
            text="暂无最新物品"
            subText="敬请期待更多好物"
          />
        </view>
      </template>

      <!-- 底部安全距离 -->
      <view class="home-safe-bottom" />
    </view>

    <!-- ========== 浮动底部导航 ========== -->
    <BottomNav :current="0" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../store/user.js'
import { useItemStore } from '../../store/item.js'
import BannerCarousel from '../../components/banner-carousel.vue'
import CategoryNav from '../../components/category-nav.vue'
import SearchBar from '../../components/search-bar.vue'
import ItemCard from '../../components/item-card.vue'
import EmptyState from '../../components/empty-state.vue'
import BottomNav from '../../components/bottom-nav.vue'

// ---- 状态栏高度 ----
const windowInfo = uni.getWindowInfo()
const statusBarHeight = ref(windowInfo.statusBarHeight || 20)

// ---- 胶囊按钮宽度 ----
const menuRight = ref(0)
try {
  const menu = uni.getMenuButtonBoundingClientRect()
  menuRight.value = (windowInfo.windowWidth - menu.right) + menu.width
} catch (e) {
  menuRight.value = 120
}

// ---- 底部导航 ----
const currentTab = ref(0)

// ---- store ----
const userStore = useUserStore()
const itemStore = useItemStore()

// ---- 头像首字符 ----
const avatarChar = computed(() => {
  const nick = userStore.userInfo?.nickname || userStore.userInfo?.nickName || ''
  return nick ? nick.charAt(0) : '👤'
})

// ---- 轮播数据 ----
const bannerItems = [
  { tag: '🔥 热门', title: '邻里共享\n让闲置发光', subtitle: '工具设备 · 免费借用', emoji: '🔧', bgClass: 1 },
  { tag: '🎁 新品', title: '露营装备\n限时免押', subtitle: '周末出游必备', emoji: '🏕️', bgClass: 2 },
  { tag: '💚 环保', title: '共享经济\n低碳生活', subtitle: '减少浪费 · 邻里互助', emoji: '🌱', bgClass: 3 }
]

// ---- 热门推荐（前 5~6 条） ----
const hotItems = computed(() => {
  return itemStore.homeItems.slice(0, 6)
})

// ---- 最新发布（剩余） ----
const newItems = computed(() => {
  return itemStore.homeItems.slice(6)
})

// ---- 生命周期 ----
onShow(() => {
  itemStore.fetchHome()
})

// ---- 事件处理 ----
function goMessages() {
  uni.navigateTo({ url: '/pages/messages/messages' })
}

function goMine() {
  uni.reLaunch({ url: '/pages/mine/mine' })
}

function goSearch() {
  uni.reLaunch({ url: '/pages/browse/browse' })
}

function goBrowse() {
  uni.reLaunch({ url: '/pages/browse/browse' })
}

function handleBannerClick(slide) {
  // 横幅点击暂不做处理，保留扩展
}

function handleCategorySelect(categoryId) {
  // TabBar 页面切换不能直接带参数，用全局事件传递分类筛选
  itemStore.setActiveCategory(categoryId)
  uni.reLaunch({ url: '/pages/browse/browse' })
}

function handleItemClick(item) {
  uni.navigateTo({ url: '/pages/detail/detail?id=' + item.id })
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.home-page {
  min-height: 100vh;
  background: #f5f5f7;
}

/* ===== 自定义导航栏 ===== */
.home-header {
  position: sticky;
  top: 0;
  z-index: 20;
  left: 0;
  right: 0;
}

.home-header__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 28rpx;
  background: $glass-bg-strong;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  margin-bottom: 28rpx;
  box-shadow: $glass-shadow-sm;
  border: 1px solid $glass-border-subtle;
}

.home-header__left {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.home-header__dot {
  width: 14rpx;
  height: 14rpx;
  background: $success;
  border-radius: 50%;
  flex-shrink: 0;
}

.home-header__title {
  font-weight: 700;
  font-size: 32rpx;
  color: $text-primary;
  font-family: $font-stack;
}

.home-header__right {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.home-header__bell {
  font-size: 36rpx;
  line-height: 1;
}

.home-header__avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: $primary-soft;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid $primary;
}

.home-header__avatar-text {
  font-size: 26rpx;
  font-weight: 600;
  color: $primary;
  line-height: 1;
}

/* ===== 页面主体 ===== */
.home-body {
  padding: 0 28rpx;
}

/* ===== 加载中 ===== */
.home-loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
}

.home-loading__text {
  font-size: 26rpx;
  color: $text-tertiary;
  font-family: $font-stack;
}

/* ===== 区块 ===== */
.home-section {
  margin-bottom: 36rpx;
}

.home-section__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.home-section__title {
  font-size: 32rpx;
  font-weight: 700;
  color: $text-primary;
  font-family: $font-stack;
}

.home-section__more {
  font-size: 24rpx;
  color: $text-tertiary;
  font-family: $font-stack;
}

.home-section__scroll {
  white-space: nowrap;
}

.home-section__scroll-inner {
  display: flex;
  gap: 20rpx;
  padding-bottom: 8rpx;
}

/* ===== 底部安全距离 ===== */
.home-safe-bottom {
  height: 200rpx;
}
</style>
