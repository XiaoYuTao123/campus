<template>
  <div class="merchant-food">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h1 class="header-title">食堂管理</h1>
        <p class="header-sub">Merchant Dashboard</p>
      </div>
      <div class="header-right">
        <div class="merchant-badge">
          <el-icon>
            <UserFilled/>
          </el-icon>
          <span>{{ store.user?.nickname || '商户' }}</span>
          <el-tag size="small" type="warning" effect="plain">食堂商家</el-tag>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card" v-for="s in stats" :key="s.label">
        <div class="stat-icon" :style="{ background: s.bg, color: s.color }">
          <el-icon :size="20">
            <component :is="s.icon"/>
          </el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ s.value }}</span>
          <span class="stat-label">{{ s.label }}</span>
        </div>
      </div>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="main-tabs">
      <el-tab-pane label="菜品管理" name="menu">
        <!-- 工具栏 -->
        <div class="toolbar">
          <el-input
              v-model="keyword"
              placeholder="搜索菜品名称..."
              clearable
              class="toolbar-search"
              @keyup.enter="searchMenu"
          >
            <template #prefix>
              <el-icon>
                <Search/>
              </el-icon>
            </template>
          </el-input>
          <el-select
              v-model="filterCategory"
              placeholder="分类筛选"
              clearable
              class="toolbar-select"
              @change="searchMenu"
          >
            <el-option v-for="c in categories" :key="c" :label="c" :value="c"/>
          </el-select>
          <el-button type="primary" class="toolbar-btn" @click="openAddDialog">
            <el-icon>
              <Plus/>
            </el-icon>
            添加菜品
          </el-button>
          <span class="toolbar-total">共 {{ total }} 道菜品</span>
        </div>

        <!-- 卡片网格 -->
        <div v-loading="loading" class="menu-grid">
          <div
              v-for="item in menuList"
              :key="item.id"
              class="menu-card"
              :class="{ 'off-shelf': item.status !== 1 }"
          >
            <!-- 缩略图 -->
            <div class="card-thumb" :style="{ background: getGradient(item.category) }">
              <img v-if="item.image" :src="imgUrl(item.image)" class="card-thumb-img"/>
              <span v-else class="thumb-emoji">{{ getEmoji(item.category) }}</span>
              <span class="thumb-status" :class="item.status === 1 ? 'on' : 'off'">
                {{ item.status === 1 ? '上架中' : '已下架' }}
              </span>
            </div>

            <!-- 信息区 -->
            <div class="card-body">
              <h4 class="card-name">{{ item.name }}</h4>
              <div class="card-meta">
                <el-tag size="small">{{ item.category }}</el-tag>
                <span class="meta-rating" v-if="item.rating">
                  <el-icon><StarFilled/></el-icon>{{ item.rating }}
                </span>
              </div>
              <p class="card-desc">{{ item.description || '暂无描述' }}</p>
              <div class="card-footer">
                <span class="card-price">&yen;{{ item.price }}</span>
                <span class="card-sales">已售 {{ item.salesCount || 0 }}</span>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="card-actions">
              <el-button size="small" text @click="openEditDialog(item)">
                <el-icon>
                  <Edit/>
                </el-icon>
                编辑
              </el-button>
              <el-button
                  size="small"
                  text
                  :type="item.status === 1 ? 'danger' : 'success'"
                  @click="toggleStatus(item)"
              >
                <el-icon>
                  <SwitchButton v-if="item.status === 1"/>
                  <CircleCheck v-else/>
                </el-icon>
                {{ item.status === 1 ? '下架' : '上架' }}
              </el-button>
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty
              v-if="!loading && menuList.length === 0"
              description="暂无菜品数据"
              class="empty-full"
          />
        </div>

        <!-- 分页 -->
        <div v-if="total > pageSize" class="pagination-wrap">
          <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              v-model:current-page="page"
              @current-change="fetchMenuList"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加/编辑菜品弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEditing ? '编辑菜品' : '添加菜品'"
        width="500px"
        class="menu-dialog"
        destroy-on-close
        @closed="resetForm"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-width="70px"
          label-position="right"
      >
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜品名称" maxlength="30"/>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option
                v-for="c in categories"
                :key="c"
                :label="c"
                :value="c"
            >
              <span>{{ getEmoji(c) }} {{ c }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
              v-model="form.price"
              :min="0"
              :max="999"
              :precision="2"
              :step="1"
              controls-position="right"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'food', oldUrl: form.image || '' }" :show-file-list="false"
                     :on-success="handleImageSuccess" :before-upload="beforeUpload">
            <img v-if="form.image" :src="imgUrl(form.image)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="菜品描述、特色等..."
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          {{ isEditing ? '保存修改' : '确认添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, computed, onMounted, reactive} from 'vue'
import {
  Search, Plus, Edit, StarFilled, UserFilled,
  SwitchButton, CircleCheck, Refresh
} from '@element-plus/icons-vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const store = useUserStore()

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
  if (url) form.image = url
}
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return false
  }
  return true
}

