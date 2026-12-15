<template>
  <div class="librarian-books">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h1 class="header-title">图书管理</h1>
        <p class="header-sub">Librarian Dashboard</p>
      </div>
      <div class="header-right">
        <div class="librarian-badge">
          <el-icon>
            <UserFilled/>
          </el-icon>
          <span>{{ store.user?.nickname || '管理员' }}</span>
          <el-tag size="small" type="success" effect="plain">图书管理员</el-tag>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(74,140,111,.1); color: #4a8c6f;">
          <el-icon :size="20">
            <Reading/>
          </el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.totalBooks }}</span>
          <span class="stat-label">馆藏总量</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(201,112,100,.1); color: #c97064;">
          <el-icon :size="20">
            <Document/>
          </el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.borrowedOut }}</span>
          <span class="stat-label">借出数量</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(107,158,107,.1); color: #6b9e6b;">
          <el-icon :size="20">
            <CircleCheck/>
          </el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.available }}</span>
          <span class="stat-label">可借数量</span>
        </div>
      </div>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="main-tabs">
      <el-tab-pane label="图书管理" name="books">
        <!-- 工具栏 -->
        <div class="toolbar">
          <el-input
              v-model="bookKeyword"
              placeholder="搜索书名/作者/ISBN..."
              clearable
              class="toolbar-search"
              @keyup.enter="searchBooks"
          >
            <template #prefix>
              <el-icon>
                <Search/>
              </el-icon>
            </template>
          </el-input>
          <el-select
              v-model="bookCategory"
              placeholder="分类筛选"
              clearable
              class="toolbar-select"
              @change="searchBooks"
          >
            <el-option v-for="c in categories" :key="c" :label="c" :value="c"/>
          </el-select>
          <el-button type="primary" class="toolbar-btn" @click="openAddDialog">
            <el-icon>
              <Plus/>
            </el-icon>
            添加图书
          </el-button>
          <span class="toolbar-total">共 {{ bookTotal }} 册图书</span>
        </div>

        <!-- 图书表格 -->
        <el-table
            v-loading="bookLoading"
            :data="bookList"
            border
            stripe
            empty-text="暂无图书数据"
        >
          <el-table-column label="封面" width="80">
            <template #default="{ row }">
              <img :src="imgUrl(row.coverImage)" style="width:60px;height:80px;object-fit:cover;border-radius:4px;"
                   @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="书名" min-width="140" show-overflow-tooltip/>
          <el-table-column prop="author" label="作者" width="100"/>
          <el-table-column prop="isbn" label="ISBN" width="140" show-overflow-tooltip/>
          <el-table-column prop="publisher" label="出版社" width="120" show-overflow-tooltip/>
          <el-table-column prop="category" label="分类" width="80"/>
          <el-table-column label="可借/共" width="90" align="center">
            <template #default="{ row }">
              <span :class="row.availableCopies === 0 ? 'out-stock' : 'in-stock'">
                {{ row.availableCopies }}/{{ row.totalCopies }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="location" label="位置" width="100" show-overflow-tooltip/>
          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" plain @click="openEditDialog(row)">
                <el-icon>
                  <Edit/>
                </el-icon>
                编辑
              </el-button>
              <el-button size="small" type="danger" plain @click="handleDelete(row)">
                <el-icon>
                  <Delete/>
                </el-icon>
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div v-if="bookTotal > 10" class="pagination-wrap">
          <el-pagination
              background
              layout="prev, pager, next"
              :total="bookTotal"
              :page-size="10"
              v-model:current-page="bookPage"
              @current-change="fetchBooks"
          />
        </div>
      </el-tab-pane>

      <!-- 待审批借阅 -->
      <el-tab-pane label="待审批借阅" name="pending">
        <div class="toolbar">
          <el-button class="toolbar-btn" @click="fetchPendingBorrows">
            <el-icon>
              <Refresh/>
            </el-icon>
            刷新
          </el-button>
          <span class="toolbar-total">共 {{ pendingBorrows.length }} 条待审批</span>
        </div>
        <el-table :data="pendingBorrows" border empty-text="暂无待审批借阅">
          <el-table-column prop="bookTitle" label="书名" min-width="160" show-overflow-tooltip/>
          <el-table-column prop="userId" label="申请用户" width="100"/>
          <el-table-column prop="createTime" label="申请时间" width="160">
            <template #default="{row}">{{ row.createTime?.slice(0, 16) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{row}">
              <el-button size="small" type="success" @click="approveBorrow(row.id)">通过</el-button>
              <el-button size="small" type="danger" @click="rejectBorrow(row.id)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 借阅管理 -->
      <el-tab-pane label="借阅管理" name="borrows">
        <div class="toolbar">
          <el-select
              v-model="borrowStatus"
              placeholder="借阅状态"
              clearable
              class="toolbar-select"
              @change="fetchBorrows"
          >
            <el-option label="借阅中" value="borrowed"/>
            <el-option label="已归还" value="returned"/>
            <el-option label="已逾期" value="overdue"/>
            <el-option label="已续借" value="renewed"/>
          </el-select>
          <el-button class="toolbar-btn" @click="fetchBorrows">
            <el-icon>
              <Refresh/>
            </el-icon>
            刷新
          </el-button>
          <span class="toolbar-total">共 {{ borrowTotal }} 条记录</span>
        </div>

        <el-table
            v-loading="borrowLoading"
            :data="filteredBorrows"
            border
            stripe
            empty-text="暂无借阅记录"
        >
          <el-table-column prop="bookTitle" label="书名" min-width="160" show-overflow-tooltip/>
          <el-table-column prop="borrowDate" label="借阅日期" width="120" align="center"/>
          <el-table-column prop="dueDate" label="应还日期" width="120" align="center"/>
          <el-table-column prop="returnDate" label="归还日期" width="120" align="center">
            <template #default="{ row }">{{ row.returnDate || '-' }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag
                  :type="row.status === 'borrowed' ? 'warning' : row.status === 'returned' ? 'success' : 'danger'"
                  size="small"
              >
                {{ statusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="fineAmount" label="罚金" width="80" align="center">
            <template #default="{ row }">
              <span class="fine-amount">{{ row.fineAmount ? '¥' + row.fineAmount : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                  v-if="row.status === 'borrowed'"
                  size="small"
                  type="warning"
                  plain
                  @click="handleReturn(row)"
              >
                确认归还
              </el-button>
              <span v-else class="done-text">-</span>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="borrowTotal > 10" class="pagination-wrap">
          <el-pagination
              background
              layout="prev, pager, next"
              :total="borrowTotal"
              :page-size="10"
              v-model:current-page="borrowPage"
              @current-change="fetchBorrows"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加/编辑图书弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEditing ? '编辑图书' : '添加图书'"
        width="520px"
        class="book-dialog"
        destroy-on-close
        @closed="resetForm"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-width="80px"
          label-position="right"
      >
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" maxlength="100"/>
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者" maxlength="50"/>
        </el-form-item>
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" placeholder="请输入ISBN" maxlength="30"/>
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'books', oldUrl: form.coverImage || '' }" :show-file-list="false"
                     :on-success="handleImageSuccess" :before-upload="beforeUpload">
            <img v-if="form.coverImage" :src="imgUrl(form.coverImage)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="form.publisher" placeholder="请输入出版社" maxlength="80"/>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c"/>
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="2"
              placeholder="图书简介..."
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="总计" prop="totalCopies" label-width="60px">
              <el-input-number
                  v-model="form.totalCopies"
                  :min="1"
                  :max="999"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="可借" prop="availableCopies" label-width="60px">
              <el-input-number
                  v-model="form.availableCopies"
                  :min="0"
                  :max="form.totalCopies"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="位置" prop="location" label-width="60px">
              <el-input v-model="form.location" placeholder="书架位置" maxlength="30"/>
            </el-form-item>
          </el-col>
        </el-row>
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
  Plus, Edit, Delete, Search, Reading, Document,
  Refresh, CircleCheck, UserFilled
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
  if (url) form.coverImage = url
}
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return false
  }
  return true
}

// Tab
const activeTab = ref('books')

// 图书分类
const categories = ['计算机', '文学', '历史', '哲学', '数学', '经济', '政治', '外语', '艺术', '其他']

// 统计
const bookList = ref([])
const bookTotal = ref(0)

const stats = computed(() => {
  const totalBooks = bookList.value.reduce((s, b) => s + (b.totalCopies || 0), 0)
  const available = bookList.value.reduce((s, b) => s + (b.availableCopies || 0), 0)
  const borrowedOut = totalBooks - available
  return {totalBooks, borrowedOut, available}
})

// 图书列表
const bookKeyword = ref('')
const bookCategory = ref('')
const bookPage = ref(1)
const bookLoading = ref(false)

const fetchBooks = async () => {
  bookLoading.value = true
  try {
    const params = {page: bookPage.value}
    if (bookKeyword.value) params.keyword = bookKeyword.value
    if (bookCategory.value) params.category = bookCategory.value
    const r = await request.get('/library/books', {params})
    bookList.value = r.data?.list || []
    bookTotal.value = r.data?.total || 0
  } finally {
    bookLoading.value = false
  }
}

const searchBooks = () => {
  bookPage.value = 1
  fetchBooks()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确认删除「${row.title}」？此操作不可恢复。`,
        '确认删除',
        {confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning'}
    )
    await request.delete(`/library/book/${row.id}`)
    ElMessage.success('图书已删除')
    fetchBooks()
  } catch { /* 取消或错误已在拦截器提示 */
  }
}

// 借阅列表
const borrowList = ref([])
const borrowTotal = ref(0)
const borrowPage = ref(1)
const borrowStatus = ref('')
const borrowLoading = ref(false)

const filteredBorrows = computed(() => {
  if (!borrowStatus.value) return borrowList.value
  return borrowList.value.filter(b => b.status === borrowStatus.value)
})

const statusLabel = (s) => {
  const map = {borrowed: '借阅中', returned: '已归还', overdue: '已逾期', renewed: '已续借'}
  return map[s] || s
}

const fetchBorrows = async () => {
  borrowLoading.value = true
  try {
    const r = await request.get('/library/all-borrows', {params: {page: borrowPage.value}})
    borrowList.value = r.data?.list || []
    borrowTotal.value = r.data?.total || 0
  } finally {
    borrowLoading.value = false
  }
}

const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确认「${row.bookTitle}」已归还？`,
        '确认归还',
        {confirmButtonText: '确认', cancelButtonText: '取消', type: 'warning'}
    )
    await request.post(`/library/return/${row.id}`)
    ElMessage.success('已确认归还')
    fetchBorrows()
    fetchBooks()
  } catch { /* 取消或错误已在拦截器提示 */
  }
}

