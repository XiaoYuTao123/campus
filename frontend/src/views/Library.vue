<template>
  <div class="library">
    <h2 class="page-title">图书借阅</h2>

    <div class="search-bar">
      <el-select v-model="category" class="category-select" placeholder="全部分类" clearable @change="page=1;fetch()">
        <el-option label="全部" value=""/>
        <el-option label="计算机" value="计算机"/>
        <el-option label="数学" value="数学"/>
        <el-option label="文学" value="文学"/>
        <el-option label="科幻" value="科幻"/>
      </el-select>
      <el-input
          v-model="keyword"
          class="search-input"
          placeholder="搜索书名或作者"
          clearable
          @keyup.enter="fetch"
      />
      <el-button type="primary" class="search-btn" @click="fetch">搜索</el-button>
    </div>

    <el-table :data="list" border class="book-table">
      <el-table-column label="封面" width="80">
        <template #default="{ row }">
          <img :src="imgUrl(row.coverImage)" style="width:60px;height:80px;object-fit:cover;border-radius:4px;"
               @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="书名"/>
      <el-table-column prop="author" label="作者" width="120"/>
      <el-table-column prop="category" label="分类" width="100"/>
      <el-table-column label="可借/共" width="80">
        <template #default="{ row }">
          {{ row.availableCopies }}/{{ row.totalCopies }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="detail(row)">详情</el-button>
          <el-button size="small" type="success" @click="borrow(row.id)">借书</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-row">
      <el-pagination
          background
          layout="prev,pager,next"
          :total="total"
          :page-size="10"
          v-model:current-page="page"
          @current-change="fetch"
      />
    </div>

    <!-- Book Detail Dialog -->
    <el-dialog
        v-model="dlg"
        :title="cur.title"
        width="450px"
        class="detail-dialog"
    >
      <div style="text-align:center;margin-bottom:16px;">
        <img :src="imgUrl(cur.coverImage)" style="width:150px;height:200px;object-fit:cover;border-radius:8px;"
             @error="$event.target.src='http://localhost:8081/images/default/default.png'"/>
      </div>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="作者">{{ cur.author }}</el-descriptions-item>
        <el-descriptions-item label="ISBN">{{ cur.isbn }}</el-descriptions-item>
        <el-descriptions-item label="出版社">{{ cur.publisher }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ cur.location }}</el-descriptions-item>
        <el-descriptions-item label="可借">{{ cur.availableCopies }}/{{ cur.totalCopies }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <h3 class="section-title">我的借阅</h3>
    <el-table :data="borrows" border class="borrow-table">
      <el-table-column prop="bookTitle" label="书名" width="200" show-overflow-tooltip/>
      <el-table-column prop="borrowDate" label="借阅日期" width="180"/>
      <el-table-column prop="dueDate" label="应还日期" width="180"/>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag
              :type="
              row.status === 'borrowed'
                ? 'warning'
                : row.status === 'returned'
                  ? 'success'
                  : 'danger'
            "
          >
            {{ row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button
              v-if="row.status === 'pending'"
              size="small"
              type="info"
              disabled
          >
            待审批
          </el-button>
          <el-button
              v-if="row.status === 'pending'"
              size="small"
              type="danger"
              @click="deleteBorrow(row.id)"
          >
            取消
          </el-button>
          <el-button
              v-if="row.status === 'borrowed'"
              size="small"
              type="primary"
              @click="renew(row.id)"
          >
            续借
          </el-button>
          <el-button
              v-if="row.status === 'borrowed'"
              size="small"
              type="warning"
              @click="returnBook(row.id)"
          >
            还书
          </el-button>
          <el-button
              v-if="row.status === 'returned' || row.status === 'rejected'"
              size="small"
              type="danger"
              @click="deleteBorrow(row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {ElMessage} from 'element-plus'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const userStore = useUserStore()

const imgBase = 'http://localhost:8081'
const imgUrl = (path) => path ? (path.startsWith('http') ? path : imgBase + path) : imgBase + '/images/default/default.png'

const keyword = ref('')
const category = ref('')
const page = ref(1)
const total = ref(0)
const list = ref([])

const dlg = ref(false)
const cur = ref({})

const borrows = ref([])

const fetch = async () => {
  const params = {page: page.value}
  if (keyword.value.trim()) {
    params.keyword = keyword.value.trim()
  }
  if (category.value) {
    params.category = category.value
  }
  const r = await request.get('/library/books', {params})
  if (r.data) {
    list.value = r.data.list || []
    total.value = r.data.total || 0
  }
}

const detail = (item) => {
  cur.value = item
  dlg.value = true
}

const borrow = async (id) => {
  await request.post(`/library/borrow/${id}`)
  ElMessage.success('借书成功')
  fetch()
  loadBorrows()
}

const renew = async (id) => {
  await request.post(`/library/renew/${id}`)
  ElMessage.success('续借成功')
  loadBorrows()
}

const returnBook = async (id) => {
  await request.post(`/library/return/${id}`)
  ElMessage.success('还书成功')
  fetch()
  loadBorrows()
}

const deleteBorrow = async (id) => {
  await request.delete(`/library/borrow/${id}`)
  ElMessage.success('已删除')
  loadBorrows()
}

const loadBorrows = async () => {
  const r = await request.get('/library/borrows', {params: {page: 1}})
  borrows.value = r.data?.list || []
}

onMounted(() => {
  fetch()
  loadBorrows()
})
</script>

<style scoped>
.library {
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

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #5d4037;
  margin: 28px 0 14px;
  padding-left: 10px;
  border-left: 3px solid #e07b5a;
}

/* search bar */
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.category-select {
  width: 140px;
  flex-shrink: 0;
}

.search-input {
  flex: 1;
}

.search-btn {
  background: #e07b5a;
  border-color: #e07b5a;
  flex-shrink: 0;
}

.search-btn:hover {
  background: #c96a4d;
  border-color: #c96a4d;
}

/* tables */
.book-table :deep(tbody tr:hover),
.borrow-table :deep(tbody tr:hover) {
  background: #fef3ed;
}

/* pagination */
.pagination-row {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

/* detail dialog */
.detail-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0ddd0;
}
</style>
