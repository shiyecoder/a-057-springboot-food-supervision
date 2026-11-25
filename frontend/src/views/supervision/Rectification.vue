<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.status" placeholder="整改状态" clearable style="width: 180px">
        <el-option label="待整改" :value="0" />
        <el-option label="已提交整改" :value="1" />
        <el-option label="整改通过" :value="2" />
        <el-option label="整改驳回" :value="3" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="isSupervisor" type="success" @click="handleAdd">发送整改通知</el-button>
    </div>

    <!-- 整改通知表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="通知标题" show-overflow-tooltip />
      <el-table-column prop="targetName" label="被通知单位" />
      <el-table-column prop="supervisorName" label="监管人员" />
      <el-table-column label="整改截止">
        <template #default="{ row }">{{ formatDate(row.deadline) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleDetail(row)">查看</el-button>
          <!-- 企业/商户：待整改或驳回时可提交整改 -->
          <el-button v-if="isTarget && (row.status === 0 || row.status === 3)" type="warning" link @click="handleSubmitRectify(row)">提交整改</el-button>
          <!-- 监管员：已提交整改时可审核 -->
          <el-button v-if="isSupervisor && row.status === 1" type="success" link @click="handleReview(row)">审核</el-button>
          <el-button v-if="isSupervisor" type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-box">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 发送整改通知弹窗（监管员） -->
    <el-dialog v-model="addDialogVisible" title="发送整改通知" width="650px" destroy-on-close>
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px">
        <el-form-item label="被通知单位" prop="targetUserId">
          <el-select v-model="addForm.targetUserId" placeholder="选择企业/商户" filterable style="width: 100%">
            <el-option v-for="u in targetUsers" :key="u.id" :label="u.realName || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入整改通知标题" />
        </el-form-item>
        <el-form-item label="问题描述" prop="content">
          <el-input v-model="addForm.content" type="textarea" :rows="4" placeholder="描述检查中发现的问题" />
        </el-form-item>
        <el-form-item label="整改要求" prop="requirement">
          <el-input v-model="addForm.requirement" type="textarea" :rows="4" placeholder="列出具体的整改要求" />
        </el-form-item>
        <el-form-item label="整改截止" prop="deadline">
          <el-date-picker v-model="addForm.deadline" type="date" placeholder="选择截止日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="关联检查">
          <el-select v-model="addForm.recordId" placeholder="可选关联检查记录" clearable style="width: 100%">
            <el-option v-for="r in supervisionRecords" :key="r.id" :label="`[${r.checkDate}] ${r.targetName} - ${r.checkType}`" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">发送通知</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="detailVisible" title="整改通知详情" width="700px">
      <div class="detail-section">
        <h4 class="detail-title">{{ detailData.title }}</h4>
        <div class="detail-meta">
          <span>被通知单位：{{ detailData.targetName }}</span>
          <span>监管人员：{{ detailData.supervisorName }}</span>
          <span>发送时间：{{ formatDateTime(detailData.createTime) }}</span>
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </div>
      </div>
      <el-divider />
      <div class="detail-section">
        <h5>问题描述</h5>
        <p class="detail-text">{{ detailData.content }}</p>
      </div>
      <div class="detail-section">
        <h5>整改要求</h5>
        <p class="detail-text">{{ detailData.requirement }}</p>
      </div>
      <div class="detail-section">
        <h5>整改截止日期</h5>
        <p class="detail-text">{{ formatDate(detailData.deadline) || '未设定' }}</p>
      </div>
      <div v-if="detailData.rectifyReply" class="detail-section reply-section">
        <h5>整改回复</h5>
        <p class="detail-text">{{ detailData.rectifyReply }}</p>
        <el-image v-if="detailData.rectifyImage" :src="detailData.rectifyImage" :preview-src-list="[detailData.rectifyImage]" preview-teleported style="width: 200px; margin-top: 8px; border-radius: 6px;" fit="cover" />
        <p class="reply-time">提交时间：{{ formatDateTime(detailData.rectifyTime) }}</p>
      </div>
      <div v-if="detailData.reviewComment" class="detail-section review-section">
        <h5>审核意见</h5>
        <p class="detail-text">{{ detailData.reviewComment }}</p>
      </div>
    </el-dialog>

    <!-- 提交整改弹窗（企业/商户） -->
    <el-dialog v-model="rectifyDialogVisible" title="提交整改结果" width="600px" destroy-on-close>
      <div class="rectify-notice-info">
        <p><strong>通知标题：</strong>{{ currentRow.title }}</p>
        <p><strong>整改要求：</strong>{{ currentRow.requirement }}</p>
        <p><strong>截止日期：</strong>{{ formatDate(currentRow.deadline) }}</p>
      </div>
      <el-divider />
      <el-form :model="rectifyForm" :rules="rectifyRules" ref="rectifyFormRef" label-width="90px">
        <el-form-item label="整改说明" prop="rectifyReply">
          <el-input v-model="rectifyForm.rectifyReply" type="textarea" :rows="5" placeholder="详细说明整改措施和完成情况" />
        </el-form-item>
        <el-form-item label="整改凭证">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleRectifyImageSuccess" accept="image/*">
            <el-image v-if="rectifyForm.rectifyImage" :src="rectifyForm.rectifyImage" style="width: 140px; height: 140px; display: block;" fit="cover" />
            <div v-else class="upload-placeholder">
              <el-icon :size="28"><Plus /></el-icon>
              <span>上传凭证图片</span>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rectifyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRectify">提交整改</el-button>
      </template>
    </el-dialog>

    <!-- 审核弹窗（监管员） -->
    <el-dialog v-model="reviewDialogVisible" title="审核整改结果" width="650px" destroy-on-close>
      <div class="rectify-notice-info">
        <p><strong>通知标题：</strong>{{ currentRow.title }}</p>
        <p><strong>被通知单位：</strong>{{ currentRow.targetName }}</p>
      </div>
      <el-divider content-position="left">企业/商户提交的整改</el-divider>
      <div class="review-reply-info">
        <p>{{ currentRow.rectifyReply }}</p>
        <el-image v-if="currentRow.rectifyImage" :src="currentRow.rectifyImage" :preview-src-list="[currentRow.rectifyImage]" preview-teleported style="width: 200px; margin-top: 8px; border-radius: 6px;" fit="cover" />
        <p class="reply-time">提交时间：{{ formatDateTime(currentRow.rectifyTime) }}</p>
      </div>
      <el-divider content-position="left">审核操作</el-divider>
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="90px">
        <el-form-item label="审核结果" prop="status">
          <el-radio-group v-model="reviewForm.status">
            <el-radio :value="2">通过</el-radio>
            <el-radio :value="3">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="reviewComment">
          <el-input v-model="reviewForm.reviewComment" type="textarea" :rows="3" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确认审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getRectificationList, saveRectification, deleteRectification, getUserList, getSupervisionList } from '@/api'
import { formatDate } from '@/utils/date'

const userInfo = JSON.parse(localStorage.getItem('userInfo'))

const isSupervisor = computed(() => {
  const role = userInfo?.roleKey
  return role === 'admin' || role === 'supervisor'
})
const isTarget = computed(() => {
  const role = userInfo?.roleKey
  return role === 'enterprise' || role === 'merchant'
})

const formatDateTime = (val) => {
  if (!val) return ''
  const d = new Date(val)
  if (isNaN(d.getTime())) return val
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

const statusTagType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')
const statusLabel = (s) => ({ 0: '待整改', 1: '已提交整改', 2: '整改通过', 3: '整改驳回' }[s] || '未知')

const searchForm = reactive({ status: '' })
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const targetUsers = ref([])
const supervisionRecords = ref([])

/** 加载列表 */
const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (searchForm.status !== '' && searchForm.status !== null) params.status = searchForm.status
    if (isTarget.value) params.targetUserId = userInfo?.id
    const res = await getRectificationList(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载整改通知列表失败', e)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => { searchForm.status = ''; pageNum.value = 1; loadData() }

/** 加载可选的企业/商户用户列表 */
const loadTargetUsers = async () => {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 200 })
    const list = res.data.records || res.data.list || []
    targetUsers.value = list.filter(u => u.roleId === 3 || u.roleId === 4)
  } catch (e) { console.error('加载用户列表失败', e) }
}

