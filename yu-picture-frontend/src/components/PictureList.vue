<template>
  <div class="picture-list">
    <!-- 加载骨架屏 -->
    <div v-if="loading" class="skeleton-grid">
      <div v-for="i in 6" :key="i" class="skeleton-card">
        <div class="skeleton-image skeleton-loading"></div>
        <div class="skeleton-content">
          <div class="skeleton-title skeleton-loading"></div>
          <div class="skeleton-tags">
            <div class="skeleton-tag skeleton-loading"></div>
            <div class="skeleton-tag skeleton-loading"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片网格 -->
    <div v-else class="picture-grid">
      <div
        v-for="(picture, index) in dataList"
        :key="picture.id"
        class="picture-card animate-fade-in-up"
        :style="{ animationDelay: `${index * 0.05}s` }"
        @click="doClickPicture(picture)"
      >
        <!-- 图片容器 -->
        <div class="image-container">
          <img
            :alt="picture.name"
            :src="picture.thumbnailUrl ?? picture.url"
            class="picture-image"
            loading="lazy"
          />
          <div class="image-overlay">
            <div class="overlay-actions">
              <a-tooltip title="查看详情">
                <div class="action-btn" @click.stop="doClickPicture(picture)">
                  <EyeOutlined />
                </div>
              </a-tooltip>
              <a-tooltip title="以图搜图">
                <div class="action-btn" @click.stop="doSearch(picture, $event)">
                  <SearchOutlined />
                </div>
              </a-tooltip>
              <a-tooltip title="分享">
                <div class="action-btn" @click.stop="doShare(picture, $event)">
                  <ShareAltOutlined />
                </div>
              </a-tooltip>
            </div>
          </div>
          <!-- 图片信息条 -->
          <div class="image-info-bar">
            <span class="image-size">
              {{ picture.picWidth }}×{{ picture.picHeight }}
            </span>
          </div>
        </div>

        <!-- 卡片内容 -->
        <div class="card-content">
          <h3 class="picture-name" :title="picture.name">
            {{ picture.name }}
          </h3>
          <div class="picture-tags">
            <span class="category-tag">
              {{ picture.category ?? '默认' }}
            </span>
            <span
              v-for="tag in (picture.tags || []).slice(0, 2)"
              :key="tag"
              class="normal-tag"
            >
              {{ tag }}
            </span>
            <span v-if="(picture.tags || []).length > 2" class="more-tag">
              +{{ picture.tags.length - 2 }}
            </span>
          </div>
        </div>

        <!-- 操作按钮（可选） -->
        <div v-if="showOp" class="card-actions">
          <a-tooltip v-if="canEdit" title="编辑">
            <a-button type="text" size="small" @click.stop="doEdit(picture, $event)">
              <EditOutlined />
            </a-button>
          </a-tooltip>
          <a-tooltip v-if="canDelete" title="删除">
            <a-popconfirm
              title="确定要删除这张图片吗？"
              ok-text="确定"
              cancel-text="取消"
              @confirm="doDelete(picture, $event)"
            >
              <a-button type="text" size="small" danger @click.stop>
                <DeleteOutlined />
              </a-button>
            </a-popconfirm>
          </a-tooltip>
        </div>
      </div>
    </div>

    <!-- 分享弹窗 -->
    <ShareModal ref="shareModalRef" :link="shareLink" />
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import {
  DeleteOutlined,
  EditOutlined,
  SearchOutlined,
  ShareAltOutlined,
  EyeOutlined,
} from '@ant-design/icons-vue'
import { deletePictureUsingPost } from '@/api/pictureController.ts'
import { message } from 'ant-design-vue'
import ShareModal from '@/components/ShareModal.vue'
import { ref } from 'vue'

interface Props {
  dataList?: API.PictureVO[]
  loading?: boolean
  showOp?: boolean
  canEdit?: boolean
  canDelete?: boolean
  onReload?: () => void
}

const props = withDefaults(defineProps<Props>(), {
  dataList: () => [],
  loading: false,
  showOp: false,
  canEdit: false,
  canDelete: false,
})

const router = useRouter()

const doClickPicture = (picture: API.PictureVO) => {
  router.push({
    path: `/picture/${picture.id}`,
  })
}

