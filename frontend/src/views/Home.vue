<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside class="sidebar" :class="{ collapsed: sbCollapsed }">
      <div class="sb-glow"></div>

      <div class="sb-brand">
        <div class="sb-logo">
          <svg viewBox="0 0 44 44" class="sb-logo-icon">
            <defs>
              <linearGradient id="bookGrad2" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#f2b8a8"/>
                <stop offset="100%" stop-color="#e08070"/>
              </linearGradient>
            </defs>
            <rect x="6" y="22" width="7" height="18" rx="2.5" fill="url(#bookGrad2)" opacity=".55"/>
            <rect x="15" y="12" width="7" height="28" rx="2.5" fill="url(#bookGrad2)" opacity=".75"/>
            <rect x="24" y="6" width="7" height="34" rx="2.5" fill="url(#bookGrad2)" opacity=".9"/>
            <rect x="33" y="14" width="7" height="26" rx="2.5" fill="url(#bookGrad2)"/>
          </svg>
        </div>
        <span class="sb-title" v-show="!sbCollapsed">智慧校园</span>
        <span class="sb-subtitle" v-show="!sbCollapsed">CampusHub</span>
      </div>

      <nav class="sb-nav">
        <template v-for="group in visibleGroups" :key="group.label">
          <div class="sb-section-label" v-show="!sbCollapsed">{{ group.label }}</div>
          <router-link
              v-for="item in group.items" :key="item.path"
              :to="item.path" class="sb-item" active-class="sb-active"
              :title="sbCollapsed ? item.title : ''"
          >
            <el-icon>
              <component :is="item.icon"/>
            </el-icon>
            <span v-show="!sbCollapsed">{{ item.title }}</span>
          </router-link>
        </template>
      </nav>

      <div class="sb-footer">
        <div class="sb-footer-deco" v-show="!sbCollapsed">
          <svg viewBox="0 0 200 40" xmlns="http://www.w3.org/2000/svg" class="sb-deco-svg">
            <circle cx="30" cy="20" r="16" fill="none" stroke="rgba(224,128,112,.12)" stroke-width="1"/>
            <circle cx="80" cy="20" r="10" fill="none" stroke="rgba(196,154,76,.1)" stroke-width="1"/>
            <circle cx="140" cy="20" r="14" fill="none" stroke="rgba(74,140,111,.1)" stroke-width="1"/>
          </svg>
        </div>
        <div class="sb-user-row">
          <router-link to="/profile" class="sb-avatar-link" title="个人中心">
            <img
                class="sb-avatar-img"
                :src="imgUrl(store.user?.avatar || '/images/default/default_avatar.png')"
                alt="avatar"
            />
          </router-link>
          <div class="sb-user-info" v-show="!sbCollapsed">
            <span class="sb-user-name">{{ store.user?.nickname || '用户' }}</span>
            <span class="sb-user-role">{{ roleLabel }}</span>
          </div>
        </div>
        <router-link to="/profile" class="sb-settings-link" v-show="!sbCollapsed">
          <el-icon>
            <Setting/>
          </el-icon>
          <span>个人中心</span>
        </router-link>
      </div>
    </el-aside>

    <!-- 右侧区域 -->
    <el-container class="main-area">
      <el-header class="topbar">
        <div class="tb-left">
          <button class="tb-toggle" @click="sbCollapsed = !sbCollapsed" title="折叠侧边栏">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                 stroke-linecap="round">
              <line x1="3" y1="6" x2="21" y2="6"/>
              <line x1="3" y1="12" x2="21" y2="12"/>
              <line x1="3" y1="18" x2="21" y2="18"/>
            </svg>
          </button>
          <div class="tb-breadcrumb">
            <el-icon class="tbb-home">
              <HomeFilled/>
            </el-icon>
            <span class="tbb-sep">/</span>
            <span class="tbb-current">{{ pageTitle }}</span>
          </div>
          <span class="tb-greeting">{{ greeting }}</span>
        </div>
        <div class="tb-right">
          <span class="tb-role-badge">{{ roleLabel }}</span>
          <button class="tb-logout" @click="logout">
            <el-icon>
              <SwitchButton/>
            </el-icon>
            <span>退出</span>
          </button>
        </div>
      </el-header>
      <el-main class="content">
        <router-view/>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import {computed, ref} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {useUserStore} from '@/store/userStore'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const imgBase = 'http://localhost:8081'
