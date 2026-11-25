<template>
  <!-- 处理记录页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.handleType" placeholder="处理方式" clearable style="width: 200px">
        <el-option label="打折" value="discount" />
        <el-option label="下架" value="remove" />
        <el-option label="销毁" value="destroy" />
        <el-option label="捐赠" value="donate" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canAdd" type="success" @click="handleAdd">新增记录</el-button>
    </div>

    <!-- 处理记录表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="foodName" label="食品名称" />
      <el-table-column prop="batchNo" label="批次号" />
      <el-table-column label="处理方式">
        <template #default="{ row }">
          <el-tag :type="handleTagType(row.handleType)">
            {{ handleTypeText(row.handleType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handleQuantity" label="处理数量" />
      <el-table-column label="处理日期">
        <template #default="{ row }">{{ formatDate(row.handleDate) }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="userName" label="处理人" />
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑处理记录' : '新增处理记录'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="食品" prop="foodId">
          <el-select v-model="form.foodId" placeholder="请选择食品" filterable style="width: 100%">
            <el-option v-for="f in foodOptions" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存ID" prop="stockId">
          <el-input v-model="form.stockId" placeholder="请输入关联库存ID" />
        </el-form-item>
        <el-form-item label="处理方式" prop="handleType">
          <el-select v-model="form.handleType" placeholder="请选择处理方式" style="width: 100%">
            <el-option label="打折" value="discount" />
            <el-option label="下架" value="remove" />
            <el-option label="销毁" value="destroy" />
            <el-option label="捐赠" value="donate" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理数量" prop="handleQuantity">
          <el-input-number v-model="form.handleQuantity" :min="1" />
        </el-form-item>
        <el-form-item label="处理日期" prop="handleDate">
          <el-date-picker v-model="form.handleDate" type="date" placeholder="请选择处理日期" value-format="YYYY-MM-DD" style="width: 100%" />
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
import { getHandleList, saveHandle, deleteHandle, getFoodList } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isMerchant, isOwner } from '@/utils/permission'

// 当前登录用户
const userInfo = JSON.parse(localStorage.getItem('userInfo'))

// 可新增：仅企业/商户及管理员
const canAdd = computed(() => isMerchant() || isAdmin())
// 某行是否可编辑
const canEditRow = (row) => isAdmin() || (isMerchant() && isOwner(row, 'userId'))

// 食品选项列表
const foodOptions = ref([])

// 搜索表单
const searchForm = reactive({
  handleType: ''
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
  stockId: '',
  handleType: '',
  handleQuantity: 1,
  handleDate: '',
  remark: '',
  userId: userInfo?.id
})

// 表单校验规则
const rules = {
  foodId: [{ required: true, message: '请选择食品', trigger: 'change' }],
  stockId: [{ required: true, message: '请输入库存ID', trigger: 'blur' }],
  handleType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
  handleQuantity: [{ required: true, message: '请输入处理数量', trigger: 'blur' }],
  handleDate: [{ required: true, message: '请选择处理日期', trigger: 'change' }]
}

/** 处理方式标签颜色 */
const handleTagType = (type) => {
  const map = { discount: 'warning', remove: 'info', destroy: 'danger', donate: 'success' }
  return map[type] || ''
}

/** 处理方式文字 */
const handleTypeText = (type) => {
  const map = { discount: '打折', remove: '下架', destroy: '销毁', donate: '捐赠' }
  return map[type] || type
}

/** 加载处理记录列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getHandleList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载处理记录列表失败', e)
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
  searchForm.handleType = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  form.value = {
    id: null,
    foodId: '',
    stockId: '',
    handleType: '',
    handleQuantity: 1,
    handleDate: '',
    remark: '',
    userId: userInfo?.id
  }
}

/** 新增处理记录 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑处理记录 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  form.value = {
    id: row.id,
    foodId: row.foodId,
    stockId: row.stockId,
    handleType: row.handleType,
    handleQuantity: row.handleQuantity,
    handleDate: row.handleDate,
    remark: row.remark,
    userId: row.userId
  }
  dialogVisible.value = true
}

/** 删除处理记录 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该处理记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteHandle(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveHandle({ ...form.value })
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存处理记录失败', e)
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
