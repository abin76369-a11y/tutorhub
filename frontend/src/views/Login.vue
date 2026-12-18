<template>
  <div class="auth-page">
    <AuthBg />

    <div class="auth-panel nm-glass nm-fade-up">
      <!-- 左侧品牌区 -->
      <div class="brand">
        <div class="logo">📚</div>
        <h1 class="brand-name">TutorHub</h1>
        <p class="slogan">家教管家 · 我的家教生意</p>
        <ul class="features">
          <li><span class="f-icon">👩‍🏫</span>严选师资，简历透明</li>
          <li><span class="f-icon">🗓️</span>空闲时段，一目了然</li>
          <li><span class="f-icon">📞</span>一键联系，随时沟通</li>
        </ul>
      </div>

      <!-- 右侧表单区 -->
      <div class="form-side">
        <!-- 登录 / 注册 切换 -->
        <div class="mode-tabs">
          <button class="mode-tab" :class="{ active: mode === 'login' }" @click="mode = 'login'">登 录</button>
          <button class="mode-tab" :class="{ active: mode === 'register' }" @click="mode = 'register'">注 册</button>
        </div>

        <!-- 登录表单 -->
        <el-form v-if="mode === 'login'" :model="loginForm" :rules="loginRules" ref="loginRef" label-width="0" size="large">
          <p class="form-sub">家长登录后查看师资与课表；管理员登录后进入后台</p>
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="手机号 / 用户名">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              show-password
              @keyup.enter="doLogin"
            >
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="submit-btn nm-btn-grad" :loading="loading" @click="doLogin">
            登 录
          </el-button>
        </el-form>

        <!-- 注册表单（家长） -->
        <el-form v-else :model="regForm" :rules="regRules" ref="regRef" label-width="0" size="large">
          <p class="form-sub">注册家长账号，免费查看师资介绍与空闲时段</p>
          <el-form-item prop="username">
            <el-input v-model="regForm.username" placeholder="手机号（用于登录）" maxlength="11">
            </el-input>
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input v-model="regForm.nickname" placeholder="昵称（可选，如：小明妈妈）">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="regForm.password" type="password" placeholder="密码（6~32 位）" show-password>
            </el-input>
          </el-form-item>
          <el-form-item prop="confirm">
            <el-input
              v-model="regForm.confirm"
              type="password"
              placeholder="确认密码"
              show-password
              @keyup.enter="doRegister"
            >
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="submit-btn nm-btn-grad" :loading="loading" @click="doRegister">
            注册并登录
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useAuthStore } from '../stores/auth'
import AuthBg from '../components/AuthBg.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const mode = ref('login')
const loading = ref(false)
const loginRef = ref()
const regRef = ref()

const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入手机号或用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const regForm = reactive({ username: '', nickname: '', password: '', confirm: '' })
const regRules = {
  username: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需在 6~32 位之间', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== regForm.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

/** 登录/注册成功后按角色分流 */
function afterAuth(data, fallback) {
  authStore.setAuth(data)
  const redirect = route.query.redirect
  if (redirect && redirect !== '/login') {
    router.push(redirect)
  } else if (data.role === 'ADMIN') {
    router.push('/admin/dashboard')
  } else {
    router.push(fallback || '/')
  }
}

async function doLogin() {
  await loginRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.login(loginForm)
    ElMessage.success(data.role === 'ADMIN' ? '欢迎回来，管理员' : '登录成功')
    afterAuth(data)
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  await regRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.register({
      username: regForm.username,
      password: regForm.password,
      nickname: regForm.nickname
    })
    ElMessage.success('注册成功，已自动登录')
    afterAuth(data)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.auth-panel {
  position: relative;
  z-index: 1;
  display: flex;
  width: min(880px, calc(100vw - 48px));
  min-height: 520px;
  border-radius: 24px;
  overflow: hidden;
}
.brand {
  flex: 1.05;
  padding: 48px 40px;
  background: linear-gradient(160deg, rgba(20, 83, 45, 0.92) 0%, rgba(22, 163, 74, 0.85) 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.logo {
  font-size: 56px;
  line-height: 1;
  margin-bottom: 18px;
  filter: drop-shadow(0 6px 16px rgba(0, 0, 0, 0.25));
}
.brand-name {
  margin: 0;
  font-size: 34px;
  font-weight: 800;
  letter-spacing: 1px;
}
.slogan {
  margin: 8px 0 28px;
  font-size: 15px;
  opacity: 0.85;
  letter-spacing: 2px;
}
.features {
  list-style: none;
  margin: 0;
  padding: 0;
}
.features li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 0;
  font-size: 14px;
  opacity: 0.92;
}
.f-icon {
  width: 34px;
  height: 34px;
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 10px;
}
.form-side {
  flex: 1;
  padding: 40px 44px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.mode-tabs {
  display: flex;
  background: #eef4ef;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 18px;
}
.mode-tab {
  flex: 1;
  padding: 10px 0;
  border: none;
  border-radius: 9px;
  background: transparent;
  color: var(--nm-text-sub);
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}
.mode-tab.active {
  background: #fff;
  color: var(--nm-primary-dark);
  box-shadow: 0 2px 8px rgba(16, 64, 32, 0.12);
}
.form-sub {
  margin: 0 0 18px;
  font-size: 12.5px;
  color: var(--nm-text-sub);
  line-height: 1.6;
}
.form-side :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 4px 14px;
  box-shadow: 0 0 0 1px #dcebe1 inset;
  transition: box-shadow 0.2s ease;
}
.form-side :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px var(--nm-primary) inset;
}
.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  border-radius: 12px;
  margin-top: 4px;
}
@media (max-width: 720px) {
  .brand {
    display: none;
  }
  .auth-panel {
    width: calc(100vw - 40px);
    min-height: 0;
  }
  .form-side {
    padding: 32px 24px;
  }
}
</style>
