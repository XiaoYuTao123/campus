<template>
  <div class="course-reviews">
    <h2 class="page-title">课程评价</h2>

    <div class="search-bar">
      <el-input
          v-model="keyword"
          placeholder="搜索课程 / 教师"
          clearable
          class="search-input"
          @keyup.enter="fetch"
      />
      <el-button type="primary" class="search-btn" @click="fetch">搜索</el-button>
    </div>

    <el-table
        :data="list"
        border
        class="course-table"
        @row-click="showReviews"
    >
      <el-table-column prop="name" label="课程名"/>
      <el-table-column prop="teacher" label="教师" width="100"/>
      <el-table-column prop="department" label="院系" width="120"/>
      <el-table-column prop="avgRating" label="评分" width="80">
        <template #default="{ row }">
          <span class="rating-cell">{{ row.avgRating || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="reviewCount" label="评价数" width="80"/>
    </el-table>

    <el-dialog
        v-model="dlg"
        :title="cur.name + ' - 评价列表'"
        width="640px"
        class="review-dialog"
    >
      <div class="dialog-summary">
        <span class="summary-tag">平均评分：{{ cur.avgRating || '-' }}</span>
        <span class="summary-tag">{{ cur.reviewCount || 0 }} 条评价</span>
      </div>

      <div v-if="!reviews.length" class="no-reviews">暂无评价</div>

      <div v-for="r in reviews" :key="r.id" class="review-card">
        <div class="review-header">
          <el-rate
              :model-value="r.rating"
              disabled
              show-score
              text-color="#e07b5a"
              size="small"
          />
          <span class="review-time">{{ r.createTime || '' }}</span>
        </div>
        <p class="review-content">{{ r.content }}</p>
        <div class="review-actions">
          <el-button
              size="small"
              class="like-btn"
              :disabled="disabledReviewIds.has(r.id)"
              @click="like(r.id)"
          >
            &#x1f44d; {{ r.likeCount || 0 }}
          </el-button>
          <el-button
              size="small"
              class="dislike-btn"
              :disabled="disabledReviewIds.has(r.id)"
              @click="dislike(r.id)"
          >
            &#x1f44e; {{ r.dislikeCount || 0 }}
          </el-button>
          <span v-if="disabledReviewIds.has(r.id)" class="voted-tag">已评价</span>
        </div>
      </div>

      <el-divider/>

      <div class="submit-section">
        <h4 class="submit-title">发表评价</h4>
        <div class="submit-rate">
          <span class="rate-label">评分</span>
          <el-rate v-model="rating"/>
        </div>
        <el-input
            v-model="content"
            type="textarea"
            :rows="3"
            placeholder="写下你的评价..."
            class="submit-textarea"
        />
        <el-button type="primary" class="submit-btn" @click="submitReview">提交评价</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, reactive} from 'vue'
import {ElMessage} from 'element-plus'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const userStore = useUserStore()
const disabledReviewIds = reactive(new Set())

const keyword = ref('')
const list = ref([])
const dlg = ref(false)
const cur = ref({})
const reviews = ref([])
const rating = ref(5)
const content = ref('')

const fetch = async () => {
  try {
    const r = await request.get('/course/search', {params: {k: keyword.value, page: 1}})
    list.value = r.data?.list || r.data?.records || []
  } catch {
    ElMessage.error('搜索失败')
  }
}

const showReviews = async (row) => {
  cur.value = row
  rating.value = 5
  content.value = ''
  try {
    const r = await request.get(`/course/${row.id}/reviews`, {params: {page: 1}})
    reviews.value = r.data?.list || r.data?.records || []
  } catch {
    reviews.value = []
  }
  dlg.value = true
}

const submitReview = async () => {
  if (!content.value.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  try {
    await request.post(`/course/${cur.value.id}/review`, {
      rating: rating.value,
      content: content.value.trim(),
    })
    ElMessage.success('评价提交成功')
    content.value = ''
    await showReviews(cur.value)
  } catch (e) {
    ElMessage.error(e.message || '提交失败')
  }
}

const like = async (id) => {
  try {
    await request.post(`/course/review/${id}/like`)
    disabledReviewIds.add(id)
    ElMessage.success('已点赞')
    await showReviews(cur.value)
  } catch (e) {
    if (e?.message?.includes('已评价过') || e?.message?.includes('已评价')) {
      disabledReviewIds.add(id)
      ElMessage.warning('已评价过')
      await showReviews(cur.value)
    } else {
      ElMessage.error('操作失败')
    }
  }
}

const dislike = async (id) => {
  try {
    await request.post(`/course/review/${id}/dislike`)
    disabledReviewIds.add(id)
    ElMessage.success('已踩')
    await showReviews(cur.value)
  } catch (e) {
    if (e?.message?.includes('已评价过') || e?.message?.includes('已评价')) {
      disabledReviewIds.add(id)
      ElMessage.warning('已评价过')
      await showReviews(cur.value)
    } else {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetch()
})
</script>

<style scoped>
.course-reviews {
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

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input {
  flex: 1;
}

.search-btn {
  background: #e07b5a;
  border-color: #e07b5a;
}

.search-btn:hover {
  background: #c96a4d;
  border-color: #c96a4d;
}

.course-table {
  cursor: pointer;
}

.course-table :deep(tbody tr:hover) {
  background: #fef3ed;
}

.rating-cell {
  color: #e07b5a;
  font-weight: 600;
}

.review-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0ddd0;
}

.dialog-summary {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.summary-tag {
  font-size: 13px;
  color: #8d6e63;
  background: #fef3ed;
  padding: 4px 12px;
  border-radius: 12px;
}

.no-reviews {
  text-align: center;
  color: #a1887f;
  padding: 24px 0;
  font-size: 14px;
}

.review-card {
  background: #fdf8f4;
  border: 1px solid #f0ddd0;
  border-radius: 10px;
  padding: 14px 16px;
  margin-bottom: 12px;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.review-time {
  font-size: 12px;
  color: #a1887f;
}

.review-content {
  margin: 0 0 10px;
  font-size: 14px;
  color: #4e342e;
  line-height: 1.6;
}

.review-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.like-btn,
.dislike-btn {
  border-color: #e8d5c4;
  color: #6d4c41;
}

.like-btn:hover:not(:disabled),
.dislike-btn:hover:not(:disabled) {
  border-color: #e07b5a;
  color: #e07b5a;
}

.voted-tag {
  font-size: 12px;
  color: #a1887f;
  margin-left: 4px;
}

.submit-section {
  margin-top: 4px;
}

.submit-title {
  font-size: 15px;
  font-weight: 600;
  color: #5d4037;
  margin: 0 0 12px;
}

.submit-rate {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.rate-label {
  font-size: 14px;
  color: #6d4c41;
}

.submit-textarea {
  margin-bottom: 12px;
}

.submit-btn {
  background: #e07b5a;
  border-color: #e07b5a;
}

.submit-btn:hover {
  background: #c96a4d;
  border-color: #c96a4d;
}
</style>
