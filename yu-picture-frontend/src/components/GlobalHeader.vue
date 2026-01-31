<template>
  <div id="globalHeader">
    <a-row :wrap="false" align="middle">
      <!-- Logo区域 -->
      <a-col flex="280px" class="logo-col">
        <router-link to="/" class="logo-link">
          <div class="title-bar">
            <div class="logo-wrapper">
              <img class="logo" src="../assets/logo.png" alt="logo" />
              <div class="logo-glow"></div>
            </div>
            <div class="title-wrapper">
              <div class="title">智能植物云图库</div>
              <div class="subtitle">PLANT AI GALLERY</div>
            </div>
          </div>
        </router-link>
      </a-col>
      
      <!-- 导航菜单 -->
      <a-col flex="auto" class="nav-col">
        <a-menu
          v-model:selectedKeys="current"
          mode="horizontal"
          :items="items"
          class="nav-menu"
          @click="doMenuClick"
        />
      </a-col>
      
      <!-- 用户信息 -->
      <a-col flex="140px">
        <div class="user-section">
          <div v-if="loginUserStore.loginUser.id" class="user-logged-in">
            <a-dropdown placement="bottomRight">
              <div class="user-avatar-wrapper">
                <a-avatar 
                  :src="loginUserStore.loginUser.userAvatar" 
                  :size="36"
                  class="user-avatar"
                >
                  <template #icon><UserOutlined /></template>
                </a-avatar>
                <span class="user-name">{{ loginUserStore.loginUser.userName ?? '用户' }}</span>
                <DownOutlined class="dropdown-arrow" />
              </div>
              <template #overlay>
                <a-menu class="user-dropdown-menu">
                  <a-menu-item key="space" class="dropdown-item">
                    <router-link to="/my_space">
                      <CloudOutlined class="dropdown-icon" />
                      我的空间
                    </router-link>
                  </a-menu-item>
                  <a-menu-item key="diagnosis" class="dropdown-item">
                    <router-link to="/plant_diagnosis">
                      <ExperimentOutlined class="dropdown-icon" />
                      植物诊断
                    </router-link>
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item key="logout" class="dropdown-item logout-item" @click="doLogout">
                    <LogoutOutlined class="dropdown-icon" />
                    退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
          <div v-else class="user-not-logged">
            <a-button type="primary" shape="round" size="middle" href="/user/login">
              <template #icon><LoginOutlined /></template>
              登录
            </a-button>
          </div>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script lang="ts" setup>
import { computed, h, ref } from 'vue'
import { 
  HomeOutlined, 
  LogoutOutlined, 
  UserOutlined, 
  DownOutlined,
  CloudOutlined,
  ExperimentOutlined,
  LoginOutlined,
  PictureOutlined,
  TeamOutlined,
  AppstoreOutlined,
  DatabaseOutlined,
  CloudUploadOutlined,
} from '@ant-design/icons-vue'
import { MenuProps, message } from 'ant-design-vue'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { userLogoutUsingPost } from '@/api/userController.ts'

const loginUserStore = useLoginUserStore()

// 菜单项配置
const originItems = [
  {
    key: '/',
    icon: () => h(HomeOutlined),
    label: '首页',
    title: '首页',
  },
  {
    key: '/plant_diagnosis',
    icon: () => h(ExperimentOutlined),
    label: '植物诊断',
    title: '植物诊断',
  },
  {
    key: '/add_picture',
    icon: () => h(CloudUploadOutlined),
    label: '上传图片',
    title: '上传图片',
  },
  {
    key: '/admin/userManage',
    icon: () => h(TeamOutlined),
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: '/admin/pictureManage',
    icon: () => h(PictureOutlined),
    label: '图片管理',
    title: '图片管理',
  },
  {
    key: '/admin/spaceManage',
    icon: () => h(DatabaseOutlined),
    label: '空间管理',
    title: '空间管理',
  },
  {
    key: 'others',
    icon: () => h(AppstoreOutlined),
    label: h(
      'a',
      { href: 'https://data.cma.cn/dataGis/static/gridgis/#/pcindex', target: '_blank' },
      '农业气象',
    ),
    title: '农业气象',
  },
]

// 根据权限过滤菜单
const filterMenus = (menus = [] as MenuProps['items']) => {
  return menus?.filter((menu) => {
    if (menu?.key?.startsWith('/admin')) {
      const loginUser = loginUserStore.loginUser
      if (!loginUser || loginUser.userRole !== 'admin') {
        return false
      }
    }
    return true
  })
}

const items = computed(() => filterMenus(originItems))

const router = useRouter()
const current = ref<string[]>([])

