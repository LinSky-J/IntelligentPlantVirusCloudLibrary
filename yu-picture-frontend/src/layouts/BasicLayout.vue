<template>
  <div id="basicLayout">
    <a-layout style="min-height: 100vh">
      <!-- 顶部导航 -->
      <a-layout-header class="header">
        <GlobalHeader />
      </a-layout-header>
      
      <a-layout class="main-layout">
        <!-- 侧边栏 -->
        <GlobalSider class="sider" />
        
        <!-- 主内容区 -->
        <a-layout-content class="content">
          <div class="content-wrapper">
            <router-view v-slot="{ Component }">
              <transition name="page-fade" mode="out-in">
                <component :is="Component" />
              </transition>
            </router-view>
          </div>
        </a-layout-content>
      </a-layout>
      
      <!-- 底部 -->
      <a-layout-footer class="footer">
        <div class="footer-content">
          <span class="footer-text">智能植物云图库</span>
          <span class="footer-divider">·</span>
          <a href="https://data.cma.cn/dataGis/static/gridgis/#/pcindex" target="_blank" class="footer-link">
            农业气象数据
          </a>
          <span class="footer-divider">·</span>
          <span class="footer-text">© 2024 JLAU</span>
        </div>
      </a-layout-footer>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalSider from '@/components/GlobalSider.vue'
</script>

<style scoped>
#basicLayout {
  min-height: 100vh;
  background: var(--bg-gradient);
}

#basicLayout .header {
  position: sticky;
  top: 0;
  z-index: 100;
  padding-inline: 24px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  transition: all var(--duration-normal) ease;
}

#basicLayout .main-layout {
  background: transparent;
}

#basicLayout .sider {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-right: 1px solid var(--border-color);
  padding-top: 20px;
  box-shadow: var(--shadow-sm);
}

#basicLayout :deep(.ant-menu-root) {
  background: transparent;
  border-bottom: none !important;
  border-inline-end: none !important;
}

#basicLayout :deep(.ant-menu-item) {
  margin: 4px 8px;
  border-radius: var(--radius-sm);
  transition: all var(--duration-fast) ease;
}

#basicLayout :deep(.ant-menu-item:hover) {
  background: rgba(16, 185, 129, 0.1);
}

#basicLayout :deep(.ant-menu-item-selected) {
  background: rgba(16, 185, 129, 0.15) !important;
  color: var(--primary-color) !important;
}

#basicLayout .content {
  padding: 24px;
  background: transparent;
  margin-bottom: 60px;
}

#basicLayout .content-wrapper {
  animation: fadeInUp var(--duration-normal) ease-out;
}

#basicLayout .footer {
  background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
  padding: 16px 24px;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
}

#basicLayout .footer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

#basicLayout .footer-text {
  color: #94a3b8;
  font-size: 13px;
}

#basicLayout .footer-divider {
  color: #475569;
}

#basicLayout .footer-link {
  color: #a5f3fc;
  font-size: 13px;
  text-decoration: none;
  transition: color var(--duration-fast) ease;
}

#basicLayout .footer-link:hover {
  color: #67e8f9;
}

/* 页面切换动画 */
.page-fade-enter-active {
  animation: fadeInUp var(--duration-normal) ease-out;
}

.page-fade-leave-active {
  animation: fadeIn var(--duration-fast) ease-in reverse;
}
</style>
