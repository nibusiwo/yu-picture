<template>
  <div id="homePage">
    <!-- 搜索框 -->
    <div class="search-container">
      <div class="search-bar">
        <a-input-search
          v-model:value="searchParams.searchText"
          :placeholder="useAiSearch ? '试试输入：找一张蓝天白云的风景照...' : '从海量图片中搜索...'"
          enter-button="搜索"
          size="large"
          @search="doSearch"
          class="search-input"
        />
        <div class="ai-search-switch">
          <a-switch v-model:checked="useAiSearch" size="small" />
          <span class="switch-label">AI 智能搜索</span>
        </div>
      </div>
    </div>
    <!-- 分类和标签筛选 -->
    <div class="filter-section">
      <a-tabs v-model:active-key="selectedCategory" @change="doSearch" class="category-tabs">
        <a-tab-pane key="all" tab="全部" />
        <a-tab-pane v-for="category in categoryList" :tab="category" :key="category" />
      </a-tabs>
      <div class="tag-bar">
        <span class="tag-label">标签：</span>
        <a-space :size="[0, 8]" wrap>
          <a-checkable-tag
            v-for="(tag, index) in tagList"
            :key="tag"
            v-model:checked="selectedTagList[index]"
            @change="doSearch"
            class="custom-tag"
          >
            {{ tag }}
          </a-checkable-tag>
        </a-space>
      </div>
    </div>
    <!-- 图片列表 -->
    <PictureList :dataList="dataList" :loading="loading" />
    <!-- 分页 -->
    <div class="pagination-container">
      <a-pagination
        v-model:current="searchParams.current"
        v-model:pageSize="searchParams.pageSize"
        :total="total"
        @change="onPageChange"
        show-size-changer
        show-quick-jumper
        :show-total="(total) => `共 ${total} 张图片`"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  listPictureTagCategoryUsingGet,
  listPictureVoByPageUsingPost,
  searchPictureByNaturalLanguageUsingPost,
} from '@/api/pictureController.ts'
import { message } from 'ant-design-vue'
import PictureList from '@/components/PictureList.vue' // 定义数据

// 是否使用 AI 搜索
const useAiSearch = ref(false)

// 定义数据
const dataList = ref<API.PictureVO[]>([])
const total = ref(0)
const loading = ref(true)

// 搜索条件
const searchParams = reactive<API.PictureQueryRequest>({
  current: 1,
  pageSize: 12,
  sortField: 'createTime',
  sortOrder: 'descend',
})

// 获取数据
const fetchData = async () => {
  loading.value = true
  // 转换搜索参数
  const params = {
    ...searchParams,
    tags: [] as string[],
  }
  if (selectedCategory.value !== 'all') {
    params.category = selectedCategory.value
  }
  // [true, false, false] => ['java']
  selectedTagList.value.forEach((useTag, index) => {
    if (useTag) {
      params.tags.push(tagList.value[index])
    }
  })
  // 根据是否使用 AI 搜索选择不同的接口
  let res
  if (useAiSearch.value && searchParams.searchText) {
    res = await searchPictureByNaturalLanguageUsingPost(params)
  } else {
    res = await listPictureVoByPageUsingPost(params)
  }
  if (res.data.code === 0 && res.data.data) {
    dataList.value = res.data.data.records ?? []
    total.value = res.data.data.total ?? 0
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
  loading.value = false
}

// 页面加载时获取数据，请求一次
onMounted(() => {
  fetchData()
})

// 分页参数
const onPageChange = (page: number, pageSize: number) => {
  searchParams.current = page
  searchParams.pageSize = pageSize
  fetchData()
}

// 搜索
const doSearch = () => {
  // 重置搜索条件
  searchParams.current = 1
  fetchData()
}

// 标签和分类列表
const categoryList = ref<string[]>([])
const selectedCategory = ref<string>('all')
const tagList = ref<string[]>([])
const selectedTagList = ref<boolean[]>([])

/**
 * 获取标签和分类选项
 * @param values
 */
const getTagCategoryOptions = async () => {
  const res = await listPictureTagCategoryUsingGet()
  if (res.data.code === 0 && res.data.data) {
    tagList.value = res.data.data.tagList ?? []
    categoryList.value = res.data.data.categoryList ?? []
  } else {
    message.error('获取标签分类列表失败，' + res.data.message)
  }
}

onMounted(() => {
  getTagCategoryOptions()
})
</script>

<style scoped>
#homePage {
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

.search-container {
  position: relative;
  margin-bottom: 32px;
  padding: 20px 0;
}

.search-bar {
  max-width: 600px;
  margin: 0 auto;
  position: relative;
  z-index: 2;
}

.ai-search-switch {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 12px;
  gap: 8px;
}

.switch-label {
  font-size: 14px;
  color: #ff69b4;
  font-weight: 500;
}

.search-input :deep(.ant-input-search) {
  box-shadow: 0 6px 24px rgba(255, 182, 193, 0.25);
  border-radius: 50px;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  border: 2px solid rgba(255, 182, 193, 0.3);
  background: rgba(255, 255, 255, 0.95);
}

.search-input :deep(.ant-input-search:hover) {
  box-shadow: 0 8px 32px rgba(255, 182, 193, 0.4);
  transform: translateY(-4px) scale(1.02);
  border-color: rgba(255, 182, 193, 0.5);
}

.search-input :deep(.ant-input) {
  border: none;
  padding: 14px 28px;
  font-size: 16px;
  background: transparent;
  color: #333;
}

.search-input :deep(.ant-input::placeholder) {
  color: rgba(255, 105, 180, 0.5);
  font-weight: 500;
}

.search-input :deep(.ant-input-search-button) {
  border: none;
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 50%, #ffb6c1 100%);
  height: 100%;
  padding: 0 30px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.4);
}

