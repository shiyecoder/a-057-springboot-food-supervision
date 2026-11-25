/**
 * 全局时间格式化工具函数
 * 统一处理系统中所有时间格式
 */

/**
 * 格式化日期时间
 * @param {string|Date|number} date - 日期值
 * @param {string} fmt - 格式字符串，默认 yyyy-MM-dd HH:mm:ss
 * @returns {string} 格式化后的字符串
 */
export function formatDate(date, fmt = 'yyyy-MM-dd HH:mm:ss') {
  if (!date) return ''
  if (typeof date === 'string') {
    date = new Date(date.replace(/-/g, '/'))
  }
  if (typeof date === 'number') {
    date = new Date(date)
  }
  const map = {
    'M+': date.getMonth() + 1,
    'd+': date.getDate(),
    'H+': date.getHours(),
    'm+': date.getMinutes(),
    's+': date.getSeconds()
  }
  if (/(y+)/.test(fmt)) {
    fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length))
  }
  for (const key in map) {
    if (new RegExp('(' + key + ')').test(fmt)) {
      const str = map[key] + ''
      fmt = fmt.replace(RegExp.$1, RegExp.$1.length === 1 ? str : ('00' + str).substr(str.length))
    }
  }
  return fmt
}

/**
 * 格式化为日期（不含时间）
 */
export function formatDay(date) {
  return formatDate(date, 'yyyy-MM-dd')
}

/**
 * 获取相对时间描述
 */
export function timeAgo(date) {
  if (!date) return ''
  const now = new Date()
  const past = new Date(typeof date === 'string' ? date.replace(/-/g, '/') : date)
  const diff = Math.floor((now - past) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  if (diff < 2592000) return Math.floor(diff / 86400) + '天前'
  return formatDate(past, 'yyyy-MM-dd')
}
