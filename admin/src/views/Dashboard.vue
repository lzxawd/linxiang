<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { UserFilled, GoodsFilled, Document, Clock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const overview = ref({
  userCount: 0,
  categoryStats: [],
  orderStats: { '申请中': 0, '已同意': 0, '借用中': 0, '已归还': 0, '已取消': 0 },
  creditRank: []
})

const pieChartRef = ref(null)
const barChartRef = ref(null)
let pieChart = null
let barChart = null

const totalItems = () => overview.value.categoryStats.reduce((sum, c) => sum + c.value, 0)
const totalOrders = () => {
  const os = overview.value.orderStats
  return (os['申请中'] || 0) + (os['已同意'] || 0) + (os['借用中'] || 0) + (os['已归还'] || 0) + (os['已取消'] || 0)
}

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/admin/stat/overview')
    overview.value = res.data
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

function initPieChart() {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 16, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,0,0,0.15)' }
      },
      data: overview.value.categoryStats
    }],
    color: ['#0071e3', '#5ac8fa', '#34c759', '#ff9500', '#ff3b30', '#af52de', '#30b4cf', '#ff6b8a']
  })
}

function initBarChart() {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)
  const keys = Object.keys(overview.value.orderStats)
  const values = keys.map(k => overview.value.orderStats[k])
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: keys,
      axisLine: { lineStyle: { color: '#ddd' } },
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#eee', type: 'dashed' } },
      axisLabel: { color: '#666' }
    },
    grid: { top: 16, right: 16, bottom: 16, left: 16 },
    series: [{
      type: 'bar',
      data: values,
      barWidth: 36,
      itemStyle: {
        borderRadius: [8, 8, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409cff' },
          { offset: 1, color: '#0071e3' }
        ])
      },
      emphasis: {
        itemStyle: { color: '#0071e3' }
      }
    }]
  })
}

function handleResize() {
  pieChart?.resize()
  barChart?.resize()
}

onMounted(async () => {
  await loadData()
  await nextTick()
  initPieChart()
  initBarChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  barChart?.dispose()
})
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card">
        <el-icon class="stat-icon" color="#0071e3"><UserFilled /></el-icon>
        <div class="stat-value">{{ overview.userCount }}</div>
        <div class="stat-label">用户总数</div>
      </div>
      <div class="stat-card">
        <el-icon class="stat-icon" color="#34c759"><GoodsFilled /></el-icon>
        <div class="stat-value">{{ totalItems() }}</div>
        <div class="stat-label">物品总数</div>
      </div>
      <div class="stat-card">
        <el-icon class="stat-icon" color="#ff9500"><Document /></el-icon>
        <div class="stat-value">{{ totalOrders() }}</div>
        <div class="stat-label">订单总数</div>
      </div>
      <div class="stat-card">
        <el-icon class="stat-icon" color="#ff3b30"><Clock /></el-icon>
        <div class="stat-value">{{ overview.orderStats['申请中'] }}</div>
        <div class="stat-label">待处理</div>
      </div>
    </div>

    <!-- 图表 -->
    <div class="chart-grid">
      <div class="glass-card chart-box">
        <h3>物品分类统计</h3>
        <div ref="pieChartRef" style="width:100%;height:300px"></div>
      </div>
      <div class="glass-card chart-box">
        <h3>订单状态统计</h3>
        <div ref="barChartRef" style="width:100%;height:300px"></div>
      </div>
    </div>

    <!-- 信用排行榜 -->
    <div class="glass-card table-box">
      <h3 style="font-size:16px;font-weight:600;margin-bottom:16px;color:var(--text-primary)">信用排行榜 TOP 20</h3>
      <el-table :data="overview.creditRank" stripe size="default">
        <el-table-column type="index" label="排名" width="70" align="center" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="creditScore" label="信用积分" align="center">
          <template #default="{ row }">
            <span :style="{ color: row.creditScore >= 90 ? '#34c759' : row.creditScore >= 60 ? '#ff9500' : '#ff3b30', fontWeight: 600 }">
              {{ row.creditScore }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
