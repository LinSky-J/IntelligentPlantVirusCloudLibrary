<template>
  <div id="homePage">
    <!-- Hero区域 -->
    <div class="hero-section">
      <div class="hero-background">
        <div class="hero-pattern"></div>
        <div class="hero-gradient"></div>
      </div>
      <div class="hero-content">
        <h1 class="hero-title animate-fade-in-up">
          <span class="title-highlight">智能</span>植物病害识别
        </h1>
        <p class="hero-subtitle animate-fade-in-up stagger-1">
          基于深度学习的植物叶片病害诊断系统，快速准确识别38种常见植物病害
        </p>
        
        <!-- 搜索框 -->
        <div class="search-wrapper animate-fade-in-up stagger-2">
          <a-input-search
            v-model:value="searchParams.searchText"
            placeholder="搜索图片、植物、病害..."
            enter-button="搜索"
            size="large"
            class="hero-search"
            @search="doSearch"
          >
            <template #prefix>
              <SearchOutlined class="search-icon" />
            </template>
          </a-input-search>
        </div>
        
        <!-- 快捷入口 -->
        <div class="quick-actions animate-fade-in-up stagger-3">
          <router-link to="/plant_diagnosis" class="action-btn primary">
            <ExperimentOutlined />
            立即诊断
          </router-link>
          <router-link to="/add_picture" class="action-btn secondary">
            <CloudUploadOutlined />
            上传图片
          </router-link>
        </div>
      </div>
      
      <!-- 装饰元素 -->
      <div class="hero-decoration">
        <div class="deco-circle circle-1"></div>
        <div class="deco-circle circle-2"></div>
        <div class="deco-circle circle-3"></div>
      </div>
    </div>

    <!-- 统计数据 -->
    <div class="stats-section">
      <div class="stats-grid">
        <div class="stat-card animate-fade-in-up stagger-1">
          <div class="stat-icon">
            <PictureOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ total.toLocaleString() }}+</div>
            <div class="stat-label">图片资源</div>
          </div>
        </div>
        <div class="stat-card animate-fade-in-up stagger-2">
          <div class="stat-icon">
            <AppstoreOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-value">38</div>
            <div class="stat-label">病害类型</div>
          </div>
        </div>
        <div class="stat-card animate-fade-in-up stagger-3">
          <div class="stat-icon">
            <ThunderboltOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-value">95%+</div>
            <div class="stat-label">识别准确率</div>
          </div>
        </div>
        <div class="stat-card animate-fade-in-up stagger-4">
          <div class="stat-icon">
            <ClockCircleOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-value">&lt;2s</div>
            <div class="stat-label">诊断速度</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分类筛选 -->
    <div class="filter-section">
      <div class="section-header">
        <h2 class="section-title">
          <FireOutlined class="section-icon" />
          图片库
        </h2>
      </div>
      
      <a-tabs v-model:active-key="selectedCategory" class="category-tabs" @change="doSearch">
        <a-tab-pane key="all">
          <template #tab>
            <span class="tab-item">
              <AppstoreOutlined />
              全部
            </span>
          </template>
        </a-tab-pane>
        <a-tab-pane v-for="category in categoryList" :key="category">
          <template #tab>
            <span class="tab-item">{{ category }}</span>
          </template>
        </a-tab-pane>
      </a-tabs>
      
      <div class="tag-bar">
        <span class="tag-label">
          <TagsOutlined />
          标签筛选：
        </span>
        <a-space :size="[8, 8]" wrap>
          <a-checkable-tag
            v-for="(tag, index) in tagList"
            :key="tag"
            v-model:checked="selectedTagList[index]"
            class="custom-tag"
            @change="doSearch"
          >
            {{ tag }}
          </a-checkable-tag>
        </a-space>
      </div>
    </div>

    <!-- 图片列表 -->
    <div class="gallery-section">
      <PictureList :dataList="dataList" :loading="loading" />
      
      <!-- 空状态 -->
      <div v-if="!loading && dataList.length === 0" class="empty-state">
        <InboxOutlined class="empty-icon" />
        <p class="empty-text">暂无图片数据</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-section">
      <a-pagination
        v-model:current="searchParams.current"
        v-model:pageSize="searchParams.pageSize"
        :total="total"
        :show-size-changer="true"
        :show-quick-jumper="true"
        :show-total="(total: number) => `共 ${total} 张图片`"
        @change="onPageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  SearchOutlined,
  ExperimentOutlined,
  CloudUploadOutlined,
  PictureOutlined,
  AppstoreOutlined,
  ThunderboltOutlined,
  ClockCircleOutlined,
  FireOutlined,
  TagsOutlined,
  InboxOutlined,
} from '@ant-design/icons-vue'
import {
  listPictureTagCategoryUsingGet,
  listPictureVoByPageUsingPost,
} from '@/api/pictureController.ts'
import { message } from 'ant-design-vue'
import PictureList from '@/components/PictureList.vue'

const dataList = ref<API.PictureVO[]>([])
const total = ref(0)
const loading = ref(true)

