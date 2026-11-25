<template>
  <!-- 消费者端：卡片式食品浏览 -->
  <div v-if="isConsumer" class="consumer-food-page">
    <div class="page-header">
      <h2 class="page-title">食品信息查询</h2>
      <p class="page-desc">浏览在售食品信息，了解品牌、规格、保质期等详情</p>
    </div>
    <div class="consumer-search">
      <div class="search-input-wrap">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input v-model="searchForm.name" placeholder="搜索食品名称…" clearable class="search-main" @keyup.enter="loadData" />
      </div>
      <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable class="search-select">
        <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" class="search-btn" @click="loadData">搜索</el-button>
      <el-button class="reset-btn" @click="resetSearch">重置</el-button>
    </div>
    <div v-loading="loading" class="food-grid">
      <div v-for="item in tableData" :key="item.id" class="food-card" @click="showFoodDetail(item)">
        <div class="card-img">
          <el-image v-if="item.image" :src="item.image" fit="cover" class="card-cover" />
          <div v-else class="card-cover-empty">
            <el-icon :size="32" color="#c0c4cc"><Dish /></el-icon>
          </div>
          <el-tag class="card-category" size="small" effect="dark">{{ item.categoryName || '未分类' }}</el-tag>
        </div>
        <div class="card-body">
          <h4 class="card-name">{{ item.name }}</h4>
          <div class="card-meta">
            <span v-if="item.brand" class="meta-item">{{ item.brand }}</span>
            <span v-if="item.specification" class="meta-item">{{ item.specification }}</span>
          </div>
          <div class="card-bottom">
            <span class="card-price">¥{{ item.price }}</span>
            <span class="card-shelf">保质期 {{ item.shelfLife }} 天</span>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无食品数据" :image-size="80" class="food-empty" />
    </div>
    <div class="consumer-pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        :total="total"
        layout="total, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        background
        small
      />
    </div>
    <!-- 食品详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detailItem.name" width="520px" destroy-on-close class="food-detail-dialog">
      <div class="detail-cover-wrap">
        <el-image v-if="detailItem.image" :src="detailItem.image" fit="cover" class="detail-cover" :preview-src-list="[detailItem.image]" preview-teleported />
        <div v-else class="detail-cover-empty"><el-icon :size="48" color="#c0c4cc"><Dish /></el-icon></div>
      </div>
      <div class="detail-info">
        <div class="detail-row"><span class="detail-label">分类</span><span>{{ detailItem.categoryName || '-' }}</span></div>
        <div class="detail-row"><span class="detail-label">品牌</span><span>{{ detailItem.brand || '-' }}</span></div>
        <div class="detail-row"><span class="detail-label">规格</span><span>{{ detailItem.specification || '-' }}</span></div>
        <div class="detail-row"><span class="detail-label">单位</span><span>{{ detailItem.unit || '-' }}</span></div>
        <div class="detail-row"><span class="detail-label">单价</span><span class="price-val">¥{{ detailItem.price }}</span></div>
        <div class="detail-row"><span class="detail-label">保质期</span><span>{{ detailItem.shelfLife }} 天</span></div>
        <div class="detail-row"><span class="detail-label">所属企业</span><span>{{ detailItem.enterpriseName || '-' }}</span></div>
        <div v-if="detailItem.description" class="detail-row detail-desc"><span class="detail-label">描述</span><span>{{ detailItem.description }}</span></div>
      </div>
    </el-dialog>
  </div>

  <!-- 管理后台：表格式管理 -->
  <div v-else class="page-container">
    <div class="search-bar">
      <el-input v-model="searchForm.name" placeholder="请输入食品名称" clearable style="width: 200px" />
      <el-select v-model="searchForm.categoryId" placeholder="选择分类" clearable style="width: 200px">
        <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 200px">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button v-if="canAdd" type="success" @click="handleAdd">新增食品</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="食品名称" />
      <el-table-column prop="categoryName" label="分类" />
      <el-table-column prop="brand" label="品牌" />
      <el-table-column prop="specification" label="规格" />
      <el-table-column prop="unit" label="单位" />
      <el-table-column prop="price" label="单价" />
      <el-table-column prop="shelfLife" label="保质期(天)" />
      <el-table-column prop="enterpriseName" label="所属企业" />
      <el-table-column label="食品图片">
        <template #default="{ row }">
          <el-image v-if="row.image" :src="row.image" :preview-src-list="[row.image]" preview-teleported style="width: 60px; height: 60px" fit="cover" />
          <span v-else>暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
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
    <div class="pagination-box">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑食品' : '新增食品'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="食品名称" prop="name"><el-input v-model="form.name" placeholder="请输入食品名称" /></el-form-item>
        <el-form-item label="食品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌"><el-input v-model="form.brand" placeholder="请输入品牌" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="form.specification" placeholder="请输入规格" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="form.unit" placeholder="请输入单位" /></el-form-item>
        <el-form-item label="单价" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" :step="0.1" /></el-form-item>
        <el-form-item label="保质期(天)" prop="shelfLife"><el-input-number v-model="form.shelfLife" :min="1" :max="9999" /></el-form-item>
        <el-form-item label="食品图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUploadSuccess" accept="image/*">
            <el-image v-if="form.image" :src="form.image" style="width: 120px; height: 120px; display: block;" fit="cover" />
            <div v-else class="upload-placeholder"><el-icon :size="28"><Plus /></el-icon><span>上传图片</span></div>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入食品描述" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" /></el-form-item>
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
import { Plus, Search, Dish } from '@element-plus/icons-vue'
import { getFoodList, saveFood, deleteFood, getAllCategories } from '@/api'
import { formatDate } from '@/utils/date'
import { isAdmin, isMerchant, isOwner } from '@/utils/permission'

