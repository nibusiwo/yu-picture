<template>
  <div id="userProfilePage">
    <a-card :bordered="false" style="max-width: 800px; margin: 0 auto">
      <template #title>
        <h2 style="margin: 0">个人设置</h2>
      </template>
      <a-form :model="formState" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }" @finish="handleSubmit">
        <!-- 头像上传 -->
        <a-form-item label="头像">
          <div class="avatar-upload-container">
            <a-upload
              name="file"
              :show-upload-list="false"
              :before-upload="beforeUpload"
              :custom-request="handleAvatarUpload"
              accept="image/*"
            >
              <div class="avatar-wrapper">
                <a-avatar :size="120" :src="avatarUrl || defaultAvatar">
                  <template #icon><UserOutlined /></template>
                </a-avatar>
                <div class="avatar-mask">
                  <CameraOutlined />
                  <div>点击上传</div>
                </div>
              </div>
            </a-upload>
            <div class="avatar-tips">
              <div>支持 JPG、PNG、GIF、WEBP 格式</div>
              <div>文件大小不超过 5MB</div>
            </div>
          </div>
        </a-form-item>

        <!-- 用户名 -->
        <a-form-item
          label="用户名"
          name="userName"
          :rules="[
            { required: true, message: '请输入用户名' },
            { max: 20, message: '用户名长度不能超过20个字符' },
          ]"
        >
          <a-input v-model:value="formState.userName" placeholder="请输入用户名" :maxlength="20" show-count />
        </a-form-item>

        <!-- 用户简介 -->
        <a-form-item
          label="个人简介"
          name="userProfile"
          :rules="[{ max: 200, message: '简介长度不能超过200个字符' }]"
        >
          <a-textarea
            v-model:value="formState.userProfile"
            placeholder="请输入个人简介（选填）"
            :rows="4"
            :maxlength="200"
            show-count
          />
        </a-form-item>

        <!-- 账号信息（只读） -->
        <a-form-item label="账号">
          <a-input v-model:value="loginUserStore.loginUser.userAccount" disabled />
        </a-form-item>

        <!-- 用户角色（只读） -->
        <a-form-item label="角色">
          <a-tag :color="loginUserStore.loginUser.userRole === 'admin' ? 'red' : 'blue'">
            {{ loginUserStore.loginUser.userRole === 'admin' ? '管理员' : '普通用户' }}
          </a-tag>
        </a-form-item>

        <!-- 提交按钮 -->
        <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
          <a-space>
            <a-button type="primary" html-type="submit" :loading="loading">保存修改</a-button>
            <a-button @click="handleReset">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script lang="ts" setup>
import { reactive, onMounted, ref, computed } from 'vue'
import { UserOutlined, CameraOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { updateUserUsingPost } from '@/api/userController.ts'
import request from '@/request'

const loginUserStore = useLoginUserStore()

// 默认头像
const defaultAvatar = 'https://gw.alipayobjects.com/zos/antfincdn/XAosXuNZyF/BiazfanxmamNRoxxVxka.png'

// 表单状态
const formState = reactive<{
  userName: string
  userAvatar: string
  userProfile: string
}>({
  userName: '',
  userAvatar: '',
  userProfile: '',
})

// 原始数据（用于重置）
const originalData = reactive({
  userName: '',
  userAvatar: '',
  userProfile: '',
})

// 加载状态
const loading = ref(false)
const uploading = ref(false)

// 头像显示URL（用于实时预览）
const avatarUrl = computed(() => {
  return formState.userAvatar || loginUserStore.loginUser.userAvatar || defaultAvatar
})

// 初始化表单数据
const initFormData = () => {
  const user = loginUserStore.loginUser
  formState.userName = user.userName || ''
  formState.userAvatar = user.userAvatar || ''
  formState.userProfile = user.userProfile || ''
  // 保存原始数据
  originalData.userName = user.userName || ''
  originalData.userAvatar = user.userAvatar || ''
  originalData.userProfile = user.userProfile || ''
}

// 上传前校验
const beforeUpload = (file: File) => {
  console.log('beforeUpload 被调用，文件：', file.name, file.type, file.size)
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    message.error('只能上传图片文件！')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    message.error('图片大小不能超过 5MB！')
    return false
  }
  // 使用 custom-request 时，返回 true 或不返回值，让 custom-request 执行
  return true
}

