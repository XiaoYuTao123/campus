<template>
  <div class="auth-page">
    <!-- 左侧装饰面板 -->
    <div class="auth-left">
      <!-- 浮动粒子 -->
      <div class="al-particles">
        <span v-for="i in 12" :key="i" class="alp-dot" :style="particleStyle(i)"></span>
      </div>

      <!-- 校园插画 -->
      <div class="al-illust">
        <svg viewBox="0 0 480 560" xmlns="http://www.w3.org/2000/svg">
          <!-- 天空渐变 -->
          <defs>
            <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="#3a3028" stop-opacity="0"/>
              <stop offset="100%" stop-color="#2c2420" stop-opacity="0"/>
            </linearGradient>
            <radialGradient id="glow" cx="50%" cy="40%" r="40%">
              <stop offset="0%" stop-color="rgba(224,128,112,.15)"/>
              <stop offset="100%" stop-color="rgba(224,128,112,0)"/>
            </radialGradient>
            <radialGradient id="petalGrad" cx="30%" cy="30%">
              <stop offset="0%" stop-color="#f2b8a8"/>
              <stop offset="100%" stop-color="#e08070"/>
            </radialGradient>
          </defs>

          <!-- 暖光 -->
          <circle cx="240" cy="180" r="180" fill="url(#glow)"/>

          <!-- 樱花树 -->
          <g transform="translate(100, 80)">
            <!-- 树干 -->
            <path d="M60,340 Q55,260 50,200 Q45,140 60,90 Q50,100 35,140 Q18,190 25,260 Q30,320 35,340"
                  fill="#4a3f38"/>
            <path d="M60,340 Q70,270 80,220 Q88,180 75,120 Q92,175 100,230 Q108,275 100,340"
                  fill="#3a3028"/>
            <!-- 树枝 -->
            <path d="M60,90 Q30,50 10,30" stroke="#4a3f38" stroke-width="3" fill="none" stroke-linecap="round"/>
            <path d="M60,90 Q90,45 120,25" stroke="#4a3f38" stroke-width="2.5" fill="none" stroke-linecap="round"/>
            <path d="M60,90 Q70,65 80,50" stroke="#4a3f38" stroke-width="2" fill="none" stroke-linecap="round"/>
            <path d="M50,140 Q30,110 15,100" stroke="#4a3f38" stroke-width="2" fill="none" stroke-linecap="round"/>
            <path d="M75,120 Q100,90 125,80" stroke="#4a3f38" stroke-width="2.5" fill="none" stroke-linecap="round"/>
            <path d="M35,200 Q15,175 5,170" stroke="#4a3f38" stroke-width="2" fill="none" stroke-linecap="round"/>
            <path d="M80,220 Q105,190 130,185" stroke="#3a3028" stroke-width="2" fill="none" stroke-linecap="round"/>

            <!-- 树冠花簇 (重叠的圆形花瓣团) -->
            <g opacity="0.9">
              <circle cx="50" cy="65" r="42" fill="url(#petalGrad)" opacity="0.75"/>
              <circle cx="10" cy="40" r="30" fill="url(#petalGrad)" opacity="0.65"/>
              <circle cx="90" cy="50" r="30" fill="url(#petalGrad)" opacity="0.7"/>
              <circle cx="120" cy="35" r="28" fill="url(#petalGrad)" opacity="0.6"/>
              <circle cx="30" cy="35" r="26" fill="url(#petalGrad)" opacity="0.7"/>
              <circle cx="70" cy="35" r="28" fill="url(#petalGrad)" opacity="0.8"/>
              <circle cx="105" cy="70" r="24" fill="url(#petalGrad)" opacity="0.55"/>
              <circle cx="15" cy="80" r="22" fill="url(#petalGrad)" opacity="0.5"/>
              <circle cx="130" cy="75" r="20" fill="url(#petalGrad)" opacity="0.45"/>
              <circle cx="60" cy="100" r="18" fill="url(#petalGrad)" opacity="0.4"/>
              <circle cx="95" cy="100" r="16" fill="url(#petalGrad)" opacity="0.35"/>
            </g>

            <!-- 飘落花瓣 -->
            <g class="falling-petal" v-for="p in petals" :key="p.id"
               :transform="`translate(${p.x},${p.y}) rotate(${p.rot})`"
               :style="{ animationDelay: p.delay + 's', animationDuration: p.dur + 's' }">
              <ellipse rx="5" ry="7" fill="#f2b8a8" opacity="0.6"/>
            </g>
          </g>

          <!-- 教学楼剪影 -->
          <g transform="translate(280, 280)" opacity="0.25">
            <!-- 主楼 -->
            <rect x="0" y="20" width="80" height="160" fill="#f0e6d8" rx="2"/>
            <rect x="15" y="60" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="35" y="60" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="55" y="60" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="15" y="110" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="35" y="110" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="55" y="110" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="15" y="145" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="35" y="145" width="14" height="14" fill="#2c2420" rx="1"/>
            <!-- 侧楼 -->
            <rect x="85" y="70" width="50" height="120" fill="#f0e6d8" rx="2"/>
            <rect x="95" y="90" width="10" height="10" fill="#2c2420" rx="1"/>
            <rect x="115" y="90" width="10" height="10" fill="#2c2420" rx="1"/>
            <rect x="95" y="130" width="10" height="10" fill="#2c2420" rx="1"/>
            <rect x="115" y="130" width="10" height="10" fill="#2c2420" rx="1"/>
            <!-- 塔楼 -->
            <rect x="-30" y="-15" width="20" height="40" fill="#f0e6d8" rx="2"/>
            <rect x="80" y="-25" width="20" height="50" fill="#f0e6d8" rx="2"/>
            <rect x="140" y="50" width="20" height="35" fill="#f0e6d8" rx="2"/>
          </g>

          <!-- 前景书本 -->
          <g transform="translate(340, 430)" opacity="0.18">
            <rect x="0" y="0" width="60" height="8" rx="2" fill="#f0e6d8"/>
            <rect x="0" y="10" width="60" height="8" rx="2" fill="#f0e6d8"/>
            <rect x="0" y="20" width="60" height="8" rx="2" fill="#f0e6d8"/>
          </g>

          <!-- 装饰圆环 -->
          <circle cx="60" cy="500" r="30" fill="none" stroke="rgba(240,230,216,.06)" stroke-width="1"/>
          <circle cx="60" cy="500" r="40" fill="none" stroke="rgba(240,230,216,.04)" stroke-width="1"/>
          <circle cx="420" cy="120" r="20" fill="none" stroke="rgba(240,230,216,.05)" stroke-width="1"/>
        </svg>
      </div>

      <!-- 文字覆盖层 -->
      <div class="al-overlay">
        <div class="al-badge">校园生活服务平台</div>
        <h1 class="al-title">智慧校园</h1>
        <p class="al-desc">
          食堂点餐 · 快递代取 · 二手交易<br/>
          图书借阅 · 社团活动 · 智能问答
        </p>
      </div>
    </div>

    <!-- 右侧表单面板 -->
    <div class="auth-right">
      <div class="ar-card">
        <h2 class="ar-heading">欢迎回来</h2>
        <p class="ar-sub">登录您的校园账号</p>

        <el-tabs v-model="mode" class="ar-tabs">
          <el-tab-pane label="密码登录" name="password">
            <div class="ar-field">
              <el-input v-model="form.account" placeholder="账号 / 手机号 / 邮箱" size="large" :prefix-icon="User"/>
            </div>
            <div class="ar-field">
              <el-input v-model="form.password" type="password" placeholder="输入密码" size="large" show-password
                        :prefix-icon="Lock" @keyup.enter="login"/>
            </div>
            <el-button type="primary" size="large" :loading="loading" @click="login" class="ar-btn">
              登 录
            </el-button>
          </el-tab-pane>

          <el-tab-pane label="短信登录" name="sms">
            <div class="ar-field">
              <el-input v-model="smsForm.phone" placeholder="输入手机号" size="large" :prefix-icon="Phone"/>
            </div>
            <div class="ar-field">
              <el-row :gutter="12">
                <el-col :span="14">
                  <el-input v-model="smsForm.code" placeholder="验证码" size="large" :prefix-icon="Message"/>
                </el-col>
                <el-col :span="10">
                  <el-button size="large" @click="sendSms" :disabled="smsCountdown>0" style="width:100%">
                    {{ smsCountdown > 0 ? smsCountdown + 's' : '获取验证码' }}
                  </el-button>
                </el-col>
              </el-row>
            </div>
            <el-button type="primary" size="large" :loading="loading" @click="smsLogin" class="ar-btn">
              登 录
            </el-button>
          </el-tab-pane>
        </el-tabs>

        <p class="ar-foot">
          还没有账号？
          <router-link to="/register">立即注册</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage} from 'element-plus'
