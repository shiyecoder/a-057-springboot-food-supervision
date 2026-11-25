<template>
  <!-- 监管检查记录页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.checkResult" placeholder="检查结果" clearable style="width: 200px">
        <el-option label="合格" value="pass" />
        <el-option label="不合格" value="fail" />
        <el-option label="需整改" value="rectify" />
      </el-select>
      <el-select v-model="searchForm.rectifyStatus" placeholder="整改状态" clearable style="width: 200px">
        <el-option label="无需整改" :value="0" />
        <el-option label="待整改" :value="1" />
        <el-option label="整改中" :value="2" />
        <el-option label="已整改" :value="3" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canAdd" type="success" @click="handleAdd">新增记录</el-button>
    </div>

    <!-- 监管记录表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="targetName" label="被检查单位" />
      <el-table-column label="检查日期">
        <template #default="{ row }">{{ formatDate(row.checkDate) }}</template>
      </el-table-column>
      <el-table-column prop="checkType" label="检查类型" />
      <el-table-column label="检查结果">
        <template #default="{ row }">
          <el-tag :type="resultTagType(row.checkResult)">
            {{ resultText(row.checkResult) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="problemDesc" label="问题描述" />
      <el-table-column label="整改状态">
        <template #default="{ row }">
          <el-tag :type="rectifyTagType(row.rectifyStatus)">
            {{ rectifyStatusText(row.rectifyStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="整改截止日期">
        <template #default="{ row }">{{ row.rectifyDeadline ? formatDate(row.rectifyDeadline) : '-' }}</template>
      </el-table-column>
      <el-table-column prop="rectifyResult" label="整改结果" />
      <el-table-column prop="supervisorName" label="检查人员" />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <template v-if="canEditRow(row)">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
          <span v-else style="color:#909399">仅可查看</span>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑监管记录' : '新增监管记录'" width="650px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="被检查单位" prop="targetUserId">
          <el-select v-model="form.targetUserId" placeholder="请选择被检查单位" filterable style="width: 100%">
            <el-option v-for="u in targetUserOptions" :key="u.id" :label="u.realName || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="检查日期" prop="checkDate">
          <el-date-picker v-model="form.checkDate" type="date" placeholder="请选择检查日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="检查类型" prop="checkType">
          <el-input v-model="form.checkType" placeholder="请输入检查类型" />
        </el-form-item>
        <el-form-item label="检查结果" prop="checkResult">
          <el-select v-model="form.checkResult" placeholder="请选择检查结果" style="width: 100%">
            <el-option label="合格" value="pass" />
            <el-option label="不合格" value="fail" />
            <el-option label="需整改" value="rectify" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题描述">
          <el-input v-model="form.problemDesc" type="textarea" :rows="3" placeholder="请输入问题描述" />
        </el-form-item>
        <el-form-item label="整改状态" prop="rectifyStatus">
          <el-select v-model="form.rectifyStatus" placeholder="请选择整改状态" style="width: 100%">
            <el-option label="无需整改" :value="0" />
            <el-option label="待整改" :value="1" />
            <el-option label="整改中" :value="2" />
            <el-option label="已整改" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="整改截止日期">
          <el-date-picker v-model="form.rectifyDeadline" type="date" placeholder="请选择整改截止日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="整改结果">
          <el-input v-model="form.rectifyResult" type="textarea" :rows="3" placeholder="请输入整改结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSupervisionList, saveSupervision, deleteSupervision, getUserList } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isSupervisor, isOwner } from '@/utils/permission'

// 当前登录用户
const userInfo = JSON.parse(localStorage.getItem('userInfo'))

// 可新增检查记录：仅监管/管理员
const canAdd = computed(() => isSupervisor())
// 某行是否可编辑：管理员全部；监管仅限自己创建的
const canEditRow = (row) => isAdmin() || isOwner(row, 'supervisorId')

// 被检查单位用户选项（角色为3或4的用户）
const targetUserOptions = ref([])

// 搜索表单
const searchForm = reactive({
  checkResult: '',
  rectifyStatus: ''
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 弹窗控制
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 表单数据
const form = ref({
  id: null,
  targetUserId: '',
  checkDate: '',
  checkType: '',
  checkResult: '',
  problemDesc: '',
  rectifyStatus: 0,
  rectifyDeadline: '',
  rectifyResult: '',
  supervisorId: userInfo?.id
})

// 表单校验规则
const rules = {
  targetUserId: [{ required: true, message: '请选择被检查单位', trigger: 'change' }],
  checkDate: [{ required: true, message: '请选择检查日期', trigger: 'change' }],
  checkType: [{ required: true, message: '请输入检查类型', trigger: 'blur' }],
  checkResult: [{ required: true, message: '请选择检查结果', trigger: 'change' }],
  rectifyStatus: [{ required: true, message: '请选择整改状态', trigger: 'change' }]
}

/** 检查结果标签颜色 */
const resultTagType = (result) => {
  const map = { pass: 'success', fail: 'danger', rectify: 'warning' }
  return map[result] || ''
}

/** 检查结果文字 */
const resultText = (result) => {
  const map = { pass: '合格', fail: '不合格', rectify: '需整改' }
  return map[result] || result
}

/** 整改状态标签颜色 */
const rectifyTagType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: '', 3: 'success' }
  return map[status] ?? ''
}

/** 整改状态文字 */
const rectifyStatusText = (status) => {
  const map = { 0: '无需整改', 1: '待整改', 2: '整改中', 3: '已整改' }
  return map[status] ?? ''
}

/** 加载监管记录列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getSupervisionList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载监管记录列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 加载被检查单位用户列表（角色3和4） */
const loadTargetUsers = async () => {
  try {
    const res3 = await getUserList({ pageNum: 1, pageSize: 1000, roleId: 3 })
    const res4 = await getUserList({ pageNum: 1, pageSize: 1000, roleId: 4 })
    const list3 = res3.data.records || res3.data.list || []
    const list4 = res4.data.records || res4.data.list || []
    // 合并并去重
    const map = new Map()
    ;[...list3, ...list4].forEach(u => map.set(u.id, u))
    targetUserOptions.value = Array.from(map.values())
  } catch (e) {
    console.error('加载用户列表失败', e)
  }
}

/** 重置搜索条件 */
const resetSearch = () => {
  searchForm.checkResult = ''
  searchForm.rectifyStatus = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  form.value = {
    id: null,
    targetUserId: '',
    checkDate: '',
    checkType: '',
    checkResult: '',
    problemDesc: '',
    rectifyStatus: 0,
    rectifyDeadline: '',
    rectifyResult: '',
    supervisorId: userInfo?.id
  }
}

/** 新增监管记录 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑监管记录 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  form.value = {
    id: row.id,
    targetUserId: row.targetUserId,
    checkDate: row.checkDate,
    checkType: row.checkType,
    checkResult: row.checkResult,
    problemDesc: row.problemDesc,
    rectifyStatus: row.rectifyStatus,
    rectifyDeadline: row.rectifyDeadline,
    rectifyResult: row.rectifyResult,
    supervisorId: row.supervisorId
  }
  dialogVisible.value = true
}

/** 删除监管记录 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该监管记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteSupervision(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveSupervision({ ...form.value })
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存监管记录失败', e)
    }
  })
}

onMounted(() => {
  loadData()
  loadTargetUsers()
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
</style>
