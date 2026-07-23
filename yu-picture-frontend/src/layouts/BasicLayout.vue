<template>
  <div id="basicLayout">
    <a-layout style="min-height: 100vh">
      <a-layout-header class="header">
        <GlobalHeader />
      </a-layout-header>
      <a-layout>
        <GlobalSider class="sider" />
        <a-layout-content class="content">
          <router-view />
        </a-layout-content>
      </a-layout>
      <a-layout-footer class="footer">
        <a href="https://blog.csdn.net/2402_87298751?spm=1000.2115.3001.5343" target="_blank"> 期待与你的下一下相遇 </a>
      </a-layout-footer>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalSider from "@/components/GlobalSider.vue";
</script>

<style scoped>
#basicLayout {
  background: linear-gradient(135deg, #ffeef8 0%, #f0e6ff 50%, #fff0f5 100%);
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
}

/* 可爱的背景装饰 */
#basicLayout::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 50%, rgba(255, 182, 193, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(221, 160, 221, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 40% 20%, rgba(255, 192, 203, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 60% 70%, rgba(255, 218, 185, 0.1) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
  animation: backgroundFloat 20s ease-in-out infinite;
}

/* 添加浮动的小装饰 */
#basicLayout::after {
  content: '✨';
  position: fixed;
  font-size: 30px;
  opacity: 0.3;
  animation: float 15s ease-in-out infinite;
  pointer-events: none;
  z-index: 0;
}

@keyframes backgroundFloat {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-20px) scale(1.05);
  }
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
    opacity: 0.3;
  }
  25% {
    transform: translate(50px, -50px) rotate(90deg);
    opacity: 0.5;
  }
  50% {
    transform: translate(100px, 0) rotate(180deg);
    opacity: 0.3;
  }
  75% {
    transform: translate(50px, 50px) rotate(270deg);
    opacity: 0.5;
  }
}

#basicLayout .header {
  padding-inline: 20px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(15px);
  color: unset;
  margin-bottom: 1px;
  box-shadow: 0 4px 20px rgba(255, 182, 193, 0.2);
  position: relative;
  z-index: 10;
  border-bottom: 2px solid rgba(255, 182, 193, 0.3);
  border-radius: 0 0 24px 24px;
}

#basicLayout .sider {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(15px);
  border-right: 2px solid rgba(255, 182, 193, 0.2);
  padding-top: 20px;
  box-shadow: 4px 0 16px rgba(255, 182, 193, 0.15);
  position: relative;
  z-index: 5;
  border-radius: 0 24px 24px 0;
}

#basicLayout :deep(.ant-menu-root) {
  border-bottom: none !important;
  border-inline-end: none !important;
  background: transparent;
}

#basicLayout :deep(.ant-menu-item) {
  border-radius: 8px;
  margin: 4px 8px;
  transition: all 0.3s ease;
}

#basicLayout :deep(.ant-menu-item:hover) {
  background: rgba(255, 182, 193, 0.2);
  transform: translateX(6px) scale(1.02);
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.3);
}

#basicLayout :deep(.ant-menu-item-selected) {
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.3) 0%, rgba(221, 160, 221, 0.3) 100%);
  color: #ff69b4;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(255, 182, 193, 0.4);
}

#basicLayout .content {
  padding: 32px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(15px);
  margin-bottom: 28px;
  border-radius: 32px;
  box-shadow: 0 8px 32px rgba(255, 182, 193, 0.2);
  position: relative;
  z-index: 1;
  min-height: calc(100vh - 200px);
  border: 2px solid rgba(255, 182, 193, 0.2);
}

#basicLayout .footer {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(15px);
  padding: 20px;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  text-align: center;
  box-shadow: 0 -4px 20px rgba(255, 182, 193, 0.2);
  border-top: 2px solid rgba(255, 182, 193, 0.3);
  z-index: 10;
  border-radius: 24px 24px 0 0;
}

#basicLayout .footer a {
  color: #ff69b4;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
  font-size: 15px;
}

#basicLayout .footer a:hover {
  color: #ff1493;
  text-shadow: 0 0 12px rgba(255, 182, 193, 0.6);
  transform: scale(1.05);
}
</style>
