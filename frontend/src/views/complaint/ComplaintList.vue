<template>
  <!-- 消费者端：投诉反馈 -->
  <div v-if="isConsumer" class="consumer-complaint-page">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">我的投诉</h2>
        <p class="page-desc">查看已提交的投诉记录与处理进度</p>
      </div>
      <el-button type="primary" class="add-btn" @click="handleAdd">
        <el-icon class="add-icon"><Plus /></el-icon>
        发起投诉
      </el-button>
    </div>
    <div class="consumer-search">
      <el-select v-model="searchForm.complaintType" placeholder="全部类型" clearable class="search-select">
        <el-option label="食品过期" value="食品过期" />
        <el-option label="标签问题" value="标签问题" />
        <el-option label="监管问题" value="监管问题" />
        <el-option label="质量问题" value="质量问题" />
        <el-option label="价格问题" value="价格问题" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="全部状态" clearable class="search-select">
        <el-option label="待处理" :value="0" />
        <el-option label="处理中" :value="1" />
        <el-option label="已处理" :value="2" />
        <el-option label="已驳回" :value="3" />
      </el-select>
      <el-button type="primary" class="search-btn" @click="loadData">搜索</el-button>
      <el-button class="reset-btn" @click="resetSearch">重置</el-button>
    </div>
    <div v-loading="loading" class="complaint-list">
      <div v-for="item in tableData" :key="item.id" class="complaint-card">
        <div class="card-status-bar" :class="'status-' + item.status"></div>
        <div class="card-main">
          <div class="card-top">
            <h4 class="card-title">{{ item.title }}</h4>
            <el-tag :type="statusTagType(item.status)" size="small" class="status-tag">{{ statusLabel(item.status) }}</el-tag>
          </div>
          <div class="card-type-row">
            <el-tag effect="plain" size="small">{{ item.complaintType }}</el-tag>
            <span class="card-time">{{ formatDate(item.createTime) }}</span>
          </div>
          <p class="card-content">{{ item.content }}</p>
          <div v-if="item.image" class="card-evidence">
            <el-image :src="item.image" :preview-src-list="[item.image]" preview-teleported fit="cover" class="evidence-img" />
          </div>
          <div v-if="item.reply" class="card-reply">
            <div class="reply-header">
              <el-icon :size="14" color="#2e7d5e"><ChatDotRound /></el-icon>
              <span class="reply-by">{{ item.handlerName || '管理员' }} 回复</span>
            </div>
            <p class="reply-text">{{ item.reply }}</p>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无投诉记录" :image-size="80" />
    </div>
    <div class="consumer-pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        background
        small
      />
    </div>

    <!-- 新增投诉弹窗 -->
    <el-dialog v-model="addDialogVisible" title="发起投诉" width="560px" destroy-on-close class="consumer-dialog">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="addForm.title" placeholder="简要描述您的问题" /></el-form-item>
        <el-form-item label="类型" prop="complaintType">
          <el-select v-model="addForm.complaintType" placeholder="请选择投诉类型" style="width: 100%">
            <el-option label="食品过期" value="食品过期" />
            <el-option label="标签问题" value="标签问题" />
            <el-option label="监管问题" value="监管问题" />
            <el-option label="质量问题" value="质量问题" />
            <el-option label="价格问题" value="价格问题" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="addForm.content" type="textarea" :rows="4" placeholder="请详细描述您遇到的问题" /></el-form-item>
        <el-form-item label="凭证">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleImageSuccess" accept="image/*">
            <el-image v-if="addForm.image" :src="addForm.image" style="width: 120px; height: 120px; display: block;" fit="cover" />
            <div v-else class="upload-placeholder"><el-icon :size="28"><Plus /></el-icon><span>上传凭证</span></div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" class="submit-btn">提交投诉</el-button>
      </template>
    </el-dialog>
  </div>

  <!-- 管理后台 -->
  <div v-else class="page-container">
    <div class="search-bar">
      <el-select v-model="searchForm.complaintType" placeholder="投诉类型" clearable style="width: 200px">
        <el-option label="食品过期" value="食品过期" />
        <el-option label="标签问题" value="标签问题" />
        <el-option label="监管问题" value="监管问题" />
        <el-option label="质量问题" value="质量问题" />
        <el-option label="价格问题" value="价格问题" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="处理状态" clearable style="width: 200px">
        <el-option label="待处理" :value="0" />
        <el-option label="处理中" :value="1" />
        <el-option label="已处理" :value="2" />
        <el-option label="已驳回" :value="3" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="投诉标题" />
      <el-table-column label="投诉类型">
        <template #default="{ row }"><el-tag>{{ row.complaintType }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="content" label="投诉内容" show-overflow-tooltip />
      <el-table-column label="凭证图片">
        <template #default="{ row }">
          <el-image v-if="row.image" :src="row.image" :preview-src-list="[row.image]" preview-teleported style="width: 60px; height: 60px" fit="cover" />
          <span v-else>暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }"><el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="userName" label="投诉人" />
      <el-table-column prop="handlerName" label="处理人" />
      <el-table-column prop="reply" label="处理回复" show-overflow-tooltip />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="canProcess(row)" type="primary" link @click="handleProcess(row)">处理</el-button>
          <el-button v-if="canDelete(row)" type="danger" link @click="handleDelete(row.id)">删除</el-button>
          <span v-if="!canProcess(row) && !canDelete(row)" style="color:#909399">仅可查看</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>
    <el-dialog v-model="processDialogVisible" title="处理投诉" width="600px" destroy-on-close>
      <el-form :model="processForm" :rules="processRules" ref="processFormRef" label-width="90px">
        <el-form-item label="投诉标题"><el-input :model-value="currentRow.title" disabled /></el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="processForm.status" placeholder="请选择处理状态" style="width: 100%">
            <el-option label="待处理" :value="0" /><el-option label="处理中" :value="1" /><el-option label="已处理" :value="2" /><el-option label="已驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理回复" prop="reply"><el-input v-model="processForm.reply" type="textarea" :rows="4" placeholder="请输入处理回复" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ChatDotRound } from '@element-plus/icons-vue'
import { getComplaintList, saveComplaint, deleteComplaint } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isSupervisor, isOwner } from '@/utils/permission'

const userInfo = JSON.parse(localStorage.getItem('userInfo'))
const isConsumer = computed(() => userInfo?.roleKey === 'consumer')

// 是否可处理：未处理过的、或自己处理过的可继续处理
const canProcess = (row) => {
  if (!isSupervisor()) return false
  if (isAdmin()) return true
  // 未处理 或 自己之前处理过
  return row.handlerId == null || isOwner(row, 'handlerId')
}
// 仅管理员、或自己处理的记录可删除
const canDelete = (row) => isAdmin() || (isSupervisor() && isOwner(row, 'handlerId'))

const searchForm = reactive({ complaintType: '', status: '' })
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const currentRow = ref({})

const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = ref({ title: '', complaintType: '', content: '', image: '', userId: userInfo?.id, status: 0 })
const addRules = {
  title: [{ required: true, message: '请输入投诉标题', trigger: 'blur' }],
  complaintType: [{ required: true, message: '请选择投诉类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入投诉内容', trigger: 'blur' }]
}

const processDialogVisible = ref(false)
const processFormRef = ref(null)
const processForm = ref({ id: null, status: '', reply: '', handlerId: userInfo?.id })
const processRules = {
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
  reply: [{ required: true, message: '请输入处理回复', trigger: 'blur' }]
}

const statusTagType = (status) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[status] || 'info')
const statusLabel = (status) => ({ 0: '待处理', 1: '处理中', 2: '已处理', 3: '已驳回' }[status] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm }
    if (isConsumer.value) params.userId = userInfo?.id
    const res = await getComplaintList(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { console.error('加载投诉列表失败', e) } finally { loading.value = false }
}

const resetSearch = () => { searchForm.complaintType = ''; searchForm.status = ''; pageNum.value = 1; loadData() }
const handleImageSuccess = (res) => { if (res.code === 200) addForm.value.image = res.data }
const handleAdd = () => { addForm.value = { title: '', complaintType: '', content: '', image: '', userId: userInfo?.id, status: 0 }; addDialogVisible.value = true }
const submitAdd = () => { addFormRef.value.validate(async (valid) => { if (!valid) return; try { await saveComplaint({ ...addForm.value }); ElMessage.success('投诉提交成功'); addDialogVisible.value = false; loadData() } catch (e) { console.error('提交投诉失败', e) } }) }
const handleProcess = (row) => { currentRow.value = row; processForm.value = { id: row.id, status: row.status, reply: row.reply || '', handlerId: userInfo?.id }; processDialogVisible.value = true }
const submitProcess = () => { processFormRef.value.validate(async (valid) => { if (!valid) return; try { await saveComplaint({ ...processForm.value }); ElMessage.success('处理成功'); processDialogVisible.value = false; loadData() } catch (e) { console.error('处理投诉失败', e) } }) }
const handleDelete = (id) => { ElMessageBox.confirm('确认删除该投诉记录吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => { await deleteComplaint(id); ElMessage.success('删除成功'); loadData() }).catch(() => {}) }

onMounted(() => { loadData() })
</script>

<style scoped>
/* ========== 消费者端投诉样式 ========== */
.consumer-complaint-page {
  min-height: 60vh;
}
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24px;
}
.header-left {}
.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0 0 6px 0;
}
.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
.add-btn {
  background: #2e7d5e;
  border-color: #2e7d5e;
  border-radius: 8px;
  padding: 10px 24px;
  font-size: 14px;
}
.add-btn:hover {
  background: #247a55;
  border-color: #247a55;
}
.add-icon {
  margin-right: 4px;
}
.consumer-search {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 10px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.06);
}
.consumer-search :deep(.search-select .el-input__wrapper) {
  border-radius: 8px;
}
.search-select {
  width: 160px;
}
.search-btn {
  background: #2e7d5e;
  border-color: #2e7d5e;
  border-radius: 8px;
  padding: 8px 24px;
}
.search-btn:hover {
  background: #247a55;
  border-color: #247a55;
}
.reset-btn {
  border-radius: 8px;
  padding: 8px 20px;
}
.complaint-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 200px;
}
.complaint-card {
  display: flex;
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 1px 6px rgba(0,0,0,0.05);
  transition: box-shadow 0.2s;
}
.complaint-card:hover {
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}
.card-status-bar {
  width: 4px;
  flex-shrink: 0;
}
.status-0 { background: #909399; }
.status-1 { background: #e6a23c; }
.status-2 { background: #2e7d5e; }
.status-3 { background: #f56c6c; }
.card-main {
  flex: 1;
  padding: 18px 22px;
  min-width: 0;
}
.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 12px;
}
.status-tag {
  flex-shrink: 0;
}
.card-type-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}
.card-time {
  font-size: 12px;
  color: #c0c4cc;
}
.card-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.card-evidence {
  margin-bottom: 12px;
}
.evidence-img {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  display: block;
}
.card-reply {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px 16px;
  border-left: 3px solid #2e7d5e;
}
.reply-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}
.reply-by {
  font-size: 12px;
  color: #2e7d5e;
  font-weight: 500;
}
.reply-text {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}
.consumer-pagination {
  display: flex;
  justify-content: center;
  margin-top: 28px;
  padding-bottom: 10px;
}
.submit-btn {
  background: #2e7d5e;
  border-color: #2e7d5e;
}
.submit-btn:hover {
  background: #247a55;
  border-color: #247a55;
}
.upload-placeholder {
  width: 120px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  cursor: pointer;
}
.upload-placeholder:hover {
  border-color: #2e7d5e;
  color: #2e7d5e;
}

/* ========== 管理后台样式 ========== */
.page-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 120px);
}
.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
  align-items: center;
}
.pagination-box {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