// 待审批借阅
const pendingBorrows = ref([])

const fetchPendingBorrows = async () => {
  try {
    const r = await request.get('/library/pending-borrows')
    pendingBorrows.value = r.data || []
  } catch {
  }
}

const approveBorrow = async (id) => {
  try {
    await request.post(`/library/approve-borrow/${id}`)
    ElMessage.success('借阅已通过')
    fetchPendingBorrows()
    fetchBorrows()
    fetchBooks()
  } catch {
  }
}

const rejectBorrow = async (id) => {
  try {
    await request.post(`/library/reject-borrow/${id}`)
    ElMessage.success('借阅已拒绝')
    fetchPendingBorrows()
  } catch {
  }
}

// 添加/编辑弹窗
const dialogVisible = ref(false)
const isEditing = ref(false)
const saving = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const form = reactive({
  title: '', author: '', isbn: '', coverImage: '', publisher: '', category: '',
  description: '', totalCopies: 1, availableCopies: 1, location: '',
})

const formRules = {
  title: [{required: true, message: '请输入书名', trigger: 'blur'}],
  author: [{required: true, message: '请输入作者', trigger: 'blur'}],
  isbn: [{required: true, message: '请输入ISBN', trigger: 'blur'}],
  publisher: [{required: true, message: '请输入出版社', trigger: 'blur'}],
  category: [{required: true, message: '请选择分类', trigger: 'change'}],
  totalCopies: [{required: true, message: '请输入总册数', trigger: 'blur'}],
  availableCopies: [{required: true, message: '请输入可借数', trigger: 'blur'}],
  location: [{required: true, message: '请输入位置', trigger: 'blur'}],
}

