<template>
  <div class="picture-list">
    <!-- 图片列表 -->
    <a-list
      :grid="{ gutter: 16, xs: 1, sm: 2, md: 3, lg: 4, xl: 5, xxl: 6 }"
      :data-source="dataList"
      :loading="loading"
    >
      <template #renderItem="{ item: picture }">
        <a-list-item style="padding: 0">
          <!-- 单张图片 -->
          <a-card hoverable @click="doClickPicture(picture)" class="picture-card">
            <template #cover>
              <div class="image-wrapper">
                <img
                  :alt="picture.name"
                  :src="picture.thumbnailUrl ?? picture.url"
                  class="picture-image"
                  loading="lazy"
                />
                <div class="image-overlay">
                  <div class="overlay-content">
                    <a-button type="primary" shape="round" size="small">
                      查看详情
                    </a-button>
                  </div>
                </div>
              </div>
            </template>
            <a-card-meta :title="picture.name" class="card-meta">
              <template #description>
                <a-flex wrap="wrap" gap="small" class="tag-container">
                  <a-tag color="green" class="category-tag">
                    {{ picture.category ?? '默认' }}
                  </a-tag>
                  <a-tag v-for="tag in picture.tags" :key="tag" class="picture-tag">
                    {{ tag }}
                  </a-tag>
                </a-flex>
              </template>
            </a-card-meta>
            <template v-if="showOp" #actions>
              <div class="card-action" @click.stop>
                <ShareAltOutlined 
                  class="action-icon" 
                  @click="(e) => doShare(picture, e)" 
                  title="分享"
                />
                <SearchOutlined 
                  class="action-icon" 
                  @click="(e) => doSearch(picture, e)" 
                  title="以图搜图"
                />
                <EditOutlined 
                  v-if="canEdit" 
                  class="action-icon" 
                  @click="(e) => doEdit(picture, e)" 
                  title="编辑"
                />
                <DeleteOutlined 
                  v-if="canDelete" 
                  class="action-icon delete-icon" 
                  @click="(e) => doDelete(picture, e)" 
                  title="删除"
                />
              </div>
            </template>
          </a-card>
        </a-list-item>
      </template>
    </a-list>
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
// 跳转至图片详情页
const doClickPicture = (picture: API.PictureVO) => {
  router.push({
    path: `/picture/${picture.id}`,
  })
}

// 搜索
const doSearch = (picture, e) => {
  // 阻止冒泡
  e.stopPropagation()
  // 打开新的页面
  window.open(`/search_picture?pictureId=${picture.id}`)
}

// 编辑
const doEdit = (picture, e) => {
  // 阻止冒泡
  e.stopPropagation()
  // 跳转时一定要携带 spaceId
  router.push({
    path: '/add_picture',
    query: {
      id: picture.id,
      spaceId: picture.spaceId,
    },
  })
}

// 删除数据
const doDelete = async (picture, e) => {
  // 阻止冒泡
  e.stopPropagation()
  const id = picture.id
  if (!id) {
    return
  }
  const res = await deletePictureUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    props.onReload?.()
  } else {
    message.error('删除失败')
  }
}

// ----- 分享操作 ----
const shareModalRef = ref()
// 分享链接
const shareLink = ref<string>()
// 分享
const doShare = (picture, e) => {
  // 阻止冒泡
  e.stopPropagation()
  shareLink.value = `${window.location.protocol}//${window.location.host}/picture/${picture.id}`
  if (shareModalRef.value) {
    shareModalRef.value.openModal()
  }
}
</script>

<style scoped>
.picture-list {
  margin-bottom: 24px;
}

.picture-card {
  border-radius: 24px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  border: 3px solid rgba(255, 182, 193, 0.2);
  box-shadow: 0 4px 16px rgba(255, 182, 193, 0.15);
  cursor: pointer;
  background: white;
  position: relative;
}

.picture-card::before {
  content: '✨';
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 20px;
  opacity: 0;
  transition: all 0.3s ease;
  z-index: 2;
  pointer-events: none;
}