import {User, Lock, Phone, Message} from '@element-plus/icons-vue'
import {useUserStore} from '@/store/userStore'
import request from '@/api/request'

const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const mode = ref('password')
const form = reactive({account: '', password: ''})
const smsForm = reactive({phone: '', code: ''})
const smsCountdown = ref(0)

const login = async () => {
  loading.value = true
  try {
    await store.login(form.account, form.password);
    ElMessage.success('登录成功');
    router.push('/')
  } catch (e) { /* interceptor handles */
  } finally {
    loading.value = false
  }
}

const sendSms = async () => {
  await request.get('/auth/sms', {params: {phone: smsForm.phone}})
  ElMessage.success('验证码已发送')
  smsCountdown.value = 60
  const timer = setInterval(() => {
    smsCountdown.value--;
    if (smsCountdown.value <= 0) clearInterval(timer)
  }, 1000)
}

const smsLogin = async () => {
  loading.value = true
  try {
    await store.smsLogin(smsForm.phone, smsForm.code);
    ElMessage.success('登录成功');
    router.push('/')
  } catch (e) { /* interceptor handles */
  } finally {
    loading.value = false
  }
}

const petals = Array.from({length: 10}, (_, i) => ({
  id: i,
  x: 10 + Math.random() * 140,
  y: 60 + Math.random() * 280,
  rot: Math.random() * 360,
  delay: Math.random() * 6,
  dur: 3 + Math.random() * 5,
}))

