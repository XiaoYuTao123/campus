<template>
  <div class="auth-page">
    <!-- 左侧装饰面板 (与登录页共享插画) -->
    <div class="auth-left">
      <div class="al-particles">
        <span v-for="i in 12" :key="i" class="alp-dot" :style="particleStyle(i)"></span>
      </div>
      <div class="al-illust">
        <svg viewBox="0 0 480 560" xmlns="http://www.w3.org/2000/svg">
          <defs>
            <radialGradient id="glow2" cx="50%" cy="40%" r="40%">
              <stop offset="0%" stop-color="rgba(196,154,76,.12)"/>
              <stop offset="100%" stop-color="rgba(196,154,76,0)"/>
            </radialGradient>
            <radialGradient id="petalGrad2" cx="30%" cy="30%">
              <stop offset="0%" stop-color="#e0c88a"/>
              <stop offset="100%" stop-color="#c49a4c"/>
            </radialGradient>
          </defs>
          <!-- 暖光 -->
          <circle cx="240" cy="180" r="180" fill="url(#glow2)"/>
          <!-- 银杏树 -->
          <g transform="translate(100, 80)">
            <path d="M60,340 Q55,260 50,200 Q45,140 60,90 Q50,100 35,140 Q18,190 25,260 Q30,320 35,340"
                  fill="#4a3f38"/>
            <path d="M60,340 Q70,270 80,220 Q88,180 75,120 Q92,175 100,230 Q108,275 100,340"
                  fill="#3a3028"/>
            <path d="M60,90 Q30,50 10,30" stroke="#4a3f38" stroke-width="3" fill="none" stroke-linecap="round"/>
            <path d="M60,90 Q90,45 120,25" stroke="#4a3f38" stroke-width="2.5" fill="none" stroke-linecap="round"/>
            <path d="M50,140 Q30,110 15,100" stroke="#4a3f38" stroke-width="2" fill="none" stroke-linecap="round"/>
            <path d="M75,120 Q100,90 125,80" stroke="#4a3f38" stroke-width="2.5" fill="none" stroke-linecap="round"/>
            <!-- 银杏树冠 -->
            <g opacity="0.8">
              <circle cx="50" cy="60" r="44" fill="url(#petalGrad2)" opacity="0.65"/>
              <circle cx="12" cy="38" r="32" fill="url(#petalGrad2)" opacity="0.55"/>
              <circle cx="92" cy="48" r="32" fill="url(#petalGrad2)" opacity="0.6"/>
              <circle cx="122" cy="36" r="30" fill="url(#petalGrad2)" opacity="0.5"/>
              <circle cx="30" cy="30" r="28" fill="url(#petalGrad2)" opacity="0.6"/>
              <circle cx="72" cy="32" r="30" fill="url(#petalGrad2)" opacity="0.7"/>
              <circle cx="108" cy="68" r="26" fill="url(#petalGrad2)" opacity="0.5"/>
              <circle cx="15" cy="78" r="24" fill="url(#petalGrad2)" opacity="0.45"/>
              <circle cx="62" cy="95" r="20" fill="url(#petalGrad2)" opacity="0.4"/>
            </g>
            <!-- 飘落银杏叶 -->
            <g v-for="p in leaves" :key="p.id"
               :transform="`translate(${p.x},${p.y}) rotate(${p.rot})`"
               :style="{ animationDelay: p.delay+'s', animationDuration: p.dur+'s' }"
               class="falling-leaf">
              <path d="M0,0 Q4,-3 8,0 Q4,3 0,0Z" fill="#e0c88a" opacity="0.5"/>
            </g>
          </g>
          <!-- 教学楼剪影 -->
          <g transform="translate(280, 280)" opacity="0.22">
            <rect x="0" y="20" width="80" height="160" fill="#f0e6d8" rx="2"/>
            <rect x="15" y="60" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="35" y="60" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="55" y="60" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="15" y="110" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="35" y="110" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="55" y="110" width="14" height="14" fill="#2c2420" rx="1"/>
            <rect x="85" y="70" width="50" height="120" fill="#f0e6d8" rx="2"/>
            <rect x="80" y="-25" width="20" height="50" fill="#f0e6d8" rx="2"/>
          </g>
          <circle cx="60" cy="500" r="30" fill="none" stroke="rgba(240,230,216,.05)" stroke-width="1"/>
          <circle cx="420" cy="120" r="20" fill="none" stroke="rgba(240,230,216,.04)" stroke-width="1"/>
        </svg>
      </div>
      <!-- 文字覆盖层 -->
      <div class="al-overlay">
        <div class="al-badge">加入我们</div>
        <h1 class="al-title">智慧校园</h1>
        <p class="al-desc">
          注册账号，开启智慧校园生活<br/>
          一站式解决校园日常所需
        </p>
        <div class="al-dots">
          <span class="ad-dot"></span>
          <span class="ad-dot active"></span>
          <span class="ad-dot"></span>
        </div>
      </div>
    </div>

    <!-- 右侧表单面板 -->
    <div class="auth-right">
      <div class="ar-card">
        <h2 class="ar-heading">创建账号</h2>
        <p class="ar-sub">注册后即可使用全部功能</p>

        <el-form :model="form" :rules="rules" ref="f">
          <div class="ar-field">
            <el-form-item prop="account">
              <el-input v-model="form.account" placeholder="账号 (3-50位)" size="large" :prefix-icon="User"/>
            </el-form-item>
          </div>
          <div class="ar-field">
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码 (6-20位)" size="large" show-password
                        :prefix-icon="Lock"/>
            </el-form-item>
          </div>
          <div class="ar-field">
            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="昵称" size="large" :prefix-icon="EditPen"/>
            </el-form-item>
          </div>
          <div class="ar-field">
            <el-form-item prop="phone">
              <el-input v-model="form.phone" placeholder="手机号（选填）" size="large" :prefix-icon="Phone"/>
            </el-form-item>
          </div>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" @click="register" class="ar-btn">
              注 册
            </el-button>
          </el-form-item>
        </el-form>

        <p class="ar-foot">
          已有账号？
          <router-link to="/login">去登录</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage} from 'element-plus'
