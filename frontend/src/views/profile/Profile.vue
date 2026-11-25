<template>
  <!-- 个人中心页面 -->
  <div class="page-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 个人信息标签页 -->
      <el-tab-pane label="个人信息" name="profile">
        <div class="profile-section">
          <!-- 头像区域 -->
          <div class="avatar-wrapper">
            <div class="avatar-box">
              <el-image
                v-if="profileForm.avatar"
                :src="profileForm.avatar"
                class="avatar-img"
                fit="cover"
              />
              <div v-else class="avatar-default">
                <el-icon :size="48"><User /></el-icon>
              </div>
              <!-- 悬浮上传按钮 -->
              <el-upload
                class="avatar-upload-overlay"
                action="/api/file/upload"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                accept="image/*"
              >
                <div class="overlay-btn">
                  <el-icon :size="20"><Camera /></el-icon>
                  <span>更换头像</span>
                </div>
              </el-upload>
            </div>
            <div class="avatar-name">{{ profileForm.realName || profileForm.username }}</div>
          </div>

          <!-- 个人信息表单 -->
          <el-form :model="profileForm" :rules="profileRules" ref="profileFormRef" label-width="90px" class="profile-form">
            <el-form-item label="用户名">
              <el-input :model-value="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="角色">
              <el-input :model-value="profileForm.roleName" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitProfile">保存信息</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 修改密码标签页 -->
      <el-tab-pane label="修改密码" name="password">
        <div class="password-section">
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="110px" class="password-form">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmNewPassword">
              <el-input v-model="passwordForm.confirmNewPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitPassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Camera } from '@element-plus/icons-vue'
import { getUserInfo, updateProfile, updatePassword } from '@/api'
import { useUserStore } from '@/store'

const userStore = useUserStore()

// 当前登录用户
const userInfo = JSON.parse(localStorage.getItem('userInfo'))

// 标签页切换
const activeTab = ref('profile')

// ==================== 个人信息 ====================
const profileFormRef = ref(null)
const profileForm = ref({
  id: userInfo?.id,
  username: '',
  roleName: '',
  realName: '',
  phone: '',
  email: '',
  avatar: ''
})

const profileRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

/** 加载用户最新信息 */
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo(userInfo?.id)
    const data = res.data || {}
    profileForm.value = {
      id: data.id,
      username: data.username,
      roleName: data.roleName,
      realName: data.realName || '',
      phone: data.phone || '',
      email: data.email || '',
      avatar: data.avatar || ''
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

/** 头像上传成功回调 */
const handleAvatarSuccess = async (res) => {
  if (res.code === 200) {
    profileForm.value.avatar = res.data
    await updateProfile(profileForm.value)
    userStore.updateAvatar(res.data)
    ElMessage.success('头像更新成功')
  }
}

/** 保存个人信息 */
const submitProfile = () => {
  profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await updateProfile({ ...profileForm.value })
      ElMessage.success('个人信息保存成功')
      loadUserInfo()
    } catch (e) {
      console.error('保存个人信息失败', e)
    }
  })
}

// ==================== 修改密码 ====================
const passwordFormRef = ref(null)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmNewPassword: ''
})

/** 确认密码校验 */
const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmNewPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/** 提交修改密码 */
const submitPassword = () => {
  passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await updatePassword({
        id: userInfo?.id,
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
      ElMessage.success('密码修改成功')
      passwordForm.value = { oldPassword: '', newPassword: '', confirmNewPassword: '' }
    } catch (e) {
      console.error('修改密码失败', e)
    }
  })
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 120px);
}
.profile-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 20px;
}

/* 头像区域 */
.avatar-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;
}
.avatar-box {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #1a5276;
}
.avatar-img {
  width: 100%;
  height: 100%;
}
.avatar-default {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #1a5276, #1e6f5c);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.avatar-upload-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
}
.overlay-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  width: 100%;
  height: 36px;
  background: rgba(26, 82, 118, 0.75);
  color: #fff;
  font-size: 12px;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.3s;
}
.avatar-box:hover .overlay-btn {
  opacity: 1;
}
.avatar-name {
  margin-top: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #1a5276;
}

/* 表单区域 */
.profile-form,
.password-form {
  width: 500px;
  max-width: 100%;
}
.password-section {
  display: flex;
  justify-content: center;
  padding-top: 40px;
}
</style>
