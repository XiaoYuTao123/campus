<template>
  <div class="lost-found">
    <h2 class="page-title">失物招领</h2>

    <el-tabs v-model="tab" class="main-tabs">
      <!-- LOST TAB -->
      <el-tab-pane label="寻物启事" name="lost">
        <div class="tab-actions">
          <el-button type="primary" class="publish-btn" @click="showPubLost = true">
            发布寻物
          </el-button>
        </div>

        <el-table
            :data="lostList"
            border
            class="item-table"
        >
          <el-table-column prop="title" label="标题"/>
          <el-table-column label="图片" width="80">
            <template #default="{ row }">
              <img v-if="row.image" :src="imgUrl(row.image)"
                   style="width:50px;height:50px;object-fit:cover;border-radius:6px;"
                   @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
              <span v-else class="no-img">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="100"/>
          <el-table-column prop="lostLocation" label="丢失地点" width="140"/>
          <el-table-column label="发布者" width="120">
            <template #default="{ row }">
              <el-tag
                  v-if="row.userId === userStore.user?.id"
                  type="warning"
                  size="small"
                  class="mine-badge"
              >
                我发布的
              </el-tag>
              <span v-else class="publisher-text">{{ row.userName || '用户' + row.userId }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag
                  :type="row.status === '已找回' ? 'success' : 'warning'"
                  size="small"
              >
                {{ row.status || '寻找中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="320" fixed="right">
            <template #default="{ row }">
              <div class="op-btns">
                <el-button size="small" type="info" @click="showDetail(row, 'lost')">详情</el-button>
                <el-button size="small" class="match-btn" @click="match(row)">智能匹配</el-button>
                <el-button v-if="row.userId===userStore.user?.id" size="small" @click="openEditLost(row)">编辑
                </el-button>
                <el-button v-if="row.userId===userStore.user?.id" size="small" type="danger" @click="delLost(row.id)">
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-row">
          <el-pagination
              v-model:current-page="lostPage"
              :total="lostTotal"
              :page-size="10"
              layout="prev, pager, next"
              small
              @current-change="loadLost"
          />
        </div>
      </el-tab-pane>

      <!-- FOUND TAB -->
      <el-tab-pane label="失物招领" name="found">
        <div class="tab-actions">
          <el-button type="primary" class="publish-btn" @click="showPubFound = true">
            发布招领
          </el-button>
        </div>

        <el-table :data="foundList" border class="item-table">
          <el-table-column prop="title" label="标题"/>
          <el-table-column label="图片" width="80">
            <template #default="{ row }">
              <img v-if="row.image" :src="imgUrl(row.image)"
                   style="width:50px;height:50px;object-fit:cover;border-radius:6px;"
                   @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
              <span v-else class="no-img">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="100"/>
          <el-table-column prop="foundLocation" label="捡到地点" width="140"/>
          <el-table-column label="发布者" width="120">
            <template #default="{ row }">
              <el-tag
                  v-if="row.userId === userStore.user?.id"
                  type="warning"
                  size="small"
                  class="mine-badge"
              >
                我发布的
              </el-tag>
              <span v-else class="publisher-text">{{ row.userName || '用户' + row.userId }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag
                  :type="row.status === '已认领' ? 'success' : 'info'"
                  size="small"
              >
                {{ row.status || '待认领' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="360" fixed="right">
            <template #default="{ row }">
              <div class="op-btns">
                <el-button size="small" type="info" @click="showDetail(row, 'found')">详情</el-button>
                <el-button v-if="row.userId!==userStore.user?.id" size="small" type="primary"
                           @click="confirmClaim(row.id)">联系认领
                </el-button>
                <el-button v-if="row.userId===userStore.user?.id" size="small" type="warning" disabled>我发布的
                </el-button>
                <el-button v-if="row.userId===userStore.user?.id" size="small" @click="openEditFound(row)">编辑
                </el-button>
                <el-button v-if="row.userId===userStore.user?.id" size="small" type="danger" @click="delFound(row.id)">
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-row">
          <el-pagination
              v-model:current-page="foundPage"
              :total="foundTotal"
              :page-size="10"
              layout="prev, pager, next"
              small
              @current-change="loadFound"
          />
        </div>
      </el-tab-pane>

      <!-- MY POSTS TAB -->
      <el-tab-pane label="我的发布" name="myPosts">
        <el-table :data="myPostsList" border class="item-table" empty-text="暂无发布记录">
          <el-table-column label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="row._type === 'lost' ? 'warning' : 'info'" size="small">
                {{ row._type === 'lost' ? '寻物' : '招领' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="图片" width="80">
            <template #default="{ row }">
              <img v-if="row.image" :src="imgUrl(row.image)"
                   style="width:50px;height:50px;object-fit:cover;border-radius:6px;"
                   @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
              <span v-else class="no-img">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题"/>
          <el-table-column prop="category" label="分类" width="100"/>
          <el-table-column label="地点" width="140">
            <template #default="{ row }">
              {{ row.lostLocation || row.foundLocation || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag
                  :type="
                  row.status === '已找回' || row.status === '已认领'
                    ? 'success'
                    : 'warning'
                "
                  size="small"
              >
                {{ row.status || (row._type === 'lost' ? '寻找中' : '待认领') }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="130">
            <template #default="{ row }">
              <el-button
                  v-if="row._type === 'lost'"
                  size="small"
                  class="match-btn"
                  @click="match(row)"
              >
                智能匹配
              </el-button>
              <span v-else class="no-op-text">-</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 认领请求 -->
      <el-tab-pane label="认领请求" name="claims">
        <div v-if="claims.length===0" class="empty-hint">暂无认领请求</div>
        <el-table v-else :data="claims" border>
          <el-table-column prop="requesterId" label="请求者ID" width="100"/>
          <el-table-column prop="foundItemId" label="拾物ID" width="100"/>
          <el-table-column prop="createTime" label="请求时间" width="180">
            <template #default="{row}">{{ row.createTime?.slice(0, 16) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{row}">
              <el-button size="small" type="success" @click="approveClaim(row.id)">通过</el-button>
              <el-button size="small" type="danger" @click="rejectClaim(row.id)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- MATCH DIALOG -->
    <el-dialog
        v-model="matchDlg"
        title="智能匹配结果"
        width="580px"
        class="match-dialog"
    >
      <p class="match-summary">
        为「{{ currentLost?.title }}」匹配到 {{ matchedItems.length }} 条{{ matchLabel }}
      </p>

      <div v-if="!matchedItems.length" class="no-match">
        暂未找到匹配的信息
      </div>

      <div v-for="item in matchedItems" :key="item.id" class="match-card">
        <div class="match-header">
          <strong class="match-title">{{ item.title }}</strong>
          <div class="match-header-right">
            <el-tag
                v-if="item.userId === userStore.user?.id"
                type="warning"
                size="small"
                class="mine-badge"
            >
              我发布的
            </el-tag>
            <el-tag v-else size="small" type="warning">{{ item.category }}</el-tag>
          </div>
        </div>
        <p class="match-desc">{{ item.description }}</p>
        <div class="match-meta">
          <span>捡到地点：{{ item.foundLocation || '未知' }}</span>
          <span v-if="item.userId !== userStore.user?.id" class="match-publisher">
            发布者：{{ item.userName || '用户' + item.userId }}
          </span>
          <span v-if="item.relevance !== undefined">
            匹配度：{{ (item.relevance * 100).toFixed(0) }}%
          </span>
        </div>
        <div class="match-actions">
          <el-button v-if="item.userId !== userStore.user?.id" size="small" type="primary"
                     @click="confirmClaim(matchMode === 'found' ? currentLost.id : item.id)">
            联系认领
          </el-button>
          <el-tag v-else type="info" size="small">无法认领自己发布的物品</el-tag>
        </div>
      </div>
    </el-dialog>

    <!-- DETAIL DIALOG -->
    <el-dialog v-model="detailDlg" :title="detailItem?._type === 'lost' ? '寻物详情' : '招领详情'" width="500px">
      <div v-if="detailItem" class="detail-body">
        <div class="detail-row" v-if="detailItem.image">
          <img :src="imgUrl(detailItem.image)" style="max-width:300px;max-height:240px;border-radius:8px;object-fit:cover;"/>
        </div>
        <div class="detail-row"><span class="detail-label">标题</span><span>{{ detailItem.title }}</span></div>
        <div class="detail-row"><span class="detail-label">分类</span><el-tag size="small" type="warning">{{ detailItem.category }}</el-tag></div>
        <div class="detail-row"><span class="detail-label">描述</span><span>{{ detailItem.description || '无' }}</span></div>
        <div class="detail-row"><span class="detail-label">地点</span><span>{{ detailItem.lostLocation || detailItem.foundLocation || '未知' }}</span></div>
        <div class="detail-row" v-if="detailItem.lostTime"><span class="detail-label">丢失时间</span><span>{{ detailItem.lostTime?.slice(0,16) }}</span></div>
        <div class="detail-row" v-if="detailItem.foundTime"><span class="detail-label">捡到时间</span><span>{{ detailItem.foundTime?.slice(0,16) }}</span></div>
        <div class="detail-row"><span class="detail-label">联系方式</span><span>{{ detailItem.contactInfo || detailItem.userName || '未填写' }}</span></div>
        <div class="detail-row"><span class="detail-label">发布者</span><span>{{ detailItem.userName || '用户' + detailItem.userId }}</span></div>
        <div class="detail-row"><span class="detail-label">状态</span>
          <el-tag :type="detailItem.status === '已找回' || detailItem.status === '已认领' ? 'success' : 'warning'" size="small">{{ detailItem.status || '进行中' }}</el-tag>
        </div>
        <div class="detail-row"><span class="detail-label">发布时间</span><span>{{ detailItem.createTime?.slice(0,16) }}</span></div>
      </div>
    </el-dialog>

    <!-- PUBLISH LOST DIALOG -->
    <el-dialog
        v-model="showPubLost"
        title="发布寻物启事"
        width="440px"
        class="publish-dialog"
    >
      <el-form :model="pubLost" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="pubLost.title" placeholder="简要描述丢失物品"/>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="pubLost.category" placeholder="如：电子产品、书籍、衣物"/>
        </el-form-item>
        <el-form-item label="丢失地点">
          <el-input v-model="pubLost.lostLocation" placeholder="大概在哪丢失的"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
              v-model="pubLost.description"
              type="textarea"
              :rows="3"
              placeholder="详细描述丢失物品的特征"
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'lostfound', oldUrl: pubLost.image || '' }" :show-file-list="false"
                     :on-success="handleLostImageSuccess" :before-upload="beforeUpload">
            <img v-if="pubLost.image" :src="imgUrl(pubLost.image)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPubLost = false">取消</el-button>
        <el-button type="primary" @click="publishLost">发布</el-button>
      </template>
    </el-dialog>

    <!-- PUBLISH FOUND DIALOG -->
    <el-dialog
        v-model="showPubFound"
        title="发布失物招领"
        width="440px"
        class="publish-dialog"
    >
      <el-form :model="pubFound" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="pubFound.title" placeholder="简要描述捡到物品"/>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="pubFound.category" placeholder="如：电子产品、书籍、衣物"/>
        </el-form-item>
        <el-form-item label="捡到地点">
          <el-input v-model="pubFound.foundLocation" placeholder="在哪捡到的"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
              v-model="pubFound.description"
              type="textarea"
              :rows="3"
              placeholder="详细描述捡到物品的特征"
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'lostfound', oldUrl: pubFound.image || '' }" :show-file-list="false"
                     :on-success="handleFoundImageSuccess" :before-upload="beforeUpload">
            <img v-if="pubFound.image" :src="imgUrl(pubFound.image)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPubFound = false">取消</el-button>
        <el-button type="primary" @click="publishFound">发布</el-button>
      </template>
    </el-dialog>

    <!-- 编辑寻物 -->
    <el-dialog v-model="showEditLost" title="编辑寻物启事" width="440px">
      <el-form :model="editLostForm">
        <el-form-item label="标题">
          <el-input v-model="editLostForm.title"/>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="editLostForm.category"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editLostForm.description" type="textarea"/>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'lostfound', oldUrl: editLostForm.image || '' }"
                     :show-file-list="false"
                     :on-success="handleEditLostImageSuccess" :before-upload="beforeUpload">
            <img v-if="editLostForm.image" :src="imgUrl(editLostForm.image)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditLost=false">取消</el-button>
        <el-button type="primary" @click="saveEditLost">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑招领 -->
    <el-dialog v-model="showEditFound" title="编辑失物招领" width="440px">
      <el-form :model="editFoundForm">
        <el-form-item label="标题">
          <el-input v-model="editFoundForm.title"/>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="editFoundForm.category"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editFoundForm.description" type="textarea"/>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'lostfound', oldUrl: editFoundForm.image || '' }"
                     :show-file-list="false"
                     :on-success="handleEditFoundImageSuccess" :before-upload="beforeUpload">
            <img v-if="editFoundForm.image" :src="imgUrl(editFoundForm.image)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditFound=false">取消</el-button>
        <el-button type="primary" @click="saveEditFound">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, reactive, watch, computed} from 'vue'
import {ElMessage} from 'element-plus'
import {Plus} from '@element-plus/icons-vue'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const imgBase = 'http://localhost:8081'
const imgUrl = (path) => path ? (path.startsWith('http') ? path : imgBase + path) : imgBase + '/images/default/default.png'

const uploadUrl = 'http://localhost:8081/api/upload'
const uploadHeaders = computed(() => ({Authorization: sessionStorage.getItem('token') || ''}))

const handleLostImageSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) pubLost.image = url
}
const handleFoundImageSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) pubFound.image = url
}
const handleEditLostImageSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) editLostForm.image = url
}
const handleEditFoundImageSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) editFoundForm.image = url
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return false
  }
  return true
}

