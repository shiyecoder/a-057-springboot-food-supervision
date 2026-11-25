<template>
  <!-- 食品分类管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchForm.name" placeholder="请输入分类名称" clearable style="width: 200px" />
      <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 200px">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canManage" type="success" @click="handleAdd">新增分类</el-button>
    </div>

    <!-- 分类表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column label="分类图片">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="row.image"
            :preview-src-list="[row.image]"
            preview-teleported
            style="width: 60px; height: 60px"
            fit="cover"
          />
          <span v-else>暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column v-if="canManage" label="操作" width="200">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="520px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类图片">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            accept="image/*"
          >
            <el-image v-if="form.image" :src="form.image" style="width: 120px; height: 120px; display: block;" fit="cover" />
            <div v-else class="upload-placeholder">
              <el-icon :size="28"><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入分类描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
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
import { Plus } from '@element-plus/icons-vue'
import { getCategoryList, saveCategory, deleteCategory } from '@/api'
import { formatDate } from '@/utils/date'
import { isSupervisor } from '@/utils/permission'

// 仅监管人员/管理员可增、删、改分类
const canManage = computed(() => isSupervisor())

// 搜索表单
const searchForm = reactive({
  name: '',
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
  name: '',
  image: '',
  description: '',
  sortOrder: 0,
  status: 1
})

// 表单校验规则
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

/** 加载分类列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getCategoryList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载分类列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 重置搜索条件 */
const resetSearch = () => {
  searchForm.name = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    image: '',
    description: '',
    sortOrder: 0,
    status: 1
  }
}

/** 图片上传成功回调 */
const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.value.image = res.data
  }
}

/** 新增分类 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑分类 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  form.value = {
    id: row.id,
    name: row.name,
    image: row.image,
    description: row.description,
    sortOrder: row.sortOrder,
    status: row.status
  }
  dialogVisible.value = true
}

/** 删除分类 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该分类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteCategory(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveCategory({ ...form.value })
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存分类失败', e)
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
  border-color: #1a5276;
  color: #1a5276;
}
</style>
