<template>
  <!-- 消费者端：公告资讯浏览 -->
  <div v-if="isConsumer" class="consumer-notice-page">
    <div class="page-header">
      <h2 class="page-title">公告通知</h2>
      <p class="page-desc">了解最新的食品安全监管通知与公告信息</p>
    </div>
    <div class="consumer-search">
      <div class="search-input-wrap">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input v-model="searchForm.title" placeholder="搜索公告标题…" clearable class="search-main" @keyup.enter="loadData" />
      </div>
      <el-select v-model="searchForm.noticeType" placeholder="全部类型" clearable class="search-select">
        <el-option label="监管通知" value="监管通知" />
        <el-option label="工作计划" value="工作计划" />
        <el-option label="指导意见" value="指导意见" />
        <el-option label="培训通知" value="培训通知" />
        <el-option label="系统通知" value="系统通知" />
      </el-select>
      <el-button type="primary" class="search-btn" @click="loadData">搜索</el-button>
      <el-button class="reset-btn" @click="resetSearch">重置</el-button>
    </div>
    <div v-loading="loading" class="notice-list">
      <div v-for="item in tableData" :key="item.id" class="notice-card" @click="showDetail(item)">
        <div class="notice-card-left">
          <div class="notice-date-block">
            <span class="date-day">{{ dayOf(item.createTime) }}</span>
            <span class="date-month">{{ monthOf(item.createTime) }}</span>
          </div>
        </div>
        <div class="notice-card-body">
          <div class="notice-card-header">
            <el-tag :type="typeColor(item.noticeType)" size="small" effect="plain" class="notice-type-tag">{{ item.noticeType }}</el-tag>
            <span class="notice-publisher">{{ item.publisherName }}</span>
          </div>
          <h4 class="notice-card-title">{{ item.title }}</h4>
          <p class="notice-card-excerpt">{{ (item.content || '').substring(0, 100) }}{{ (item.content || '').length > 100 ? '…' : '' }}</p>
        </div>
        <div class="notice-card-arrow">
          <el-icon :size="18"><ArrowRight /></el-icon>
        </div>
      </div>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无公告" :image-size="80" />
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
    <el-dialog v-model="detailDialogVisible" :title="detailData.title" width="680px" class="notice-detail-dialog">
      <div class="detail-wrapper">
        <div class="detail-meta">
          <el-tag :type="typeColor(detailData.noticeType)" size="small">{{ detailData.noticeType }}</el-tag>
          <span>发布人：{{ detailData.publisherName }}</span>
          <span>{{ formatDate(detailData.createTime) }}</span>
        </div>
        <div class="detail-content">{{ detailData.content }}</div>
      </div>
    </el-dialog>
  </div>

  <!-- 管理后台 -->
  <div v-else class="page-container">
    <div class="search-bar">
      <el-input v-model="searchForm.title" placeholder="请输入公告标题" clearable style="width: 200px" />
      <el-select v-model="searchForm.noticeType" placeholder="公告类型" clearable style="width: 200px">
        <el-option label="监管通知" value="监管通知" />
        <el-option label="工作计划" value="工作计划" />
        <el-option label="指导意见" value="指导意见" />
        <el-option label="培训通知" value="培训通知" />
        <el-option label="系统通知" value="系统通知" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 200px">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canManage" type="success" @click="handleAdd">新增公告</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading" @row-click="showDetail">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="公告标题">
        <template #default="{ row }"><span class="title-link">{{ row.title }}</span></template>
      </el-table-column>
      <el-table-column label="公告类型">
        <template #default="{ row }"><el-tag>{{ row.noticeType }}</el-tag></template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisherName" label="发布人" />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <template v-if="canEditRow(row)">
            <el-button type="primary" link @click.stop="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click.stop="handleDelete(row.id)">删除</el-button>
          </template>
          <span v-else style="color:#909399">仅可查看</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-box">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>
    <el-dialog v-model="editDialogVisible" :title="isEdit ? '编辑公告' : '新增公告'" width="700px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="公告标题" prop="title"><el-input v-model="form.title" placeholder="请输入公告标题" /></el-form-item>
        <el-form-item label="公告类型" prop="noticeType">
          <el-select v-model="form.noticeType" placeholder="请选择公告类型" style="width: 100%">
            <el-option label="监管通知" value="监管通知" />
            <el-option label="工作计划" value="工作计划" />
            <el-option label="指导意见" value="指导意见" />
            <el-option label="培训通知" value="培训通知" />
            <el-option label="系统通知" value="系统通知" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入公告内容" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="已发布" inactive-text="草稿" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="detailDialogVisible" title="公告详情" width="700px">
      <div class="detail-wrapper">
        <h2 class="admin-detail-title">{{ detailData.title }}</h2>
        <div class="detail-meta">
          <el-tag size="small">{{ detailData.noticeType }}</el-tag>
          <span>发布人：{{ detailData.publisherName }}</span>
          <span>{{ formatDate(detailData.createTime) }}</span>
        </div>
        <div class="detail-content">{{ detailData.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, ArrowRight } from '@element-plus/icons-vue'
import { getNoticeList, saveNotice, deleteNotice } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isOwner } from '@/utils/permission'

