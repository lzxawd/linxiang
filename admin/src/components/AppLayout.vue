<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const isCollapsed = ref(false)
const isMobileOpen = ref(false)

const menuItems = [
  { path: '/dashboard', icon: 'Odometer', label: '数据看板' },
  { path: '/users', icon: 'User', label: '用户管理' },
  { path: '/items', icon: 'Goods', label: '物品管理' },
  { path: '/categories', icon: 'Menu', label: '分类管理' },
  { path: '/orders', icon: 'Document', label: '订单管理' },
  { path: '/comments', icon: 'ChatLineSquare', label: '评论管理' },
  { path: '/messages', icon: 'Bell', label: '消息管理' },
]

function goTo(path) {
  router.push(path)
  isMobileOpen.value = false
}
</script>

<template>
  <div class="app-layout" :class="{ 'sidebar-collapsed': isCollapsed }">
    <!-- 移动端遮罩 -->
    <div v-if="isMobileOpen" class="mobile-overlay" @click="isMobileOpen = false"></div>

    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ open: isMobileOpen }">
      <div class="sidebar-header">
        <div class="logo">
          <span class="logo-dot"></span>
          <span v-if="!isCollapsed" class="logo-text">邻享后台</span>
        </div>
        <el-button class="collapse-btn" :icon="isCollapsed ? 'Expand' : 'Fold'" text @click="isCollapsed = !isCollapsed" />
      </div>

      <nav class="sidebar-nav">
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
          @click="goTo(item.path)"
        >
          <el-icon :size="20"><component :is="item.icon" /></el-icon>
          <span v-if="!isCollapsed" class="nav-label">{{ item.label }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="nav-item" @click="auth.logout()">
          <el-icon :size="20"><SwitchButton /></el-icon>
          <span v-if="!isCollapsed" class="nav-label">退出登录</span>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-area">
      <!-- 顶部导航栏 -->
      <header class="topbar">
        <div class="topbar-left">
          <el-button class="hamburger" text @click="isMobileOpen = !isMobileOpen">
            <el-icon :size="22"><component :is="isMobileOpen ? 'Close' : 'Menu'" /></el-icon>
          </el-button>
          <h1 class="page-title">{{ route.meta.title }}</h1>
        </div>
        <div class="topbar-right">
          <span class="admin-name">{{ auth.userInfo?.nickname || auth.userInfo?.username || '管理员' }}</span>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
}

/* ===== 侧边栏 ===== */
.sidebar {
  width: 240px;
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.45);
  backdrop-filter: blur(30px);
  -webkit-backdrop-filter: blur(30px);
  border-right: 1px solid rgba(255, 255, 255, 0.4);
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  z-index: 100;
  flex-shrink: 0;
}

.sidebar-collapsed .sidebar {
  width: 72px;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 16px;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-dot {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, #0071e3, #409cff);
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.3px;
  white-space: nowrap;
}

.collapse-btn {
  display: none;
}

.sidebar-nav {
  flex: 1;
  padding: 8px 12px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: var(--text-secondary);
  font-size: 15px;
  font-weight: 500;
}

.nav-item:hover {
  background: rgba(0, 113, 227, 0.08);
  color: var(--primary);
}

.nav-item.active {
  background: rgba(0, 113, 227, 0.12);
  color: var(--primary);
  font-weight: 600;
}

.nav-label {
  white-space: nowrap;
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid var(--border);
}

/* ===== 主内容区 ===== */
.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

/* ===== 顶部导航栏 ===== */
.topbar {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
  z-index: 50;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hamburger {
  display: none;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: -0.3px;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-name {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

/* ===== 内容区 ===== */
.content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* ===== 移动端 ===== */
@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: -280px;
    top: 0;
    width: 260px;
    transition: left 0.3s ease;
  }

  .sidebar.open {
    left: 0;
  }

  .sidebar-collapsed .sidebar {
    width: 260px;
  }

  .collapse-btn {
    display: none !important;
  }

  .mobile-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.35);
    z-index: 99;
    backdrop-filter: blur(2px);
  }

  .hamburger {
    display: flex;
  }

  .content {
    padding: 16px;
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .collapse-btn {
    display: flex;
  }
}
</style>
