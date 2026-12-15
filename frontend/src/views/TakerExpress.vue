<template>
  <div class="taker-express-page">
    <h2 class="page-title">代取任务看板</h2>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card stat-completed">
        <div class="stat-icon">
          <el-icon :size="28">
            <CircleCheckFilled/>
          </el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-num">{{ stats.completed }}</div>
          <div class="stat-label">已完成</div>
        </div>
      </div>
      <div class="stat-card stat-pending">
        <div class="stat-icon">
          <el-icon :size="28">
            <Clock/>
          </el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-num">{{ stats.pending }}</div>
          <div class="stat-label">待处理</div>
        </div>
      </div>
      <div class="stat-card stat-earnings">
        <div class="stat-icon">
          <el-icon :size="28">
            <Wallet/>
          </el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-num">&yen;{{ stats.earnings.toFixed(2) }}</div>
          <div class="stat-label">累计收入</div>
        </div>
      </div>
    </div>

    <!-- 选项卡 -->
    <el-tabs v-model="activeTab" class="taker-tabs" @tab-change="onTabChange">
      <el-tab-pane label="可接任务" name="available">
        <!-- 搜索栏 -->
        <div class="toolbar">
          <div class="search-group">
            <el-input
                v-model="keyword"
                placeholder="搜索任务描述..."
                clearable
                class="search-input"
                @keyup.enter="fetchAvailable"
            />
            <el-button type="primary" @click="fetchAvailable">查询</el-button>
          </div>
        </div>

        <!-- 可用任务表格 -->
        <el-table
            :data="availableList"
            border
            v-loading="availableLoading"
            highlight-current-row
            @row-click="openDetail"
        >
          <el-table-column prop="description" label="任务描述" min-width="160" show-overflow-tooltip/>
          <el-table-column prop="pickupLocation" label="取件地点" width="140"/>
          <el-table-column prop="destination" label="送达地点" width="140"/>
          <el-table-column prop="expressCode" label="快递单号" width="140"/>
          <el-table-column label="酬金" width="90">
            <template #default="{ row }">
              <span class="reward-text">&yen;{{ row.reward }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button
                  size="small"
                  type="success"
                  :loading="acting === row.id"
                  @click.stop="accept(row.id)"
              >
                接单
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!availableLoading && availableList.length === 0" description="暂无可接任务"/>

        <div v-if="availableTotal > availablePageSize" class="pagination-wrap">
          <el-pagination
              background
              layout="prev, pager, next"
              :total="availableTotal"
              :page-size="availablePageSize"
              v-model:current-page="availablePage"
              @current-change="fetchAvailable"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的任务" name="my">
        <!-- 状态筛选 -->
        <div class="toolbar">
          <div class="filter-group">
            <el-radio-group v-model="myStatusFilter" size="small" @change="onMyStatusChange">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="accepted">已接单</el-radio-button>
              <el-radio-button label="picked">已取件</el-radio-button>
              <el-radio-button label="delivered">已送达</el-radio-button>
            </el-radio-group>
          </div>
        </div>

        <!-- 我的任务表格 -->
        <el-table
            :data="myList"
            border
            v-loading="myLoading"
        >
          <el-table-column prop="description" label="任务描述" min-width="160" show-overflow-tooltip/>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" size="small">
                {{ statusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="pickupLocation" label="取件地点" width="140"/>
          <el-table-column prop="destination" label="送达地点" width="140"/>
          <el-table-column label="酬金" width="90">
            <template #default="{ row }">
              <span class="reward-text">&yen;{{ row.reward }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="130" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === 'accepted'">
                <el-button
                    size="small"
                    type="warning"
                    :loading="acting === row.id"
                    @click="confirmPickup(row.id)"
                >
                  确认取件
                </el-button>
              </template>
              <template v-else-if="row.status === 'picked'">
                <el-button
                    size="small"
                    type="warning"
                    :loading="acting === row.id"
                    @click="confirmDeliver(row.id)"
                >
                  确认送达
                </el-button>
              </template>
              <template v-else-if="row.status === 'delivered'">
                <el-tag type="success" size="small">已完成</el-tag>
              </template>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!myLoading && myList.length === 0" description="暂无任务"/>

        <div v-if="myTotal > myPageSize" class="pagination-wrap">
          <el-pagination
              background
              layout="prev, pager, next"
              :total="myTotal"
              :page-size="myPageSize"
              v-model:current-page="myPage"
              @current-change="fetchMyTasks"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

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
            {{ formatTime(detailTask.createTime) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
        <el-button
            v-if="activeTab === 'available'"
            type="success"
            :loading="acting === detailTask.id"
            @click="accept(detailTask.id)"
        >
          接单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted, watch} from 'vue'
import {ElMessage} from 'element-plus'
import {CircleCheckFilled, Clock, Wallet} from '@element-plus/icons-vue'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const store = useUserStore()

// ---- 选项卡 ----
const activeTab = ref('available')

// ---- 统计 ----
const stats = reactive({
  completed: 0,
  pending: 0,
  earnings: 0
})

// ---- 状态工具 ----
function statusType(status) {
  const map = {open: 'success', accepted: 'warning', picked: 'primary', delivered: 'info'}
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = {open: '待接单', accepted: '已接单', picked: '已取件', delivered: '已送达'}
  return map[status] || status
}

function formatTime(val) {
  if (!val) return '-'
  if (typeof val === 'number') {
    const d = new Date(val)
    if (isNaN(d.getTime())) return '-'
    return d.toLocaleString('zh-CN')
  }
  return val
}

// 可用任务
const keyword = ref('')
const availablePage = ref(1)
const availablePageSize = ref(10)
const availableTotal = ref(0)
const availableList = ref([])
const availableLoading = ref(false)
const acting = ref(null)

async function fetchAvailable() {
  availableLoading.value = true
  try {
    const r = await request.get('/express/tasks', {
      params: {page: availablePage.value, keyword: keyword.value || undefined}
    })
    if (r.data) {
      availableList.value = r.data.list || []
      availableTotal.value = r.data.total || 0
    }
  } catch {
    // 拦截器已提示
  } finally {
    availableLoading.value = false
  }
}

// 我的任务
const myPage = ref(1)
const myPageSize = ref(10)
const myTotal = ref(0)
const myList = ref([])
const myLoading = ref(false)
const myStatusFilter = ref('')

async function fetchMyTasks() {
  myLoading.value = true
  try {
    const params = {page: myPage.value}
    if (myStatusFilter.value) params.status = myStatusFilter.value
    const r = await request.get('/express/taker/tasks', {params})
    if (r.data) {
      myList.value = r.data.list || []
      myTotal.value = r.data.total || 0
    }
  } catch {
    // 拦截器已提示
  } finally {
    myLoading.value = false
  }
}

function onMyStatusChange() {
  myPage.value = 1
  fetchMyTasks()
}

// 统计加载
async function fetchStats() {
  try {
    // 获取全部 taker 任务用于统计（取较大页容量覆盖常见场景）
    const r = await request.get('/express/taker/tasks', {params: {page: 1, size: 200}})
    if (r.data && r.data.list) {
      const tasks = r.data.list
      stats.completed = tasks.filter(t => t.status === 'delivered').length
      stats.pending = tasks.filter(t => t.status === 'accepted' || t.status === 'picked').length
      stats.earnings = tasks
          .filter(t => t.status === 'delivered')
          .reduce((sum, t) => sum + Number(t.reward || 0), 0)
    }
  } catch {
    // 静默失败，统计保持为 0
  }
}

// 详情弹窗
const showDetail = ref(false)
const detailLoading = ref(false)
const detailTask = ref({})

async function openDetail(row) {
  showDetail.value = true
  detailLoading.value = true
  try {
    const r = await request.get(`/express/task/${row.id}`)
    detailTask.value = r.data || row
  } catch {
    detailTask.value = row
  } finally {
    detailLoading.value = false
  }
}

// 操作
async function accept(taskId) {
  acting.value = taskId
  try {
    await request.post(`/express/accept/${taskId}`)
    ElMessage.success('接单成功，请尽快取件')
    showDetail.value = false
    await refreshAll()
  } catch {
    // 拦截器已提示
  } finally {
    acting.value = null
  }
}

async function confirmPickup(taskId) {
  acting.value = taskId
  try {
    await request.post(`/express/pickup/${taskId}`, {photo: ''})
    ElMessage.success('已确认取件')
    await refreshAll()
  } catch {
    // 拦截器已提示
  } finally {
    acting.value = null
  }
}

async function confirmDeliver(taskId) {
  acting.value = taskId
  try {
    await request.post(`/express/deliver/${taskId}`)
    ElMessage.success('已确认送达')
    await refreshAll()
  } catch {
    // 拦截器已提示
  } finally {
    acting.value = null
  }
}

// 刷新
async function refreshAll() {
  await Promise.all([fetchAvailable(), fetchMyTasks(), fetchStats()])
}

function onTabChange(tab) {
  if (tab === 'available') fetchAvailable()
  else {
    fetchMyTasks();
    fetchStats()
  }
}

// 初始化
onMounted(async () => {
  await fetchAvailable()
  await fetchStats()
})
</script>

<style scoped>
/* ---- 页面容器 ---- */
.taker-express-page {
  max-width: 1200px;
}

/* ---- 统计卡片 ---- */
.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-card);
  transition: box-shadow 0.25s ease, transform 0.25s ease;
}

.stat-card:hover {
  box-shadow: var(--shadow-warm);
  transform: translateY(-2px);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-completed .stat-icon {
  background: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
}

.stat-pending .stat-icon {
  background: #fdf4e8;
  color: var(--el-color-warning);
}

.stat-earnings .stat-icon {
  background: var(--coral-bg);
  color: var(--coral);
}

.stat-body {
  flex: 1;
  min-width: 0;
}

.stat-num {
  font-family: var(--font-heading);
  font-size: 26px;
  font-weight: 700;
  color: var(--wood-dark);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

/* ---- 选项卡 ---- */
.taker-tabs {
  margin-top: 4px;
}

.taker-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

/* ---- 工具栏 ---- */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.search-group {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  width: 220px;
}

.filter-group {
  display: flex;
  align-items: center;
}

/* ---- 表格 ---- */
.reward-text {
  color: var(--coral);
  font-weight: 600;
}

/* 可用任务表格行可点击 */
.taker-express-page :deep(.el-table__body tr) {
  cursor: pointer;
}

/* ---- 分页 ---- */
.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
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
.taker-express-page :deep(.el-empty) {
  padding: 48px 0;
}

.taker-express-page :deep(.el-empty__description) {
  color: var(--el-text-color-secondary);
}

/* ---- 响应式 ---- */
@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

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
