<template>
  <text class="status-badge" :class="[badgeClass]">
    {{ label }}
  </text>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: { type: Number, required: true },
  type: { type: String, default: 'item' },
  role: { type: String, default: '' } // 'borrower' 或 'owner'，仅对订单有效
})

const ITEM_STATUS_MAP = {
  0: { label: '待审核', class: 'status-badge--item-pending' },
  1: { label: '可借用', class: 'status-badge--item-available' },
  2: { label: '借用中', class: 'status-badge--item-borrowed' },
  3: { label: '已下架', class: 'status-badge--item-off' }
}

const ORDER_STATUS_MAP = {
  0: { label: '申请中', class: 'status-badge--order-applying' },
  1: { label: '已同意', class: 'status-badge--order-agreed' },
  2: { label: '借用中', class: 'status-badge--order-borrowing' },
  3: { label: '已归还', class: 'status-badge--order-returned' },
  4: { label: '已取消', class: 'status-badge--order-cancelled' }
}

const BORROWER_STATUS_MAP = {
  0: { label: '申请中', class: 'status-badge--order-applying' },
  1: { label: '借用中', class: 'status-badge--item-available' },
  2: { label: '借用中', class: 'status-badge--order-borrowing' },
  3: { label: '已归还', class: 'status-badge--order-returned' },
  4: { label: '已取消', class: 'status-badge--order-cancelled' }
}

const label = computed(() => {
  if (props.type === 'item') {
    const entry = ITEM_STATUS_MAP[props.status]
    return entry ? entry.label : '未知'
  }
  // 订单状态：借用人看借用视角，物主看常规订单状态
  const map = props.role === 'borrower' ? BORROWER_STATUS_MAP : ORDER_STATUS_MAP
  const entry = map[props.status]
  return entry ? entry.label : '未知'
})

const badgeClass = computed(() => {
  if (props.type === 'item') {
    const entry = ITEM_STATUS_MAP[props.status]
    return entry ? entry.class : 'status-badge--unknown'
  }
  const map = props.role === 'borrower' ? BORROWER_STATUS_MAP : ORDER_STATUS_MAP
  const entry = map[props.status]
  return entry ? entry.class : 'status-badge--unknown'
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.status-badge {
  font-size: 18rpx;
  padding: 6rpx 14rpx;
  border-radius: 20rpx;
  font-weight: 600;
  white-space: nowrap;
  display: inline-block;
  line-height: 1.4;
}

/* ---- 物品状态 ---- */
.status-badge--item-pending {
  background: #fef6e8;
  color: #b08a40;
}

.status-badge--item-available {
  background: $success-soft;
  color: #3d9e7e;
}

.status-badge--item-borrowed {
  background: $warning-soft;
  color: #c88a3a;
}

.status-badge--item-off {
  background: #f2f2f7;
  color: #6d6d72;
}

/* ---- 订单状态 ---- */
.status-badge--order-applying {
  background: #fef6e8;
  color: #b08a40;
}

.status-badge--order-agreed {
  background: $primary-soft;
  color: $primary;
}

.status-badge--order-borrowing {
  background: $warning-soft;
  color: #c88a3a;
}

.status-badge--order-returned {
  background: #f2f2f7;
  color: #6d6d72;
}

.status-badge--order-cancelled {
  background: rgba(0, 0, 0, 0.03);
  color: $text-tertiary;
}

/* 兜底 */
.status-badge--unknown {
  background: #f2f2f7;
  color: $text-tertiary;
}
</style>