const userStore = useUserStore()

const tab = ref('lost')

// lost list
const lostList = ref([])
const lostPage = ref(1)
const lostTotal = ref(0)

// found list
const foundList = ref([])
const foundPage = ref(1)
const foundTotal = ref(0)

// my posts list
const myPostsList = ref([])

// publish forms
const showPubLost = ref(false)
const showPubFound = ref(false)
const showEditLost = ref(false), showEditFound = ref(false)
const editLostForm = reactive({id: null, title: '', category: '', description: '', image: ''})
const editFoundForm = reactive({id: null, title: '', category: '', description: '', image: ''})

const pubLost = reactive({
  title: '',
  description: '',
  category: '',
  lostLocation: '',
  image: '',
})

const pubFound = reactive({
  title: '',
  description: '',
  category: '',
  foundLocation: '',
  image: '',
})

// detail
const detailDlg = ref(false)
const detailItem = ref(null)
const showDetail = async (row, type) => {
  try {
    const url = type === 'lost' ? `/lost-found/lost/${row.id}` : `/lost-found/found/${row.id}`
    const r = await request.get(url)
    detailItem.value = {...(r.data || r), _type: type}
    detailDlg.value = true
  } catch {
    ElMessage.error('加载详情失败')
  }
}

// match
const matchDlg = ref(false)
const currentLost = ref(null)
const matchedItems = ref([])
const matchLabel = ref('招领信息')
const matchMode = ref('lost') // 'lost' or 'found'
const claims = ref([])

