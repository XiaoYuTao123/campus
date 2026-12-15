<template>
  <div class="dash">
    <!-- 英雄横幅 -->
    <div class="hero">
      <div class="hero-bg">
        <svg viewBox="0 0 800 200" preserveAspectRatio="xMidYMid slice" class="hero-svg">
          <defs>
            <linearGradient id="hg" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stop-color="var(--coral)" stop-opacity="0.12"/>
              <stop offset="100%" stop-color="var(--gold)" stop-opacity="0.08"/>
            </linearGradient>
          </defs>
          <rect width="800" height="200" fill="url(#hg)"/>
          <circle cx="680" cy="40" r="160" fill="rgba(224,128,112,.06)"/>
          <circle cx="720" cy="180" r="100" fill="rgba(196,154,76,.05)"/>
          <circle cx="60" cy="160" r="80" fill="rgba(74,140,111,.04)"/>
          <!-- 装饰线条 -->
          <line x1="40" y1="80" x2="120" y2="80" stroke="rgba(224,128,112,.15)" stroke-width="2"
                stroke-linecap="round"/>
          <line x1="40" y1="95" x2="80" y2="95" stroke="rgba(196,154,76,.12)" stroke-width="2" stroke-linecap="round"/>
        </svg>
      </div>
      <div class="hero-body">
        <div class="hero-text">
          <h1 class="hero-greet">{{ greeting }}</h1>
          <p class="hero-date">{{ dateText }}</p>
          <p class="hero-sub">今天也是充满校园活力的一天</p>
        </div>
        <div class="hero-icon">
          <svg viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="hig" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0%" stop-color="#e08070"/>
                <stop offset="100%" stop-color="#c49a4c"/>
              </linearGradient>
            </defs>
            <!-- 学位帽 -->
            <path d="M10,45 L60,18 L110,45 L60,60 L30,50 L10,45Z" fill="none" stroke="url(#hig)" stroke-width="2.5"
                  stroke-linejoin="round"/>
            <rect x="52" y="42" width="16" height="8" rx="2" fill="none" stroke="url(#hig)" stroke-width="1.5"
                  transform="rotate(-15,60,46)"/>
            <!-- 书籍 -->
            <rect x="22" y="70" width="55" height="6" rx="2" fill="#e08070" opacity="0.3"/>
            <rect x="25" y="78" width="55" height="6" rx="2" fill="#c49a4c" opacity="0.25"/>
            <rect x="28" y="86" width="55" height="6" rx="2" fill="#4a8c6f" opacity="0.2"/>
            <!-- 树叶 -->
            <ellipse cx="95" cy="30" rx="14" ry="8" fill="#4a8c6f" opacity="0.2" transform="rotate(-30,95,30)"/>
            <ellipse cx="100" cy="42" rx="12" ry="7" fill="#4a8c6f" opacity="0.15" transform="rotate(15,100,42)"/>
          </svg>
        </div>
      </div>
      <!-- 快速信息条 -->
      <div class="hero-stats">
        <div class="hstat" v-for="s in campusStats" :key="s.label">
          <span class="hstat-num">{{ s.value }}</span>
          <span class="hstat-label">{{ s.label }}</span>
        </div>
      </div>
    </div>

    <!-- 服务入口 -->
    <div class="svc-section">
      <h3 class="svc-heading">校园服务</h3>
      <div class="svc-grid">
        <div
            v-for="card in cards" :key="card.title"
            class="svc-card"
            :style="{ '--accent': card.color }"
            @click="$router.push(card.path)"
        >
          <div class="sc-shine"></div>
          <div class="sc-icon">
            <el-icon :size="26">
              <component :is="card.icon"/>
            </el-icon>
          </div>
          <div class="sc-body">
            <h4 class="sc-title">{{ card.title }}</h4>
            <p class="sc-desc">{{ card.desc }}</p>
          </div>
          <div class="sc-arrow">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                 stroke-linecap="round" stroke-linejoin="round">
              <line x1="5" y1="12" x2="19" y2="12"/>
              <polyline points="12 5 19 12 12 19"/>
            </svg>
          </div>
        </div>
      </div>
    </div>

    <!-- 校园公告 -->
    <div class="ann-section" v-if="announcements.length > 0">
      <h3 class="ann-heading">📢 校园公告</h3>
      <div class="ann-list">
        <div v-for="a in announcements" :key="a.id" class="ann-item">
          <div class="ann-dot" :class="'pri'+a.priority"></div>
          <div class="ann-body">
            <span class="ann-title">{{ a.title }}</span>
            <span class="ann-content">{{ a.content }}</span>
          </div>
          <span class="ann-time">{{ a.createTime?.slice(0, 10) }}</span>
        </div>
      </div>
    </div>

    <!-- 底部 -->
    <div class="dash-footer">
      <div class="df-quote">
        <p>「 校园生活的每一刻，都值得被温柔以待 」</p>
      </div>
      <div class="df-time">
        <span class="dft-clock">{{ currentTime }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed, ref, onMounted, onUnmounted} from 'vue'
