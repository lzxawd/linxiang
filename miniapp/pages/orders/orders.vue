<template>
  <view class="orders-page">
    <!-- ========== 导航栏 ========== -->
    <nav-header title="📋 借用管理" />

    <view class="orders-body">
      <!-- ========== 主 Tab 切换 ========== -->
      <view class="orders-tabs">
        <view
          v-for="tab in mainTabs"
          :key="tab.value"
          class="orders-tabs__item"
          :class="{ 'orders-tabs__item--active': activeTab === tab.value }"
          @click="switchTab(tab.value)"
        >
          <text>{{ tab.label }}</text>
        </view>
      </view>

      <!-- ========== 状态筛选 pills ========== -->
      <scroll-view scroll-x class="orders-filters" :show-scrollbar="false">
        <view class="orders-filters__inner">
          <view
            v-for="pill in statusPills"
            :key="pill.value"
            class="orders-filters__pill"
            :class="{ 'orders-filters__pill--active': activeFilter === pill.value }"
            @click="setFilter(pill.value)"
          >
            <text>{{ pill.label }}</text>
          </view>
        </view>
      </scroll-view>

      <!-- ========== 加载中 ========== -->
      <view v-if="loading" class="orders-loading">
        <text class="orders-loading__text">加载中...</text>
      </view>

      <!-- ========== 订单列表 ========== -->
      <template v-else>
        <scroll-view
          scroll-y
          class="orders-list-scroll"
          :refresher-enabled="true"
          :refresher-triggered="refreshing"
          @refresherrefresh="onRefresh"
        >
          <view v-if="filteredRecords.length > 0">
            <view
              v-for="record in filteredRecords"
              :key="record.id"
              class="order-card"
              @click="record._type ? goItemDetail(record) : undefined"
            >
              <!-- 卡片头部：图标 + 名称 + 对方 + 状态 -->
              <view class="order-card__header">
                <view class="order-card__icon-box">
                  <text class="order-card__icon-text">{{ record.categoryIcon || '📦' }}</text>
                </view>
                <view class="order-card__info">
                  <text class="order-card__name">{{ record.itemTitle || record.title || '物品 #' + record.itemId }}</text>
                  <text v-if="!record._type" class="order-card__other">
                    {{ activeTab === 'my' ? '借自 ' : '借给 ' }}{{ record.otherNickname || '用户' }}
                  </text>
                </view>
                <status-badge v-if="record._type" :status="record.status" type="item" />
                <status-badge v-else :status="record.status" type="order" :role="getMyRole(record)" />
              </view>

              <!-- 分割线 -->
              <view class="order-card__divider" />

              <!-- 时间信息行 -->
              <view class="order-card__time-row">
                <text class="order-card__time-text">{{ getTimeText(record) }}</text>
              </view>

              <!-- 操作按钮 -->
              <view v-if="getActions(record).length > 0" class="order-card__actions">
                <view
                  v-for="action in getActions(record)"
                  :key="action.label"
                  class="order-card__btn"
                  :class="action.cls"
                  @click="handleAction(record, action)"
                >
                  <text>{{ action.label }}</text>
                </view>
              </view>
            </view>

            <!-- 底部安全距离 -->
            <view class="orders-safe-bottom" />
          </view>

          <!-- 空状态 -->
          <empty-state
            v-else
            icon="📭"
            :text="activeTab === 'my' ? '暂无借用记录' : '暂无发布记录'"
            :subText="activeFilter !== 'all' ? '试试切换筛选条件' : ''"
          />
        </scroll-view>
      </template>
    </view>
    <BottomNav :current="3" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavHeader from '../../components/nav-header.vue'
import StatusBadge from '../../components/status-badge.vue'
import EmptyState from '../../components/empty-state.vue'
import BottomNav from '../../components/bottom-nav.vue'
import { orderApi } from '../../api/order.js'
import { itemApi } from '../../api/item.js'
import { useUserStore } from '../../store/user.js'

const CATEGORY_ICON = { 1: '🔧', 2: '💻', 3: '⚽', 4: '🏕️', 5: '🏠' }

const userStore = useUserStore()
const currentUserId = computed(() => userStore.userInfo?.id || userStore.userInfo?.userId || 0)

// 判断当前用户在订单中的角色
function getMyRole(record) {
  if (!record) return ''
  if (currentUserId.value === record.borrowerId) return 'borrower'
  if (currentUserId.value === record.ownerId) return 'owner'
  return ''
}

// ---- 主 Tab ----
const mainTabs = [
  { label: '我的借用', value: 'my' },
  { label: '我的发布', value: 'publish' }
]
const activeTab = ref('my')

// ---- 状态筛选 pills ----
const statusPills = [
  { label: '全部', value: 'all' },
  { label: '进行中', value: 'active' },
  { label: '已完成', value: 'done' }
]
const activeFilter = ref('all')