const searchParams = reactive<API.PictureQueryRequest>({
  current: 1,
  pageSize: 12,
  sortField: 'createTime',
  sortOrder: 'descend',
})

const fetchData = async () => {
  loading.value = true
  const params = {
    ...searchParams,
    tags: [] as string[],
  }
  if (selectedCategory.value !== 'all') {
    params.category = selectedCategory.value
  }
  selectedTagList.value.forEach((useTag, index) => {
    if (useTag) {
      params.tags.push(tagList.value[index])
    }
  })
  const res = await listPictureVoByPageUsingPost(params)
  if (res.data.code === 0 && res.data.data) {
    dataList.value = res.data.data.records ?? []
    total.value = res.data.data.total ?? 0
  } else {
    message.error('获取数据失败：' + res.data.message)
  }
  loading.value = false
}

onMounted(() => {
  fetchData()
})

const onPageChange = (page: number, pageSize: number) => {
  searchParams.current = page
  searchParams.pageSize = pageSize
  fetchData()
}

const doSearch = () => {
  searchParams.current = 1
  fetchData()
}

const categoryList = ref<string[]>([])
const selectedCategory = ref<string>('all')
const tagList = ref<string[]>([])
const selectedTagList = ref<boolean[]>([])

const getTagCategoryOptions = async () => {
  const res = await listPictureTagCategoryUsingGet()
  if (res.data.code === 0 && res.data.data) {
    tagList.value = res.data.data.tagList ?? []
    categoryList.value = res.data.data.categoryList ?? []
  } else {
    message.error('获取标签分类失败：' + res.data.message)
  }
}

onMounted(() => {
  getTagCategoryOptions()
})
</script>

<style scoped>
#homePage {
  margin-bottom: 24px;
}

/* Hero区域 */
.hero-section {
  position: relative;
  padding: 60px 40px;
  border-radius: var(--radius-xl);
  overflow: hidden;
  margin-bottom: 32px;
}

.hero-background {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.hero-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #064e3b 0%, #065f46 40%, #047857 100%);
}

.hero-pattern {
  position: absolute;
  inset: 0;
  background-image: 
    radial-gradient(circle at 20% 80%, rgba(16, 185, 129, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(52, 211, 153, 0.2) 0%, transparent 50%);
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 700px;
  margin: 0 auto;
}

.hero-title {
  font-size: 42px;
  font-weight: 800;
  color: white;
  margin-bottom: 16px;
  letter-spacing: -1px;
}

.title-highlight {
  background: linear-gradient(135deg, #a7f3d0 0%, #6ee7b7 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 17px;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 32px;
  line-height: 1.6;
}

.search-wrapper {
  max-width: 520px;
  margin: 0 auto 28px;
}

.hero-search {
  background: white;
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.hero-search :deep(.ant-input-wrapper) {
  border-radius: 28px;
}

.hero-search :deep(.ant-input) {
  padding-left: 16px;
  height: 48px;
  font-size: 15px;
  border: none !important;
}

.hero-search :deep(.ant-input-search-button) {
  height: 48px;
  border-radius: 0 28px 28px 0 !important;
  padding: 0 28px;
  font-weight: 600;
}

.search-icon {
  color: var(--text-muted);
}

.quick-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 600;
  text-decoration: none;
  transition: all var(--duration-normal) ease;
}

.action-btn.primary {
  background: white;
  color: var(--primary-dark);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.2);
}

.action-btn.secondary {
  background: rgba(255, 255, 255, 0.15);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.action-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

/* 装饰圆圈 */
.hero-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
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
  right: -50px;
  animation: float 6s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: 10%;
  animation: float 8s ease-in-out infinite reverse;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 30%;
  left: -30px;
  animation: float 5s ease-in-out infinite;
}

/* 统计区域 */
.stats-section {
  margin-bottom: 32px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  transition: all var(--duration-normal) ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.05) 100%);
  color: var(--primary-color);
  font-size: 24px;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

/* 筛选区域 */
.filter-section {
  background: white;
  border-radius: var(--radius-lg);
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: var(--shadow-sm);
}

.section-header {
  margin-bottom: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.section-icon {
  color: var(--primary-color);
}

.category-tabs :deep(.ant-tabs-nav) {
  margin-bottom: 16px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tag-bar {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.tag-label {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 14px;
  white-space: nowrap;
  padding-top: 4px;
}

.custom-tag {
  border-radius: 16px !important;
  padding: 4px 14px !important;
  font-size: 13px;
  transition: all var(--duration-fast) ease !important;
}

.custom-tag:hover {
  transform: scale(1.05);
}

:deep(.ant-tag-checkable-checked) {
  background: var(--primary-color) !important;
  color: white !important;
}

/* 图片库区域 */
.gallery-section {
  min-height: 300px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
}

/* 分页 */
.pagination-section {
  display: flex;
  justify-content: center;
  padding: 32px 0;
}

:deep(.ant-pagination) {
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.ant-pagination-item) {
  border-radius: var(--radius-sm) !important;
}

:deep(.ant-pagination-item-active) {
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
}

:deep(.ant-pagination-item-active a) {
  color: white !important;
}
</style>
