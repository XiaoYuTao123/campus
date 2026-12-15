<template>
  <div class="club-page">
    <!-- 社团列表视图  -->
    <template v-if="!viewingClub">
      <div class="club-toolbar">
        <h2 class="page-title">社团活动</h2>
        <el-tabs v-model="clubTab" class="club-tabs" @tab-change="onTabChange">
          <el-tab-pane label="全部社团" name="all"/>
          <el-tab-pane label="我的社团" name="my"/>
          <el-tab-pane label="我的活动" name="myActs"/>
          <el-tab-pane v-if="isSystemAdmin" label="待审批社团" name="pending"/>
        </el-tabs>
        <el-input v-model="keyword" placeholder="搜索社团" clearable @keyup.enter="fetchClubs" style="width:200px"/>
        <el-button v-if="isClubAdmin" type="primary" @click="showApplyClub=true">申请创建社团</el-button>
      </div>

      <!-- 全部社团 / 我的社团 -->
      <template v-if="clubTab==='all' || clubTab==='my'">
        <div v-if="clubs.length===0" class="cd-empty">暂无社团</div>
        <div class="card-grid" v-else>
          <div v-for="c in clubs" :key="c.id" class="club-card" @click="openClub(c)">
            <div class="cc-thumb" :style="{background: thumbColor(c.id)}">
              <img v-if="c.logo" class="cc-logo" :src="imgUrl(c.logo)" alt="logo"/>
              <span v-else class="cc-emoji">{{ catEmoji(c.category) }}</span>
            </div>
            <div class="cc-body">
              <h4 class="cc-name">{{ c.name }}</h4>
              <el-tag size="small" effect="plain">{{ c.category }}</el-tag>
              <p class="cc-desc">{{ c.description }}</p>
              <span class="cc-meta">{{ c.memberCount || 0 }} 名成员</span>
              <div class="cc-actions" @click.stop>
                <el-button size="small" type="primary" @click="openClub(c)">查看详情</el-button>
                <el-button v-if="isSystemAdmin" size="small" type="danger" @click="disbandClub(c.id)">解散社团</el-button>
                <el-button v-if="clubTab==='all' && joinStatus(c.id)==='none'" size="small" type="success"
                           @click="joinClub(c.id)">申请加入
                </el-button>
                <el-tag v-else-if="joinStatus(c.id)==='pending'" type="warning">等待审核</el-tag>
                <el-tag v-else-if="joinStatus(c.id)==='approved'" type="success">已加入</el-tag>
              </div>
            </div>
          </div>
        </div>
        <el-pagination v-if="clubTab==='all'" style="margin-top:20px;justify-content:center" background
                       layout="prev,pager,next"
                       :total="total" :page-size="10" v-model:current-page="page" @current-change="fetchClubs"/>
      </template>

      <!-- 我的活动 -->
      <template v-if="clubTab==='myActs'">
        <div v-if="myActs.length===0" class="cd-empty">暂无报名记录</div>
        <el-table v-else :data="myActs" border>
          <el-table-column prop="activityId" label="活动ID" width="80"/>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{row}">
              <el-tag :type="row.status==='checked_in'?'success':row.status==='signed_up'?'warning':'info'"
                      size="small">
                {{ row.status === 'checked_in' ? '已签到' : row.status === 'signed_up' ? '已报名' : row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="signupTime" label="报名时间" width="180">
            <template #default="{row}">{{ row.signupTime?.slice(0, 16) }}</template>
          </el-table-column>
          <el-table-column prop="checkinTime" label="签到时间" width="180">
            <template #default="{row}">{{ row.checkinTime?.slice(0, 16) || '-' }}</template>
          </el-table-column>
        </el-table>
      </template>

      <!-- 待审批社团 -->
      <template v-if="clubTab==='pending'">
        <div v-if="pendingClubs.length===0" class="cd-empty">暂无待审批社团</div>
        <el-table v-else :data="pendingClubs" border>
          <el-table-column prop="name" label="社团名称"/>
          <el-table-column prop="category" label="分类" width="100"/>
          <el-table-column prop="description" label="描述" show-overflow-tooltip/>
          <el-table-column prop="createTime" label="申请时间" width="180">
            <template #default="{row}">{{ row.createTime?.slice(0, 16) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{row}">
              <el-button size="small" type="success" @click="approveClub(row.id)">通过</el-button>
              <el-button size="small" type="danger" @click="rejectClub(row.id)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </template>

    <!-- 社团详情视图  -->
    <template v-else>
      <div class="club-detail">
        <div style="display:flex;gap:10px;margin-bottom:16px">
          <el-button @click="viewingClub=null;club=null" size="small">← 返回社团列表</el-button>
          <el-button size="small" @click="$router.push('/dashboard')">🏠 返回首页</el-button>
        </div>

        <div class="cd-header">
          <div class="cdh-thumb" :style="{background: thumbColor(club.id)}">
            <img v-if="club.logo" class="cdh-logo-img" :src="imgUrl(club.logo)" alt="logo"/>
            <span v-else class="cc-emoji" style="font-size:36px">{{ catEmoji(club.category) }}</span>
          </div>
          <div class="cdh-info">
            <h1 class="cdh-name">{{ club.name }}</h1>
            <div class="cdh-tags">
              <el-tag effect="plain">{{ club.category }}</el-tag>
              <el-tag type="info" effect="plain">{{ club.memberCount || 0 }} 名成员</el-tag>
              <el-tag v-if="isClubAdmin" type="danger" effect="dark">管理员</el-tag>
            </div>
            <p class="cdh-desc">{{ club.description }}</p>
            <div class="cdh-btns">
              <el-button v-if="joinStatus(club.id)==='none'" type="success" @click="joinClub(club.id)">申请加入
              </el-button>
              <el-tag v-else-if="joinStatus(club.id)==='pending'" type="warning" size="large">等待管理员审核</el-tag>
              <template v-else-if="joinStatus(club.id)==='approved'">
                <el-tag type="success" size="large">已加入</el-tag>
                <el-button v-if="!isClubAdmin" type="warning" size="small" @click="leaveClub">退出社团</el-button>
              </template>
              <el-button v-if="isClubAdmin" size="small"
                         @click="editClubLogo = club.logo || ''; editClubDesc = club.description || ''; showEditClub = true">
                编辑社团
              </el-button>
            </div>
          </div>
        </div>

        <!-- 管理员面板  -->
        <div v-if="isClubAdmin" class="cd-admin">
          <h3 class="cd-section-title">🔧 社团管理</h3>
          <el-tabs v-model="adminTab">
            <el-tab-pane label="待审核申请" name="applications">
              <div v-if="applications.length===0" class="cd-empty">暂无待审核申请</div>
              <el-table v-else :data="applications" border>
                <el-table-column prop="userId" label="用户ID" width="100"/>
                <el-table-column prop="applyTime" label="申请时间" width="180">
                  <template #default="{row}">{{ row.applyTime?.slice(0, 16) }}</template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template #default="{row}">
                    <el-button size="small" type="success" @click="approveApp(row.id)">通过</el-button>
                    <el-button size="small" type="danger" @click="rejectApp(row.id)">拒绝</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-button @click="loadApplications" style="margin-top:8px" size="small">刷新</el-button>
            </el-tab-pane>

            <el-tab-pane label="社团成员" name="members">
              <el-table :data="members" border>
                <el-table-column prop="userId" label="用户ID" width="100"/>
                <el-table-column prop="role" label="角色" width="100">
                  <template #default="{row}">
                    <el-tag :type="row.role==='admin'?'danger':''" size="small">
                      {{ row.role === 'admin' ? '管理员' : '成员' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="approveTime" label="加入时间" width="180">
                  <template #default="{row}">{{
                      row.approveTime?.slice(0, 16) || row.applyTime?.slice(0, 16)
                    }}
                  </template>
                </el-table-column>
              </el-table>
              <el-button @click="loadMembers" style="margin-top:8px" size="small">刷新</el-button>
            </el-tab-pane>

            <el-tab-pane label="活动管理" name="activities">
              <el-button type="primary" size="small" @click="showCreateAct=true" style="margin-bottom:12px">创建活动
              </el-button>
              <el-table :data="activities" border>
                <el-table-column prop="title" label="活动名称"/>
                <el-table-column prop="location" label="地点" width="120"/>
                <el-table-column prop="startTime" label="开始时间" width="160">
                  <template #default="{row}">{{ row.startTime?.slice(0, 16) }}</template>
                </el-table-column>
                <el-table-column prop="signupCount" label="已报名" width="80"/>
                <el-table-column label="签到码" width="100">
                  <template #default="{row}">
                    <el-tag type="warning">{{ row.checkinCode }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="240">
                  <template #default="{row}">
                    <el-button v-if="row.status==='active'" size="small" @click="openEditAct(row)">编辑</el-button>
                    <el-button v-if="row.status==='active'" size="small" type="danger" @click="cancelAct(row.id)">取消
                    </el-button>
                    <el-button size="small" type="info" @click="showCheckinRecords(row)">签到记录</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>

            <el-tab-pane label="社团动态" name="posts">
              <div style="display:flex;gap:10px;margin-bottom:12px">
                <el-input v-model="newPost" placeholder="发布社团动态..." size="small" style="flex:1"
                          @keyup.enter="addPost"/>
                <el-button size="small" type="primary" @click="addPost">发布</el-button>
              </div>
              <div v-if="posts.length===0" class="cd-empty">暂无动态</div>
              <div v-for="p in posts" :key="p.id" class="post-item">
                <p class="post-content">{{ p.content }}</p>
                <span class="post-time">{{ p.createTime?.slice(0, 16) }}</span>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <!--  公开活动  -->
        <div class="cd-activities">
          <h3 class="cd-section-title">📅 社团活动</h3>
          <el-table :data="activities" border v-loading="actsLoading">
            <el-table-column prop="title" label="活动名称"/>
            <el-table-column prop="description" label="描述" show-overflow-tooltip/>
            <el-table-column prop="location" label="地点" width="100"/>
            <el-table-column prop="startTime" label="时间" width="160">
              <template #default="{row}">{{ row.startTime?.slice(0, 16) }}</template>
            </el-table-column>
            <el-table-column prop="signupCount" label="人数" width="70"/>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{row}">
                <el-tag :type="row.status==='active'?'success':'info'" size="small">
                  {{ row.status === 'active' ? '进行中' : '已取消' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{row}">
                <el-button v-if="row.status==='active'" size="small" type="primary" @click="signupAct(row.id)">报名
                </el-button>
                <el-button v-if="row.status==='active'" size="small" @click="openCheckin(row)">签到</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 社团动态（所有人可见） -->
        <div class="cd-posts">
          <h3 class="cd-section-title">📝 社团动态</h3>
          <div v-if="posts.length===0" class="cd-empty">暂无动态</div>
          <div v-for="p in posts" :key="p.id" class="post-item">
            <p class="post-content">{{ p.content }}</p>
            <span class="post-time">{{ p.createTime?.slice(0, 16) }}</span>
          </div>
        </div>
      </div>
    </template>

    <!-- 申请创建社团 -->
    <el-dialog v-model="showApplyClub" title="申请创建社团" width="440px">
      <el-form :model="createClubForm">
        <el-form-item label="名称">
          <el-input v-model="createClubForm.name"/>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="createClubForm.category" style="width:100%">
            <el-option v-for="c in cats" :key="c" :label="c" :value="c"/>
          </el-select>
        </el-form-item>
        <el-form-item label="Logo">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'club', oldUrl: createClubForm.logo || '' }" :show-file-list="false"
                     :on-success="handleImageSuccess" :before-upload="beforeUpload">
            <img v-if="createClubForm.logo" :src="imgUrl(createClubForm.logo)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createClubForm.description" type="textarea"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApplyClub=false">取消</el-button>
        <el-button type="primary" @click="applyCreateClub">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 编辑社团 -->
    <el-dialog v-model="showEditClub" title="编辑社团" width="440px">
      <el-form>
        <el-form-item label="Logo">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'club', oldUrl: editClubLogo || '' }" :show-file-list="false"
                     :on-success="handleEditClubLogoSuccess" :before-upload="beforeUpload">
            <img v-if="editClubLogo" :src="imgUrl(editClubLogo)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editClubDesc" type="textarea"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditClub=false">取消</el-button>
        <el-button type="primary" @click="saveClubDesc">保存</el-button>
      </template>
    </el-dialog>

    <!-- 创建活动 -->
    <el-dialog v-model="showCreateAct" title="创建活动" width="480px">
      <el-form :model="createActForm">
        <el-form-item label="标题">
          <el-input v-model="createActForm.title"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createActForm.description" type="textarea"/>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="createActForm.location"/>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-input v-model="createActForm.startTime" placeholder="2026-06-01T19:00:00"/>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-input v-model="createActForm.endTime" placeholder="2026-06-01T21:00:00"/>
        </el-form-item>
        <el-form-item label="签到码">
          <el-input v-model="createActForm.checkinCode" placeholder="6位数字，留空自动生成"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateAct=false">取消</el-button>
        <el-button type="primary" @click="createActivity">创建</el-button>
      </template>
    </el-dialog>

    <!-- 编辑活动 -->
    <el-dialog v-model="showEditAct" title="编辑活动" width="480px">
      <el-form :model="editActForm">
        <el-form-item label="标题">
          <el-input v-model="editActForm.title"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editActForm.description" type="textarea"/>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="editActForm.location"/>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-input v-model="editActForm.startTime"/>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-input v-model="editActForm.endTime"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditAct=false">取消</el-button>
        <el-button type="primary" @click="saveEditAct">保存</el-button>
      </template>
    </el-dialog>

    <!-- 签到 -->
    <el-dialog v-model="showCheckin" title="活动签到" width="360px">
      <p>活动：<strong>{{ checkinAct?.title }}</strong></p>
      <el-input v-model="checkinCode" placeholder="输入签到码" style="margin-top:12px"/>
      <template #footer>
        <el-button @click="showCheckin=false">取消</el-button>
        <el-button type="primary" @click="doCheckin">签到</el-button>
      </template>
    </el-dialog>

    <!-- 签到记录 -->
    <el-dialog v-model="showCheckins" :title="checkinsTitle" width="500px">
      <div v-if="checkinRecords.length===0" style="color:var(--el-text-color-secondary);text-align:center;padding:20px">
        暂无签到记录
      </div>
      <el-table v-else :data="checkinRecords" border max-height="360">
        <el-table-column prop="userId" label="用户ID" width="100"/>
        <el-table-column label="签到时间" width="180">
          <template #default="{row}">{{ row.checkinTime?.slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{row}">
            <el-tag type="success" size="small">已签到</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="showCheckins=false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, reactive, computed, onMounted} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {Plus} from '@element-plus/icons-vue'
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
  if (url) createClubForm.logo = url
}
const handleEditClubLogoSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) editClubLogo.value = url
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
const userId = computed(() => store.user?.id || 0)
const userRole = computed(() => store.user?.role || 'student')
const isSystemAdmin = computed(() => userRole.value === 'admin')
const isClubAdmin = computed(() => userRole.value === 'club_admin' || userRole.value === 'admin')

const keyword = ref(''), page = ref(1), total = ref(0), clubs = ref([])
const clubTab = ref('all'), cats = ['学术科技', '体育竞技', '文化艺术', '志愿服务', '其他']

const viewingClub = ref(null), club = ref(null)
const activities = ref([]), actsLoading = ref(false)
const adminTab = ref('applications')
const applications = ref([]), members = ref([])
const posts = ref([]), newPost = ref('')
const myActs = ref([]), pendingClubs = ref([])

const showApplyClub = ref(false), showEditClub = ref(false), editClubDesc = ref(''), editClubLogo = ref('')
const createClubForm = reactive({name: '', category: '学术科技', description: '', logo: ''})

const showCreateAct = ref(false)
const createActForm = reactive({title: '', description: '', location: '', startTime: '', endTime: '', checkinCode: ''})

const showEditActDlg = ref(false), editingActId = ref(null)
const editActForm = reactive({title: '', description: '', location: '', startTime: '', endTime: ''})

const showCheckin = ref(false), checkinAct = ref(null), checkinCode = ref('')
const showCheckins = ref(false), checkinRecords = ref([]), checkinsTitle = ref('')
const memberStatus = reactive({})

const isClubAdminOf = computed(() => club.value?.adminId === userId.value)

const catEmoji = (cat) => ({'体育竞技': '🏸', '文化艺术': '🎨', '学术科技': '💻', '志愿服务': '🤝'}[cat] || '🎯')
const thumbColor = (id) => ['#fdf4f0', '#f0f7f4', '#f4f6fb', '#fef9f0', '#f8f4f8'][id % 5]

const fetchClubs = async () => {
  const r = await request.get('/club/list', {params: {page: page.value, keyword: keyword.value}})
  if (r.data) {
    clubs.value = r.data.list || r.data.records || [];
    total.value = r.data.total || 0
  }
  // 同步成员状态：查当前用户所有已加入/已申请的社团
  try {
    const my = await request.get('/club/my-memberships')
    if (Array.isArray(my.data)) {
      (clubs.value || []).forEach(c => { memberStatus[c.id] = 'none' })
      my.data.forEach(m => {
        memberStatus[m.clubId] = m.status
      })
    }
  } catch {}
}
const fetchMyClubs = async () => {
  try {
    const r = await request.get('/club/my');
    clubs.value = r.data || []
    clubs.value.forEach(c => {
      memberStatus[c.id] = 'approved'
    })
  } catch {
    clubs.value = []
  }
}
const fetchMyActs = async () => {
  try {
    const r = await request.get('/club/my-activities');
    myActs.value = r.data || []
  } catch {
    myActs.value = []
  }
}
const fetchPendingClubs = async () => {
  try {
    const r = await request.get('/club/pending');
    pendingClubs.value = r.data || []
  } catch {
  }
}

const onTabChange = (tab) => {
  if (tab === 'my') fetchMyClubs()
  else if (tab === 'myActs') fetchMyActs()
  else if (tab === 'pending') fetchPendingClubs()
  else {
    page.value = 1;
    fetchClubs()
  }
}

const joinStatus = (clubId) => memberStatus[clubId] || 'none'

const joinClub = async (clubId) => {
  if (!store.token) return ElMessage.warning('请先登录')
  try {
    await request.post(`/club/${clubId}/join`)
    memberStatus[clubId] = 'pending'
    ElMessage.success('申请已提交，等待管理员审核')
  } catch (e) {
    const msg = e?.response?.data?.message || ''
    if (msg.includes('已申请')) memberStatus[clubId] = 'pending'
    else if (msg.includes('已加入')) memberStatus[clubId] = 'approved'
    ElMessage.info(msg || '操作失败')
  }
}

const leaveClub = async () => {
  try {
    await ElMessageBox.confirm('确定要退出该社团吗？', '确认退出')
    await request.post(`/club/${club.value.id}/leave`)
    memberStatus[club.value.id] = 'none'
    ElMessage.success('已退出社团')
    viewingClub.value = null
  } catch {
  }
}

const openClub = async (clubObj) => {
  viewingClub.value = clubObj
  const r = await request.get(`/club/${clubObj.id}`)
  if (r.data) club.value = r.data
  loadActivities();
  loadPosts()
  if (club.value?.adminId === userId.value || isSystemAdmin.value) {
    loadApplications();
    loadMembers()
  }
}

const loadActivities = async () => {
  if (!club.value) return
  actsLoading.value = true
  try {
    const r = await request.get(`/club/${club.value.id}/activities`)
    activities.value = r.data?.list || r.data?.records || []
  } finally {
    actsLoading.value = false
  }
}

const loadApplications = async () => {
  try {
    const r = await request.get(`/club/${club.value.id}/applications`);
    applications.value = r.data || []
  } catch {
  }
}
const loadMembers = async () => {
  try {
    const r = await request.get(`/club/${club.value.id}/members`);
    members.value = r.data || []
  } catch {
  }
}
const loadPosts = async () => {
  try {
    const r = await request.get(`/club/${club.value.id}/posts`);
    posts.value = r.data || []
  } catch {
  }
}

const applyCreateClub = async () => {
  try {
    await request.post('/club/apply', createClubForm);
    ElMessage.success('申请已提交，等待管理员审批');
    showApplyClub.value = false
  } catch {
  }
}
const approveClub = async (id) => {
  try {
    await request.post(`/club/${id}/approve-club`);
    ElMessage.success('社团已通过');
    page.value = 1;
    fetchPendingClubs();
    fetchClubs()
  } catch {
  }
}
const rejectClub = async (id) => {
  try {
    await request.post(`/club/${id}/reject-club`);
    ElMessage.success('已拒绝');
    fetchPendingClubs()
  } catch {
  }
}

const approveApp = async (memberId) => {
  try {
    await request.post(`/club/application/${memberId}/approve`);
    ElMessage.success('已通过');
    loadApplications();
    loadMembers()
  } catch {
  }
}
const rejectApp = async (memberId) => {
  try {
    await request.post(`/club/application/${memberId}/reject`);
    ElMessage.success('已拒绝');
    loadApplications()
  } catch {
  }
}

const disbandClub = async (clubId) => {
  try {
    await ElMessageBox.confirm('确定解散该社团？此操作不可撤销。', '警告', {type: 'warning'})
    await request.delete(`/club/${clubId}`)
    ElMessage.success('社团已解散')
    page.value = 1
    fetchClubs()
    fetchMyClubs()
  } catch {}
}

const saveClubDesc = async () => {
  try {
    await request.put(`/club/${club.value.id}`, {description: editClubDesc.value, logo: editClubLogo.value})
    ElMessage.success('已更新');
    showEditClub.value = false
    club.value.description = editClubDesc.value
    club.value.logo = editClubLogo.value
  } catch {
  }
}

const createActivity = async () => {
  if (!club.value) return
  try {
    const body = {...createActForm};
    if (!body.checkinCode) delete body.checkinCode
    await request.post(`/club/${club.value.id}/activity`, body)
    ElMessage.success('活动创建成功');
    showCreateAct.value = false;
    loadActivities()
  } catch {
  }
}

const openEditAct = (act) => {
  editingActId.value = act.id
  Object.assign(editActForm, {
    title: act.title,
    description: act.description,
    location: act.location,
    startTime: act.startTime,
    endTime: act.endTime
  })
  showEditActDlg.value = true
}
const saveEditAct = async () => {
  try {
    await request.put(`/club/${club.value.id}/activity/${editingActId.value}`, editActForm)
    ElMessage.success('活动已更新');
    showEditActDlg.value = false;
    loadActivities()
  } catch {
  }
}
const cancelAct = async (actId) => {
  try {
    await ElMessageBox.confirm('确定要取消该活动吗？', '确认取消')
    await request.post(`/club/${club.value.id}/activity/${actId}/cancel`)
    ElMessage.success('活动已取消');
    loadActivities()
  } catch {
  }
}

const signupAct = async (actId) => {
  try {
    await request.post(`/club/activity/${actId}/signup`);
    ElMessage.success('报名成功');
    loadActivities()
  } catch {
  }
}
const openCheckin = (act) => {
  checkinAct.value = act;
  checkinCode.value = '';
  showCheckin.value = true
}
const doCheckin = async () => {
  if (!checkinAct.value) return
  try {
    await request.post(`/club/activity/${checkinAct.value.id}/checkin`, {code: checkinCode.value});
    ElMessage.success('签到成功');
    showCheckin.value = false
  } catch {
  }
}
const showCheckinRecords = async (act) => {
  checkinsTitle.value = `签到记录 — ${act.title}`
  try {
    const r = await request.get(`/club/activity/${act.id}/checkins`)
    checkinRecords.value = r.data || []
    showCheckins.value = true
  } catch {
  }
}

const addPost = async () => {
  if (!newPost.value.trim() || !club.value) return
  try {
    await request.post(`/club/${club.value.id}/post`, {content: newPost.value});
    ElMessage.success('动态已发布');
    newPost.value = '';
    loadPosts()
  } catch {
  }
}

onMounted(fetchClubs)
</script>

<style scoped>
.club-page {
  max-width: 1100px;
}

.club-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.club-toolbar .page-title {
  margin: 0;
}

.club-tabs {
  flex: 1;
}

.club-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 18px;
}

