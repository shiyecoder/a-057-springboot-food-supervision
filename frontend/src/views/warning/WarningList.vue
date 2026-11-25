<template>
  <!-- 临期预警列表页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.warningStatus" placeholder="预警状态" clearable style="width: 200px">
        <el-option label="临期" :value="1" />
        <el-option label="已过期" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 预警表格 -->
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
      <el-table-column label="剩余天数">
        <template #default="{ row }">
          <span :style="{ color: row.remainDays < 0 ? '#e74c3c' : row.remainDays <= 7 ? '#e67e22' : '' }">
            {{ row.remainDays }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="预警状态">
        <template #default="{ row }">
          <el-tag :type="row.warningStatus === 1 ? 'warning' : 'danger'">
            {{ row.warningStatus === 1 ? '临期' : '已过期' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="所属用户" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="canHandleRow(row)" type="primary" link @click="handleProcess(row)">处理</el-button>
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

    <!-- 处理弹窗 -->
    <el-dialog v-model="dialogVisible" title="临期食品处理" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="食品名称">
          <el-input :model-value="currentRow.foodName" disabled />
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
          <el-input-number v-model="form.handleQuantity" :min="1" :max="currentRow.quantity" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getWarningList, saveHandle } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isMerchant, isOwner } from '@/utils/permission'

// 当前登录用户
const userInfo = JSON.parse(localStorage.getItem('userInfo'))

// 某行是否可处理：管理员全部；企业/商户仅自家库存
const canHandleRow = (row) => isAdmin() || (isMerchant() && isOwner(row, 'userId'))

// 搜索表单
const searchForm = reactive({
  warningStatus: ''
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

// 当前选中行（用于处理弹窗展示信息）
const currentRow = ref({})

// 处理表单数据
const form = ref({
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
  handleType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
  handleQuantity: [
    { required: true, message: '请输入处理数量', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        const max = currentRow.value?.quantity ?? 0
        if (value == null || value === '') return callback(new Error('请输入处理数量'))
        if (!Number.isInteger(Number(value))) return callback(new Error('处理数量必须为整数'))
        if (Number(value) <= 0) return callback(new Error('处理数量必须大于 0'))
        if (Number(value) > Number(max)) return callback(new Error(`处理数量不能超过库存数量(${max})`))
        callback()
      },
      trigger: 'blur'
    }
  ],
  handleDate: [{ required: true, message: '请选择处理日期', trigger: 'change' }]
}

/** 加载预警列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getWarningList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载预警列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 重置搜索条件 */
const resetSearch = () => {
  searchForm.warningStatus = ''
  pageNum.value = 1
  loadData()
}

/** 打开处理弹窗 */
const handleProcess = (row) => {
  currentRow.value = row
  form.value = {
    foodId: row.foodId,
    stockId: row.id,
    handleType: '',
    handleQuantity: 1,
    handleDate: '',
    remark: '',
    userId: userInfo?.id
  }
  dialogVisible.value = true
}

/** 提交处理表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveHandle({ ...form.value })
      ElMessage.success('处理成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存处理记录失败', e)
    }
  })
}

onMounted(() => {
  loadData()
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