const openAddDialog = () => {
  isEditing.value = false
  editingId.value = null
  Object.assign(form, {
    title: '', author: '', isbn: '', coverImage: '', publisher: '', category: '',
    description: '', totalCopies: 1, availableCopies: 1, location: '',
  })
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEditing.value = true
  editingId.value = row.id
  Object.assign(form, {
    title: row.title || '', author: row.author || '', isbn: row.isbn || '',
    coverImage: row.coverImage || '', publisher: row.publisher || '', category: row.category || '',
    description: row.description || '',
    totalCopies: row.totalCopies ?? 1, availableCopies: row.availableCopies ?? 1,
    location: row.location || '',
  })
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
      await request.put(`/library/book/${editingId.value}`, form)
      ElMessage.success('图书信息已更新')
    } else {
      await request.post('/library/book', form)
      ElMessage.success('图书已添加')
    }
    dialogVisible.value = false
    fetchBooks()
  } catch { /* 错误已在拦截器提示 */
  } finally {
    saving.value = false
  }
}

// 初始化
onMounted(() => {
  fetchBooks();
  fetchBorrows();
  fetchPendingBorrows()
})
</script>

<style scoped>
/* 页面容器 */
.librarian-books {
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

.librarian-badge {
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
  grid-template-columns: repeat(3, 1fr);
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

/* 表格 */
.in-stock {
  color: var(--el-color-success);
  font-weight: 500;
}

.out-stock {
  color: var(--el-color-danger);
  font-weight: 500;
}

.fine-amount {
  font-weight: 600;
  color: var(--coral);
  font-family: var(--font-heading);
}

.done-text {
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}

/* 分页 */
.pagination-wrap {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

/* 弹窗 */
.book-dialog :deep(.el-dialog__header) {
  padding: 22px 28px 16px;
}

.book-dialog :deep(.el-dialog__body) {
  padding: 18px 28px;
}

.book-dialog :deep(.el-dialog__footer) {
  padding: 14px 28px 22px;
}

.dialog-alert {
  margin-top: 16px;
}

/* 响应式 */
@media (max-width: 900px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
}
</style>