router.afterEach((to) => {
  current.value = [to.path]
})

const doMenuClick = ({ key }: { key: string }) => {
  router.push({ path: key })
}

const doLogout = async () => {
  const res = await userLogoutUsingPost()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({ userName: '未登录' })
    message.success('退出成功')
    await router.push('/user/login')
  } else {
    message.error('退出失败：' + res.data.message)
  }
}
</script>

<style scoped>
#globalHeader {
  height: 64px;
  display: flex;
  align-items: center;
  overflow: visible;
  position: relative;
  z-index: 1;
}

#globalHeader :deep(.ant-row) {
  width: 100%;
  overflow: visible;
}

#globalHeader :deep(.ant-col) {
  overflow: visible;
}

/* Logo区域 */
.logo-col {
  min-width: 280px;
  max-width: 300px;
  overflow: visible !important;
  flex-shrink: 0;
}

.logo-col :deep(.ant-col) {
  overflow: visible !important;
}

.logo-link {
  text-decoration: none;
  display: block;
  width: 100%;
  overflow: visible !important;
}

.title-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  transition: transform var(--duration-fast) ease;
  width: 100%;
  overflow: visible !important;
  flex-wrap: nowrap;
}

.title-bar:hover {
  transform: scale(1.02);
}

.logo-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo {
  height: 38px;
  width: 38px;
  object-fit: contain;
  border-radius: 8px;
  transition: transform var(--duration-normal) ease;
  flex-shrink: 0;
}

.logo-glow {
  position: absolute;
  inset: -4px;
  background: radial-gradient(circle, rgba(16, 185, 129, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  opacity: 0;
  transition: opacity var(--duration-normal) ease;
}

.title-bar:hover .logo-glow {
  opacity: 1;
}

.title-bar:hover .logo {
  transform: rotate(-5deg) scale(1.1);
}

.title-wrapper {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 140px;
  overflow: visible !important;
  flex-shrink: 0;
}

.title {
  font-size: 15px;
  font-weight: 700;
  line-height: 1.3;
  white-space: nowrap;
  overflow: visible !important;
  text-overflow: clip;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: block;
  width: auto;
  max-width: 100%;
  word-break: keep-all;
}

.subtitle {
  color: var(--text-muted);
  font-size: 10px;
  letter-spacing: 0.8px;
  text-transform: uppercase;
  white-space: nowrap;
  overflow: visible !important;
  line-height: 1.2;
  margin-top: 1px;
  width: auto;
  max-width: 100%;
  word-break: keep-all;
}

/* 导航菜单 */
.nav-col {
  min-width: 0;
  overflow: hidden;
}

.nav-menu {
  border-bottom: none !important;
  background: transparent !important;
}

:deep(.ant-menu-horizontal) {
  line-height: 62px;
}

:deep(.ant-menu-item) {
  padding: 0 16px !important;
  margin: 0 4px !important;
  border-radius: var(--radius-sm);
  transition: all var(--duration-fast) ease !important;
}

:deep(.ant-menu-item:hover) {
  background: rgba(16, 185, 129, 0.08) !important;
}

:deep(.ant-menu-item-selected) {
  background: rgba(16, 185, 129, 0.12) !important;
  color: var(--primary-color) !important;
}

:deep(.ant-menu-item-selected::after) {
  border-bottom-color: var(--primary-color) !important;
}

/* 用户区域 */
.user-section {
  display: flex;
  justify-content: flex-end;
}

.user-avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 24px;
  cursor: pointer;
  transition: all var(--duration-fast) ease;
  background: transparent;
}

.user-avatar-wrapper:hover {
  background: rgba(16, 185, 129, 0.08);
}

.user-avatar {
  border: 2px solid var(--primary-light);
  transition: all var(--duration-fast) ease;
}

.user-avatar-wrapper:hover .user-avatar {
  border-color: var(--primary-color);
  transform: scale(1.05);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  font-size: 10px;
  color: var(--text-muted);
  transition: transform var(--duration-fast) ease;
}

.user-avatar-wrapper:hover .dropdown-arrow {
  transform: rotate(180deg);
}

/* 下拉菜单 */
.user-dropdown-menu {
  min-width: 160px;
  padding: 8px;
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-lg) !important;
}

.dropdown-item {
  border-radius: var(--radius-sm);
  margin: 2px 0;
}

.dropdown-item a {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-primary);
}

.dropdown-icon {
  font-size: 14px;
  color: var(--text-secondary);
}

.logout-item {
  color: var(--error-color) !important;
}

.logout-item .dropdown-icon {
  color: var(--error-color);
}

/* 登录按钮 */
.user-not-logged :deep(.ant-btn) {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}
</style>