const imgUrl = (path) => path ? (path.startsWith('http') ? path : imgBase + path) : imgBase + '/images/default/default.png'

const sbCollapsed = ref(false)

const logout = () => {
  store.logout();
  router.push('/login')
}

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 8) return '夜深了，注意休息  🌙'
  if (h < 12) return '早上好  ☀️'
  if (h < 14) return '中午好  🌤️'
  if (h < 18) return '下午好  🌿'
  return '晚上好  🌙'
})

const pageTitle = computed(() => {
  const map = {
    dashboard: '首页概览', menu: '食堂点餐', express: '快递代取',
    trade: '二手交易', lostfound: '失物招领', course: '课程评价',
    library: '图书借阅', club: '社团活动', qa: '智能问答', admin: '系统管理',
    'merchant-food': '食堂管理', 'taker-express': '快递管理', profile: '个人中心'
  }
  return map[route.path.split('/')[1] || 'dashboard'] || ''
})

const roleLabel = computed(() => {
  const map = {
    admin: '系统管理员',
    merchant: '食堂商家',
    taker: '代取员',
    librarian: '图书管理员',
    club_admin: '社团管理员'
  }
  return map[store.user?.role] || '学生'
})

/* 按角色过滤菜单 */
const allGroups = [
  {
    label: '校园生活', items: [
      {path: '/menu', title: '食堂点餐', icon: 'Food'},
      {path: '/express', title: '快递代取', icon: 'Van'},
      {path: '/trade', title: '二手交易', icon: 'Sell'},
      {path: '/lostfound', title: '失物招领', icon: 'Search'},
    ]
  },
  {
    label: '学习成长', items: [
      {path: '/course', title: '课程评价', icon: 'Edit'},
      {path: '/library', title: '图书借阅', icon: 'Reading'},
      {path: '/club', title: '社团活动', icon: 'UserFilled'},
    ]
  },
  {
    label: '智能服务', items: [
      {path: '/qa', title: '智能问答', icon: 'ChatDotRound'},
      {path: '/admin', title: '系统管理', icon: 'Setting'},
    ]
  },
]

const rolePages = {
  merchant: {path: '/merchant-food', title: '食堂管理', icon: 'Food'},
  taker: {path: '/taker-express', title: '快递管理', icon: 'Van'},
  librarian: {path: '/librarian-books', title: '图书管理', icon: 'Reading'},
}

const visibleGroups = computed(() => {
  const role = store.user?.role || 'student'
  // admin: 管理后台 + 全部模块
  if (role === 'admin') return [
    {
      label: '管理后台', items: [
        {path: '/admin', title: '系统管理', icon: 'Setting'},
        rolePages.librarian,
      ]
    },
    ...allGroups.map(g => ({...g, items: g.items.filter(i => i.path !== '/admin')})).filter(g => g.items.length > 0)
  ]
  if (role === 'merchant') return [{label: '食堂管理', items: [rolePages.merchant]}]
  if (role === 'taker') return [{label: '快递管理', items: [rolePages.taker]}]
  if (role === 'librarian') return [
    {label: '图书管理', items: [rolePages.librarian, {path: '/library', title: '图书借阅', icon: 'Reading'}]},
  ]
  // club_admin 是学生+管理员
  if (role === 'club_admin') return allGroups.map(g => ({
    ...g, items: g.items.filter(i => i.path !== '/admin')
  })).filter(g => g.items.length > 0)
  // student
  return allGroups.map(g => ({
    ...g, items: g.items.filter(i => i.path !== '/admin')
  })).filter(g => g.items.length > 0)
})
</script>

<style scoped>
.layout {
  height: 100vh;
  overflow: hidden;
}

/* 侧边栏 */
.sidebar {
  width: 248px !important;
  background: linear-gradient(180deg, #231d19 0%, #2c2420 30%, #3a3028 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
  transition: width .25s cubic-bezier(.4, 0, .2, 1);
}

.sidebar.collapsed {
  width: 68px !important;
}

.sb-glow {
  position: absolute;
  top: -60px;
  left: -60px;
  width: 140px;
  height: 140px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(224, 128, 112, .1) 0%, transparent 70%);
  pointer-events: none;
}

.sb-brand {
  padding: 26px 20px 20px;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, .05);
  position: relative;
}

.collapsed .sb-brand {
  padding: 18px 8px 14px;
}

.sb-logo {
  margin-bottom: 10px;
}

.sb-logo-icon {
  width: 48px;
  height: 48px;
}

