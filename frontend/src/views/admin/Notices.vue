<template>
  <div>
    <div class="page-head">
      <div>
        <h1>公告管理</h1>
        <p>发布计价调整、服务规范与运营活动通知，发布后乘客端即时可见</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openEdit(null)">发布公告</el-button>
    </div>

    <div class="card card-pad">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column prop="title" label="公告标题" min-width="240" />
        <el-table-column label="内容摘要" min-width="300">
          <template #default="{ row }">
            <span class="muted">{{ row.content.slice(0, 60) }}{{ row.content.length > 60 ? '…' : '' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="发布人" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'" effect="light">
              {{ row.status === 1 ? '已发布' : '已下线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">{{ dt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑公告' : '发布公告'" width="560px">
      <el-form :model="form" label-position="top">
        <el-form-item label="公告标题">
          <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input v-model="form.content" type="textarea" :rows="7" maxlength="800" show-word-limit
                    placeholder="请输入公告正文" />
        </el-form-item>
        <div class="row">
          <el-form-item label="发布人">
            <el-input v-model="form.publisher" style="width: 180px" />
          </el-form-item>
          <el-form-item label="发布状态">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0"
                       active-text="发布" inactive-text="下线" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存并发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import http from '../../api/http'
import { dt } from '../../utils/format'

const rows = ref([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive({ id: null, title: '', content: '', publisher: '运营部', status: 1 })

async function load() {
  loading.value = true
  try {
    rows.value = await http.get('/admin/notices')
  } finally {
    loading.value = false
  }
}

function openEdit(n) {
  if (n) {
    Object.assign(form, n)
  } else {
    Object.assign(form, { id: null, title: '', content: '', publisher: '运营部', status: 1 })
  }
  dialog.value = true
}

async function save() {
  if (!form.title || !form.content) {
    ElMessage.warning('标题和内容不能为空')
    return
  }
  if (form.id) {
    await http.put(`/admin/notices/${form.id}`, form)
  } else {
    await http.post('/admin/notices', form)
  }
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function remove(n) {
  await ElMessageBox.confirm(`确定删除公告「${n.title}」吗？`, '删除公告', { type: 'warning' })
  await http.delete(`/admin/notices/${n.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.row { display: flex; gap: 24px; align-items: flex-start; }
</style>
