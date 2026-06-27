<template>
  <view class="favorites-page">
    <NavHeader title="❤️ 我的收藏" :showBack="true" />

    <view v-if="loading" class="favorites-page__loading">
      <text>加载中...</text>
    </view>

    <EmptyState
      v-else-if="!loading && enriched.length === 0"
      icon="💝"
      text="还没有收藏"
      subText="去首页逛逛，发现好物收藏起来吧"
    />

    <view v-else class="favorites-page__grid">
      <view
        v-for="item in enriched"
        :key="item.id"
        class="favorites-page__grid-item"
        @click="handleItemClick(item)"
      >
        <view class="favorites-page__card">
          <view class="favorites-page__card-icon">{{ item.categoryIcon || '📦' }}</view>
          <text class="favorites-page__card-title">{{ item.title }}</text>
          <view class="favorites-page__card-meta">
            <text class="favorites-page__card-deposit">押 ¥{{ item.deposit || 0 }}</text>
            <StatusBadge :status="item.status" type="item" />
          </view>
        </view>
        <view class="favorites-page__unfavorite" @click.stop="handleRemoveFavorite(item)">
          <text>取消收藏</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import StatusBadge from '../../components/status-badge.vue'
import EmptyState from '../../components/empty-state.vue'
import { favoriteApi } from '../../api/favorite.js'
import { itemApi } from '../../api/item.js'
import { BASE_URL } from '../../api/request.js'

// 分类ID → 图标
const CATEGORY_ICON = { 1: '🔧', 2: '💻', 3: '⚽', 4: '🏕️', 5: '🏠' }

const rawFavorites = ref([])
const enriched = ref([])
const loading = ref(false)

async function fetchFavorites() {
  loading.value = true
  try {
    // 1. 获取收藏列表
    const favRes = await favoriteApi.getList()
    const list = favRes.data || []
    rawFavorites.value = list

    if (list.length === 0) {
      enriched.value = []
      return
    }

    // 2. 并行获取每个收藏物品的详情
    const detailPromises = list.map(fav =>
      itemApi.detail(fav.itemId).catch(() => null)
    )
    const results = await Promise.all(detailPromises)

    // 3. 合并数据
    enriched.value = list.map((fav, index) => {
      const detail = results[index]
      if (detail && detail.data) {
        const d = detail.data
        const img = d.item?.imageUrl || ''
        return {
          id: d.item?.id || fav.id,
          _favId: fav.id,
          _itemId: fav.itemId,
          title: d.item?.title || `物品 #${fav.itemId}`,
          categoryIcon: CATEGORY_ICON[d.item?.categoryId] || '📦',
          deposit: d.item?.deposit || 0,
          status: d.item?.status ?? 0,
          imageUrl: img.startsWith('/') ? BASE_URL + img : img
        }
      }
      return {
        id: fav.id,
        _favId: fav.id,
        _itemId: fav.itemId,
        title: `物品 #${fav.itemId}`,
        categoryIcon: '📦',
        deposit: 0,
        status: 0,
        imageUrl: ''
      }
    })
  } catch (e) {
    console.error('获取收藏列表失败:', e)
  } finally {
    loading.value = false
  }
}

function handleItemClick(item) {
  if (item._itemId) {
    uni.navigateTo({ url: `/pages/detail/detail?id=${item._itemId}` })
  }
}

async function handleRemoveFavorite(item) {
  try {
    const itemId = item._itemId || item.id
    await favoriteApi.remove(itemId)
    enriched.value = enriched.value.filter(f => f._itemId !== itemId && f._itemId !== item._itemId)
    uni.showToast({ title: '已取消收藏', icon: 'none' })
  } catch (e) {
    console.error('取消收藏失败:', e)
  }
}

onShow(() => {
  fetchFavorites()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.favorites-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 28rpx;
}

.favorites-page__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
  color: $text-tertiary;
  font-size: 26rpx;
}

.favorites-page__grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.favorites-page__grid-item {
  width: calc(50% - 10rpx);
  display: flex;
  flex-direction: column;
}

.favorites-page__card {
  background: $glass-bg-card;
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border: 1px solid $glass-border-subtle;
  border-radius: $radius-lg;
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  box-shadow: $glass-shadow-sm;
}

.favorites-page__card-icon {
  font-size: 64rpx;
  width: 100%;
  height: 140rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.03);
  border-radius: $radius-md;
}

.favorites-page__card-title {
  font-size: 26rpx;
  font-weight: 600;
  color: $text-primary;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
}

.favorites-page__card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  gap: 8rpx;
}

.favorites-page__card-deposit {
  font-size: 22rpx;
  font-weight: 600;
  color: $accent;
}

.favorites-page__unfavorite {
  display: flex;
  justify-content: center;
  padding: 12rpx 0 4rpx;
  font-size: 22rpx;
  color: $text-quaternary;
  font-weight: 500;

  &:active {
    color: $red-text;
  }
}
</style>
