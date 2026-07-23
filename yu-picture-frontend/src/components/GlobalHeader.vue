<template>
  <div id="globalHeader">
    <a-row :wrap="false">
      <a-col flex="200px">
        <router-link to="/">
          <div class="title-bar">
            <img class="logo" src="../assets/logo2.png" alt="logo" />
            <div class="title">智慧图灵</div>
          </div>
        </router-link>
      </a-col>
      <a-col flex="auto">
        <a-menu
          v-model:selectedKeys="current"
          mode="horizontal"
          :items="items"
          @click="doMenuClick"
        />
      </a-col>
      <!-- 用户信息展示栏 -->
      <a-col flex="120px">
        <div class="user-login-status">
          <div v-if="loginUserStore.loginUser.id">
            <a-dropdown>
              <a-space>
                <a-avatar :src="loginUserStore.loginUser.userAvatar" />
                {{ loginUserStore.loginUser.userName ?? '无名' }}
              </a-space>
              <template #overlay>
                <a-menu>
                  <a-menu-item>
                    <router-link to="/user/profile">
                      <SettingOutlined />
                      个人设置
                    </router-link>
                  </a-menu-item>
                  <a-menu-item>
                    <router-link to="/my_space">
                      <UserOutlined />
                      我的空间
                    </router-link>
                  </a-menu-item>
                  <a-menu-item @click="doLogout">
                    <LogoutOutlined />
                    退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
          <div v-else>
            <a-button type="primary" href="/user/login">登录</a-button>
          </div>
        </div>
      </a-col>
    </a-row>
  </div>
</template>
<script lang="ts" setup>
import { computed, h, ref } from 'vue'
import { HomeOutlined, LogoutOutlined, UserOutlined, SettingOutlined } from '@ant-design/icons-vue'
import { MenuProps, message } from 'ant-design-vue'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { userLogoutUsingPost } from '@/api/userController.ts'

const loginUserStore = useLoginUserStore()

// 未经过滤的菜单项
const originItems = [
  {
    key: '/',
    icon: () => h(HomeOutlined),
    label: '主页',
    title: '主页',
  },
  {
    key: '/add_picture',
    label: '创建图片',
    title: '创建图片',
  },
  {
    key: '/admin/userManage',
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: '/admin/pictureManage',
    label: '图片管理',
    title: '图片管理',
  },
  {
    key: '/admin/spaceManage',
    label: '空间管理',
    title: '空间管理',
  },
  {
    key: 'others',
    label: h('a', { href: 'https://blog.csdn.net/2402_87298751?spm=1000.2115.3001.5343', target: '_blank' }, '个人博客'),
    title: '个人博客',
  },
]

// 根据权限过滤菜单项
const filterMenus = (menus = [] as MenuProps['items']) => {
  return menus?.filter((menu) => {
    // 管理员才能看到 /admin 开头的菜单
    if (menu?.key?.startsWith('/admin')) {
      const loginUser = loginUserStore.loginUser
      if (!loginUser || loginUser.userRole !== 'admin') {
        return false
      }
    }
    return true
  })
}

// 展示在菜单的路由数组
const items = computed(() => filterMenus(originItems))

const router = useRouter()
// 当前要高亮的菜单项
const current = ref<string[]>([])
// 监听路由变化，更新高亮菜单项
router.afterEach((to, from, next) => {
  current.value = [to.path]
})

// 路由跳转事件
const doMenuClick = ({ key }) => {
  router.push({
    path: key,
  })
}

// 用户注销
const doLogout = async () => {
  const res = await userLogoutUsingPost()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败，' + res.data.message)
  }
}
</script>

<style scoped>
#globalHeader {
  transition: all 0.3s ease;
}

#globalHeader .title-bar {
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
  padding: 4px 0;
}

#globalHeader .title-bar:hover {
  transform: scale(1.02);
}

.title {
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 50%, #ffc0cb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 22px;
  font-weight: 700;
  margin-left: 16px;
  letter-spacing: 1px;
  text-shadow: 0 0 20px rgba(255, 182, 193, 0.3);
  animation: titleShine 3s ease-in-out infinite;
}

@keyframes titleShine {
  0%, 100% {
    filter: brightness(1);
  }
  50% {
    filter: brightness(1.2);
  }
}

.logo {
  height: 48px;
  transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  filter: drop-shadow(0 4px 8px rgba(255, 182, 193, 0.4));
  animation: logoFloat 3s ease-in-out infinite;
}

.logo:hover {
  transform: rotate(10deg) scale(1.1);
  filter: drop-shadow(0 6px 12px rgba(255, 182, 193, 0.6));
}

@keyframes logoFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

#globalHeader :deep(.ant-menu) {
  background: transparent;
  border-bottom: none;
}

#globalHeader :deep(.ant-menu-item) {
  border-radius: 8px;
  margin: 0 4px;
  transition: all 0.3s ease;
  font-weight: 500;
}

#globalHeader :deep(.ant-menu-item:hover) {
  background: rgba(255, 182, 193, 0.2);
  color: #ff69b4;
  transform: translateY(-2px);
  border-radius: 12px;
}

#globalHeader :deep(.ant-menu-item-selected) {
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.3) 0%, rgba(255, 192, 203, 0.3) 100%);
  color: #ff69b4;
  border-bottom: 3px solid #ffb6c1;
  border-radius: 12px 12px 0 0;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.3);
}

.user-login-status {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.user-login-status :deep(.ant-avatar) {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
}

.user-login-status :deep(.ant-avatar:hover) {
  transform: scale(1.15) rotate(5deg);
  box-shadow: 0 6px 16px rgba(255, 182, 193, 0.5);
}

.user-login-status :deep(.ant-space) {
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.user-login-status :deep(.ant-space:hover) {
  background: rgba(255, 182, 193, 0.2);
  transform: scale(1.05);
}

.user-login-status :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #ffb6c1 0%, #ffc0cb 100%);
  border: none;
  border-radius: 24px;
  padding: 6px 24px;
  height: auto;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.4);
  color: white;
}

.user-login-status :deep(.ant-btn-primary:hover) {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.6);
  background: linear-gradient(135deg, #ffc0cb 0%, #ffb6c1 100%);
}
</style>
