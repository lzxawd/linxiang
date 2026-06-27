<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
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

const dialogVisible = ref(false)
const form = reactive({
  title: '',
  content: ''
})

const typeMap = {
  0: '借用申请',
  1: '申请结果',
  2: '归还提醒',
  3: '系统通知'
}

const typeTagMap = {
  0: 'warning',
  1: 'success',
  2: 'info',
  3: 'primary'
}

async function fetchData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    const res = await request.get('/api/admin/message', { params })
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

function openSendDialog() {
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

async function handleSend() {
  if (!form.title) {
    ElMessage.warning('请输入消息标题')
    return
  }
  if (!form.content) {
    ElMessage.warning('请输入消息内容')
    return
  }
  try {
    await request.post('/api/admin/message', {
      title: form.title,
      content: form.content
    })
    ElMessage.success('发送成功')
    dialogVisible.value = false
    fetchData()
  } catch {
    // error handled by interceptor
  }
}

function truncateContent(content) {
  if (!content) return '-'
  return content.length > 50 ? content.slice(0, 50) + '...' : content
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <h2>消息管理</h2>
    </div>

    <div class="glass-card table-box">
      <div class="action-bar">
        <span></span>
        <el-button type="primary" :icon="Plus" @click="openSendDialog">发送系统通知</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="userId" label="接收用户ID" width="100" />
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="content" label="内容" min-width="200">
          <template #default="{ row }">
            {{ truncateContent(row.content) }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.type] || 'info'" size="small">
              {{ typeMap[row.type] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isRead" label="已读" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isRead === 1 ? 'info' : 'danger'" size="small">
              {{ row.isRead === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发送时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) || '-' }}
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

    <el-dialog v-model="dialogVisible" title="发送系统通知" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入消息标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入消息内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSend">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>
