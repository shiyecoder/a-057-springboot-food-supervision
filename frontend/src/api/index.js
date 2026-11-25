/**
 * API 接口统一管理
 * 所有后端接口在此统一定义，方便维护和管理
 */
import request from '@/utils/request'

// ==================== 用户相关接口 ====================
/** 用户登录 */
export const login = (data) => request.post('/api/user/login', data)
/** 用户注册 */
export const register = (data) => request.post('/api/user/register', data)
/** 获取用户列表（分页） */
export const getUserList = (params) => request.get('/api/user/list', { params })
/** 获取用户详情 */
export const getUserInfo = (id) => request.get(`/api/user/info/${id}`)
/** 保存用户（新增/编辑） */
export const saveUser = (data) => request.post('/api/user/save', data)
/** 删除用户 */
export const deleteUser = (id) => request.delete(`/api/user/delete/${id}`)
/** 修改密码 */
export const updatePassword = (data) => request.put('/api/user/updatePassword', data)
/** 修改个人信息 */
export const updateProfile = (data) => request.put('/api/user/updateProfile', data)
/** 用户角色分布统计 */
export const countByRole = () => request.get('/api/user/countByRole')

// ==================== 角色相关接口 ====================
/** 获取角色列表（分页） */
export const getRoleList = (params) => request.get('/api/role/list', { params })
/** 获取所有角色 */
export const getAllRoles = () => request.get('/api/role/all')
/** 获取角色详情 */
export const getRoleInfo = (id) => request.get(`/api/role/info/${id}`)
/** 保存角色 */
export const saveRole = (data) => request.post('/api/role/save', data)
/** 删除角色 */
export const deleteRole = (id) => request.delete(`/api/role/delete/${id}`)
/** 为角色分配菜单 */
export const assignMenus = (data) => request.post('/api/role/assignMenus', data)

// ==================== 菜单相关接口 ====================
/** 获取所有菜单（树形结构） */
export const getAllMenus = () => request.get('/api/menu/all')
/** 获取菜单详情 */
export const getMenuInfo = (id) => request.get(`/api/menu/info/${id}`)
/** 根据角色获取菜单树 */
export const getMenusByRole = (roleId) => request.get(`/api/menu/listByRole/${roleId}`)
/** 根据角色获取菜单ID列表 */
export const getMenuIdsByRole = (roleId) => request.get(`/api/menu/idsByRole/${roleId}`)
/** 保存菜单 */
export const saveMenu = (data) => request.post('/api/menu/save', data)
/** 删除菜单 */
export const deleteMenu = (id) => request.delete(`/api/menu/delete/${id}`)

// ==================== 食品分类接口 ====================
/** 获取分类列表（分页） */
export const getCategoryList = (params) => request.get('/api/category/list', { params })
/** 获取所有分类 */
export const getAllCategories = () => request.get('/api/category/all')
/** 获取分类详情 */
export const getCategoryInfo = (id) => request.get(`/api/category/info/${id}`)
/** 保存分类 */
export const saveCategory = (data) => request.post('/api/category/save', data)
/** 删除分类 */
export const deleteCategory = (id) => request.delete(`/api/category/delete/${id}`)

// ==================== 食品信息接口 ====================
/** 获取食品列表（分页） */
export const getFoodList = (params) => request.get('/api/food/list', { params })
/** 获取食品详情 */
export const getFoodInfo = (id) => request.get(`/api/food/info/${id}`)
/** 保存食品 */
export const saveFood = (data) => request.post('/api/food/save', data)
/** 删除食品 */
export const deleteFood = (id) => request.delete(`/api/food/delete/${id}`)
/** 食品分类统计 */
export const countByCategory = () => request.get('/api/food/countByCategory')