/** 加载可关联的检查记录 */
const loadSupervisionRecords = async () => {
  try {
    const res = await getSupervisionList({ pageNum: 1, pageSize: 100 })
    supervisionRecords.value = res.data.records || res.data.list || []
  } catch (e) { console.error('加载检查记录失败', e) }
}

// ========== 发送整改通知 ==========
const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = ref({
  targetUserId: '', title: '', content: '', requirement: '', deadline: '', recordId: null, supervisorId: userInfo?.id, status: 0
})
const addRules = {
  targetUserId: [{ required: true, message: '请选择被通知单位', trigger: 'change' }],
  title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入问题描述', trigger: 'blur' }],
  requirement: [{ required: true, message: '请输入整改要求', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
}

const handleAdd = () => {
  addForm.value = { targetUserId: '', title: '', content: '', requirement: '', deadline: '', recordId: null, supervisorId: userInfo?.id, status: 0 }
  addDialogVisible.value = true
}
const submitAdd = () => {
  addFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveRectification({ ...addForm.value })
      ElMessage.success('整改通知已发送')
      addDialogVisible.value = false
      loadData()
    } catch (e) { console.error('发送整改通知失败', e) }
  })
}

// ========== 查看详情 ==========
const detailVisible = ref(false)
const detailData = ref({})
const handleDetail = (row) => { detailData.value = row; detailVisible.value = true }

