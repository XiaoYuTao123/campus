<template>
  <div class="profile-page">
    <!-- 返回按钮 -->
    <div class="profile-header">
      <router-link to="/dashboard" class="back-link">
        <el-icon>
          <ArrowLeft/>
        </el-icon>
        <span>返回首页</span>
      </router-link>
      <h2 class="page-title">个人中心</h2>
    </div>

    <div class="profile-grid">
      <!-- 用户信息卡片 -->
      <el-card class="info-card">
        <template #header>
          <span class="card-header-title">个人信息</span>
        </template>
        <div class="info-body">
          <div class="avatar-section">
            <img
                class="profile-avatar-img"
                :src="imgUrl(store.user?.avatar || '/images/default/default_avatar.png')"
                alt="avatar"
            />
            <span class="avatar-label">{{ store.user?.nickname || '用户' }}</span>
          </div>
          <div class="info-details">
            <div class="detail-row">
              <span class="detail-label">账号</span>
              <span class="detail-value">{{ store.user?.account || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">昵称</span>
              <span class="detail-value">{{ store.user?.nickname || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">手机号</span>
              <span class="detail-value">{{ store.user?.phone || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">角色</span>
              <span class="detail-value role-badge">{{ roleLabel }}</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 编辑资料 -->
      <el-card class="edit-card">
        <template #header>
          <span class="card-header-title">编辑资料</span>
        </template>
        <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="80px"
            label-position="left"
        >
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="profileForm.nickname" placeholder="请输入昵称" maxlength="20"/>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="profileForm.phone" placeholder="请输入手机号" maxlength="11"/>
          </el-form-item>
          <el-form-item label="头像图片">
            <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                       name="file" :data="{ category: 'avatars', oldUrl: profileForm.avatar || '' }"
                       :show-file-list="false"
                       :on-success="handleImageSuccess" :before-upload="beforeUpload">
              <img v-if="profileForm.avatar" :src="imgUrl(profileForm.avatar)" class="upload-thumb"/>
              <el-icon v-else class="upload-icon">
                <Plus/>
              </el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">
              保存修改
            </el-button>
            <el-button @click="handleResetProfile">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 修改密码 -->
      <el-card class="password-card">
        <template #header>
          <span class="card-header-title">修改密码</span>
        </template>
        <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            label-position="left"
        >
          <el-form-item label="旧密码" prop="oldPassword">
            <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入旧密码"
                show-password
            />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
            />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import {computed, reactive, ref} from 'vue'
import {ElMessage} from 'element-plus'
import {ArrowLeft, Plus} from '@element-plus/icons-vue'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const imgBase = 'http://localhost:8081'
const imgUrl = (path) => path ? (path.startsWith('http') ? path : imgBase + path) : imgBase + '/images/default/default.png'

const uploadUrl = 'http://localhost:8081/api/upload'
const uploadHeaders = computed(() => ({Authorization: sessionStorage.getItem('token') || ''}))
const handleImageSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) profileForm.avatar = url
}
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return false
  }
  return true
}

const store = useUserStore()

const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const profileLoading = ref(false)
const passwordLoading = ref(false)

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

/* 编辑资料表单 */
const profileForm = reactive({
  nickname: store.user?.nickname || '',
  phone: store.user?.phone || '',
  avatar: store.user?.avatar || ''
})

const profileRules = {
  nickname: [
    {required: true, message: '请输入昵称', trigger: 'blur'},
    {min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur'}
  ],
  phone: [
    {required: true, message: '请输入手机号', trigger: 'blur'},
    {pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur'}
  ]
}

const handleResetProfile = () => {
  profileForm.nickname = store.user?.nickname || ''
  profileForm.phone = store.user?.phone || ''
  profileForm.avatar = store.user?.avatar || ''
  profileFormRef.value?.clearValidate()
}

const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return
  try {
    await profileFormRef.value.validate()
  } catch {
    return
  }
  profileLoading.value = true
  try {
    const res = await request.put('/user/profile', {
      nickname: profileForm.nickname,
      phone: profileForm.phone,
      avatar: profileForm.avatar
    })
    store.user = {...store.user, ...res.data}
    sessionStorage.setItem('user', JSON.stringify(store.user))
    ElMessage.success('资料修改成功')
  } catch {
    ElMessage.error('修改失败，请稍后重试')
  } finally {
    profileLoading.value = false
  }
}

/* 修改密码表单 */
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (_rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    {required: true, message: '请输入旧密码', trigger: 'blur'}
  ],
  newPassword: [
    {required: true, message: '请输入新密码', trigger: 'blur'},
    {min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur'}
  ],
  confirmPassword: [
    {required: true, message: '请再次输入新密码', trigger: 'blur'},
    {validator: validateConfirmPassword, trigger: 'blur'}
  ]
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }
  passwordLoading.value = true
  try {
    await request.put('/user/password', {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordFormRef.value?.clearValidate();
    setTimeout(() => {
      store.logout();
      router.push("/login")
    }, 1500)
  } catch {
    ElMessage.error('密码修改失败，请检查旧密码是否正确')
  } finally {
    passwordLoading.value = false
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 960px;
  margin: 0 auto;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;
}

.back-link {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  text-decoration: none;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.2s ease;
  border: 1px solid var(--el-border-color-light);
  background: var(--cream-card);
  flex-shrink: 0;
}

.back-link:hover {
  color: var(--coral);
  border-color: var(--coral-light);
  background: var(--coral-bg);
}

.page-title {
  font-family: var(--font-heading);
  font-size: 22px;
  color: var(--wood-dark);
  margin: 0;
  padding: 0;
  border: none;
}

.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.info-card {
  grid-column: 1 / -1;
}

.edit-card,
.password-card {
  min-width: 0;
}

.card-header-title {
  font-family: var(--font-heading);
  font-size: 16px;
  color: var(--wood-mid);
}

/* 用户信息 */
.info-body {
  display: flex;
  align-items: center;
  gap: 36px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.profile-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--coral), var(--coral-light));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-heading);
  font-size: 30px;
  flex-shrink: 0;
  box-shadow: 0 4px 14px rgba(224, 128, 112, 0.25);
}

.profile-avatar-img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  box-shadow: 0 4px 14px rgba(224, 128, 112, 0.25);
}

.avatar-label {
  font-family: var(--font-heading);
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.info-details {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
}

.detail-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.detail-value {
  font-size: 15px;
  color: var(--el-text-color-primary);
  font-weight: 500;
}

.role-badge {
  display: inline-block;
  background: var(--el-fill-color);
  padding: 2px 12px;
  border-radius: 12px;
  font-size: 13px;
  color: var(--coral);
  width: fit-content;
}

/* 响应式 */
@media (max-width: 720px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }

  .info-body {
    flex-direction: column;
    gap: 20px;
  }

  .info-details {
    grid-template-columns: 1fr;
  }
}
</style>