import {User, Lock, Phone, EditPen} from '@element-plus/icons-vue'
import {useUserStore} from '@/store/userStore'

const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const f = ref(null)
const form = reactive({account: '', password: '', nickname: '', phone: ''})
const rules = {
  account: [{required: true, message: '请输入账号', trigger: 'blur'}, {min: 3, max: 50}],
  password: [{required: true, message: '请输入密码', trigger: 'blur'}, {min: 6, max: 20}],
  nickname: [{required: true, message: '请输入昵称', trigger: 'blur'}],
}

const register = async () => {
  const valid = await f.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await store.register(form);
    ElMessage.success('注册成功，请登录');
    router.push('/login')
  } catch (e) { /* interceptor handles */
  } finally {
    loading.value = false
  }
}

const leaves = Array.from({length: 10}, (_, i) => ({
  id: i,
  x: 10 + Math.random() * 140,
  y: 60 + Math.random() * 280,
  rot: Math.random() * 360,
  delay: Math.random() * 7,
  dur: 3.5 + Math.random() * 5,
}))

const particleStyle = (i) => ({
  left: `${8 + (i * 37) % 92}%`,
  top: `${5 + (i * 23) % 90}%`,
  animationDelay: `${i * 0.7}s`,
  animationDuration: `${3 + (i % 4) * 1.2}s`,
  opacity: 0.12 + (i % 5) * 0.07,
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

.auth-left {
  width: 46%;
  background: linear-gradient(160deg, #1f1a17 0%, #2c2420 25%, #3a3028 55%, #4a8c6f 100%);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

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

.al-illust {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.al-illust svg {
  width: 100%;
  height: 100%;
}

.falling-leaf {
  animation: leafFall linear infinite;
}

@keyframes leafFall {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 0.5;
  }
  30% {
    opacity: 0.6;
  }
  100% {
    transform: translateY(320px) rotate(400deg);
    opacity: 0;
  }
}

.al-overlay {
  position: relative;
  z-index: 2;
  text-align: center;
  padding: 40px;
}

.al-badge {
  display: inline-block;
  padding: 6px 20px;
  border: 1px solid rgba(196, 154, 76, .4);
  border-radius: 24px;
  color: var(--gold-light);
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
  background: var(--gold);
  width: 28px;
  border-radius: 4px;
  box-shadow: 0 0 12px rgba(196, 154, 76, .4);
}

.auth-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--cream);
  position: relative;
}

.auth-right::before {
  content: '';
  position: absolute;
  top: -80px;
  right: -80px;
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(196, 154, 76, .06) 0%, transparent 70%);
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

.ar-field {
  margin-bottom: 4px;
}

.ar-field :deep(.el-form-item) {
  margin-bottom: 0;
}

.ar-field + .ar-field {
  margin-top: 16px;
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
