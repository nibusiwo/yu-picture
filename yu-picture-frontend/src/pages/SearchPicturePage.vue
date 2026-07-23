<template>
  <div id="searchPicturePage">
    <div class="page-header">
      <h2 class="page-title">以图搜图</h2>
      <p class="page-subtitle">通过图片搜索相似图片</p>
    </div>
    <div class="original-image-section">
      <h3 class="section-title">原图</h3>
      <a-card hoverable class="original-image-card">
        <template #cover>
          <div class="image-container">
            <img
              :alt="picture.name"
              :src="picture.thumbnailUrl ?? picture.url"
              class="original-image"
            />
          </div>
        </template>
        <a-card-meta :title="picture.name" />
      </a-card>
    </div>
    <div class="results-section">
      <h3 class="section-title">
        识图结果
        <a-tag v-if="dataList.length > 0" color="blue" class="result-count">
          找到 {{ dataList.length }} 张相似图片
        </a-tag>
      </h3>
      <!-- 图片结果列表 -->
      <a-list
        :grid="{ gutter: 16, xs: 1, sm: 2, md: 3, lg: 4, xl: 5, xxl: 6 }"
        :data-source="dataList"
        :loading="loading"
        class="results-list"
      >
        <template #renderItem="{ item: picture }">
          <a-list-item style="padding: 0">
            <a :href="picture.fromUrl" target="_blank" class="result-link">
              <!-- 单张图片 -->
              <a-card hoverable class="result-card">
                <template #cover>
                  <div class="result-image-wrapper">
                    <img
                      :alt="picture.name"
                      :src="picture.thumbUrl"
                      class="result-image"
                      loading="lazy"
                    />
                    <div class="result-overlay">
                      <span class="overlay-text">查看原图</span>
                    </div>
                  </div>
                </template>
              </a-card>
            </a>
          </a-list-item>
        </template>
      </a-list>
      <div v-if="!loading && dataList.length === 0" class="empty-state">
        <a-empty description="未找到相似图片" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {
  getPictureVoByIdUsingGet,
  searchPictureByPictureUsingPost,
} from '@/api/pictureController.ts'
import { message } from 'ant-design-vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const pictureId = computed(() => {
  return route.query?.pictureId
})
const picture = ref<API.PictureVO>({})

// 获取图片详情
const fetchPictureDetail = async () => {
  try {
    const res = await getPictureVoByIdUsingGet({
      id: pictureId.value,
    })
    if (res.data.code === 0 && res.data.data) {
      picture.value = res.data.data
    } else {
      message.error('获取图片详情失败，' + res.data.message)
    }
  } catch (e: any) {
    message.error('获取图片详情失败：' + e.message)
  }
}

onMounted(() => {
  fetchPictureDetail()
})

// 以图搜图结果
const dataList = ref<API.ImageSearchResult[]>([])
const loading = ref<boolean>(true)
// 获取搜图结果
const fetchResultData = async () => {
  loading.value = true;
  try {
    const res = await searchPictureByPictureUsingPost({
      pictureId: pictureId.value,
    })
    if (res.data.code === 0 && res.data.data) {
      dataList.value = res.data.data ?? []
    } else {
      message.error('获取数据失败，' + res.data.message)
    }
  } catch (e: any) {
    message.error('获取数据失败，' + e.message)
  }
  loading.value = false;
}

// 页面加载时请求一次
onMounted(() => {
  fetchResultData()
})
</script>

<style scoped>
#searchPicturePage {
  margin-bottom: 16px;
  animation: fadeIn 0.6s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
  padding: 20px 0;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
  letter-spacing: 1px;
}

.page-subtitle {
  color: #666;
  font-size: 16px;
  margin: 0;
}

.original-image-section {
  margin-bottom: 40px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.result-count {
  font-size: 13px;
  padding: 4px 12px;
  border-radius: 12px;
}

.original-image-card {
  width: 280px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border: 2px solid rgba(102, 126, 234, 0.2);
}

.original-image-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.4);
}

.image-container {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  height: 200px;
}

.original-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.original-image-card:hover .original-image {
  transform: scale(1.05);
}

.results-section {
  margin-top: 32px;
}

.results-list {
  margin-top: 20px;
}

.result-link {
  text-decoration: none;
  display: block;
}

.result-card {
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  background: white;
}

.result-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.3);
}

.result-image-wrapper {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  height: 180px;
}

.result-image {
  width: 100%;
  height: 180px;
  object-fit: cover;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  display: block;
}

.result-card:hover .result-image {
  transform: scale(1.1);
  filter: brightness(1.05);
}

.result-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    to bottom,
    rgba(102, 126, 234, 0) 0%,
    rgba(102, 126, 234, 0.7) 100%
  );
  opacity: 0;
  transition: opacity 0.4s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-card:hover .result-overlay {
  opacity: 1;
}

.overlay-text {
  color: white;
  font-weight: 600;
  font-size: 16px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  transform: translateY(10px);
  transition: transform 0.4s ease;
}

.result-card:hover .overlay-text {
  transform: translateY(0);
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.empty-state :deep(.ant-empty-description) {
  color: #999;
  font-size: 16px;
}

/* 加载动画 */
.results-list :deep(.ant-list-item) {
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

.results-list :deep(.ant-list-item:nth-child(1)) {
  animation-delay: 0.05s;
}

.results-list :deep(.ant-list-item:nth-child(2)) {
  animation-delay: 0.1s;
}

.results-list :deep(.ant-list-item:nth-child(3)) {
  animation-delay: 0.15s;
}

.results-list :deep(.ant-list-item:nth-child(4)) {
  animation-delay: 0.2s;
}

.results-list :deep(.ant-list-item:nth-child(5)) {
  animation-delay: 0.25s;
}

.results-list :deep(.ant-list-item:nth-child(6)) {
  animation-delay: 0.3s;
}
</style>