// ========== 提交整改（企业/商户） ==========
const rectifyDialogVisible = ref(false)
const rectifyFormRef = ref(null)
const currentRow = ref({})
const rectifyForm = ref({ rectifyReply: '', rectifyImage: '' })
const rectifyRules = { rectifyReply: [{ required: true, message: '请输入整改说明', trigger: 'blur' }] }

const handleSubmitRectify = (row) => {
  currentRow.value = row
  rectifyForm.value = { rectifyReply: '', rectifyImage: '' }
  rectifyDialogVisible.value = true
}
const handleRectifyImageSuccess = (res) => { if (res.code === 200) rectifyForm.value.rectifyImage = res.data }
const submitRectify = () => {
  rectifyFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveRectification({
        id: currentRow.value.id,
        status: 1,
        rectifyReply: rectifyForm.value.rectifyReply,
        rectifyImage: rectifyForm.value.rectifyImage,
        rectifyTime: formatDateTime(new Date())
      })
      ElMessage.success('整改结果已提交')
      rectifyDialogVisible.value = false
      loadData()
    } catch (e) { console.error('提交整改失败', e) }
  })
}

// ========== 审核整改（监管员） ==========
const reviewDialogVisible = ref(false)
const reviewFormRef = ref(null)
const reviewForm = ref({ status: 2, reviewComment: '' })
const reviewRules = {
  status: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  reviewComment: [{ required: true, message: '请输入审核意见', trigger: 'blur' }]
}

const handleReview = (row) => {
  currentRow.value = row
  reviewForm.value = { status: 2, reviewComment: '' }
  reviewDialogVisible.value = true
}
const submitReview = () => {
  reviewFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveRectification({
        id: currentRow.value.id,
        status: reviewForm.value.status,
        reviewComment: reviewForm.value.reviewComment
      })
      ElMessage.success('审核完成')
      reviewDialogVisible.value = false
      loadData()
    } catch (e) { console.error('审核失败', e) }
  })
}

// ========== 删除 ==========
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该整改通知吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await deleteRectification(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  if (isSupervisor.value) {
    loadTargetUsers()
    loadSupervisionRecords()
  }
})
</script>

<style scoped>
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

/* 详情弹窗 */
.detail-section {
  margin-bottom: 16px;
}
.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a5276;
  margin: 0 0 12px 0;
}
.detail-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}
.detail-section h5 {
  font-size: 14px;
  color: #1f2d3d;
  margin: 0 0 8px 0;
  font-weight: 600;
}
.detail-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.7;
  white-space: pre-wrap;
  margin: 0;
}
.reply-section {
  background: #f0f9f4;
  border-left: 3px solid #2e7d5e;
  padding: 14px 18px;
  border-radius: 6px;
}
.review-section {
  background: #fdf6ec;
  border-left: 3px solid #e6a23c;
  padding: 14px 18px;
  border-radius: 6px;
}
.reply-time {
  font-size: 12px;
  color: #b0b8c1;
  margin: 8px 0 0;
}

/* 提交整改弹窗内信息展示 */
.rectify-notice-info {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 14px 18px;
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
}
.rectify-notice-info p {
  margin: 4px 0;
}
.review-reply-info {
  font-size: 14px;
  color: #606266;
  line-height: 1.7;
  padding: 0 4px;
}
.review-reply-info p {
  margin: 4px 0;
  white-space: pre-wrap;
}

.upload-placeholder {
  width: 140px;
  height: 140px;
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
  border-color: #1a5276;
  color: #1a5276;
}
</style>