.picture-card:hover {
  transform: translateY(-12px) scale(1.03) rotate(1deg);
  box-shadow: 0 16px 40px rgba(255, 182, 193, 0.4);
  border-color: rgba(255, 182, 193, 0.6);
}

.picture-card:hover::before {
  opacity: 1;
  transform: rotate(360deg) scale(1.2);
}

.image-wrapper {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #ffeef8 0%, #f0e6ff 50%, #fff0f5 100%);
  height: 200px;
}

.picture-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  display: block;
}

.picture-card:hover .picture-image {
  transform: scale(1.1);
  filter: brightness(1.05);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    to bottom,
    rgba(255, 182, 193, 0) 0%,
    rgba(255, 182, 193, 0.3) 70%,
    rgba(255, 182, 193, 0.6) 100%
  );
  opacity: 0;
  transition: opacity 0.4s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.picture-card:hover .image-overlay {
  opacity: 1;
}

.overlay-content {
  transform: translateY(20px) scale(0.9);
  transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
}

.picture-card:hover .overlay-content {
  transform: translateY(0) scale(1);
}

.overlay-content :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  border: none;
  border-radius: 20px;
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.5);
  font-weight: 600;
}

.overlay-content :deep(.ant-btn-primary:hover) {
  background: linear-gradient(135deg, #ffc0cb 0%, #ffb6c1 100%);
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.7);
}

.card-meta :deep(.ant-card-meta-title) {
  font-weight: 500;
  font-size: 15px;
  margin-bottom: 8px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tag-container {
  margin-top: 4px;
}

.category-tag {
  border-radius: 16px;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 600;
  border: none;
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(255, 182, 193, 0.4);
}

.picture-tag {
  border-radius: 16px;
  padding: 4px 12px;
  font-size: 12px;
  background: rgba(255, 240, 245, 0.8);
  border: 1px solid rgba(255, 182, 193, 0.3);
  color: #ff69b4;
  transition: all 0.3s ease;
  font-weight: 500;
}

.picture-tag:hover {
  background: rgba(255, 182, 193, 0.3);
  transform: scale(1.1) translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.4);
  border-color: rgba(255, 182, 193, 0.6);
}

.card-action {
  display: flex;
  gap: 12px;
  justify-content: center;
  padding: 8px 0;
}

.action-icon {
  font-size: 18px;
  color: #ff69b4;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  cursor: pointer;
  padding: 6px;
  border-radius: 12px;
  background: rgba(255, 240, 245, 0.5);
}

.action-icon:hover {
  color: #ff1493;
  background: rgba(255, 182, 193, 0.3);
  transform: scale(1.3) rotate(10deg);
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.4);
}

.delete-icon:hover {
  color: #ff69b4;
  background: rgba(255, 182, 193, 0.3);
  transform: scale(1.3) rotate(-10deg);
}

/* 加载动画 */
.picture-list :deep(.ant-list-item) {
  animation: fadeInUp 0.5s ease-out;
  animation-fill-mode: both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 为每个卡片添加延迟动画 */
.picture-list :deep(.ant-list-item:nth-child(1)) {
  animation-delay: 0.05s;
}

.picture-list :deep(.ant-list-item:nth-child(2)) {
  animation-delay: 0.1s;
}

.picture-list :deep(.ant-list-item:nth-child(3)) {
  animation-delay: 0.15s;
}

.picture-list :deep(.ant-list-item:nth-child(4)) {
  animation-delay: 0.2s;
}

.picture-list :deep(.ant-list-item:nth-child(5)) {
  animation-delay: 0.25s;
}

.picture-list :deep(.ant-list-item:nth-child(6)) {
  animation-delay: 0.3s;
}

/* 骨架屏样式优化 */
.picture-list :deep(.ant-skeleton) {
  padding: 16px;
}

.picture-list :deep(.ant-skeleton-image) {
  border-radius: 12px;
}
</style>