// 自定义头像上传
const handleAvatarUpload = async (options: any) => {
  console.log('handleAvatarUpload 被调用，options：', options)
  const { file } = options
  if (!file) {
    console.error('文件为空')
    message.error('文件不能为空')
    return
  }
  if (uploading.value) {
    console.log('正在上传中，跳过')
    return
  }
  uploading.value = true
  console.log('开始上传文件：', file.name, file.type, file.size)
  const formData = new FormData()
  formData.append('file', file)

  try {
    const res = await request<API.BaseResponseString_>('/api/file/upload/avatar', {
      method: 'POST',
      data: formData,
      // 不手动设置 Content-Type，让 axios 自动设置 multipart/form-data 和 boundary
    })
    console.log('头像上传响应：', res)
    if (res.data.code === 0 && res.data.data) {
      const avatarUrl = res.data.data
      console.log('头像URL：', avatarUrl)
      formState.userAvatar = avatarUrl
      message.success('头像上传成功')
      // 立即更新显示
      console.log('更新后的头像URL：', formState.userAvatar)
    } else {
      console.error('头像上传失败，响应：', res.data)
      message.error('头像上传失败：' + (res.data.message || '未知错误'))
    }
  } catch (error: any) {
    console.error('头像上传错误：', error)
    if (error.response) {
      console.error('错误响应：', error.response)
      message.error('头像上传失败：' + (error.response.data?.message || error.response.statusText || '服务器错误'))
    } else if (error.request) {
      message.error('头像上传失败：无法连接到服务器，请检查网络连接')
    } else {
      message.error('头像上传失败：' + (error.message || '未知错误'))
    }
  } finally {
    uploading.value = false
  }
}

// 提交表单
const handleSubmit = async (values: any) => {
  if (loading.value) {
    return
  }
  loading.value = true
  try {
    // 调用更新接口（使用 /update/my 接口）
    const res = await request<API.BaseResponseBoolean_>('/api/user/update/my', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      data: {
        userName: formState.userName,
        userAvatar: formState.userAvatar,
        userProfile: formState.userProfile,
      },
    })
    if (res.data.code === 0) {
      message.success('修改成功')
      // 刷新用户信息
      await loginUserStore.fetchLoginUser()
      // 更新原始数据
      originalData.userName = formState.userName
      originalData.userAvatar = formState.userAvatar
      originalData.userProfile = formState.userProfile
    } else {
      message.error('修改失败：' + res.data.message)
    }
  } catch (error: any) {
    console.error('修改个人信息错误：', error)
    console.error('请求URL：', '/api/user/update/my')
    console.error('请求数据：', {
      userName: formState.userName,
      userAvatar: formState.userAvatar,
      userProfile: formState.userProfile,
    })
    if (error.response) {
      if (error.response.status === 404) {
        message.error('修改失败：接口不存在（404）。请确认：1. 后端服务已重启 2. 后端代码已编译 3. 接口路径为 /api/user/update/my')
        console.error('404 错误详情：', {
          status: error.response.status,
          statusText: error.response.statusText,
          url: error.config?.url,
          method: error.config?.method,
        })
      } else {
        message.error('修改失败：' + (error.response.data?.message || error.response.statusText || '服务器错误'))
      }
    } else if (error.request) {
      message.error('修改失败：无法连接到服务器，请检查网络连接和后端服务是否运行')
      console.error('请求失败详情：', error.request)
    } else {
      message.error('修改失败：' + (error.message || '未知错误'))
    }
  } finally {
    loading.value = false
  }
}

// 重置表单
const handleReset = () => {
  formState.userName = originalData.userName
  formState.userAvatar = originalData.userAvatar
  formState.userProfile = originalData.userProfile
  message.info('已重置为原始数据')
}

// 组件挂载时初始化
onMounted(async () => {
  // 确保用户信息已加载
  if (!loginUserStore.loginUser.id) {
    await loginUserStore.fetchLoginUser()
  }
  initFormData()
})
</script>

<style scoped>
#userProfilePage {
  padding: 24px;
  min-height: calc(100vh - 64px);
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.avatar-upload-container {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 16px;
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-wrapper:hover {
  transform: scale(1.05);
}

.avatar-wrapper:hover .avatar-mask {
  opacity: 1;
}

.avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.avatar-mask .anticon {
  font-size: 24px;
  margin-bottom: 8px;
}

.avatar-tips {
  color: #8c8c8c;
  font-size: 12px;
  line-height: 1.5;
}

:deep(.ant-card) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
}

:deep(.ant-form-item-label > label) {
  font-weight: 500;
}

:deep(.ant-input-disabled) {
  background-color: #f5f5f5;
  cursor: not-allowed;
}
</style>

