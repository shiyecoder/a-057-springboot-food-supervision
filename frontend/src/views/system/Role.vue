<template>
  <!-- 角色管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable style="width: 200px" />
      <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 200px">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="success" @click="handleAdd">新增角色</el-button>
    </div>

    <!-- 角色表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="roleName" label="角色名称" />
      <el-table-column prop="roleKey" label="角色标识" />
      <el-table-column prop="description" label="描述" />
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
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleAssignMenus(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="520px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入角色标识（如admin）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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

    <!-- 分配菜单弹窗 -->
    <el-dialog v-model="menuDialogVisible" title="分配菜单" width="480px" destroy-on-close>
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        check-strictly
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssignMenus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, saveRole, deleteRole, getAllMenus, getMenuIdsByRole, assignMenus } from '@/api'
import { formatDate } from '@/utils/date'

// 搜索表单
const searchForm = reactive({
  roleName: '',
  status: ''
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 角色表单弹窗控制
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 角色表单数据
const form = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

// 表单校验规则
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 菜单分配弹窗
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

/** 过滤掉"菜单管理"菜单节点 */
const filterMenuTree = (menus) => {
  return menus
    .filter(item => item.name !== '菜单管理')
    .map(item => ({
      ...item,
      children: item.children ? filterMenuTree(item.children) : []
    }))
}

/** 加载角色列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getRoleList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载角色列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 重置搜索条件 */
const resetSearch = () => {
  searchForm.roleName = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单 */
const resetForm = () => {
  form.id = null
  form.roleName = ''
  form.roleKey = ''
  form.description = ''
  form.status = 1
}

/** 新增角色 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑角色 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

/** 删除角色 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该角色吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteRole(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交角色表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveRole({ ...form })
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存角色失败', e)
    }
  })
}

/** 打开分配菜单弹窗 */
const handleAssignMenus = async (row) => {
  currentRoleId.value = row.id
  checkedMenuIds.value = []
  try {
    // 加载全部菜单树，过滤掉菜单管理
    const menuRes = await getAllMenus()
    menuTreeData.value = filterMenuTree(menuRes.data || [])
    // 加载当前角色已有的菜单ID
    const idRes = await getMenuIdsByRole(row.id)
    checkedMenuIds.value = idRes.data || []
    menuDialogVisible.value = true
  } catch (e) {
    console.error('加载菜单数据失败', e)
  }
}

/** 提交菜单分配 */
const submitAssignMenus = async () => {
  try {
    // 获取选中和半选中的菜单ID
    const checked = menuTreeRef.value.getCheckedKeys()
    const halfChecked = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checked, ...halfChecked]
    await assignMenus({ roleId: currentRoleId.value, menuIds })
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } catch (e) {
    console.error('分配菜单失败', e)
  }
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