const loadClaims = async () => {
  try {
    const r = await request.get('/lost-found/my-claims');
    claims.value = r.data || []
  } catch {
  }
}
const approveClaim = async (id) => {
  try {
    await request.post(`/lost-found/claim/${id}/approve`);
    ElMessage.success('已通过');
    loadClaims()
  } catch {
  }
}
const rejectClaim = async (id) => {
  try {
    await request.post(`/lost-found/claim/${id}/reject`);
    ElMessage.success('已拒绝');
    loadClaims()
  } catch {
  }
}

const loadLost = async (page = 1) => {
  try {
    const r = await request.get('/lost-found/lost', {params: {page}})
    lostList.value = r.data?.list || r.data?.records || []
    lostTotal.value = r.data?.total || 0
    lostPage.value = page
  } catch {
    ElMessage.error('加载寻物列表失败')
  }
}

const loadFound = async (page = 1) => {
  try {
    const r = await request.get('/lost-found/found', {params: {page}})
    foundList.value = r.data?.list || r.data?.records || []
    foundTotal.value = r.data?.total || 0
    foundPage.value = page
  } catch {
    ElMessage.error('加载招领列表失败')
  }
}

const loadMyPosts = async () => {
  try {
    const uid = userStore.user?.id
    if (!uid) {
      myPostsList.value = []
      return
    }
    const [lostRes, foundRes] = await Promise.all([
      request.get('/lost-found/lost', {params: {page: 1, size: 50}}),
      request.get('/lost-found/found', {params: {page: 1, size: 50}}),
    ])
    const lostItems = (lostRes.data?.list || lostRes.data?.records || []).map(
        (item) => ({...item, _type: 'lost'})
    )
    const foundItems = (foundRes.data?.list || foundRes.data?.records || []).map(
        (item) => ({...item, _type: 'found'})
    )
    myPostsList.value = [...lostItems, ...foundItems].filter(
        (item) => item.userId === uid
    )
  } catch {
    ElMessage.error('加载我的发布失败')
  }
}

