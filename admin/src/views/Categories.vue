<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const isEdit = ref(false)
const editId = ref(null)

const form = reactive({
  categoryName: '',
  sort: 1
})

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/api/admin/category')
    tableData.value = res.data || []
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

function openAdd() {
  dialogTitle.value = '新增分类'
  isEdit.value = false
  editId.value = null
  form.categoryName = ''
  form.sort = 1
  dialogVisible.value = true
}

function openEdit(row) {
  dialogTitle.value = '编辑分类'
  isEdit.value = true
  editId.value = row.id
  form.categoryName = row.categoryName
  form.sort = row.sort
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.categoryName) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (isEdit.value) {
      await request.put('/api/admin/category/' + editId.value, form)
      ElMessage.success('编辑成功')
    } else {
      await request.post('/api/admin/category', form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {
    // error handled by interceptor
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete('/api/admin/category/' + row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // user cancelled or error
  }
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <h2>分类管理</h2>
    </div>

    <div class="glass-card table-box">
      <div class="action-bar">
        <span></span>
        <el-button type="primary" :icon="Plus" @click="openAdd">新增分类</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="categoryName" label="分类名称" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" class="glass-card">
      <el-form :model="form" label-width="100px">
        <el-form-item label="分类名称">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
