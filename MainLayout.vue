<template>
  <el-container class="main-layout">
    <el-header class="header">
      <div class="header-container">
        <div class="logo-area" @click="router.push('/home')">
          <div class="el-header_logo"></div>
          <span class="logo-text">快找</span>
        </div>

        <el-menu
          class="nav-menu"
          mode="horizontal"
          active-text-color="#ff6700"
          background-color="#ffffff"
          :default-active="activeMenu"
          text-color="#333333"
          :ellipsis="false"
          router
        >
          <el-menu-item index="/home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <template v-if="userRole === 'ADMIN'">
            <el-sub-menu index="/admin">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>系统管理</span>
              </template>
              <el-menu-item index="/home/admin/user-manage">用户管理</el-menu-item>
              <el-menu-item index="/home/admin/audit">职位审核</el-menu-item>
            </el-sub-menu>
          </template>

          <template v-if="userRole === 'HR' ">
            <el-menu-item index="/home/jobadd">
              <el-icon><Position /></el-icon>
              <span>发布职位</span>
            </el-menu-item>
            <el-menu-item index="/home/message">
              <el-icon><User /></el-icon>
              <span>收到的简历</span>
            </el-menu-item>
          </template>

          <template v-if="userRole === 'CANDIDATE'">
            <el-menu-item index="/home/resume">
              <el-icon><Document /></el-icon>
              <span>个人简历</span>
            </el-menu-item>
            <el-menu-item index="/home/user/profile">
              <el-icon><User /></el-icon>
              <span>个人资料</span>
            </el-menu-item>
          </template>
        </el-menu>

        <div class="user-info">
          <span class="welcome-text">欢迎你，<el-tag size="small">{{ userRole }}</el-tag></span>
          <el-divider direction="vertical" />
          <el-button type="danger" size="small" plain @click="handleLogout">退出</el-button>
        </div>
      </div>
    </el-header>

    <el-main class="content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled,
  Document,
  User,
  Setting,
  Position
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)


const userRole = localStorage.getItem('role') || '未登录'


const handleLogout = () => {
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
}

.header {
  height: 60px !important;
  background-color: #ffffff;
  padding: 0;
  width: 100%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-bottom: 1px solid #e8e8e8;
  z-index: 100;
}

.header-container {
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.el-header_logo {
  width: 36px;
  height: 36px;
  background: url('@/assets/logo.png') no-repeat center;
  background-size: contain;
  background-color: #ff6700;
  border-radius: 50%;
}

.logo-text {
  color: #ff6700;
  font-size: 22px;
  font-weight: bold;
}

.nav-menu {
  height: 60px;
  border: none;
  margin-left: 20px;
  flex: 1; /* 占据中间空间 */
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.welcome-text {
  font-size: 14px;
  color: #666;
}

.content {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
  overflow-y: auto;
}

:deep(.el-menu--horizontal) {
  border-bottom: none !important;
}

:deep(.el-menu-item) {
  height: 60px !important;
  line-height: 60px !important;
}
</style>