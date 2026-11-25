/**
 * 权限工具
 * 统一封装当前用户角色判断与"数据所有者"判断
 *
 * 角色 roleKey:
 *   admin       - 管理员
 *   supervisor  - 监管人员
 *   enterprise  - 食品企业
 *   merchant    - 商户
 *   consumer    - 消费者
 */

/** 获取当前登录用户信息 */
export function getCurrentUser() {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || 'null')
  } catch (e) {
    return null
  }
}

/** 当前用户ID */
export function currentUserId() {
  const u = getCurrentUser()
  return u?.id ?? null
}

/** 当前用户角色 key */
export function currentRoleKey() {
  return getCurrentUser()?.roleKey || ''
}

/** 是否为管理员 */
export function isAdmin() {
  return currentRoleKey() === 'admin'
}

/** 是否为监管人员（含管理员） */
export function isSupervisor() {
  const r = currentRoleKey()
  return r === 'admin' || r === 'supervisor'
}

/** 是否为企业 / 商户 */
export function isMerchant() {
  const r = currentRoleKey()
  return r === 'enterprise' || r === 'merchant'
}

/** 是否为消费者 */
export function isConsumer() {
  return currentRoleKey() === 'consumer'
}

/**
 * 是否为该数据行的"所有者"
 * @param {Object} row 数据行
 * @param {String|String[]} ownerField 所有者字段名（可传多个，命中任一即可）
 */
export function isOwner(row, ownerField) {
  if (!row) return false
  const uid = currentUserId()
  if (uid == null) return false
  const fields = Array.isArray(ownerField) ? ownerField : [ownerField]
  return fields.some(f => row[f] != null && Number(row[f]) === Number(uid))
}
