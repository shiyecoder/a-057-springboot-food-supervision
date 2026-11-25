<template>
  <!-- 库存操作记录页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.recordType" placeholder="操作类型" clearable style="width: 200px">
        <el-option label="入库" :value="1" />
        <el-option label="出库" :value="2" />
        <el-option label="盘点" :value="3" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canAdd" type="success" @click="handleAdd">新增记录</el-button>
    </div>

    <!-- 记录表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="foodName" label="食品名称" />
      <el-table-column label="操作类型">
        <template #default="{ row }">
          <el-tag :type="recordTagType(row.recordType)">
            {{ recordTypeText(row.recordType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" />
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="userName" label="操作人" />
      <el-table-column label="操作时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="canEditRow(row)" type="danger" link @click="handleDelete(row.id)">删除</el-button>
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

    <!-- 新增弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增操作记录" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="食品" prop="foodId">
          <el-select v-model="form.foodId" placeholder="请选择食品" filterable style="width: 100%">
            <el-option v-for="f in foodOptions" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型" prop="recordType">
          <el-select v-model="form.recordType" placeholder="请选择操作类型" style="width: 100%">
            <el-option label="入库" :value="1" />
            <el-option label="出库" :value="2" />
            <el-option label="盘点" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
import { getStockRecordList, saveStockRecord, deleteStockRecord, getFoodList } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isMerchant, isOwner } from '@/utils/permission'

// 当前登录用户
const userInfo = JSON.parse(localStorage.getItem('userInfo'))

// 可新增记录：仅企业/商户及管理员
const canAdd = computed(() => isMerchant() || isAdmin())
// 删除限制：管理员全部；企业/商户仅自己的记录
const canEditRow = (row) => isAdmin() || (isMerchant() && isOwner(row, 'userId'))

// 食品选项列表
const foodOptions = ref([])

// 搜索表单
const searchForm = reactive({
  recordType: ''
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
const formRef = ref(null)

// 表单数据
const form = ref({
  foodId: '',
  recordType: '',
  quantity: 1,
  remark: '',
  userId: userInfo?.id
})

// 表单校验规则
const rules = {
  foodId: [{ required: true, message: '请选择食品', trigger: 'change' }],
  recordType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

/** 操作类型标签颜色 */
const recordTagType = (type) => {
  if (type === 1) return ''
  if (type === 2) return 'warning'
  return 'info'
}

/** 操作类型文字 */
const recordTypeText = (type) => {
  if (type === 1) return '入库'
  if (type === 2) return '出库'
  return '盘点'
}

/** 加载记录列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockRecordList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载库存记录列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 加载食品选项 */
const loadFoodOptions = async () => {
  try {
    const res = await getFoodList({ pageNum: 1, pageSize: 1000 })
    foodOptions.value = res.data.records || res.data.list || []
  } catch (e) {
    console.error('加载食品列表失败', e)
  }
}

/** 重置搜索条件 */
const resetSearch = () => {
  searchForm.recordType = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  form.value = {
    foodId: '',
    recordType: '',
    quantity: 1,
    remark: '',
    userId: userInfo?.id
  }
}

/** 新增记录 */
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

/** 删除记录 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该操作记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteStockRecord(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveStockRecord({ ...form.value })
      ElMessage.success('新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存库存记录失败', e)
    }
  })
}

onMounted(() => {
  loadData()
  loadFoodOptions()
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