const userInfo = JSON.parse(localStorage.getItem('userInfo'))
const isConsumer = computed(() => userInfo?.roleKey === 'consumer')
const canManage = computed(() => { const role = userInfo?.roleKey; return role === 'admin' || role === 'supervisor' })
// 某行是否可编辑：管理员全部；监管仅限自己发布的
const canEditRow = (row) => isAdmin() || (canManage.value && isOwner(row, 'publisherId'))

const dayOf = (t) => { if (!t) return '--'; const d = new Date(t); return String(d.getDate()).padStart(2, '0') }
const monthOf = (t) => { if (!t) return ''; const d = new Date(t); return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}` }
const typeColor = (type) => {
  const map = { '监管通知': 'danger', '工作计划': '', '指导意见': 'success', '培训通知': 'warning', '系统通知': 'info' }
  return map[type] || ''
}

const searchForm = reactive({ title: '', noticeType: '', status: '' })
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const editDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({ id: null, title: '', noticeType: '', content: '', status: 0, publisherId: userInfo?.id })
const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  noticeType: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}
const detailDialogVisible = ref(false)
const detailData = ref({})

const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm }
    if (isConsumer.value) params.status = 1
    const res = await getNoticeList(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { console.error('加载公告列表失败', e) } finally { loading.value = false }
}

const resetSearch = () => { searchForm.title = ''; searchForm.noticeType = ''; searchForm.status = ''; pageNum.value = 1; loadData() }
const resetForm = () => { form.value = { id: null, title: '', noticeType: '', content: '', status: 0, publisherId: userInfo?.id } }
const handleAdd = () => { resetForm(); isEdit.value = false; editDialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { id: row.id, title: row.title, noticeType: row.noticeType, content: row.content, status: row.status, publisherId: row.publisherId || userInfo?.id }; editDialogVisible.value = true }
const showDetail = (row) => { detailData.value = row; detailDialogVisible.value = true }
const submitForm = () => { formRef.value.validate(async (valid) => { if (!valid) return; try { await saveNotice({ ...form.value }); ElMessage.success(isEdit.value ? '编辑成功' : '新增成功'); editDialogVisible.value = false; loadData() } catch (e) { console.error('保存公告失败', e) } }) }
const handleDelete = (id) => { ElMessageBox.confirm('确认删除该公告吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => { await deleteNotice(id); ElMessage.success('删除成功'); loadData() }).catch(() => {}) }

onMounted(() => { loadData() })
</script>

<style scoped>
/* ========== 消费者端公告样式 ========== */
.consumer-notice-page {
  min-height: 60vh;
}
.page-header {
  margin-bottom: 24px;
}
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
.search-input-wrap {
  position: relative;
  flex: 1;
  max-width: 360px;
}
.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #c0c4cc;
  z-index: 1;
  font-size: 16px;
}
.consumer-search :deep(.search-main .el-input__wrapper) {
  padding-left: 36px;
  border-radius: 8px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}
.consumer-search :deep(.search-main .el-input__wrapper:hover),
.consumer-search :deep(.search-main .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2e7d5e inset;
}
.consumer-search :deep(.search-select .el-input__wrapper) {
  border-radius: 8px;
}
.search-select {
  width: 150px;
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

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 200px;
}
.notice-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 10px;
  padding: 20px 24px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 1px 6px rgba(0,0,0,0.05);
  gap: 20px;
}
.notice-card:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}
.notice-card-left {
  flex-shrink: 0;
}
.notice-date-block {
  width: 56px;
  text-align: center;
  background: linear-gradient(135deg, #1a5276, #2e7d5e);
  border-radius: 8px;
  padding: 10px 6px;
  color: #fff;
}
.date-day {
  display: block;
  font-size: 22px;
  font-weight: 700;
  line-height: 1.1;
}
.date-month {
  display: block;
  font-size: 10px;
  opacity: 0.8;
  margin-top: 2px;
}
.notice-card-body {
  flex: 1;
  min-width: 0;
}
.notice-card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.notice-type-tag {
  flex-shrink: 0;
}
.notice-publisher {
  font-size: 12px;
  color: #b0b8c1;
}
.notice-card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-card-excerpt {
  font-size: 13px;
  color: #909399;
  margin: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.notice-card-arrow {
  flex-shrink: 0;
  color: #c0c4cc;
  transition: color 0.2s;
}
.notice-card:hover .notice-card-arrow {
  color: #2e7d5e;
}
.consumer-pagination {
  display: flex;
  justify-content: center;
  margin-top: 28px;
  padding-bottom: 10px;
}

/* 详情弹窗 */
.detail-wrapper {
  padding: 0 10px;
}
.admin-detail-title {
  text-align: center;
  font-size: 20px;
  color: #1a5276;
  margin-bottom: 16px;
}
.detail-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  color: #999;
  font-size: 14px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}
.detail-content {
  white-space: pre-wrap;
  line-height: 1.8;
  font-size: 15px;
  color: #333;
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
.title-link {
  color: #1a5276;
  cursor: pointer;
}
.title-link:hover {
  text-decoration: underline;
}
</style>
