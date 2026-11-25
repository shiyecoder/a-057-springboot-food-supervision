<template>
  <div class="login-page">
    <div class="login-bg"></div>
    <div class="login-wrapper">
      <div class="login-left">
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
      <div class="login-right">
        <div class="form-area">
          <h3>用户登录</h3>
          <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" size="large">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="rememberMe">记住用户名</el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="handleLogin">登 录</el-button>
            </el-form-item>
          </el-form>
          <div class="form-bottom">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
        </div>
        <div class="login-copy">© 2025 临期食品监管平台 版权所有</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api'
import { useUserStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form.value)
      userStore.setUserInfo(res.data)
      await userStore.loadMenus()
      ElMessage.success('登录成功')
      router.push('/')
    } catch (e) {
      // 拦截器已处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  position: relative;
  background: #e9ecef;
}
.login-bg {
  position: absolute;
  inset: 0;
  background: url('@/assets/login-bg.jpg') center/cover no-repeat;
  filter: brightness(0.35) saturate(0.7);
}
.login-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  height: 100%;
}

/* ===== 左侧品牌区域 ===== */
.login-left {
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
.login-right {
  width: 420px;
  background: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 50px;
  box-shadow: -4px 0 20px rgba(0,0,0,0.08);
}
.form-area {
  width: 100%;
}
.form-area h3 {
  font-size: 22px;
  color: #1f2d3d;
  font-weight: 600;
  margin: 0 0 32px 0;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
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
.form-area :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #2e7d5e;
  border-color: #2e7d5e;
}
.form-area :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #2e7d5e;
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
  margin-top: 20px;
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
.login-copy {
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 60px;
}

@media (max-width: 960px) {
  .login-left { display: none; }
  .login-right { width: 100%; padding: 0 32px; }
}
</style>