// ---- 数据 ----
const records = ref([])
const loading = ref(false)
const refreshing = ref(false)

// ---- 筛选后的数据 ----
const filteredRecords = computed(() => {
  let list = records.value
  if (activeFilter.value === 'active') {
    list = list.filter(r => r.status >= 0 && r.status <= 2)
  } else if (activeFilter.value === 'done') {
    list = list.filter(r => r.status >= 3 && r.status <= 4)
  }
  return list
})

// ---- 时间文本 ----
function formatTime(timeStr) {
  if (!timeStr) return ''
  const d = new Date(timeStr)
  if (isNaN(d.getTime())) return String(timeStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(d.getMonth()+1)}/${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function getTimeText(record) {
  // 物品：显示发布时间
  if (record._type) {
    return record.createTime ? `发布时间: ${formatTime(record.createTime)}` : ''
  }
  // 订单：显示借用/归还时间
  if (record.startTime && record.endTime) {
    return `借用: ${formatTime(record.startTime)} · 归还: ${formatTime(record.endTime)}`
  }
  if (record.startTime) {
    return `借用时间: ${formatTime(record.startTime)}`
  }
  return '等待对方确认...'
}

// ---- 操作按钮 ----
function getActions(record) {
  const actions = []
  // 通知按钮
  actions.push({ label: '📋 通知', cls: 'btn-sm-outline', type: 'goMessages' })

  // 物品类型（我的发布 - 已发布的物品）
  if (record._type) {
    return actions
  }

  // 订单类型 - 联系按钮
  if (record.status >= 0 && record.status <= 2) {
    actions.push({ label: '💬 联系', cls: 'btn-sm-outline', type: 'chat' })
  }
  if (activeTab.value === 'my') {
    // 我的借用
    if (record.status === 1 || record.status === 2) {
      actions.push({ label: '确认归还', cls: 'btn-sm-primary', type: 'confirmReturn' })
    } else if (record.status === 3) {
      actions.push({ label: '写评价 ✏️', cls: 'btn-sm-primary', type: 'goReview' })
    } else if (record.status === 0) {
      actions.push({ label: '取消申请', cls: 'btn-sm-danger', type: 'cancel' })
    }
  } else {
    // 我的发布 - 收到的借用申请
    if (record.status === 0) {
      actions.push({ label: '同意', cls: 'btn-sm-primary', type: 'agree' })
      actions.push({ label: '拒绝', cls: 'btn-sm-danger', type: 'reject' })
    }
  }
  return actions
}

// ---- 操作处理 ----
function handleAction(record, action) {
  switch (action.type) {
    case 'confirmReturn':
      uni.showModal({
        title: '确认归还',
        content: '确定该物品已归还吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await orderApi.confirmReturn(record.id)
              uni.showToast({ title: '已确认归还', icon: 'success' })
              loadData()
            } catch (e) {
              // error handled by request interceptor
            }
          }
        }
      })
      break
    case 'goReview':
      uni.navigateTo({ url: `/pages/review/review?orderId=${record.id}` })
      break
    case 'agree':
      uni.showModal({
        title: '同意申请',
        content: '确定同意该借用申请吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await orderApi.agree(record.id)
              uni.showToast({ title: '已同意', icon: 'success' })
              loadData()
            } catch (e) {
              // error handled by request interceptor
            }
          }
        }
      })
      break
    case 'reject':
      uni.showModal({
        title: '拒绝申请',
        content: '确定拒绝该借用申请吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await orderApi.reject(record.id)
              uni.showToast({ title: '已拒绝', icon: 'success' })
              loadData()
            } catch (e) {
              // error handled by request interceptor
            }
          }
        }
      })
      break
    case 'cancel':
      uni.showModal({
        title: '取消申请',
        content: '确定取消该借用申请吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await orderApi.cancel(record.id)
              uni.showToast({ title: '已取消', icon: 'success' })
              loadData()
            } catch (e) {
              // error handled by request interceptor
            }
          }
        }
      })
      break
    case 'goMessages':
      uni.navigateTo({ url: '/pages/messages/messages' })
      break
    case 'chat':
      uni.navigateTo({ url: `/pages/chat/chat?orderId=${record.id}` })
      break
  }
}

function goItemDetail(item) {
  uni.navigateTo({ url: `/pages/detail/detail?id=${item.id}` })
}

