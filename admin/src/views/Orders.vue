<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import request from '@/utils/request'

function formatTime(str) {
  if (!str) return ''
  return str.replace('T', ' ')
}

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const statusFilter = ref('')

const dialogVisible = ref(false)
const currentRow = ref(null)
const newStatus = ref(0)

const statusMap = {
  0: '申请中',
  1: '已同意',
  2: '借用中',
  3: '已归还',
  4: '已取消'
}

const statusTypeMap = {
  0: 'warning',
  1: 'primary',
  2: 'info',
  3: 'success',
  4: 'danger'
}

async function fetchData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (statusFilter.value !== '') {
      params.status = statusFilter.value
    }
    const res = await request.get('/api/admin/order', { params })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleSizeChange(val) {
  size.value = val
  page.value = 1
  fetchData()
}

function handlePageChange(val) {
  page.value = val
  fetchData()
}

function openStatusChange(row) {
  currentRow.value = row
  newStatus.value = row.status
  dialogVisible.value = true
}

async function handleStatusSubmit() {
  try {
    await request.put('/api/admin/order/' + currentRow.value.id + '/status', {
      status: newStatus.value
    })
    ElMessage.success('状态变更成功')
    dialogVisible.value = false
    fetchData()
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <h2>订单管理</h2>
    </div>

    <div class="glass-card table-box">
      <div class="action-bar">
        <div style="display: flex; align-items: center; gap: 8px;">
          <span>状态筛选：</span>
          <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 140px;" @change="fetchData">
            <el-option v-for="(label, value) in statusMap" :key="value" :label="label" :value="Number(value)" />
          </el-select>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="itemId" label="物品ID" width="80" />
        <el-table-column prop="borrowerId" label="借用人ID" width="90" />
        <el-table-column prop="ownerId" label="发布人ID" width="90" />
        <el-table-column prop="startTime" label="借用时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.startTime) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="归还时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.endTime) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTypeMap[row.status]" size="small">
              {{ statusMap[row.status] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openStatusChange(row)">
              状态变更
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[5, 10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="状态变更" width="420px">
      <el-form label-width="100px">
        <el-form-item label="订单ID">
          <span>{{ currentRow?.id }}</span>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="currentRow ? statusTypeMap[currentRow.status] : 'info'" size="small">
            {{ currentRow ? statusMap[currentRow.status] : '-' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="newStatus" style="width: 100%;">
            <el-option v-for="(label, value) in statusMap" :key="value" :label="label" :value="Number(value)" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStatusSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