.club-card {
  display: flex;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: all .22s ease;
}

.club-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-warm);
}

.cc-thumb {
  width: 100px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cc-emoji {
  font-size: 32px;
}

.cc-logo {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  object-fit: cover;
}

.cc-body {
  padding: 16px;
  flex: 1;
  min-width: 0;
}

.cc-name {
  font-family: var(--font-heading);
  font-size: 16px;
  color: var(--wood-dark);
  margin: 0 0 6px;
}

.cc-desc {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin: 6px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.cc-meta {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
}

.cc-actions {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  align-items: center;
}

.cd-header {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
  align-items: flex-start;
}

.cdh-thumb {
  width: 100px;
  height: 100px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cdh-logo-img {
  width: 80px;
  height: 80px;
  border-radius: 14px;
  object-fit: cover;
}

.cdh-info {
  flex: 1;
}

.cdh-name {
  font-family: var(--font-heading);
  font-size: 24px;
  color: var(--wood-dark);
  margin: 0 0 8px;
}

.cdh-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.cdh-desc {
  font-size: 14px;
  color: var(--el-text-color-regular);
  margin: 0 0 12px;
  line-height: 1.6;
}

.cdh-btns {
  display: flex;
  gap: 10px;
  align-items: center;
}

.cd-section-title {
  font-family: var(--font-heading);
  font-size: 16px;
  color: var(--wood-mid);
  margin: 0 0 12px;
}

.cd-admin {
  margin-bottom: 24px;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 16px 20px;
}

.cd-empty {
  color: var(--el-text-color-secondary);
  padding: 20px;
  text-align: center;
}

.cd-activities {
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 16px 20px;
}

.cd-posts {
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 16px 20px;
  margin-top: 20px;
}

.post-item {
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.post-item:last-child {
  border-bottom: none;
}

.post-content {
  font-size: 14px;
  color: var(--el-text-color-regular);
  margin: 0 0 4px;
}

.post-time {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
}
</style>
