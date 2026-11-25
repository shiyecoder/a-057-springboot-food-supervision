<template>
  <div class="register-page">
    <div class="register-bg"></div>
    <div class="register-wrapper">
      <div class="register-left">
        <div class="system-brand">
          <img src="@/assets/login-bg.jpg" alt="" class="brand-bg" />
          <div class="brand-mask"></div>
          <div class="brand-text">
            <h1>临期食品监管平台</h1>
            <div class="brand-divider"></div>
            <p>保障食品安全 · 守护百姓餐桌</p>
          </div>
        </div>
      </div>
      <div class="register-right">
        <div class="form-area">
          <h3>用户注册</h3>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" size="large">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="realName">
              <el-input v-model="form.realName" placeholder="真实姓名/企业名称" size="large">
                <template #prefix><el-icon><Postcard /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="form.phone" placeholder="手机号" size="large">
                <template #prefix><el-icon><Phone /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="roleId">
              <el-select v-model="form.roleId" placeholder="选择角色" size="large" style="width: 100%">
                <el-option label="食品企业" :value="3" />
                <el-option label="商户" :value="4" />
                <el-option label="消费者" :value="5" />
              </el-select>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="设置密码（不少于6位）" size="large" show-password>
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" size="large" show-password>
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="handleRegister">注 册</el-button>
            </el-form-item>
          </el-form>
          <div class="form-bottom">
            <span>已有账号？</span>
            <router-link to="/login">返回登录</router-link>
          </div>
        </div>
        <div class="register-copy">© 2025 临期食品监管平台 版权所有</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '', password: '', confirmPassword: '',
  realName: '', phone: '', roleId: null
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleRegister = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register(form.value)
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (e) {
      // 拦截器已处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  position: relative;
  background: #e9ecef;
}
.register-bg {
  position: absolute;
  inset: 0;
  background: url('@/assets/login-bg.jpg') center/cover no-repeat;
  filter: brightness(0.35) saturate(0.7);
}
.register-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  height: 100%;
}

/* ===== 左侧品牌区域 ===== */
.register-left {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
}
.system-brand {
  position: relative;
  width: 520px;
  height: 340px;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0,0,0,0.25);
}
.brand-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.brand-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(10,40,55,0.3) 0%, rgba(10,40,55,0.75) 100%);
}
.brand-text {
  position: absolute;
  bottom: 40px;
  left: 36px;
  right: 36px;
  color: #fff;
}
.brand-text h1 {
  font-size: 30px;
  font-weight: 600;
  letter-spacing: 3px;
  margin: 0 0 14px 0;
}
.brand-divider {
  width: 40px;
  height: 3px;
  background: #2e9d6a;
  margin-bottom: 14px;
}
.brand-text p {
  font-size: 15px;
  color: rgba(255,255,255,0.75);
  letter-spacing: 2px;
  margin: 0;
  font-weight: 300;
}

/* ===== 右侧表单区域 ===== */
.register-right {
  width: 440px;
  background: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 48px;
  box-shadow: -4px 0 20px rgba(0,0,0,0.08);
  overflow-y: auto;
}
.form-area {
  width: 100%;
  padding: 30px 0;
}
.form-area h3 {
  font-size: 22px;
  color: #1f2d3d;
  font-weight: 600;
  margin: 0 0 28px 0;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
}
.form-area :deep(.el-form-item) {
  margin-bottom: 18px;
}
.form-area :deep(.el-input__wrapper) {
  border-radius: 4px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}
.form-area :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #a0a8b4 inset;
}
.form-area :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2e7d5e inset;
}
.form-area :deep(.el-input__prefix .el-icon) {
  color: #909399;
}
.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  letter-spacing: 8px;
  text-indent: 8px;
  border: none;
  border-radius: 4px;
  background: #2e7d5e;
}
.submit-btn:hover,
.submit-btn:focus {
  background: #267152;
}
.form-bottom {
  text-align: center;
  margin-top: 16px;
  font-size: 13px;
  color: #909399;
}
.form-bottom a {
  color: #2e7d5e;
  text-decoration: none;
  margin-left: 4px;
}
.form-bottom a:hover {
  text-decoration: underline;
}
.register-copy {
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
  padding-bottom: 20px;
}

@media (max-width: 960px) {
  .register-left { display: none; }
  .register-right { width: 100%; padding: 0 32px; }
}
</style>
