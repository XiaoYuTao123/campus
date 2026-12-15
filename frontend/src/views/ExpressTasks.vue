<template>
  <div class="express-page">
    <h2 class="page-title">快递代取</h2>

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="search-group">
        <el-input
            v-model="keyword"
            placeholder="搜索任务..."
            clearable
            class="search-input"
            @keyup.enter="fetchTasks"
        />
        <el-button type="primary" @click="fetchTasks">查询</el-button>
      </div>
      <el-button type="success" @click="openPublish">发布任务</el-button>
    </div>

    <!-- 任务表格 -->
    <el-table
        :data="list"
        border
        v-loading="loading"
        highlight-current-row
        @row-click="openDetail"
    >
      <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip/>
      <el-table-column prop="pickupLocation" label="取件地" width="140"/>
      <el-table-column prop="destination" label="目的地" width="140"/>
      <el-table-column prop="reward" label="酬金" width="90">
        <template #default="{ row }">
          <span class="reward-text">&yen;{{ row.reward }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">
            {{ statusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click.stop="openDetail(row)">详情</el-button>

          <!-- 代取员专属按钮 -->
          <el-button
              v-if="isTaker && row.status === 'open'"
              size="small"
              type="success"
              :loading="acting === row.id"
              @click.stop="accept(row.id)"
          >
            接单
          </el-button>
          <el-button
              v-if="isTaker && row.status === 'accepted' && row.takerId === userId"
              size="small"
              :loading="acting === row.id"
              @click.stop="confirmPickup(row.id)"
          >
            确认取件
          </el-button>
          <el-button
              v-if="isTaker && row.status === 'picked' && row.takerId === userId"
              size="small"
              type="warning"
              :loading="acting === row.id"
              @click.stop="confirmDeliver(row.id)"
          >
            确认送达
          </el-button>

          <!-- 发布者专属按钮 -->
          <el-button
              v-if="row.status === 'delivered' && row.publisherId === userId"
              size="small"
              type="warning"
              @click.stop="openRate(row)"
          >
            评价
          </el-button>
          <el-button
              v-if="(row.status==='picked'||row.status==='delivered') && row.publisherId===userId"
              size="small"
              type="danger"
              @click.stop="deleteTask(row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty v-if="!loading && list.length === 0" description="暂无快递任务"/>

    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination-wrap">
      <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="page"
          @current-change="fetchTasks"
      />
    </div>

    <!-- 任务详情弹窗 -->
    <el-dialog
        v-model="showDetail"
        title="任务详情"
        width="560px"
        class="detail-dialog"
        :close-on-click-modal="false"
    >
      <div v-loading="detailLoading" class="detail-body">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="任务描述" label-class-name="desc-label">
            <div class="detail-desc">{{ detailTask.description }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="取件地点">
            {{ detailTask.pickupLocation || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="送达地点">
            {{ detailTask.destination || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="快递单号">
            {{ detailTask.expressCode || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="酬金">
            <span class="detail-reward">&yen;{{ detailTask.reward }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detailTask.status)" size="small">
              {{ statusLabel(detailTask.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发布时间">
            {{ formatTime(detailTask.createdTime) }}
          </el-descriptions-item>

          <!-- 接单人信息（已接单 / 已取件 / 已送达） -->
          <template v-if="detailTask.status !== 'open' && detailTask.takerName">
            <el-descriptions-item label="接单人">
              <span class="detail-taker">{{ detailTask.takerName }}</span>
              <span v-if="detailTask.takerPhone" class="detail-taker-phone">
                （{{ detailTask.takerPhone }}）
              </span>
            </el-descriptions-item>
            <el-descriptions-item v-if="detailTask.pickupTime" label="取件时间">
              {{ formatTime(detailTask.pickupTime) }}
            </el-descriptions-item>
          </template>

          <!-- 送达确认信息 -->
          <template v-if="detailTask.status === 'delivered'">
            <el-descriptions-item label="送达时间">
              {{ formatTime(detailTask.deliverTime) || '-' }}
            </el-descriptions-item>
            <el-descriptions-item
                v-if="detailTask.deliveryPhoto"
                label="送达凭证"
            >
              <img :src="detailTask.deliveryPhoto" class="delivery-thumb" style="object-fit:cover"
                   @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
            </el-descriptions-item>
          </template>

          <!-- 发布人信息 -->
          <el-descriptions-item v-if="detailTask.publisherName" label="发布人">
            {{ detailTask.publisherName }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>

        <!-- 代取员按钮 -->
        <el-button
            v-if="isTaker && detailTask.status === 'open'"
            type="success"
            :loading="acting === detailTask.id"
            @click="accept(detailTask.id)"
        >
          接单
        </el-button>
        <el-button
            v-if="isTaker && detailTask.status === 'accepted' && detailTask.takerId === userId"
            type="warning"
            :loading="acting === detailTask.id"
            @click="confirmPickup(detailTask.id)"
        >
          确认取件
        </el-button>
        <el-button
            v-if="isTaker && detailTask.status === 'picked' && detailTask.takerId === userId"
            type="warning"
            :loading="acting === detailTask.id"
            @click="confirmDeliver(detailTask.id)"
        >
          确认送达
        </el-button>

        <!-- 发布者按钮 -->
        <el-button
            v-if="detailTask.status === 'delivered' && detailTask.publisherId === userId"
            type="warning"
            @click="showDetail = false; openRate(detailTask)"
        >
          评价
        </el-button>
      </template>
    </el-dialog>

    <!-- 发布任务弹窗 -->
    <el-dialog v-model="showPub" title="发布快递任务" width="480px" class="publish-dialog">
      <el-form :model="pub" label-width="80px">
        <el-form-item label="描述">
          <el-input
              v-model="pub.description"
              placeholder="包裹内容、大小等"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
        <el-form-item label="取件地点">
          <el-input v-model="pub.pickupLocation" placeholder="快递站点名称"/>
        </el-form-item>
        <el-form-item label="送达地点">
          <el-input v-model="pub.destination" placeholder="宿舍楼、教学楼等"/>
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="pub.expressCode" placeholder="运单号"/>
        </el-form-item>
        <el-form-item label="酬金">
          <el-input-number v-model="pub.reward" :min="1" :max="50" class="form-full-width"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPub = false">取消</el-button>
        <el-button type="primary" :loading="publishing" @click="publish">确认发布</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="showRateDlg" title="评价服务" width="420px" class="rate-dialog">
      <el-form :model="rateForm" label-width="70px">
        <el-form-item label="评分">
          <el-rate v-model="rateForm.rating" :max="5" show-score/>
        </el-form-item>
        <el-form-item label="评语">
          <el-input
              v-model="rateForm.comment"
              type="textarea"
              :rows="3"
              placeholder="说点什么吧..."
              maxlength="300"
              show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRateDlg = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitRate">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, reactive, computed} from 'vue'
import {ElMessage} from 'element-plus'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const store = useUserStore()

// ---- 角色计算 ----
const isTaker = computed(() => store.user?.role === 'taker')
const userId = computed(() => store.user?.id)

// ---- 列表状态 ----
const keyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const list = ref([])
const loading = ref(false)
const acting = ref(null)

// ---- 详情弹窗状态 ----
const showDetail = ref(false)
const detailLoading = ref(false)
const detailTask = ref({})

// ---- 发布状态 ----
const showPub = ref(false)
const publishing = ref(false)
const pub = reactive({
  description: '',
  pickupLocation: '',
  destination: '',
  expressCode: '',
  reward: 5
})

// ---- 评价状态 ----
const showRateDlg = ref(false)
const submitting = ref(false)
const rateTarget = ref(null)
const rateForm = reactive({rating: 5, comment: ''})

// ---- 状态工具 ----
function statusType(status) {
  const map = {open: 'success', accepted: 'warning', picked: 'primary', delivered: 'info'}
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = {open: '待接单', accepted: '已接单', picked: '已取件', delivered: '已送达'}
  return map[status] || status
}

// ---- 时间格式化 ----
function formatTime(val) {
  if (!val) return '-'
  if (typeof val === 'number') {
    const d = new Date(val)
    if (isNaN(d.getTime())) return '-'
    return d.toLocaleString('zh-CN')
  }
  return val
}

// ---- 鉴权 ----
function ensureAuth() {
  if (!store.token) {
    ElMessage.warning('请先登录后再操作')
    return false
  }
  return true
}

// ---- 数据加载 ----
async function fetchTasks() {
  loading.value = true
  try {
    const r = await request.get('/express/tasks', {
      params: {page: page.value, keyword: keyword.value || undefined}
    })
    if (r.data) {
      list.value = r.data.list || []
      total.value = r.data.total || 0
    }
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

// ---- 详情 ----
async function openDetail(row) {
  showDetail.value = true
  detailLoading.value = true
  try {
    const r = await request.get(`/express/task/${row.id}`)
    detailTask.value = r.data || row
  } catch {
    // 请求失败时回退使用列表行数据
    detailTask.value = row
  } finally {
    detailLoading.value = false
  }
}

// ---- 发布 ----
function openPublish() {
  if (!ensureAuth()) return
  Object.assign(pub, {
    description: '',
    pickupLocation: '',
    destination: '',
    expressCode: '',
    reward: 5
  })
  showPub.value = true
}

async function publish() {
  if (!pub.description.trim()) {
    ElMessage.warning('请填写任务描述')
    return
  }
  publishing.value = true
  try {
    await request.post('/express/task', pub)
    ElMessage.success('发布成功')
    showPub.value = false
    await fetchTasks()
  } catch {
    // 拦截器已提示
  } finally {
    publishing.value = false
  }
}

// ---- 接单 ----
async function accept(taskId) {
  acting.value = taskId
  try {
    await request.post(`/express/accept/${taskId}`)
    ElMessage.success('接单成功，请尽快取件')
    showDetail.value = false
    await fetchTasks()
  } catch {
    // 拦截器已提示
  } finally {
    acting.value = null
  }
}

// ---- 确认取件 ----
async function confirmPickup(taskId) {
  acting.value = taskId
  try {
    await request.post(`/express/pickup/${taskId}`, {photo: ''})
    ElMessage.success('已确认取件')
    showDetail.value = false
    await fetchTasks()
  } catch {
    // 拦截器已提示
  } finally {
    acting.value = null
  }
}

// ---- 确认送达 ----
async function confirmDeliver(taskId) {
  acting.value = taskId
  try {
    await request.post(`/express/deliver/${taskId}`)
    ElMessage.success('已确认送达')
    showDetail.value = false
    await fetchTasks()
  } catch {
    // 拦截器已提示
  } finally {
    acting.value = null
  }
}

// ---- 评价 ----
function openRate(row) {
  rateTarget.value = row
  rateForm.rating = 5
  rateForm.comment = ''
  showRateDlg.value = true
}

async function submitRate() {
  if (!rateTarget.value) return
  const orderId = rateTarget.value.orderId || rateTarget.value.id
  submitting.value = true
  try {
    await request.post(`/express/rate/${orderId}`, {
      rating: rateForm.rating,
      comment: rateForm.comment
    })
    ElMessage.success('评价成功')
    showRateDlg.value = false
    await fetchTasks()
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

const deleteTask = async (id) => {
  try {
    await request.delete(`/express/task/${id}`)
    ElMessage.success('已删除')
    fetchTasks()
  } catch {
  }
}

// ---- 初始化 ----
onMounted(fetchTasks)
</script>

<style scoped>
/* ---- 页面容器 ---- */
.express-page {
  max-width: 1200px;
}

/* ---- 工具栏 ---- */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
}

.search-group {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  width: 220px;
}

/* ---- 表格 ---- */
.reward-text {
  color: var(--coral);
  font-weight: 600;
}

/* 行悬停光标 */
.express-page :deep(.el-table__body tr) {
  cursor: pointer;
}

/* ---- 分页 ---- */
.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

/* ---- 表单全宽 ---- */
.form-full-width {
  width: 100%;
}

/* ---- 详情弹窗 ---- */
.detail-body {
  min-height: 120px;
}

.detail-desc {
  color: var(--el-text-color-primary);
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-reward {
  color: var(--coral);
  font-size: 20px;
  font-weight: 700;
  font-family: var(--font-heading);
}

.detail-taker {
  color: var(--el-color-primary);
  font-weight: 600;
}

.detail-taker-phone {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.delivery-thumb {
  width: 120px;
  height: 90px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-light);
}

/* 详情描述标签加宽 */
.detail-dialog :deep(.desc-label) {
  width: 80px;
}

.detail-dialog :deep(.el-descriptions__label) {
  width: 80px;
  color: var(--el-text-color-secondary);
}

.detail-dialog :deep(.el-descriptions__content) {
  color: var(--el-text-color-primary);
}

/* ---- 空状态 ---- */
.express-page :deep(.el-empty) {
  padding: 48px 0;
}

.express-page :deep(.el-empty__description) {
  color: var(--el-text-color-secondary);
}

/* ---- 响应式 ---- */
@media (max-width: 640px) {
  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-group {
    flex-direction: column;
  }

  .search-input {
    width: 100%;
  }
}
</style>