.search-input :deep(.ant-input-search-button:hover) {
  background: linear-gradient(135deg, #ffc0cb 0%, #ffb6c1 50%, #ffc0cb 100%);
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.6);
}


.filter-section {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(15px);
  border-radius: 24px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 6px 24px rgba(255, 182, 193, 0.2);
  border: 2px solid rgba(255, 182, 193, 0.2);
  position: relative;
  overflow: hidden;
}

.filter-section::before {
  content: '💖';
  position: absolute;
  top: -10px;
  right: -10px;
  font-size: 60px;
  opacity: 0.1;
  transform: rotate(15deg);
  pointer-events: none;
}

.category-tabs :deep(.ant-tabs-nav) {
  margin-bottom: 16px;
}

.category-tabs :deep(.ant-tabs-tab) {
  padding: 12px 20px;
  font-size: 15px;
  transition: all 0.3s ease;
}

.category-tabs :deep(.ant-tabs-tab:hover) {
  color: #ff69b4;
  transform: translateY(-2px);
}

.category-tabs :deep(.ant-tabs-tab-active) {
  font-weight: 700;
  color: #ff69b4;
}

.category-tabs :deep(.ant-tabs-ink-bar) {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  height: 4px;
  border-radius: 2px;
  box-shadow: 0 2px 8px rgba(255, 182, 193, 0.5);
}

.tag-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-label {
  margin-right: 8px;
  font-weight: 600;
  color: #ff69b4;
  font-size: 15px;
}

.custom-tag {
  padding: 8px 18px;
  border-radius: 24px;
  font-size: 13px;
  transition: all 0.3s ease;
  border: 2px solid rgba(255, 182, 193, 0.3);
  background: rgba(255, 240, 245, 0.8);
  font-weight: 500;
  cursor: pointer;
}

.custom-tag:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 16px rgba(255, 182, 193, 0.4);
  border-color: rgba(255, 182, 193, 0.6);
  background: rgba(255, 240, 245, 1);
}

.custom-tag:checked {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.6);
  font-weight: 600;
  transform: scale(1.05);
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(15px);
  border-radius: 24px;
  box-shadow: 0 6px 24px rgba(255, 182, 193, 0.15);
  border: 2px solid rgba(255, 182, 193, 0.2);
}

.pagination-container :deep(.ant-pagination) {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-container :deep(.ant-pagination-item) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.pagination-container :deep(.ant-pagination-item:hover) {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 16px rgba(255, 182, 193, 0.4);
  border-color: rgba(255, 182, 193, 0.5);
}

.pagination-container :deep(.ant-pagination-item-active) {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  border-color: transparent;
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.6);
}

.pagination-container :deep(.ant-pagination-item-active a) {
  color: white;
  font-weight: 600;
}
</style>