const doSearch = (picture: API.PictureVO, e: Event) => {
  e.stopPropagation()
  window.open(`/search_picture?pictureId=${picture.id}`)
}

const doEdit = (picture: API.PictureVO, e: Event) => {
  e.stopPropagation()
  router.push({
    path: '/add_picture',
    query: {
      id: picture.id,
      spaceId: picture.spaceId,
    },
  })
}

const doDelete = async (picture: API.PictureVO, e: Event) => {
  e.stopPropagation()
  const id = picture.id
  if (!id) return
  
  const res = await deletePictureUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    props.onReload?.()
  } else {
    message.error('删除失败')
  }
}

// 分享功能
const shareModalRef = ref()
const shareLink = ref<string>()

const doShare = (picture: API.PictureVO, e: Event) => {
  e.stopPropagation()
  shareLink.value = `${window.location.protocol}//${window.location.host}/picture/${picture.id}`
  if (shareModalRef.value) {
    shareModalRef.value.openModal()
  }
}
</script>

<style scoped>
.picture-list {
  width: 100%;
}

/* 骨架屏 */
.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.skeleton-card {
  background: white;
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.skeleton-image {
  height: 180px;
}

.skeleton-content {
  padding: 16px;
}

.skeleton-title {
  height: 20px;
  border-radius: 4px;
  margin-bottom: 12px;
}

.skeleton-tags {
  display: flex;
  gap: 8px;
}

.skeleton-tag {
  width: 60px;
  height: 24px;
  border-radius: 12px;
}

/* 图片网格 */
.picture-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

/* 图片卡片 */
.picture-card {
  background: white;
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all var(--duration-normal) ease;
  opacity: 0;
  animation-fill-mode: forwards;
}

.picture-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}

/* 图片容器 */
.image-container {
  position: relative;
  height: 180px;
  overflow: hidden;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
}

.picture-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--duration-slow) ease;
}

.picture-card:hover .picture-image {
  transform: scale(1.08);
}

/* 悬浮遮罩 */
.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0) 0%,
    rgba(0, 0, 0, 0.1) 50%,
    rgba(0, 0, 0, 0.5) 100%
  );
  opacity: 0;
  transition: opacity var(--duration-normal) ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.picture-card:hover .image-overlay {
  opacity: 1;
}

.overlay-actions {
  display: flex;
  gap: 8px;
  transform: translateY(20px);
  transition: transform var(--duration-normal) ease;
}

.picture-card:hover .overlay-actions {
  transform: translateY(0);
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 50%;
  color: var(--text-primary);
  font-size: 16px;
  transition: all var(--duration-fast) ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.action-btn:hover {
  background: var(--primary-color);
  color: white;
  transform: scale(1.1);
}

/* 图片信息条 */
.image-info-bar {
  position: absolute;
  bottom: 8px;
  right: 8px;
  padding: 4px 8px;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 4px;
  font-size: 11px;
  color: white;
  opacity: 0;
  transition: opacity var(--duration-fast) ease;
}

.picture-card:hover .image-info-bar {
  opacity: 1;
}

/* 卡片内容 */
.card-content {
  padding: 14px 16px;
}

.picture-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.picture-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.category-tag {
  display: inline-block;
  padding: 3px 10px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15) 0%, rgba(16, 185, 129, 0.1) 100%);
  color: var(--primary-dark);
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.normal-tag {
  display: inline-block;
  padding: 3px 10px;
  background: var(--bg-secondary);
  color: var(--text-secondary);
  border-radius: 12px;
  font-size: 12px;
}

.more-tag {
  display: inline-block;
  padding: 3px 8px;
  background: var(--border-color);
  color: var(--text-muted);
  border-radius: 12px;
  font-size: 11px;
}

/* 操作按钮区 */
.card-actions {
  display: flex;
  justify-content: flex-end;
  padding: 8px 12px;
  border-top: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.card-actions :deep(.ant-btn) {
  color: var(--text-secondary);
}

.card-actions :deep(.ant-btn:hover) {
  color: var(--primary-color);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .picture-grid,
  .skeleton-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .image-container {
    height: 140px;
  }
}

@media (max-width: 480px) {
  .picture-grid,
  .skeleton-grid {
    grid-template-columns: 1fr;
  }
}
</style>
