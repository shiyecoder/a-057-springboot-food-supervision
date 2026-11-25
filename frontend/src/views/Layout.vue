<template>
  <!-- 根据角色切换布局：消费者用顶部导航，其他角色用侧边栏 -->
  <div v-if="isConsumer" class="consumer-layout">
    <!-- ===== 消费者前台布局 ===== -->
    <header class="consumer-header">
      <div class="header-inner">
        <div class="brand" @click="$router.push('/home')">
          <el-icon :size="22" color="#2e7d5e"><Monitor /></el-icon>
          <span class="brand-name">临期食品监管平台</span>
        </div>
        <nav class="top-nav">
          <router-link
            v-for="item in flatMenus"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: $route.path === item.path }"
          >{{ item.name }}</router-link>
        </nav>
        <div class="header-user">
          <el-dropdown @command="handleCommand">
            <div class="user-entry">
              <el-avatar :size="30" :src="avatarUrl" class="user-av">
                <el-icon :size="16"><User /></el-icon>
              </el-avatar>
              <span>{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <main class="consumer-main">
      <router-view />
    </main>
    <footer class="consumer-footer">
      <span>© 2025 临期食品监管平台 · 保障食品安全 守护百姓餐桌</span>
    </footer>
  </div>

  <!-- ===== 管理后台布局（原样保留） ===== -->
  <el-container v-else class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="aside-header">
        <el-icon :size="24" color="#fff"><Monitor /></el-icon>
        <span v-show="!isCollapse" class="aside-title">食品监管平台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#0e2a3b"
        text-color="#b0c4d8"
        active-text-color="#4fc08d"
        router
        class="aside-menu"
      >
        <template v-for="menu in menuList" :key="menu.id">
          <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path">
            <template #title>
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.name }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path"
            >
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.name }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="menu.icon" /></el-icon>
            <span>{{ menu.name }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ $route.meta.title || '首页' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><User /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const isConsumer = computed(() => userStore.userInfo?.roleKey === 'consumer')

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo?.avatar
  if (!avatar) return ''
  return avatar
})

const menuList = computed(() => userStore.menuList || [])

/** 将树形菜单展平为一维数组，只保留叶子节点用于顶部导航 */
const flatMenus = computed(() => {
  const result = []
  const walk = (list) => {
    for (const m of list) {
      if (m.children && m.children.length) {
        walk(m.children)
      } else {
        result.push(m)
      }
    }
  }
  walk(menuList.value)
  return result
})

const handleCommand = (cmd) => {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}

onMounted(() => {
  if (userStore.userInfo) {
    userStore.loadMenus()
  }
})
</script>

<style scoped>
/* =============== 消费者前台布局 =============== */
.consumer-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f6f8;
}
.consumer-header {
  background: #fff;
  box-shadow: 0 1px 6px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 40px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}
.brand-name {
  font-size: 17px;
  font-weight: 600;
  color: #1f2d3d;
  white-space: nowrap;
}
.top-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}
.nav-link {
  padding: 8px 18px;
  font-size: 14px;
  color: #5a6d7e;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.2s;
  white-space: nowrap;
}
.nav-link:hover {
  color: #2e7d5e;
  background: #f0f7f4;
}
.nav-link.active {
  color: #2e7d5e;
  background: #e8f5ef;
  font-weight: 500;
}
.header-user {
  flex-shrink: 0;
  margin-left: auto;
}
.user-entry {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #5a6d7e;
  font-size: 14px;
}
.user-av {
  background: linear-gradient(135deg, #1a5276, #2e7d5e);
}
.consumer-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 24px;
}
.consumer-footer {
  text-align: center;
  padding: 20px 0;
  font-size: 12px;
  color: #b0b8c1;
  border-top: 1px solid #e8eaed;
  background: #fff;
}

/* =============== 管理后台布局（原样） =============== */
.layout-container {
  height: 100vh;
}
.layout-aside {
  background: #0e2a3b;
  transition: width 0.3s;
  overflow: hidden;
}
.aside-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}
.aside-title {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}
.aside-menu {
  border-right: none;
}
.aside-menu:not(.el-menu--collapse) {
  width: 220px;
}
.layout-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  z-index: 10;
  height: 60px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #5a6d7e;
}
.collapse-btn:hover {
  color: #1a5276;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #5a6d7e;
}
.user-name {
  font-size: 14px;
}
.user-avatar {
  background: linear-gradient(135deg, #1a5276, #1e6f5c);
}
.layout-main {
  background: #f0f2f5;
  padding: 16px;
  overflow-y: auto;
}
</style>
