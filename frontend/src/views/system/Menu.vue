<template>
  <!-- 菜单管理页面 - 树形表格展示 -->
  <div class="page-container">
    <!-- 操作栏 -->
    <div class="search-bar">
      <el-button type="success" @click="handleAdd(null)">新增菜单</el-button>
    </div>

    <!-- 菜单树形表格 -->
    <el-table :data="tableData" border stripe row-key="id" v-loading="loading" default-expand-all>
      <el-table-column prop="name" label="菜单名称" />
      <el-table-column prop="path" label="路由路径" />
      <el-table-column prop="component" label="组件路径" />
      <el-table-column prop="icon" label="图标" />
      <el-table-column prop="sortOrder" label="排序" width="60" />
      <el-table-column label="类型">
        <template #default="{ row }">
          <el-tag :type="row.menuType === 0 ? '' : 'success'">
            {{ row.menuType === 0 ? '目录' : '菜单' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleAdd(row.id)">新增子菜单</el-button>
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="560px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="parentMenuOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="无（顶级菜单）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由路径（如/system/user）" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径（如system/User）" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否可见">
          <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" active-text="显示" inactive-text="隐藏" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllMenus, saveMenu, deleteMenu } from '@/api'
import { formatDate } from '@/utils/date'

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 弹窗控制
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 上级菜单选项（带顶级选项）
const parentMenuOptions = ref([])

// 表单数据
const form = reactive({
  id: null,
  parentId: null,
  name: '',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  menuType: 1,
  visible: 1,
  status: 1
})

// 表单校验规则
const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

/** 过滤掉"菜单管理"菜单节点 */
const filterMenuTree = (menus) => {
  return menus
    .filter(item => item.name !== '菜单管理')
    .map(item => ({
      ...item,
      children: item.children ? filterMenuTree(item.children) : []
    }))
}

/** 加载菜单树数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAllMenus()
    // 过滤掉菜单管理节点
    tableData.value = filterMenuTree(res.data || [])
  } catch (e) {
    console.error('加载菜单列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  form.id = null
  form.parentId = null
  form.name = ''
  form.path = ''
  form.component = ''
  form.icon = ''
  form.sortOrder = 0
  form.menuType = 1
  form.visible = 1
  form.status = 1
}

/** 新增菜单（parentId为null则为顶级菜单） */
const handleAdd = (parentId) => {
  resetForm()
  isEdit.value = false
  form.parentId = parentId
  // 构建上级菜单选项
  parentMenuOptions.value = tableData.value
  dialogVisible.value = true
}

/** 编辑菜单 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId,
    name: row.name,
    path: row.path,
    component: row.component,
    icon: row.icon,
    sortOrder: row.sortOrder,
    menuType: row.menuType,
    visible: row.visible,
    status: row.status
  })
  parentMenuOptions.value = tableData.value
  dialogVisible.value = true
}

/** 删除菜单 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该菜单吗？删除后子菜单也将被删除', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteMenu(id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await saveMenu({ ...form })
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error('保存菜单失败', e)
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
</style>