// 分类 & 辅助
const categories = ['热菜', '汤类', '小吃', '主食', '素菜']

const emojiMap = {
  热菜: '🍖',  // 🍖
  汤类: '🍲',  // 🍲
  小吃: '🍢',  // 🍢
  主食: '🍚',  // 🍚
  素菜: '🥬',  // 🥬
}

const gradientMap = {
  热菜: 'linear-gradient(135deg, #fef0e6 0%, #fde2c4 50%, #f5cba0 100%)',
  汤类: 'linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%)',
  小吃: 'linear-gradient(135deg, #fff8e1 0%, #ffecb3 50%, #ffe082 100%)',
  主食: 'linear-gradient(135deg, #fce4ec 0%, #f8bbd0 50%, #f48fb1 100%)',
  素菜: 'linear-gradient(135deg, #e0f2f1 0%, #b2dfdb 50%, #80cbc4 100%)',
}

const getEmoji = (cat) => emojiMap[cat] || '🍽️'
const getGradient = (cat) => gradientMap[cat] || 'linear-gradient(135deg, #f5f5f5 0%, #e0e0e0 50%, #cecece 100%)'

// Tab
const activeTab = ref('menu')

// 统计
const menuList = ref([])
const total = ref(0)

const stats = computed(() => {
  const distinctCategories = new Set(menuList.value.map(m => m.category))
  const onShelf = menuList.value.filter(m => m.status === 1).length
  const totalSales = menuList.value.reduce((sum, m) => sum + (m.salesCount || 0), 0)
  return [
    {
      label: '菜品总数',
      value: total.value,
      icon: 'Food',
      bg: 'rgba(74,140,111,.1)',
      color: '#4a8c6f',
    },
    {
      label: '分类数',
      value: distinctCategories.size,
      icon: 'Grid',
      bg: 'rgba(196,154,76,.1)',
      color: '#c49a4c',
    },
    {
      label: '上架中',
      value: onShelf,
      icon: 'CircleCheck',
      bg: 'rgba(107,158,107,.1)',
      color: '#6b9e6b',
    },
    {
      label: '累计销量',
      value: totalSales,
      icon: 'TrendCharts',
      bg: 'rgba(224,128,112,.1)',
      color: '#e08070',
    },
  ]
})

// 菜品列表
const keyword = ref('')
const filterCategory = ref('')
const page = ref(1)
const pageSize = 8
const loading = ref(false)

const fetchMenuList = async () => {
  loading.value = true
  try {
    const params = {page: page.value, size: pageSize}
    if (filterCategory.value) params.category = filterCategory.value
    if (keyword.value) params.keyword = keyword.value
    const r = await request.get('/menu/list', {params})
    if (r.data) {
      menuList.value = r.data.list || r.data.records || []
      total.value = r.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

const searchMenu = () => {
  page.value = 1
  fetchMenuList()
}

// 添加/编辑弹窗
const dialogVisible = ref(false)
const isEditing = ref(false)
const saving = ref(false)
const formRef = ref(null)
const editingItemId = ref(null)

const form = reactive({
  name: '',
  category: '',
  price: 0,
  image: '',
  description: '',
})

const formRules = {
  name: [{required: true, message: '请输入菜品名称', trigger: 'blur'}],
  category: [{required: true, message: '请选择分类', trigger: 'change'}],
  price: [{required: true, message: '请输入价格', trigger: 'blur'}],
}

const openAddDialog = () => {
  isEditing.value = false
  editingItemId.value = null
  form.name = ''
  form.category = ''
  form.price = 0
  form.image = ''
  form.description = ''
  dialogVisible.value = true
}

const openEditDialog = (item) => {
  isEditing.value = true
  editingItemId.value = item.id
  form.name = item.name || ''
  form.category = item.category || ''
  form.price = Number(item.price) || 0
  form.image = item.image || ''
  form.description = item.description || ''
  dialogVisible.value = true
}

const resetForm = () => {
  formRef.value?.resetFields()
}

const handleSave = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    if (isEditing.value) {
      await request.put(`/menu/${editingItemId.value}`, {
        name: form.name, category: form.category,
        price: form.price, image: form.image, description: form.description,
      })
      ElMessage.success('菜品信息已更新')
    } else {
      await request.post('/menu', {
        name: form.name, category: form.category,
        price: form.price, image: form.image, description: form.description,
      })
      ElMessage.success('菜品已添加')
    }
    dialogVisible.value = false
    fetchMenuList()
  } catch {
    // interceptor handles error
  } finally {
    saving.value = false
  }
}

// 上架/下架
const toggleStatus = async (item) => {
  const actionText = item.status === 1 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(
        `确认将「${item.name}」${actionText}？`,
        '确认操作',
        {confirmButtonText: actionText, cancelButtonText: '取消', type: 'warning'}
    )
    await request.put(`/menu/${item.id}/toggle`)
    item.status = item.status === 1 ? 0 : 1
    ElMessage.success(`「${item.name}」已${actionText}`)
  } catch {
    // user cancelled or interceptor handles
  }
}

