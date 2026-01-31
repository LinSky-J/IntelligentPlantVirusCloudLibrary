<template>
  <div id="userLoginPage">
    <div class="login-container animate-fade-in">
      <!-- 左侧装饰 -->
      <div class="login-banner">
        <div class="banner-content">
          <div class="banner-icon animate-float">
            <img src="@/assets/logo.png" alt="Logo" class="banner-logo" />
          </div>
          <h1 class="banner-title">智能植物云图库</h1>
          <p class="banner-desc">基于AI的植物病害智能诊断平台</p>
          <div class="feature-list">
            <div class="feature-item stagger-1 animate-fade-in-left">
              <CheckCircleOutlined />
              <span>38种常见病害识别</span>
            </div>
            <div class="feature-item stagger-2 animate-fade-in-left">
              <CheckCircleOutlined />
              <span>毫秒级诊断速度</span>
            </div>
            <div class="feature-item stagger-3 animate-fade-in-left">
              <CheckCircleOutlined />
              <span>专业防治建议</span>
            </div>
          </div>
        </div>
        <div class="banner-decoration">
          <div class="deco-circle circle-1"></div>
          <div class="deco-circle circle-2"></div>
          <div class="deco-circle circle-3"></div>
        </div>
      </div>

      <!-- 右侧表单 -->
      <div class="login-form-section">
        <div class="form-header">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-subtitle">登录您的账户继续使用</p>
        </div>

        <a-form
          :model="formState"
          name="login"
          autocomplete="off"
          layout="vertical"
          class="login-form"
          @finish="handleSubmit"
        >
          <a-form-item
            name="userAccount"
            :rules="[{ required: true, message: '请输入账号' }]"
          >
            <a-input
              v-model:value="formState.userAccount"
              placeholder="请输入账号"
              size="large"
              class="form-input"
            >
              <template #prefix>
                <UserOutlined class="input-icon" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item
            name="userPassword"
            :rules="[
              { required: true, message: '请输入密码' },
              { min: 8, message: '密码长度不能小于 8 位' },
            ]"
          >
            <a-input-password
              v-model:value="formState.userPassword"
              placeholder="请输入密码"
              size="large"
              class="form-input"
            >
              <template #prefix>
                <LockOutlined class="input-icon" />
              </template>
            </a-input-password>
          </a-form-item>

          <div class="form-options">
            <a-checkbox>记住我</a-checkbox>
            <a class="forgot-link">忘记密码？</a>
          </div>

          <a-form-item>
            <a-button
              type="primary"
              html-type="submit"
              size="large"
              block
              class="submit-btn"
              :loading="loading"
            >
              <template #icon>
                <LoginOutlined v-if="!loading" />
              </template>
              {{ loading ? '登录中...' : '登 录' }}
            </a-button>
          </a-form-item>
        </a-form>

        <div class="form-footer">
          <span class="footer-text">还没有账号？</span>
          <RouterLink to="/user/register" class="register-link">
            立即注册
            <ArrowRightOutlined />
          </RouterLink>
        </div>

        <div class="divider">
          <span>其他登录方式</span>
        </div>

        <div class="social-login">
          <a-button shape="circle" size="large" class="social-btn">
            <WechatOutlined />
          </a-button>
          <a-button shape="circle" size="large" class="social-btn">
            <QqOutlined />
          </a-button>
          <a-button shape="circle" size="large" class="social-btn">
            <GithubOutlined />
          </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import {
  UserOutlined,
  LockOutlined,
  LoginOutlined,
  CheckCircleOutlined,
  ArrowRightOutlined,
  WechatOutlined,
  QqOutlined,
  GithubOutlined,
} from '@ant-design/icons-vue'
import { userLoginUsingPost } from '@/api/userController.ts'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { message } from 'ant-design-vue'
import router from '@/router'

const formState = reactive<API.UserLoginRequest>({
  userAccount: '',
  userPassword: '',
})

const loading = ref(false)
const loginUserStore = useLoginUserStore()

const handleSubmit = async (values: any) => {
  loading.value = true
  try {
    const res = await userLoginUsingPost(values)
    if (res.data.code === 0 && res.data.data) {
      await loginUserStore.fetchLoginUser()
      message.success('登录成功！')
      router.push({
        path: '/',
        replace: true,
      })
    } else {
      message.error('登录失败：' + res.data.message)
    }
  } catch (error: any) {
    message.error('登录失败：' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
#userLoginPage {
  min-height: calc(100vh - 150px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.login-container {
  display: flex;
  width: 100%;
  max-width: 900px;
  background: white;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-xl);
  overflow: hidden;
}

/* 左侧装饰区 */
.login-banner {
  flex: 1;
  min-width: 380px;
  padding: 48px;
  background: linear-gradient(135deg, #064e3b 0%, #065f46 50%, #047857 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
}

.banner-content {
  position: relative;
  z-index: 1;
}

.banner-icon {
  margin-bottom: 24px;
}

.banner-logo {
  width: 72px;
  height: 72px;
  border-radius: 18px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.banner-title {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin: 0 0 12px 0;
}

.banner-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0 0 32px 0;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  opacity: 0;
}

.feature-item :deep(.anticon) {
  color: #a7f3d0;
  font-size: 16px;
}

/* 装饰圆圈 */
.banner-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation: float 6s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation: float 8s ease-in-out infinite reverse;
}

.circle-3 {
  width: 100px;
  height: 100px;
  top: 40%;
  right: 20%;
  animation: float 5s ease-in-out infinite;
}

/* 右侧表单区 */
.login-form-section {
  flex: 1;
  min-width: 360px;
  padding: 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-header {
  margin-bottom: 32px;
}

.form-title {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.form-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.login-form {
  margin-bottom: 24px;
}

.form-input {
  height: 48px;
  border-radius: var(--radius-md) !important;
}

.input-icon {
  color: var(--text-muted);
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.forgot-link {
  font-size: 13px;
  color: var(--primary-color);
}

.submit-btn {
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: var(--radius-md) !important;
}

.form-footer {
  text-align: center;
  margin-bottom: 24px;
}

.footer-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.register-link {
  color: var(--primary-color);
  font-weight: 500;
  margin-left: 8px;
  transition: all var(--duration-fast) ease;
}

.register-link:hover {
  color: var(--primary-dark);
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.divider span {
  padding: 0 16px;
  color: var(--text-muted);
  font-size: 13px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.social-btn {
  width: 48px;
  height: 48px;
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
  transition: all var(--duration-fast) ease;
}

.social-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: translateY(-2px);
}

/* 响应式 */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-banner {
    min-width: 100%;
    padding: 32px;
  }
  
  .login-form-section {
    min-width: 100%;
    padding: 32px;
  }
}
</style>
