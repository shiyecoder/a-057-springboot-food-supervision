/**
 * Pinia 状态管理
 * 管理用户登录状态和菜单信息
 */
import { defineStore } from 'pinia'
import { getMenusByRole } from '@/api'

/** 从菜单树中递归过滤掉"菜单管理" */
function filterHiddenMenus(menus) {
  return menus
    .filter(item => item.name !== '菜单管理')
    .map(item => ({
      ...item,
      children: item.children ? filterHiddenMenus(item.children) : []
    }))
}

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    menuList: []
  }),
  actions: {
    setUserInfo(info) {
      this.userInfo = info
      localStorage.setItem('userInfo', JSON.stringify(info))
    },
    logout() {
      this.userInfo = null
      this.menuList = []
      localStorage.removeItem('userInfo')
    },
    async loadMenus() {
      if (!this.userInfo) return
      try {
        const res = await getMenusByRole(this.userInfo.roleId)
        this.menuList = filterHiddenMenus(res.data || [])
      } catch (e) {
        this.menuList = []
      }
    },
    updateAvatar(avatar) {
      if (this.userInfo) {
        this.userInfo.avatar = avatar
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      }
    }
  }
})