// 初始化
onMounted(() => {
  fetchMenuList()
})
</script>

<style scoped>
/* 页面容器 */
.merchant-food {
  max-width: 1180px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}

/* 页面标题 */
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.header-left {
  flex: 1;
}

.header-title {
  margin: 0;
  font-family: var(--font-heading);
  font-size: 27px;
  font-weight: 700;
  color: var(--wood-dark);
}

.header-sub {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.merchant-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 10px;
  font-size: 14px;
  color: var(--wood-mid);
  box-shadow: var(--shadow-card);
}

/* 统计卡片 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 18px;
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 13px;
  box-shadow: var(--shadow-card);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-warm);
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-body {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-family: var(--font-heading);
  font-size: 24px;
  font-weight: 700;
  color: var(--wood-dark);
  line-height: 1.1;
}

.stat-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

/* Tabs */
.main-tabs {
  margin-top: 4px;
}

.main-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

/* 工具栏 */
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.toolbar-search {
  width: 220px;
}

.toolbar-select {
  width: 130px;
}

.toolbar-btn {
  font-weight: 500;
}

.toolbar-total {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-left: auto;
}

/* 菜品卡片网格 */
.menu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  min-height: 200px;
}

@media (max-width: 1200px) {
  .menu-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 800px) {
  .menu-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 500px) {
  .menu-grid {
    grid-template-columns: 1fr;
  }

  .stats-row {
    grid-template-columns: 1fr;
  }
}

.empty-full {
  grid-column: 1 / -1;
}

/* 菜单卡片 */
.menu-card {
  background: var(--cream-card);
  border-radius: 13px;
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--el-border-color-light);
}

.menu-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-warm);
}

.menu-card.off-shelf {
  opacity: 0.75;
}

.menu-card.off-shelf .card-thumb {
  filter: grayscale(0.5);
}

/* 缩略图 */
.card-thumb {
  width: 100%;
  height: 130px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.card-thumb-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb-emoji {
  font-size: 44px;
  line-height: 1;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, .08));
}

.thumb-status {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 10px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.thumb-status.on {
  background: rgba(107, 158, 107, .18);
  color: #4a8c6f;
}

.thumb-status.off {
  background: rgba(201, 112, 100, .14);
  color: #c97064;
}

/* 内容 */
.card-body {
  padding: 14px 16px 10px;
}

.card-name {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--wood-dark);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.meta-rating {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 13px;
  color: var(--gold);
  font-weight: 500;
}

.card-desc {
  margin: 0 0 10px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 36px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-price {
  font-size: 22px;
  font-weight: 700;
  color: var(--coral);
  font-family: var(--font-heading);
}

.card-sales {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

/* 操作按钮区 */
.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 4px;
  padding: 6px 12px 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}

/* 分页 */
.pagination-wrap {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

/* 订单表格 */
.orders-table {
  border-radius: 10px;
  overflow: hidden;
}

.order-price {
  font-weight: 700;
  color: var(--coral);
  font-family: var(--font-heading);
  font-size: 15px;
}

.done-text {
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}

/* 弹窗 */
.menu-dialog :deep(.el-dialog__header) {
  padding: 22px 28px 16px;
}

.menu-dialog :deep(.el-dialog__body) {
  padding: 18px 28px;
}

.menu-dialog :deep(.el-dialog__footer) {
  padding: 14px 28px 22px;
}

.dialog-alert {
  margin-top: 16px;
}
</style>
