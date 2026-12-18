<template>
  <el-container class="layout">
    <!-- ============ 侧边栏 ============ -->
    <aside class="aside" :class="{ collapsed }" :style="{ width: collapsed ? '68px' : '224px' }">
      <div class="logo">
        <span class="logo-icon">📚</span>
        <transition name="fade">
          <span v-if="!collapsed" class="logo-text">TutorHub</span>
        </transition>
      </div>

      <nav class="menu">
        <router-link
          v-for="m in MENUS"
          :key="m.path"
          :to="m.path"
          class="menu-item"
          :class="{ active: activeMenu === m.path }"
          :title="collapsed ? m.label : ''"
        >
          <span class="m-icon">{{ m.icon }}</span>
          <transition name="fade">
            <span v-if="!collapsed" class="m-label">{{ m.label }}</span>
          </transition>
          <span v-if="activeMenu === m.path" class="active-dot"></span>
        </router-link>
      </nav>

      <div class="aside-footer">
        <div class="collapse-btn" @click="collapsed = !collapsed">
          {{ collapsed ? '»' : '« 收起菜单' }}
        </div>
      </div>
    </aside>

    <!-- ============ 右侧主体 ============ -->
    <el-container class="right">
      <header class="header">
        <div class="greet">
          <div class="greet-text">{{ greeting }}，{{ userName }} {{ greetEmoji }}</div>
          <div class="greet-date">{{ dateText }}</div>
        </div>
        <div class="header-right">
          <div class="page-badge">{{ pageTitle }}</div>
          <el-button class="logout-btn" plain @click="confirmLogout">🚪 退出登录</el-button>
          <div class="avatar" title="管理员">🙂</div>
        </div>
      </header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const collapsed = ref(false)

const MENUS = [
  { path: '/admin/dashboard', label: '工作台', icon: '📊' },
  { path: '/admin/students', label: '学生管理', icon: '🧑‍🎓' },
  { path: '/admin/teachers', label: '老师管理', icon: '👩‍🏫' },
  { path: '/admin/schedule', label: '排课表', icon: '🗓️' },
  { path: '/admin/records', label: '课时记录', icon: '📝' },
  { path: '/admin/finance', label: '财务', icon: '💰' },
  { path: '/admin/parents', label: '家长管理', icon: '👨‍👩‍👧' },
  { path: '/admin/settings', label: '宣传设置', icon: '📣' }
]

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => MENUS.find((m) => m.path === route.path)?.label || 'TutorHub')

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 9) return '早上好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})
const greetEmoji = computed(() => {
  const h = new Date().getHours()
  if (h < 9) return '🌅'
  if (h < 18) return '☀️'
  return '🌙'
})
const userName = computed(() => authStore.nickname || '老板')
const dateText = computed(() =>
  new Date().toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })
)

async function confirmLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background: var(--nm-sidebar-grad);
  display: flex;
  flex-direction: column;
  transition: width 0.28s cubic-bezier(0.22, 1, 0.36, 1);
  overflow: hidden;
  flex: none;
  box-shadow: 2px 0 16px rgba(10, 60, 30, 0.15);
  z-index: 10;
}
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  flex: none;
}
.logo-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.3));
}
.logo-text {
  color: #fff;
  font-size: 19px;
  font-weight: 800;
  letter-spacing: 0.5px;
  white-space: nowrap;
}
.menu {
  flex: 1;
  padding: 12px 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}
.menu-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.72);
  text-decoration: none;
  font-size: 14.5px;
  white-space: nowrap;
  transition: background 0.2s ease, color 0.2s ease, transform 0.15s ease;
}
.menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  transform: translateX(2px);
}
.menu-item.active {
  background: linear-gradient(135deg, rgba(74, 222, 128, 0.28), rgba(34, 197, 94, 0.2));
  color: #fff;
  font-weight: 600;
  box-shadow: inset 0 0 0 1px rgba(134, 239, 172, 0.25);
}
.m-icon {
  font-size: 18px;
  width: 22px;
  text-align: center;
  flex: none;
}
.active-dot {
  position: absolute;
  right: 10px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #86efac;
  box-shadow: 0 0 8px #86efac;
}
.aside-footer {
  padding: 12px 10px 16px;
  flex: none;
}
.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 9px;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.55);
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.2s ease, color 0.2s ease;
}
.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
.right {
  min-width: 0;
}
.header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid #e8f2eb;
  position: sticky;
  top: 0;
  z-index: 9;
}
.greet-text {
  font-size: 16px;
  font-weight: 700;
  color: var(--nm-text);
}
.greet-date {
  font-size: 12px;
  color: var(--nm-text-mute);
  margin-top: 2px;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}
.page-badge {
  font-size: 13px;
  color: var(--nm-primary-deep, #15803d);
  background: #e8faf0;
  border: 1px solid #c9efd9;
  padding: 5px 14px;
  border-radius: 999px;
  font-weight: 600;
}
.logout-btn {
  border-radius: 999px;
  color: #ef4444;
  border-color: #fecaca;
  font-size: 13px;
  transition: all 0.2s ease;
}
.logout-btn:hover {
  background: #fef2f2;
  border-color: #ef4444;
  color: #dc2626;
}
.avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--nm-grad-soft);
  border: 2px solid #c9efd9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 19px;
}
.main {
  background: var(--nm-bg);
  padding: 20px 24px;
  overflow-y: auto;
}
@media (max-width: 768px) {
  .page-badge,
  .greet-date {
    display: none;
  }
  .main {
    padding: 14px;
  }
}
</style>
