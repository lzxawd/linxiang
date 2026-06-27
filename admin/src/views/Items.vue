<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const BASE_URL = 'http://localhost:8080'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const statusFilter = ref('')

const categories = ref([])

const editVisible = ref(false)
const editForm = reactive({
  id: null,
  title: '',
  categoryId: null,
  description: '',
  imageUrl: '',
  deposit: ''
})
const uploading = ref(false)

const detailVisible = ref(false)
const detailItem = ref(null)

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待审核', value: 0 },
  { label: '可借用', value: 1 },
  { label: '借用中', value: 2 },
  { label: '已下架', value: 3 }
]

const statusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '可借用', type: 'success' },
  2: { text: '借用中', type: 'primary' },
  3: { text: '已下架', type: 'info' }
}

const categoryMap = computed(() => {
  const map = {}
  categories.value.forEach(c => { map[c.id] = c.categoryName })
  return map
})

function fullImageUrl(path) {
  if (!path) return ''
  return path.startsWith('http') ? path : BASE_URL + path
}

function formatDeposit(val) {
  return '¥' + (Number(val) || 0).toFixed(2)
}

function formatTime(str) {
  if (!str) return ''
  return str.replace('T', ' ')
}

function truncate(str, maxLen = 30) {
  if (!str) return ''
  return str.length > maxLen ? str.slice(0, maxLen) + '...' : str
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (statusFilter.value !== '') {
      params.status = statusFilter.value
    }
    const res = await request.get('/api/admin/item', { params })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await request.get('/api/admin/category')
    categories.value = res.data
  } catch {
    // error handled by interceptor
  }
}

async function audit(row, pass) {
  const action = pass ? '审核通过' : '审核不通过'
  try {
    await ElMessageBox.confirm(`确定要${action}该物品吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    const status = pass ? 1 : 3
    await request.put(`/api/admin/item/${row.id}/audit`, { status })
    ElMessage.success(`${action}成功`)
    await loadData()
  } catch {
    // error handled by interceptor
  }
}

async function offShelf(row) {
  try {
    await ElMessageBox.confirm('确定要下架该物品吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await request.put(`/api/admin/item/${row.id}/off`)
    ElMessage.success('下架成功')
    await loadData()
  } catch {
    // error handled by interceptor
  }
}

function openEdit(row) {
  editForm.id = row.id
  editForm.title = row.title
  editForm.categoryId = row.categoryId
  editForm.description = row.description || ''
  editForm.imageUrl = row.imageUrl || ''
  editForm.deposit = row.deposit != null ? String(row.deposit) : ''
  editVisible.value = true
}

async function handleUpload(file) {
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const result = await request.post('/api/item/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    editForm.imageUrl = result.data
    ElMessage.success('上传成功')
  } catch {
    // error handled by interceptor
  } finally {
    uploading.value = false
  }
}

async function saveEdit() {
  try {
    await request.put('/api/admin/item/' + editForm.id, editForm)
    editVisible.value = false
    ElMessage.success('保存成功')
    await loadData()
  } catch {
    // error handled by interceptor
  }
}

function openDetail(row) {
  detailItem.value = row
  detailVisible.value = true
}

function handlePageChange(p) {
  page.value = p
  loadData()
}

function handleStatusChange() {
  page.value = 1
  loadData()
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<template>
  <div class="items">
    <div class="page-header">
      <h2>物品管理</h2>
    </div>

    <div class="glass-card table-box">
      <div class="action-bar">
        <el-select
          v-model="statusFilter"
          placeholder="物品状态"
          style="width: 140px"
          @change="handleStatusChange"
        >
          <el-option
            v-for="opt in statusOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe size="default">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="图片" width="80" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="fullImageUrl(row.imageUrl)"
              style="width:50px;height:50px;border-radius:8px"
              fit="cover"
              preview-teleported
              :preview-src-list="[fullImageUrl(row.imageUrl)]"
            />
            <span v-else style="color:var(--text-tertiary);font-size:12px">无图</span>
          </template>
        </el-table-column>
        <el-table-column label="物品名称" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">
              {{ row.title }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="100" align="center">
          <template #default="{ row }">
            {{ categoryMap[row.categoryId] || row.categoryId }}
          </template>
        </el-table-column>
        <el-table-column label="描述" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ truncate(row.description) }}
          </template>
        </el-table-column>
        <el-table-column label="押金" width="100" align="center">
          <template #default="{ row }">
            <span style="font-weight:500;color:var(--text-primary)">{{ formatDeposit(row.deposit) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag
              v-if="statusMap[row.status]"
              :type="statusMap[row.status].type"
              size="small"
            >
              {{ statusMap[row.status].text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" align="center" >
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openEdit(row)">
              编辑
            </el-button>
            <template v-if="row.status === 0">
              <el-button type="primary" size="small" link @click="audit(row, true)">
                审核通过
              </el-button>
              <el-button type="danger" size="small" link @click="audit(row, false)">
                审核不通过
              </el-button>
            </template>
            <template v-else-if="row.status === 1 || row.status === 2">
              <el-button type="danger" size="small" link @click="offShelf(row)">
                下架
              </el-button>
            </template>
            <span v-else-if="row.status === 3" style="color:var(--text-tertiary);font-size:13px">-</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editVisible" title="编辑物品" width="560px" destroy-on-close>
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editForm.categoryId" style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="图片">
          <div style="display:flex;gap:12px;align-items:center;width:100%;flex-wrap:wrap">
            <el-input v-model="editForm.imageUrl" placeholder="图片URL" style="flex:1;min-width:200px" />
            <el-upload :auto-upload="false" :show-file-list="false" :on-change="handleUpload" accept="image/*">
              <el-button :loading="uploading">上传</el-button>
            </el-upload>
          </div>
          <div v-if="editForm.imageUrl" style="margin-top:8px">
            <el-image
              :src="fullImageUrl(editForm.imageUrl)"
              style="width:120px;height:80px;border-radius:8px"
              fit="cover"
            />
          </div>
        </el-form-item>
        <el-form-item label="押金">
          <el-input v-model="editForm.deposit" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="物品详情" width="560px" destroy-on-close>
      <div v-if="detailItem">
        <el-image
          v-if="detailItem.imageUrl"
          :src="fullImageUrl(detailItem.imageUrl)"
          style="width:100%;max-height:300px;border-radius:12px;margin-bottom:20px"
          fit="contain"
        />
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题" :span="2">{{ detailItem.title }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ categoryMap[detailItem.categoryId] || detailItem.categoryId }}</el-descriptions-item>
          <el-descriptions-item label="押金">{{ formatDeposit(detailItem.deposit) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag
              v-if="statusMap[detailItem.status]"
              :type="statusMap[detailItem.status].type"
              size="small"
            >
              {{ statusMap[detailItem.status].text }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ formatTime(detailItem.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ detailItem.description }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>