// ---- 加载数据 ----
async function loadData() {
  loading.value = true
  try {
    let list = []
    if (activeTab.value === 'my') {
      // "我的借用"：获取借用订单
      const res = await orderApi.myOrders({ page: 1, size: 50 })
      list = res.data?.records || []

      // 补全物品名称、分类图标、对方昵称
      if (list.length > 0) {
        const detailPromises = list.map(r =>
          itemApi.detail(r.itemId).catch(() => null)
        )
        const details = await Promise.all(detailPromises)
        list.forEach((r, i) => {
          const d = details[i]?.data
          if (d) {
            r.itemTitle = d.item?.title || '物品'
            r.categoryIcon = CATEGORY_ICON[d.item?.categoryId] || '📦'
            r.otherNickname = d.ownerNickname || '用户'
          } else {
            r.itemTitle = `物品 #${r.itemId}`
            r.categoryIcon = '📦'
            r.otherNickname = '用户'
          }
        })
      }
    } else {
      // "我的发布"：获取我发布的物品
      const res = await itemApi.myPublish({ page: 1, size: 50 })
      list = (res.data?.records || res.data || []).map(item => ({
        id: item.id,
        _type: 'item', // 标记为物品类型
        title: item.title || '未命名',
        itemId: item.id,
        status: item.status,
        deposit: item.deposit,
        categoryIcon: CATEGORY_ICON[item.categoryId] || '📦',
        itemTitle: item.title,
        createTime: item.createTime,
        description: item.description,
        imageUrl: item.imageUrl
      }))
    }

    records.value = list
  } catch (e) {
    records.value = []
  } finally {
    loading.value = false
  }
}

// ---- Tab 切换 ----
function switchTab(value) {
  if (activeTab.value === value) return
  activeTab.value = value
  activeFilter.value = 'all'
  loadData()
}

// ---- 筛选切换 ----
function setFilter(value) {
  activeFilter.value = value
}

// ---- 下拉刷新 ----
async function onRefresh() {
  refreshing.value = true
  await loadData()
  refreshing.value = false
}

// ---- 生命周期 ----
onShow(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.orders-page {
  min-height: 100vh;
  background: #f5f5f7;
}

.orders-body {
  padding: 0 28rpx;
}

/* ===== 主 Tab 切换 ===== */
.orders-tabs {
  display: flex;
  border-bottom: 2rpx solid $glass-border-subtle;
  margin-bottom: 20rpx;
}

.orders-tabs__item {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 16rpx 0;
  font-size: 28rpx;
  font-weight: 600;
  color: $text-tertiary;
  border-bottom: 4rpx solid transparent;
  transition: all $transition-fast;
}

.orders-tabs__item--active {
  color: $primary;
  border-bottom-color: $primary;
}

/* ===== 筛选 pills ===== */
.orders-filters {
  margin-bottom: 20rpx;
}

.orders-filters__inner {
  display: flex;
  gap: 16rpx;
}

.orders-filters__pill {
  padding: 10rpx 24rpx;
  border-radius: 40rpx;
  background: rgba(0, 0, 0, 0.04);
  color: $text-tertiary;
  font-size: 24rpx;
  font-weight: 500;
  white-space: nowrap;
  transition: all $transition-fast;
}

.orders-filters__pill--active {
  background: $primary-soft;
  color: $primary;
}

/* ===== 加载中 ===== */
.orders-loading {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 0;
}

.orders-loading__text {
  font-size: 26rpx;
  color: $text-tertiary;
  font-family: $font-stack;
}

/* ===== 列表滚动区 ===== */
.orders-list-scroll {
  height: calc(100vh - 260rpx);
}

/* ===== 订单卡片 ===== */
.order-card {
  background: $glass-bg-strong;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: $radius-lg;
  padding: 24rpx 28rpx;
  margin-bottom: 16rpx;
  border: 1px solid $glass-border-subtle;
  box-shadow: $glass-shadow-sm;
}

.order-card__header {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.order-card__icon-box {
  width: 56rpx;
  height: 56rpx;
  border-radius: $radius-md;
  border: 2rpx solid $glass-border-subtle;
  background: rgba(0, 0, 0, 0.03);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.order-card__icon-text {
  font-size: 32rpx;
  line-height: 1;
}

.order-card__info {
  flex: 1;
  min-width: 0;
}

.order-card__name {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: $text-primary;
  font-family: $font-stack;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-card__other {
  display: block;
  font-size: 22rpx;
  color: $text-tertiary;
  margin-top: 4rpx;
}

.order-card__divider {
  height: 1rpx;
  background: $glass-border-subtle;
  margin: 16rpx 0;
}

.order-card__time-row {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.order-card__time-text {
  font-size: 22rpx;
  color: $text-tertiary;
  font-family: $font-stack;
}

.order-card__actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
}

.order-card__btn {
  padding: 10rpx 24rpx;
  border-radius: 40rpx;
  font-size: 22rpx;
  font-weight: 600;
  transition: all $transition-fast;
}

.btn-sm-primary {
  background: $primary-soft;
  color: $primary;
  border: 1px solid rgba($primary, 0.2);
}

.btn-sm-danger {
  background: $red-soft;
  color: $red-text;
  border: 1px solid rgba($red-text, 0.15);
}

/* ===== 底部安全距离 ===== */
.orders-safe-bottom {
  height: 160rpx;
}
</style>
