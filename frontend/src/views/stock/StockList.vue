<template>
  <!-- 库存管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.foodId" placeholder="选择食品" clearable filterable style="width: 200px">
        <el-option v-for="f in foodOptions" :key="f.id" :label="f.name" :value="f.id" />
      </el-select>
      <el-select v-model="searchForm.warningStatus" placeholder="预警状态" clearable style="width: 200px">
        <el-option label="正常" :value="0" />
        <el-option label="临期" :value="1" />
        <el-option label="已过期" :value="2" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="库存状态" clearable style="width: 200px">
        <el-option label="在库" :value="1" />
        <el-option label="已处理" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canAdd" type="success" @click="handleAdd">新增库存</el-button>
    </div>

    <!-- 库存表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="foodName" label="食品名称" />
      <el-table-column prop="batchNo" label="批次号" />
      <el-table-column prop="quantity" label="数量" />
      <el-table-column label="生产日期">
        <template #default="{ row }">{{ formatDate(row.productionDate) }}</template>
      </el-table-column>
      <el-table-column label="过期日期">
        <template #default="{ row }">{{ formatDate(row.expiryDate) }}</template>
      </el-table-column>
      <el-table-column prop="warningDays" label="预警天数" />
      <el-table-column label="预警状态">
        <template #default="{ row }">
          <el-tag :type="warningTagType(row.warningStatus)">
            {{ warningStatusText(row.warningStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="剩余天数">
        <template #default="{ row }">
          <span :style="{ color: row.remainDays < 0 ? '#e74c3c' : '' }">{{ row.remainDays }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="所属用户" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '在库' : '已处理' }}
          </el-tag>
        </template>
      </el-table-column>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑库存' : '新增库存'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="食品" prop="foodId">
          <el-select v-model="form.foodId" placeholder="请选择食品" filterable style="width: 100%" :disabled="isEdit" @change="recalcExpiryDate">
            <el-option v-for="f in foodOptions" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNo">
          <el-input v-model="form.batchNo" placeholder="请输入批次号" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" />
        </el-form-item>
        <el-form-item label="生产日期" prop="productionDate">
          <el-date-picker v-model="form.productionDate" type="date" placeholder="请选择生产日期" value-format="YYYY-MM-DD" style="width: 100%" :disabled="isEdit" @change="recalcExpiryDate" />
        </el-form-item>
        <el-form-item label="过期日期" prop="expiryDate">
          <el-date-picker v-model="form.expiryDate" type="date" placeholder="根据保质期自动计算" value-format="YYYY-MM-DD" style="width: 100%" disabled />
        </el-form-item>
        <el-form-item label="预警天数" prop="warningDays">
          <el-input-number v-model="form.warningDays" :min="1" :max="365" />
        </el-form-item>
        <el-form-item label="预警状态" prop="warningStatus">
          <el-select v-model="form.warningStatus" placeholder="请选择预警状态" style="width: 100%">
            <el-option label="正常" :value="0" />
            <el-option label="临期" :value="1" />
            <el-option label="已过期" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="在库" inactive-text="已处理" />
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
import { getStockList, saveStock, deleteStock, getFoodList } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isMerchant, isOwner } from '@/utils/permission'

// 当前登录用户
const userInfo = JSON.parse(localStorage.getItem('userInfo'))

// 可新增库存：仅企业/商户及管理员
const canAdd = computed(() => isMerchant() || isAdmin())
// 某行是否可编辑：管理员全部；企业/商户仅自己的库存
const canEditRow = (row) => isAdmin() || (isMerchant() && isOwner(row, 'userId'))

// 食品选项列表
const foodOptions = ref([])

// 搜索表单
const searchForm = reactive({
  foodId: '',
  warningStatus: '',
  status: ''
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
  foodId: '',
  batchNo: '',
  quantity: 0,
  productionDate: '',
  expiryDate: '',
  warningDays: 7,
  warningStatus: 0,
  userId: userInfo?.id,
  status: 1
})

// 表单校验规则
const rules = {
  foodId: [{ required: true, message: '请选择食品', trigger: 'change' }],
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  productionDate: [{ required: true, message: '请选择生产日期', trigger: 'change' }],
  warningDays: [{ required: true, message: '请输入预警天数', trigger: 'blur' }]
}

/** 根据选择的食品保质期与生产日期，自动计算过期日期 */
const recalcExpiryDate = () => {
  if (isEdit.value) return
  if (!form.value.foodId || !form.value.productionDate) {
    form.value.expiryDate = ''
    return
  }
  const food = foodOptions.value.find(f => f.id === form.value.foodId)
  if (!food || !food.shelfLife) {
    form.value.expiryDate = ''
    return
  }
  const prod = new Date(form.value.productionDate)
  if (isNaN(prod.getTime())) return
  prod.setDate(prod.getDate() + Number(food.shelfLife))
  const y = prod.getFullYear()
  const m = String(prod.getMonth() + 1).padStart(2, '0')
  const d = String(prod.getDate()).padStart(2, '0')
  form.value.expiryDate = `${y}-${m}-${d}`
}

/** 预警状态标签颜色 */
const warningTagType = (status) => {
  if (status === 0) return 'success'
  if (status === 1) return 'warning'
  return 'danger'
}

/** 预警状态文字 */
const warningStatusText = (status) => {
  if (status === 0) return '正常'
  if (status === 1) return '临期'
  return '已过期'
}

/** 加载库存列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载库存列表失败', e)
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
  searchForm.foodId = ''
  searchForm.warningStatus = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  form.value = {
    id: null,
    foodId: '',
    batchNo: '',
    quantity: 0,
    productionDate: '',
    expiryDate: '',
    warningDays: 7,
    warningStatus: 0,
    userId: userInfo?.id,
    status: 1
  }
}

/** 新增库存 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑库存 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  form.value = {
    id: row.id,
    foodId: row.foodId,
    batchNo: row.batchNo,
    quantity: row.quantity,
    productionDate: row.productionDate,
    expiryDate: row.expiryDate,
    warningDays: row.warningDays,
    warningStatus: row.warningStatus,
    userId: row.userId,
    status: row.status
  }
  dialogVisible.value = true
}

/** 删除库存 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该库存记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteStock(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveStock({ ...form.value })
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存库存失败', e)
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