const particleStyle = (i) => ({
  left: `${8 + (i * 37) % 92}%`,
  top: `${5 + (i * 23) % 90}%`,
  animationDelay: `${i * 0.7}s`,
  animationDuration: `${3 + (i % 4) * 1.2}s`,
  opacity: 0.15 + (i % 5) * 0.08,
  width: `${3 + (i % 4) * 2}px`,
  height: `${3 + (i % 4) * 2}px`,
})
</script>

<style scoped>
.auth-page {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

/* 左侧装饰面板 */
.auth-left {
  width: 46%;
  background: linear-gradient(160deg, #1f1a17 0%, #2c2420 25%, #3a3028 55%, #3a7058 100%);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* 浮动粒子 */
.al-particles {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
}

.alp-dot {
  position: absolute;
  border-radius: 50%;
  background: #f0e6d8;
  animation: floatUp linear infinite;
}

@keyframes floatUp {
  0% {
    transform: translateY(0) scale(1);
    opacity: 0;
  }
  20% {
    opacity: var(--o, 0.3);
  }
  80% {
    opacity: var(--o, 0.3);
  }
  100% {
    transform: translateY(-120px) scale(0.5);
    opacity: 0;
  }
}

/* SVG 插画 */
.al-illust {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.al-illust svg {
  width: 100%;
  height: 100%;
}

/* 飘落花瓣动画 */
.falling-petal {
  animation: petalFall linear infinite;
}

@keyframes petalFall {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 0.6;
  }
  30% {
    opacity: 0.7;
  }
  100% {
    transform: translateY(320px) rotate(360deg);
    opacity: 0;
  }
}

/* 文字覆盖层 */
.al-overlay {
  position: relative;
  z-index: 2;
  text-align: center;
  padding: 40px;
}

.al-badge {
  display: inline-block;
  padding: 6px 20px;
  border: 1px solid rgba(224, 128, 112, .45);
  border-radius: 24px;
  color: var(--coral-light);
  font-size: 13px;
  letter-spacing: .08em;
  margin-bottom: 20px;
  backdrop-filter: blur(4px);
  background: rgba(44, 36, 32, .3);
}

.al-title {
  font-family: var(--font-heading);
  font-size: 48px;
  font-weight: 400;
  color: #f0e6d8;
  margin: 0 0 18px;
  letter-spacing: .14em;
  text-shadow: 0 2px 20px rgba(0, 0, 0, .3);
}

.al-desc {
  font-size: 14px;
  color: rgba(240, 230, 216, .5);
  line-height: 1.9;
  margin: 0;
}

.al-dots {
  margin-top: 36px;
  display: flex;
  gap: 10px;
  justify-content: center;
}

.ad-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(240, 230, 216, .2);
  transition: all .4s ease;
}

.ad-dot.active {
  background: var(--coral);
  width: 28px;
  border-radius: 4px;
  box-shadow: 0 0 12px rgba(224, 128, 112, .4);
}

/* 右侧表单 */
.auth-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--cream);
  position: relative;
}

/* 右侧装饰光斑 */
.auth-right::before {
  content: '';
  position: absolute;
  top: -80px;
  right: -80px;
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(224, 128, 112, .06) 0%, transparent 70%);
  pointer-events: none;
}

.ar-card {
  width: 400px;
  padding: 40px 0;
  position: relative;
}

.ar-heading {
  font-family: var(--font-heading);
  font-size: 28px;
  color: var(--wood-dark);
  margin: 0 0 6px;
  font-weight: 400;
}

.ar-sub {
  color: var(--el-text-color-secondary);
  margin: 0 0 32px;
  font-size: 14px;
}

.ar-tabs {
  margin-bottom: 4px;
}

.ar-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
}

.ar-field {
  margin-bottom: 18px;
}

.ar-btn {
  width: 100%;
  margin-top: 10px;
  letter-spacing: .14em;
  font-size: 16px;
  height: 46px;
  border-radius: 10px;
}

.ar-foot {
  text-align: center;
  margin-top: 28px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.ar-foot a {
  color: var(--coral);
  text-decoration: none;
  font-weight: 600;
}
</style>