// ==================== 库存相关接口 ====================
/** 获取库存列表（分页） */
export const getStockList = (params) => request.get('/api/stock/list', { params })
/** 获取库存详情 */
export const getStockInfo = (id) => request.get(`/api/stock/info/${id}`)
/** 保存库存 */
export const saveStock = (data) => request.post('/api/stock/save', data)
/** 删除库存 */
export const deleteStock = (id) => request.delete(`/api/stock/delete/${id}`)
/** 获取预警列表 */
export const getWarningList = (params) => request.get('/api/stock/warning', { params })
/** 预警状态统计 */
export const countByWarning = () => request.get('/api/stock/countByWarning')

// ==================== 库存记录接口 ====================
/** 获取库存记录列表（分页） */
export const getStockRecordList = (params) => request.get('/api/stockRecord/list', { params })
/** 保存库存记录 */
export const saveStockRecord = (data) => request.post('/api/stockRecord/save', data)
/** 删除库存记录 */
export const deleteStockRecord = (id) => request.delete(`/api/stockRecord/delete/${id}`)

// ==================== 临期处理记录接口 ====================
/** 获取处理记录列表（分页） */
export const getHandleList = (params) => request.get('/api/expiryHandle/list', { params })
/** 获取处理记录详情 */
export const getHandleInfo = (id) => request.get(`/api/expiryHandle/info/${id}`)
/** 保存处理记录 */
export const saveHandle = (data) => request.post('/api/expiryHandle/save', data)
/** 删除处理记录 */
export const deleteHandle = (id) => request.delete(`/api/expiryHandle/delete/${id}`)
/** 处理方式统计 */
export const countByHandleType = () => request.get('/api/expiryHandle/countByType')

// ==================== 监管检查接口 ====================
/** 获取监管记录列表（分页） */
export const getSupervisionList = (params) => request.get('/api/supervision/list', { params })
/** 获取监管记录详情 */
export const getSupervisionInfo = (id) => request.get(`/api/supervision/info/${id}`)
/** 保存监管记录 */
export const saveSupervision = (data) => request.post('/api/supervision/save', data)
/** 删除监管记录 */
export const deleteSupervision = (id) => request.delete(`/api/supervision/delete/${id}`)
/** 检查结果统计 */
export const countByCheckResult = () => request.get('/api/supervision/countByResult')

// ==================== 整改通知接口 ====================
/** 获取整改通知列表（分页） */
export const getRectificationList = (params) => request.get('/api/rectification/list', { params })
/** 获取整改通知详情 */
export const getRectificationInfo = (id) => request.get(`/api/rectification/info/${id}`)
/** 保存整改通知（新增/更新） */
export const saveRectification = (data) => request.post('/api/rectification/save', data)
/** 删除整改通知 */
export const deleteRectification = (id) => request.delete(`/api/rectification/delete/${id}`)

// ==================== 投诉反馈接口 ====================
/** 获取投诉列表（分页） */
export const getComplaintList = (params) => request.get('/api/complaint/list', { params })
/** 获取投诉详情 */
export const getComplaintInfo = (id) => request.get(`/api/complaint/info/${id}`)
/** 保存投诉 */
export const saveComplaint = (data) => request.post('/api/complaint/save', data)
/** 删除投诉 */
export const deleteComplaint = (id) => request.delete(`/api/complaint/delete/${id}`)
/** 投诉状态统计 */
export const countByComplaintStatus = () => request.get('/api/complaint/countByStatus')

// ==================== 公告相关接口 ====================
/** 获取公告列表（分页） */
export const getNoticeList = (params) => request.get('/api/notice/list', { params })
/** 获取公告详情 */
export const getNoticeInfo = (id) => request.get(`/api/notice/info/${id}`)
/** 保存公告 */
export const saveNotice = (data) => request.post('/api/notice/save', data)
/** 删除公告 */
export const deleteNotice = (id) => request.delete(`/api/notice/delete/${id}`)

// ==================== 仪表盘统计接口 ====================
/** 获取仪表盘统计数据 */
export const getDashboardStats = () => request.get('/api/dashboard/stats')

// ==================== 文件上传接口 ====================
/** 文件上传地址（用于el-upload的action属性） */
export const uploadUrl = '/api/file/upload'
