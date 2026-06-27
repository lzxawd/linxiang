<template>
  <view class="browse-page">
    <!-- 导航栏 -->
    <NavHeader title="📂 物品广场" />

    <!-- 搜索栏 -->
    <view class="browse-page__search">
      <SearchBar
        v-model="keyword"
        placeholder="搜索物品名称..."
        :showInput="true"
        @search="handleSearch"
      />
    </view>

    <!-- 分类筛选胶囊 -->
    <scroll-view class="browse-page__categories" scroll-x :show-scrollbar="false">
      <view class="browse-page__pills">
        <view
          v-for="cat in categories"
          :key="cat.value"
          class="browse-page__pill"
          :class="{ 'browse-page__pill--active': activeCategoryId === cat.value }"
          @click="handleCategoryChange(cat.value)"
        >
          {{ cat.label }}
        </view>
      </view>
    </scroll-view>

    <!-- 首次加载中 -->
    <view v-if="itemStore.loading && itemStore.browseList.length === 0" class="browse-page__loading">
      <text>加载中...</text>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-else-if="!itemStore.loading && itemStore.browseList.length === 0"
      icon="📭"
      text="暂无物品"
      subText="换个分类试试~"
    />

    <!-- 物品网格 -->
    <view v-else class="browse-page__grid">
      <ItemCard
        v-for="item in itemStore.browseList"
        :key="item.id"
        :item="item"
        layout="grid"
        @click="handleItemClick"
      />
    </view>

    <!-- 加载更多中 -->
    <view v-if="itemStore.loading && itemStore.browseList.length > 0" class="browse-page__loading">
      <text>加载更多...</text>
    </view>

    <view class="browse-page__safe" />
    <BottomNav :current="1" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow, onReachBottom } from '@dcloudio/uni-app'
import NavHeader from '@/components/nav-header.vue'
import SearchBar from '@/components/search-bar.vue'
import ItemCard from '@/components/item-card.vue'
import EmptyState from '@/components/empty-state.vue'
import { useItemStore } from '@/store/item.js'
import BottomNav from '@/components/bottom-nav.vue'

const itemStore = useItemStore()

// 分类数据
const categories = [
  { label: '全部', value: null },
  { label: '🔧 工具', value: 1 },
  { label: '💻 电子', value: 2 },
  { label: '⚽ 运动', value: 3 },
  { label: '🏕️ 露营', value: 4 },
  { label: '🏠 生活', value: 5 }
]

const activeCategoryId = ref(null)
const keyword = ref('')

// 切换分类
function handleCategoryChange(value) {
  activeCategoryId.value = value
  if (value === null) {
    itemStore.fetchList({ page: 1, size: 10 })
  } else {
    itemStore.fetchList({ page: 1, size: 10, categoryId: value })
  }
}

// 搜索
function handleSearch(val) {
  itemStore.searchItems({ page: 1, size: 10, keyword: val })
}

// 点击物品卡片 → 跳转详情
function handleItemClick(item) {
  uni.navigateTo({ url: '/pages/detail/detail?id=' + item.id })
}

// 上拉加载更多
function handleLoadMore() {
  if (itemStore.loading) return
  if (itemStore.browseList.length >= itemStore.browseTotal) return
  const params = { page: itemStore.browsePage + 1, size: 10 }
  if (activeCategoryId.value !== null) {
    params.categoryId = activeCategoryId.value
  }
  itemStore.loadMore(params)
}

// 页面生命周期
onLoad((options) => {
  if (options && options.categoryId) {
    const catId = Number(options.categoryId)
    activeCategoryId.value = catId
    itemStore.fetchList({ page: 1, size: 10, categoryId: catId })
  } else if (options && options.keyword) {
    keyword.value = options.keyword
    itemStore.searchItems({ page: 1, size: 10, keyword: options.keyword })
  } else {
    itemStore.fetchList({ page: 1, size: 10 })
  }
})

onShow(() => {
  // 从首页分类点击切换过来时，读取store中的分类筛选状态
  if (itemStore.activeCategoryId !== null) {
    const catId = itemStore.activeCategoryId
    activeCategoryId.value = catId
    itemStore.fetchList({ page: 1, size: 10, categoryId: catId })
    itemStore.activeCategoryId = null // 清除状态，避免下次再触发
  }
})

onReachBottom(() => {
  handleLoadMore()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.browse-page {
  min-height: 100vh;
  background: $page-bg;
  padding: 28rpx;
}

.browse-page__search {
  margin-bottom: 24rpx;
}

.browse-page__categories {
  margin-bottom: 24rpx;
  white-space: nowrap;
}

.browse-page__pills {
  display: flex;
  gap: 16rpx;
}

.browse-page__pill {
  flex-shrink: 0;
  padding: 12rpx 24rpx;
  border-radius: 100rpx;
  font-size: 22rpx;
  background: rgba(0, 0, 0, 0.04);
  color: $text-tertiary;
  transition: all $transition-fast;

  &--active {
    background: $primary-soft;
    color: $primary;
    font-weight: 600;
  }
}

.browse-page__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.browse-page__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40rpx 0;
  color: $text-tertiary;
  font-size: 26rpx;
}

.browse-page__safe {
  height: 160rpx;
}
</style>
