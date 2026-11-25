/**
 * Vue Router 路由配置
 * 定义所有页面路由，并设置导航守卫
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'Home', component: () => import('@/views/Home.vue'), meta: { title: '首页' } },
      // 系统管理
      { path: 'system/user', name: 'User', component: () => import('@/views/system/User.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', name: 'Role', component: () => import('@/views/system/Role.vue'), meta: { title: '角色管理' } },
      { path: 'system/menu', name: 'Menu', component: () => import('@/views/system/Menu.vue'), meta: { title: '菜单管理' } },
      // 食品管理
      { path: 'food/category', name: 'Category', component: () => import('@/views/food/Category.vue'), meta: { title: '食品分类' } },
      { path: 'food/info', name: 'FoodInfo', component: () => import('@/views/food/FoodInfo.vue'), meta: { title: '食品信息' } },
      // 库存管理
      { path: 'stock/list', name: 'StockList', component: () => import('@/views/stock/StockList.vue'), meta: { title: '库存列表' } },
      { path: 'stock/record', name: 'StockRecord', component: () => import('@/views/stock/StockRecord.vue'), meta: { title: '库存记录' } },
      // 临期预警
      { path: 'warning/list', name: 'WarningList', component: () => import('@/views/warning/WarningList.vue'), meta: { title: '预警列表' } },
      { path: 'warning/handle', name: 'HandleRecord', component: () => import('@/views/warning/HandleRecord.vue'), meta: { title: '处理记录' } },
      // 监管检查
      { path: 'supervision/record', name: 'SupervisionRecord', component: () => import('@/views/supervision/Record.vue'), meta: { title: '检查记录' } },
      { path: 'supervision/rectification', name: 'Rectification', component: () => import('@/views/supervision/Rectification.vue'), meta: { title: '整改通知' } },
      // 投诉反馈
      { path: 'complaint/list', name: 'ComplaintList', component: () => import('@/views/complaint/ComplaintList.vue'), meta: { title: '投诉列表' } },
      // 公告管理
      { path: 'notice/list', name: 'NoticeList', component: () => import('@/views/notice/NoticeList.vue'), meta: { title: '公告列表' } },
      // 个人中心
      { path: 'profile', name: 'Profile', component: () => import('@/views/profile/Profile.vue'), meta: { title: '个人中心' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 导航守卫：未登录跳转登录页
router.beforeEach((to, from, next) => {
  const userInfo = localStorage.getItem('userInfo')
  if (to.path !== '/login' && to.path !== '/register' && !userInfo) {
    next('/login')
  } else {
    next()
  }
})

export default router
