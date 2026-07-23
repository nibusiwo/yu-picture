<template>
  <div id="globalSider">
    <a-layout-sider
      v-if="loginUserStore.loginUser.id"
      width="200"
      breakpoint="lg"
      collapsed-width="0"
    >
      <a-menu
        v-model:selectedKeys="current"
        mode="inline"
        :items="menuItems"
        @click="doMenuClick"
      />
    </a-layout-sider>
  </div>
</template>
<script lang="ts" setup>
import { computed, h, ref, watchEffect } from 'vue'
import { PictureOutlined, TeamOutlined, UserOutlined } from '@ant-design/icons-vue'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { SPACE_TYPE_ENUM } from '@/constants/space.ts'
import { listMyTeamSpaceUsingPost } from '@/api/spaceUserController.ts'
import { message } from 'ant-design-vue'

const loginUserStore = useLoginUserStore()

// 固定的菜单列表
const fixedMenuItems = [
  {
    key: '/',
    icon: () => h(PictureOutlined),
    label: '公共图库',
  },
  {
    key: '/my_space',
    label: '我的空间',
    icon: () => h(UserOutlined),
  },
  {
    key: '/add_space?type=' + SPACE_TYPE_ENUM.TEAM,
    label: '创建团队',
    icon: () => h(TeamOutlined),
  },
]

const teamSpaceList = ref<API.SpaceUserVO[]>([])
const menuItems = computed(() => {
  // 如果用户没有团队空间，则只展示固定菜单
  if (teamSpaceList.value.length < 1) {
    return fixedMenuItems
  }
  // 如果用户有团队空间，则展示固定菜单和团队空间菜单
  // 展示团队空间分组
  const teamSpaceSubMenus = teamSpaceList.value.map((spaceUser) => {
    const space = spaceUser.space
    return {
      key: '/space/' + spaceUser.spaceId,
      label: space?.spaceName,
    }
  })
  const teamSpaceMenuGroup = {
    type: 'group',
    label: '我的团队',
    key: 'teamSpace',
    children: teamSpaceSubMenus,
  }
  return [...fixedMenuItems, teamSpaceMenuGroup]
})

// 加载团队空间列表
const fetchTeamSpaceList = async () => {
  const res = await listMyTeamSpaceUsingPost()
  if (res.data.code === 0 && res.data.data) {
    teamSpaceList.value = res.data.data
  } else {
    message.error('加载我的团队空间失败，' + res.data.message)
  }
}

/**
 * 监听变量，改变时触发数据的重新加载
 */
watchEffect(() => {
  // 登录才加载
  if (loginUserStore.loginUser.id) {
    fetchTeamSpaceList()
  }
})

const router = useRouter()
// 当前要高亮的菜单项
const current = ref<string[]>([])
// 监听路由变化，更新高亮菜单项
router.afterEach((to, from, next) => {
  current.value = [to.path]
})

// 路由跳转事件
const doMenuClick = ({ key }) => {
  router.push(key)
}
</script>

<style scoped>
#globalSider :deep(.ant-layout-sider) {
  background: none;
}

#globalSider :deep(.ant-menu) {
  background: transparent;
  border: none;
}

#globalSider :deep(.ant-menu-item) {
  border-radius: 16px;
  margin: 8px 12px;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  height: 52px;
  line-height: 52px;
  font-weight: 500;
  border: 2px solid transparent;
}

#globalSider :deep(.ant-menu-item:hover) {
  background: rgba(255, 182, 193, 0.25);
  transform: translateX(8px) scale(1.02);
  color: #ff69b4;
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.3);
}

#globalSider :deep(.ant-menu-item-selected) {
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.35) 0%, rgba(255, 192, 203, 0.35) 100%);
  color: #ff69b4;
  font-weight: 700;
  box-shadow: 0 6px 20px rgba(255, 182, 193, 0.4);
  border-left: 4px solid #ffb6c1;
}

#globalSider :deep(.ant-menu-item-selected::after) {
  display: none;
}

#globalSider :deep(.ant-menu-item-icon) {
  font-size: 20px;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  color: #ff69b4;
}

#globalSider :deep(.ant-menu-item:hover .ant-menu-item-icon) {
  transform: scale(1.2) rotate(5deg);
  color: #ff1493;
}

#globalSider :deep(.ant-menu-item-group-title) {
  color: #ff69b4;
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1.5px;
  padding: 20px 12px 12px;
  margin-top: 12px;
  position: relative;
}

#globalSider :deep(.ant-menu-item-group-title::before) {
  content: '💕';
  margin-right: 8px;
  font-size: 14px;
}

#globalSider :deep(.ant-menu-submenu-title) {
  border-radius: 10px;
  margin: 6px 12px;
  transition: all 0.3s ease;
}

#globalSider :deep(.ant-menu-submenu-title:hover) {
  background: rgba(255, 182, 193, 0.25);
  color: #ff69b4;
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.3);
}
</style>
