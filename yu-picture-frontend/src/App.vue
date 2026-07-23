<template>
  <div id="app">
    <a-config-provider :locale="zhCN">
      <BasicLayout />
    </a-config-provider>
  </div>
</template>

<script setup lang="ts">
import zhCN from 'ant-design-vue/es/locale/zh_CN';
import dayjs from 'dayjs';
import 'dayjs/locale/zh-cn';
dayjs.locale('zh-cn');

import BasicLayout from '@/layouts/BasicLayout.vue'
// import { healthUsingGet } from '@/api/mainController.ts'
// import {useLoginUserStore} from "@/stores/useLoginUserStore.ts";

// 已经改为在权限校验文件中获取
// const loginUserStore = useLoginUserStore()
// loginUserStore.fetchLoginUser()

// healthUsingGet().then((res) => {
//   console.log(res)
// })
</script>

<style>
/* 全局可爱样式 */
* {
  scrollbar-width: thin;
  scrollbar-color: rgba(255, 182, 193, 0.5) transparent;
}

*::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

*::-webkit-scrollbar-track {
  background: rgba(255, 240, 245, 0.3);
  border-radius: 10px;
}

*::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  border-radius: 10px;
  border: 2px solid transparent;
  background-clip: padding-box;
}

*::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #ffc0cb 0%, #ffb6c1 100%);
}

/* 全局按钮样式优化 */
.ant-btn {
  border-radius: 20px !important;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55) !important;
}

.ant-btn:hover {
  transform: translateY(-2px) scale(1.02);
}

.ant-btn-primary {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%) !important;
  border: none !important;
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.4) !important;
}

.ant-btn-primary:hover {
  background: linear-gradient(135deg, #ffc0cb 0%, #ffb6c1 100%) !important;
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.6) !important;
}

/* 输入框样式优化 */
.ant-input,
.ant-input-affix-wrapper {
  border-radius: 20px !important;
  border-color: rgba(255, 182, 193, 0.3) !important;
  transition: all 0.3s ease !important;
}

.ant-input:focus,
.ant-input-affix-wrapper:focus,
.ant-input-affix-wrapper-focused {
  border-color: #ffb6c1 !important;
  box-shadow: 0 0 0 2px rgba(255, 182, 193, 0.2) !important;
}

/* 卡片样式优化 */
.ant-card {
  border-radius: 24px !important;
  border: 2px solid rgba(255, 182, 193, 0.2) !important;
  box-shadow: 0 4px 16px rgba(255, 182, 193, 0.15) !important;
  transition: all 0.3s ease !important;
}

.ant-card:hover {
  box-shadow: 0 8px 24px rgba(255, 182, 193, 0.25) !important;
  transform: translateY(-4px);
}

/* 标签样式优化 */
.ant-tag {
  border-radius: 16px !important;
  border: 1px solid rgba(255, 182, 193, 0.3) !important;
  transition: all 0.3s ease !important;
}

.ant-tag:hover {
  transform: scale(1.05) translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.3);
}

/* 分页样式优化 */
.ant-pagination-item {
  border-radius: 12px !important;
  border-color: rgba(255, 182, 193, 0.3) !important;
  transition: all 0.3s ease !important;
}

.ant-pagination-item:hover {
  border-color: #ffb6c1 !important;
  transform: translateY(-2px);
}

.ant-pagination-item-active {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%) !important;
  border-color: transparent !important;
}

.ant-pagination-item-active a {
  color: white !important;
  font-weight: 600 !important;
}

/* 模态框样式优化 */
.ant-modal-content {
  border-radius: 24px !important;
  border: 2px solid rgba(255, 182, 193, 0.2) !important;
  box-shadow: 0 8px 32px rgba(255, 182, 193, 0.3) !important;
}

.ant-modal-header {
  border-radius: 24px 24px 0 0 !important;
  border-bottom: 2px solid rgba(255, 182, 193, 0.2) !important;
  background: linear-gradient(135deg, rgba(255, 240, 245, 0.5) 0%, rgba(255, 250, 250, 0.5) 100%) !important;
}

/* 消息提示样式优化 */
.ant-message-notice-content {
  border-radius: 20px !important;
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.3) !important;
}

/* 下拉菜单样式优化 */
.ant-dropdown-menu {
  border-radius: 16px !important;
  border: 2px solid rgba(255, 182, 193, 0.2) !important;
  box-shadow: 0 8px 24px rgba(255, 182, 193, 0.25) !important;
  padding: 8px !important;
}

.ant-dropdown-menu-item {
  border-radius: 12px !important;
  transition: all 0.3s ease !important;
  margin: 4px 0 !important;
}

.ant-dropdown-menu-item:hover {
  background: rgba(255, 182, 193, 0.2) !important;
  transform: translateX(4px);
}

/* 加载动画优化 */
.ant-spin-dot-item {
  background-color: #ffb6c1 !important;
}

/* 表格样式优化 */
.ant-table {
  border-radius: 20px !important;
  overflow: hidden;
}

.ant-table-thead > tr > th {
  background: linear-gradient(135deg, rgba(255, 240, 245, 0.5) 0%, rgba(255, 250, 250, 0.5) 100%) !important;
  border-bottom: 2px solid rgba(255, 182, 193, 0.2) !important;
  font-weight: 600 !important;
  color: #ff69b4 !important;
}

/* 可爱的动画效果 */
@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes wiggle {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(5deg);
  }
  75% {
    transform: rotate(-5deg);
  }
}

/* 添加一些可爱的装饰 */
body::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 9999;
  background-image: 
    radial-gradient(circle at 10% 20%, rgba(255, 182, 193, 0.05) 0%, transparent 50%),
    radial-gradient(circle at 90% 80%, rgba(221, 160, 221, 0.05) 0%, transparent 50%);
  animation: backgroundFloat 25s ease-in-out infinite;
}

@keyframes backgroundFloat {
  0%, 100% {
    transform: translate(0, 0);
  }
  33% {
    transform: translate(30px, -30px);
  }
  66% {
    transform: translate(-30px, 30px);
  }
}
</style>