watch(tab, (val) => {
  if (val === 'myPosts') loadMyPosts()
  if (val === 'claims') loadClaims()
})

const publishLost = async () => {
  if (!pubLost.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  try {
    await request.post('/lost-found/lost', {
      title: pubLost.title.trim(),
      description: pubLost.description.trim(),
      category: pubLost.category.trim(),
      lostLocation: pubLost.lostLocation.trim(),
      image: pubLost.image.trim(),
    })
    ElMessage.success('发布成功')
    showPubLost.value = false
    pubLost.title = ''
    pubLost.description = ''
    pubLost.category = ''
    pubLost.lostLocation = ''
    pubLost.image = ''
    await loadLost()
    if (tab.value === 'myPosts') loadMyPosts()
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  }
}

const publishFound = async () => {
  if (!pubFound.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  try {
    await request.post('/lost-found/found', {
      title: pubFound.title.trim(),
      description: pubFound.description.trim(),
      category: pubFound.category.trim(),
      foundLocation: pubFound.foundLocation.trim(),
      image: pubFound.image.trim(),
    })
    ElMessage.success('发布成功')
    showPubFound.value = false
    pubFound.title = ''
    pubFound.description = ''
    pubFound.category = ''
    pubFound.foundLocation = ''
    pubFound.image = ''
    await loadFound()
    if (tab.value === 'myPosts') loadMyPosts()
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  }
}

const openEditLost = (row) => {
  Object.assign(editLostForm, {
    id: row.id,
    title: row.title,
    category: row.category,
    description: row.description,
    image: row.image || ''
  })
  showEditLost.value = true
}
const saveEditLost = async () => {
  try {
    await request.put(`/lost-found/lost/${editLostForm.id}`, {
      title: editLostForm.title,
      category: editLostForm.category,
      description: editLostForm.description,
      image: editLostForm.image
    })
    ElMessage.success('已更新')
    showEditLost.value = false
    loadLost()
  } catch {
  }
}
const openEditFound = (row) => {
  Object.assign(editFoundForm, {
    id: row.id,
    title: row.title,
    category: row.category,
    description: row.description,
    image: row.image || ''
  })
  showEditFound.value = true
}
const saveEditFound = async () => {
  try {
    await request.put(`/lost-found/found/${editFoundForm.id}`, {
      title: editFoundForm.title,
      category: editFoundForm.category,
      description: editFoundForm.description,
      image: editFoundForm.image
    })
    ElMessage.success('已更新')
    showEditFound.value = false
    loadFound()
  } catch {
  }
}

const delLost = async (id) => {
  try {
    await request.delete(`/lost-found/lost/${id}`)
    ElMessage.success('已删除')
    loadLost()
  } catch {
  }
}
const delFound = async (id) => {
  try {
    await request.delete(`/lost-found/found/${id}`)
    ElMessage.success('已删除')
    loadFound()
  } catch {
  }
}

const matchFound = async (row) => {
  currentLost.value = row;
  matchMode.value = 'found';
  matchLabel.value = '寻物信息'
  try {
    const r = await request.get(`/lost-found/match-found/${row.id}`)
    matchedItems.value = (r.data || []).map(i => ({...i, _type: 'lost'}))
    matchDlg.value = true
  } catch {
  }
}

const match = async (row) => {
  currentLost.value = row;
  matchMode.value = 'lost';
  matchLabel.value = '招领信息'
  try {
    const r = await request.get(`/lost-found/match/${row.id}`)
    matchedItems.value = r.data?.list || r.data || []
    matchDlg.value = true
  } catch {
    ElMessage.error('匹配查询失败')
  }
}

const confirmClaim = async (id) => {
  try {
    await request.post(`/lost-found/claim/${id}`)
    ElMessage.success('认领请求已发送，等待对方确认')
    matchDlg.value = false
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(() => {
  loadLost()
  loadFound()
})
</script>

<style scoped>
.lost-found {
  max-width: 960px;
  margin: 0 auto;
  padding: 20px 16px 40px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #5d4037;
  margin: 0 0 20px;
  padding-left: 12px;
  border-left: 4px solid #e07b5a;
}

.main-tabs :deep(.el-tabs__item.is-active) {
  color: #e07b5a;
}

.main-tabs :deep(.el-tabs__active-bar) {
  background: #e07b5a;
}

.tab-actions {
  margin-bottom: 14px;
}

.publish-btn {
  background: #e07b5a;
  border-color: #e07b5a;
}

.publish-btn:hover {
  background: #c96a4d;
  border-color: #c96a4d;
}

.item-table {
  cursor: default;
}

.item-table :deep(tbody tr:hover) {
  background: #fef3ed;
}

.pagination-row {
  display: flex;
  justify-content: center;
  margin-top: 14px;
}

/* publisher info */
.mine-badge {
  font-weight: 500;
}

.publisher-text {
  font-size: 12px;
  color: #a1887f;
}

.no-op-text {
  color: #c9b99a;
  font-size: 14px;
}

/* match dialog */
.match-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0ddd0;
}

.match-summary {
  font-size: 14px;
  color: #6d4c41;
  margin: 0 0 16px;
}

.no-match {
  text-align: center;
  color: #a1887f;
  padding: 24px 0;
  font-size: 14px;
}

.match-card {
  background: #fdf8f4;
  border: 1px solid #f0ddd0;
  border-radius: 10px;
  padding: 14px 16px;
  margin-bottom: 12px;
}

.match-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.match-header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.match-title {
  font-size: 15px;
  color: #5d4037;
}

.match-desc {
  margin: 0 0 8px;
  font-size: 13px;
  color: #6d4c41;
  line-height: 1.5;
}

.match-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  font-size: 12px;
  color: #a1887f;
  margin-bottom: 10px;
}

.match-publisher {
  color: #bcaaa4;
}

.match-actions {
  display: flex;
  justify-content: flex-end;
}

.match-btn {
  color: #e07b5a;
  border-color: #e8d5c4;
}

.match-btn:hover {
  color: #fff;
  background: #e07b5a;
  border-color: #e07b5a;
}

/* publish dialogs */
.publish-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0ddd0;
}

.op-btns {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.empty-hint {
  text-align: center;
  color: var(--el-text-color-secondary);
  padding: 40px 0;
  font-size: 14px;
}

.img-fallback {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
}

.no-img {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

/* detail dialog */
.detail-body { display:flex; flex-direction:column; gap:12px; }
.detail-row { display:flex; align-items:flex-start; gap:12px; font-size:14px; }
.detail-label { min-width:70px; color:#a1887f; font-weight:500; flex-shrink:0; }
</style>