const userInfo = JSON.parse(localStorage.getItem('userInfo'))
const isConsumer = computed(() => userInfo?.roleKey === 'consumer')
// 可新增：仅企业/商户及管理员（监管人员不能新增其它人食品）
const canAdd = computed(() => isMerchant() || isAdmin())
// 某行是否可编辑：管理员全部；企业/商户仅限自己的记录
const canEditRow = (row) => isAdmin() || (isMerchant() && isOwner(row, 'enterpriseId'))

const searchForm = reactive({ name: '', categoryId: '', status: '' })
const pageNum = ref(1)
const pageSize = ref(isConsumer.value ? 12 : 10)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const categoryOptions = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = ref({
  id: null, name: '', categoryId: '', brand: '', specification: '',
  unit: '', price: 0, shelfLife: 1, image: '', description: '',
  enterpriseId: userInfo?.id, status: 1
})

const rules = {
  name: [{ required: true, message: '请输入食品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择食品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  shelfLife: [{ required: true, message: '请输入保质期', trigger: 'blur' }]
}

const detailVisible = ref(false)
const detailItem = ref({})
const showFoodDetail = (item) => { detailItem.value = item; detailVisible.value = true }

const loadData = async () => {
  loading.value = true
  try {
    const res = await getFoodList({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm })
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { console.error('加载食品列表失败', e) } finally { loading.value = false }
}

const loadCategories = async () => {
  try { const res = await getAllCategories(); categoryOptions.value = res.data || [] } catch (e) { console.error('加载分类列表失败', e) }
}

const resetSearch = () => { searchForm.name = ''; searchForm.categoryId = ''; searchForm.status = ''; pageNum.value = 1; loadData() }
const resetForm = () => { form.value = { id: null, name: '', categoryId: '', brand: '', specification: '', unit: '', price: 0, shelfLife: 1, image: '', description: '', enterpriseId: userInfo?.id, status: 1 } }
const handleUploadSuccess = (res) => { if (res.code === 200) form.value.image = res.data }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogVisible.value = true }
const handleEdit = (row) => { resetForm(); isEdit.value = true; form.value = { id: row.id, name: row.name, categoryId: row.categoryId, brand: row.brand, specification: row.specification, unit: row.unit, price: row.price, shelfLife: row.shelfLife, image: row.image, description: row.description, enterpriseId: row.enterpriseId, status: row.status }; dialogVisible.value = true }
const handleDelete = (id) => { ElMessageBox.confirm('确认删除该食品吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => { await deleteFood(id); ElMessage.success('删除成功'); loadData() }).catch(() => {}) }
const submitForm = () => { formRef.value.validate(async (valid) => { if (!valid) return; try { await saveFood({ ...form.value }); ElMessage.success(isEdit.value ? '编辑成功' : '新增成功'); dialogVisible.value = false; loadData() } catch (e) { console.error('保存食品失败', e) } }) }

onMounted(() => { loadData(); loadCategories() })
</script>

<style scoped>
/* ========== 消费者端样式 ========== */
.consumer-food-page {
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
.food-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  min-height: 200px;
}
.food-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.22s, box-shadow 0.22s;
  box-shadow: 0 1px 6px rgba(0,0,0,0.06);
}
.food-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}
.card-img {
  position: relative;
  height: 170px;
  background: #f5f7fa;
  overflow: hidden;
}
.card-cover {
  width: 100%;
  height: 100%;
  display: block;
}
.card-cover-empty {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}
.card-category {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(46,125,94,0.88);
  border: none;
  font-size: 11px;
  letter-spacing: 0.5px;
}
.card-body {
  padding: 14px 16px 16px;
}
.card-name {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
  min-height: 20px;
}
.meta-item {
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 4px;
}
.card-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-price {
  font-size: 18px;
  font-weight: 700;
  color: #e74c3c;
}
.card-shelf {
  font-size: 12px;
  color: #b0b8c1;
}
.food-empty {
  grid-column: 1 / -1;
}
.consumer-pagination {
  display: flex;
  justify-content: center;
  margin-top: 28px;
  padding-bottom: 10px;
}

/* 详情弹窗 */
.detail-cover-wrap {
  width: 100%;
  height: 240px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
  margin-bottom: 20px;
}
.detail-cover {
  width: 100%;
  height: 100%;
  display: block;
}
.detail-cover-empty {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.detail-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.detail-row {
  display: flex;
  align-items: baseline;
  font-size: 14px;
  color: #303133;
}
.detail-label {
  width: 72px;
  flex-shrink: 0;
  color: #909399;
  font-size: 13px;
}
.price-val {
  color: #e74c3c;
  font-weight: 600;
  font-size: 16px;
}
.detail-desc span:last-child {
  line-height: 1.6;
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