.collapsed .sb-logo-icon {
  width: 34px;
  height: 34px;
}

.sb-title {
  display: block;
  font-family: var(--font-heading);
  font-size: 20px;
  color: #f0e6d8;
  letter-spacing: .1em;
}

.sb-subtitle {
  display: block;
  font-size: 10px;
  color: rgba(240, 230, 216, .35);
  letter-spacing: .16em;
  margin-top: 3px;
}

.sb-nav {
  flex: 1;
  padding: 8px 0;
  overflow-y: auto;
}

.sb-section-label {
  font-size: 10px;
  color: rgba(240, 230, 216, .2);
  letter-spacing: .14em;
  padding: 14px 24px 6px;
}

.collapsed .sb-section-label {
  padding: 8px 0 2px;
  text-align: center;
  font-size: 0;
}

.collapsed .sb-section-label::before {
  content: '·';
  font-size: 14px;
}

.sb-item {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 24px;
  margin: 2px 10px;
  border-radius: 8px;
  font-size: 13.5px;
  color: rgba(240, 230, 216, .5);
  text-decoration: none;
  transition: all .2s ease;
  position: relative;
}

.collapsed .sb-item {
  padding: 10px 0;
  margin: 2px 14px;
  justify-content: center;
}

.sb-item:hover {
  color: #f0e6d8;
  background: rgba(255, 255, 255, .03);
}

.sb-active {
  color: #f0e6d8 !important;
  background: rgba(224, 128, 112, .12) !important;
}

.sb-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: var(--coral);
}

.sb-item .el-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.sb-footer {
  padding: 12px 16px 18px;
  border-top: 1px solid rgba(255, 255, 255, .05);
}

.collapsed .sb-footer {
  padding: 10px 8px 14px;
}

.sb-footer-deco {
  margin-bottom: 10px;
}

.sb-deco-svg {
  width: 100%;
  height: 24px;
  opacity: 0.5;
}

.sb-user-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.collapsed .sb-user-row {
  justify-content: center;
}

.sb-avatar-link {
  display: flex;
  text-decoration: none;
  border-radius: 50%;
  transition: box-shadow .2s ease;
}

.sb-avatar-link:hover {
  box-shadow: 0 0 0 3px rgba(224, 128, 112, .25);
}

.sb-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--coral), var(--coral-light));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-heading);
  font-size: 15px;
  flex-shrink: 0;
}

.sb-avatar-img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.sb-settings-link {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
  padding: 6px 0;
  font-size: 12px;
  color: rgba(240, 230, 216, .3);
  text-decoration: none;
  transition: color .2s ease;
}

.sb-settings-link:hover {
  color: var(--coral-light);
}

.sb-settings-link .el-icon {
  font-size: 14px;
}

.sb-user-info {
  flex: 1;
  min-width: 0;
}

.sb-user-name {
  display: block;
  font-size: 13px;
  color: rgba(240, 230, 216, .7);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sb-user-role {
  font-size: 11px;
  color: rgba(240, 230, 216, .35);
}

/* 顶栏 */
.topbar {
  height: 56px !important;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  background: rgba(255, 253, 249, .84);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border-bottom: 1px solid #f0e8dd;
}

.tb-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.tb-toggle {
  width: 34px;
  height: 34px;
  border: none;
  background: none;
  cursor: pointer;
  color: var(--el-text-color-secondary);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all .15s ease;
}

.tb-toggle:hover {
  background: var(--el-fill-color);
  color: var(--wood-mid);
}

.tb-breadcrumb {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.tbb-home {
  font-size: 14px;
  color: var(--coral);
}

.tbb-sep {
  color: #d5cdc3;
}

.tbb-current {
  font-family: var(--font-heading);
  font-size: 14px;
  color: var(--wood-mid);
}

.tb-greeting {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

.tb-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tb-role-badge {
  font-size: 11px;
  color: var(--el-text-color-secondary);
  background: var(--el-fill-color);
  padding: 4px 12px;
  border-radius: 20px;
  letter-spacing: .03em;
}

.tb-logout {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  background: none;
  border: none;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all .18s ease;
}

.tb-logout:hover {
  color: var(--coral);
  background: var(--coral-bg);
}

.tb-logout .el-icon {
  font-size: 15px;
}

.content {
  background: var(--el-bg-color-page);
  padding: 28px 32px;
  overflow-y: auto;
  height: calc(100vh - 56px);
}
</style>