import {useRouter} from 'vue-router'
import {useUserStore} from '@/store/userStore'
import request from '@/api/request'

const router = useRouter()
const store = useUserStore()

const announcements = ref([])

const greeting = computed(() => {
  const h = new Date().getHours()
  const name = store.user?.nickname || '同学'
  if (h < 8) return `${name}，夜深了`
  if (h < 12) return `早上好，${name}`
  if (h < 14) return `中午好，${name}`
  if (h < 18) return `下午好，${name}`
  return `晚上好，${name}`
})

const dateText = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${week[d.getDay()]}`
})

const currentTime = ref('')
let timer = null
onMounted(async () => {
  const update = () => {
    const d = new Date()
    currentTime.value = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
  }
  update()
  timer = setInterval(update, 1000)
  try {
    const r = await request.get('/admin/announcements', {params: {page: 1}})
    if (r.data) announcements.value = r.data.list || r.data.records || []
  } catch (e) { /* ignore */
  }
})
onUnmounted(() => clearInterval(timer))

const campusStats = [
  {label: '服务模块', value: '10'},
  {label: '今日菜品', value: '28+'},
  {label: '馆藏图书', value: '8万+'},
  {label: '活跃社团', value: '15+'},
]

const cards = [
  {title: '食堂点餐', desc: '浏览菜单 · AI 推荐', icon: 'Food', color: '#4a8c6f', path: '/menu'},
  {title: '快递代取', desc: '发布任务 · 帮取快递', icon: 'Van', color: '#5b8c9e', path: '/express'},
  {title: '二手交易', desc: '闲置物品 · 自由买卖', icon: 'Sell', color: '#c49a4c', path: '/trade'},
  {title: '失物招领', desc: '寻物启事 · 失物招领', icon: 'Search', color: '#c97064', path: '/lostfound'},
  {title: '课程评价', desc: '选课参考 · 真实评价', icon: 'Edit', color: '#7a8c6f', path: '/course'},
  {title: '图书借阅', desc: '馆藏检索 · 便捷借阅', icon: 'Reading', color: '#8c7a5b', path: '/library'},
  {title: '社团活动', desc: '加入社团 · 参与活动', icon: 'UserFilled', color: '#6b8c9e', path: '/club'},
  {title: '智能问答', desc: 'AI 助手 · 有问必答', icon: 'ChatDotRound', color: '#8c6b7a', path: '/qa'},
]
</script>

<style scoped>
.dash {
  max-width: 1100px;
}

/* 英雄横幅 */
.hero {
  position: relative;
  border-radius: 18px;
  overflow: hidden;
  margin-bottom: 28px;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  box-shadow: var(--shadow-card);
}

.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.hero-svg {
  width: 100%;
  height: 100%;
  opacity: 0.7;
}

.hero-body {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28px 32px 20px;
}

.hero-text {
  flex: 1;
}

.hero-greet {
  font-family: var(--font-heading);
  font-size: 26px;
  color: var(--wood-dark);
  margin: 0 0 6px;
  font-weight: 400;
}

.hero-date {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin: 0 0 4px;
}

.hero-sub {
  font-size: 13px;
  color: var(--coral);
  margin: 0;
  opacity: 0.7;
}

.hero-icon {
  flex-shrink: 0;
  width: 100px;
  height: 100px;
  margin-left: 20px;
}

/* 快速信息条 */
.hero-stats {
  position: relative;
  display: flex;
  gap: 0;
  border-top: 1px solid var(--el-border-color-lighter);
  padding: 0;
}

.hstat {
  flex: 1;
  text-align: center;
  padding: 14px 12px;
  position: relative;
}

.hstat + .hstat::before {
  content: '';
  position: absolute;
  left: 0;
  top: 25%;
  bottom: 25%;
  width: 1px;
  background: var(--el-border-color-lighter);
}

.hstat-num {
  display: block;
  font-family: var(--font-heading);
  font-size: 22px;
  color: var(--wood-dark);
  margin-bottom: 2px;
}

.hstat-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

/* 服务标题 */
.svc-section {
  margin-bottom: 20px;
}

.svc-heading {
  font-family: var(--font-heading);
  font-size: 18px;
  color: var(--wood-mid);
  margin: 0 0 16px;
  font-weight: 400;
  padding-left: 4px;
}

/* 服务卡片网格 */
.svc-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

/* 服务卡片 */
.svc-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 16px;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  cursor: pointer;
  overflow: hidden;
  transition: all .28s cubic-bezier(.4, 0, .2, 1);
}

.svc-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 28px rgba(44, 36, 32, .09);
  border-color: color-mix(in srgb, var(--accent) 30%, var(--el-border-color));
}

/* 光泽 */
.sc-shine {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 20% 0%, rgba(255, 255, 255, .4) 0%, transparent 60%);
  opacity: 0;
  transition: opacity .28s ease;
  pointer-events: none;
}

.svc-card:hover .sc-shine {
  opacity: 1;
}

.sc-icon {
  width: 50px;
  height: 50px;
  border-radius: 13px;
  background: color-mix(in srgb, var(--accent) 12%, transparent);
  color: var(--accent);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform .28s cubic-bezier(.4, 0, .2, 1);
}

.svc-card:hover .sc-icon {
  transform: scale(1.08);
}

.sc-body {
  flex: 1;
  min-width: 0;
}

.sc-title {
  font-family: var(--font-heading);
  font-size: 15px;
  color: var(--wood-dark);
  margin: 0 0 3px;
  font-weight: 400;
}

.sc-desc {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin: 0;
}

.sc-arrow {
  color: #d5cdc3;
  flex-shrink: 0;
  transition: all .28s ease;
}

.svc-card:hover .sc-arrow {
  color: var(--accent);
  transform: translateX(4px);
}

/* 公告 */
.ann-section {
  margin-top: 28px;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 20px 24px;
  box-shadow: var(--shadow-card);
}

.ann-heading {
  font-family: var(--font-heading);
  font-size: 16px;
  color: var(--wood-mid);
  margin: 0 0 14px;
  font-weight: 400;
}

.ann-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.ann-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.ann-item:last-child {
  border-bottom: none;
}

.ann-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 5px;
  flex-shrink: 0;
  background: #d0c8bc;
}

.ann-dot.pri1 {
  background: var(--coral);
}

.ann-dot.pri2 {
  background: var(--gold);
}

.ann-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.ann-title {
  font-size: 14px;
  color: var(--wood-dark);
  font-weight: 500;
}

.ann-content {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ann-time {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
  flex-shrink: 0;
  white-space: nowrap;
}

/* 底部 */
.dash-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 36px;
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.df-quote p {
  font-family: var(--font-heading);
  font-size: 14px;
  color: #c8bda8;
  margin: 0;
  font-style: italic;
}

.df-time {
  font-family: var(--font-heading);
  font-size: 16px;
  color: var(--wood-mid);
  letter-spacing: .04em;
}
</style>
