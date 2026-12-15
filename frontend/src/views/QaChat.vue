<template>
  <div class="qa-chat">
    <div class="qa-header">
      <h2 class="page-title">校园智能问答</h2>
      <div class="qa-header-actions">
        <el-button size="small" text type="danger" @click="clearHistory">清空对话</el-button>
        <el-button v-if="isAdmin" type="warning" size="small" @click="kbDialog = true; loadKbMgmt()">管理知识库
        </el-button>
      </div>
    </div>

    <div class="chat-history" ref="chatBox">
      <div v-if="!history.length" class="chat-empty">
        <p>还没有对话记录，输入问题开始提问吧</p>
      </div>
      <div v-for="(h, i) in history" :key="i" class="chat-item">
        <div class="chat-question">
          <div class="chat-bubble user-bubble">
            <span class="chat-icon">&#x1f64b;</span>
            <span>{{ h.question }}</span>
          </div>
        </div>
        <div class="chat-answer">
          <div class="chat-bubble ai-bubble">
            <span class="chat-icon">&#x1f916;</span>
            <div class="answer-body">
              <p class="answer-text">{{ h.answer }}</p>
              <div class="answer-footer">
                <span class="source-tag" :class="h.source === 'kb' ? 'source-kb' : 'source-llm'">
                  {{ h.source === 'kb' ? '知识库' : 'AI 生成' }}
                </span>
                <span class="answer-meta">置信度 {{ (h.confidence * 100).toFixed(0) }}%</span>
                <span class="rating-btns">
                  <button :class="{ active: h.rating === 1 }" title="有用"
                          @click="rate(h, 1)">&#x1f44d; {{ h.upCount || '' }}</button>
                  <button :class="{ active: h.rating === -1 }" title="没用"
                          @click="rate(h, -1)">&#x1f44e; {{ h.downCount || '' }}</button>
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="input-area">
      <el-input v-model="question" placeholder="输入问题，如：怎么选课？宿舍几点关门？" class="question-input"
                @keyup.enter="ask" :disabled="asking"/>
      <el-button type="primary" class="ask-btn" @click="ask" :loading="asking">提问</el-button>
    </div>

    <div class="kb-section">
      <p class="kb-hint">&#x1f4a1; 试试点击知识库条目快速提问</p>
      <el-table :data="kb" border class="kb-table" @row-click="onKbRowClick">
        <el-table-column prop="title" label="标题"/>
        <el-table-column prop="category" label="分类" width="100"/>
        <el-table-column prop="priority" label="优先级" width="80"/>
        <el-table-column prop="viewCount" label="浏览" width="70"/>
      </el-table>
      <div class="kb-pagination">
        <el-pagination v-model:current-page="kbPage" :total="kbTotal" :page-size="10" layout="prev, pager, next" small
                       @current-change="loadKb"/>
      </div>
    </div>

    <!-- 知识库管理弹窗 -->
    <el-dialog v-model="kbDialog" title="知识库管理" width="750px" @close="kbEditMode = false">
      <div style="margin-bottom:12px">
        <el-button type="primary" size="small" @click="openKbAdd">添加条目</el-button>
      </div>
      <el-table :data="kbMgmt" border max-height="400">
        <el-table-column prop="title" label="标题" width="160"/>
        <el-table-column prop="category" label="分类" width="90"/>
        <el-table-column prop="keywords" label="关键词" width="120"/>
        <el-table-column prop="priority" label="优先级" width="70"/>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openKbEdit(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="delKb(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:center;margin-top:12px">
        <el-pagination v-model:current-page="kbMgmtPage" :total="kbTotal" :page-size="10" layout="prev, pager, next"
                       small @current-change="loadKbMgmt"/>
      </div>
    </el-dialog>

    <!-- 知识库编辑弹窗 -->
    <el-dialog v-model="kbFormDialog" :title="kbEditMode ? '编辑知识条目' : '新增知识条目'" width="520px">
      <el-form :model="kbForm" label-width="70px">
        <el-form-item label="标题">
          <el-input v-model="kbForm.title" placeholder="如：选课流程指南"/>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="kbForm.category" placeholder="如：教务"/>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="kbForm.keywords" placeholder="多个关键词用逗号分隔"/>
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="kbForm.priority" :min="0" :max="100"/>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="kbForm.content" type="textarea" :rows="6" placeholder="知识条目的详细内容..."/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="kbFormDialog = false">取消</el-button>
        <el-button type="primary" @click="saveKb">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, nextTick, computed} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'admin')

const question = ref('')
const history = ref([])
const kb = ref([])
const kbPage = ref(1)
const kbTotal = ref(0)
const chatBox = ref(null)
const asking = ref(false)

// KB management
const kbDialog = ref(false)
const kbFormDialog = ref(false)
const kbEditMode = ref(false)
const kbEditId = ref(null)
const kbMgmt = ref([])
const kbMgmtPage = ref(1)
const kbForm = ref({title: '', content: '', category: '', keywords: '', priority: 0})

const scrollToBottom = async () => {
  await nextTick()
  if (chatBox.value) chatBox.value.scrollTop = chatBox.value.scrollHeight
}

const loadHistory = async () => {
  try {
    const r = await request.get('/qa/history', {params: {page: 1}})
    const list = r.data?.list || r.data?.records || []
    history.value = list.reverse().map(item => ({
      id: item.id,
      question: item.question || '',
      answer: item.content || '',
      source: item.source || 'unknown',
      confidence: item.confidence || 0,
      rating: item.rating || 0,
    }))
  } catch { /* non-critical */
  }
}

const ask = async () => {
  if (!question.value.trim() || asking.value) return
  const q = question.value.trim()
  asking.value = true
  try {
    const r = await request.post('/qa/ask', {question: q}, {timeout: 120000})
    const data = r.data || {}
    history.value.push({
      id: data.id,
      question: data.question || q,
      answer: data.content || '抱歉，暂时无法回答该问题',
      source: data.source || 'unknown',
      confidence: data.confidence || 0,
      rating: data.rating || 0,
    })
    question.value = ''
    await scrollToBottom()
  } catch {
    ElMessage.error('提问失败，请稍后重试')
  } finally {
    asking.value = false
  }
}

const rate = async (item, rating) => {
  if (!item.id) return
  try {
    await request.post(`/qa/rate/${item.id}`, {rating})
    item.rating = rating
    ElMessage.success(rating === 1 ? '感谢反馈！' : '已记录')
  } catch {
    ElMessage.error('评价失败')
  }
}

const onKbRowClick = async (row) => {
  question.value = row.title
  await ask()
}

const loadKb = async (page = 1) => {
  try {
    const r = await request.get('/qa/kb', {params: {page}})
    kb.value = r.data?.list || r.data?.records || []
    kbTotal.value = r.data?.total || 0
    kbPage.value = page
  } catch { /* */
  }
}

const loadKbMgmt = async (page = 1) => {
  try {
    const r = await request.get('/qa/kb', {params: {page}})
    kbMgmt.value = r.data?.list || r.data?.records || []
    kbTotal.value = r.data?.total || 0
    kbMgmtPage.value = page
  } catch { /* */
  }
}

const openKbAdd = () => {
  kbEditMode.value = false
  kbEditId.value = null
  kbForm.value = {title: '', content: '', category: '', keywords: '', priority: 0}
  kbFormDialog.value = true
}

const openKbEdit = (row) => {
  kbEditMode.value = true
  kbEditId.value = row.id
  kbForm.value = {...row}
  kbFormDialog.value = true
}

const saveKb = async () => {
  try {
    if (kbEditMode.value) {
      await request.put(`/qa/kb/${kbEditId.value}`, kbForm.value)
      ElMessage.success('已更新')
    } else {
      await request.post('/qa/kb', kbForm.value)
      ElMessage.success('已添加')
    }
    kbFormDialog.value = false
    loadKb()
    loadKbMgmt()
  } catch {
    ElMessage.error('保存失败')
  }
}

const clearHistory = async () => {
  try {
    await ElMessageBox.confirm('确认清空所有对话记录？', '提示', {type: 'warning'})
    await request.delete('/qa/history')
    history.value = []
    ElMessage.success('已清空')
  } catch { /* cancelled */
  }
}

const delKb = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该知识库条目？', '提示', {type: 'warning'})
    await request.delete(`/qa/kb/${id}`)
    ElMessage.success('已删除')
    loadKb()
    loadKbMgmt()
  } catch { /* cancelled */
  }
}

onMounted(() => {
  loadKb()
  loadHistory()
})
</script>

<style scoped>
.qa-chat {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px 16px 40px;
}

.qa-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #5d4037;
  margin: 0;
  padding-left: 12px;
  border-left: 4px solid #e07b5a;
}

.qa-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chat-history {
  max-height: 420px;
  overflow-y: auto;
  padding: 16px;
  margin-bottom: 20px;
  background: #fdf8f4;
  border-radius: 12px;
  border: 1px solid #f0ddd0;
}

.chat-empty {
  text-align: center;
  color: #a1887f;
  padding: 40px 0;
  font-size: 14px;
}

.chat-item {
  margin-bottom: 18px;
}

.chat-question {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.chat-answer {
  display: flex;
  justify-content: flex-start;
}

.chat-bubble {
  max-width: 78%;
  padding: 12px 16px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.6;
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.user-bubble {
  background: #f08a6b;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.ai-bubble {
  background: #fff;
  color: #4e342e;
  border: 1px solid #e8d5c4;
  border-bottom-left-radius: 4px;
}

.chat-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.answer-body {
  flex: 1;
}

.answer-text {
  margin: 0 0 8px;
  white-space: pre-wrap;
}

.answer-footer {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #a1887f;
}

.source-tag {
  padding: 1px 8px;
  border-radius: 10px;
  font-size: 11px;
}

.source-kb {
  background: #e8f5e9;
  color: #2e7d32;
}

.source-llm {
  background: #e3f2fd;
  color: #1565c0;
}

.answer-meta {
  color: #bcaaa4;
}

.rating-btns {
  display: flex;
  gap: 4px;
  margin-left: auto;
}

.rating-btns button {
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 14px;
  padding: 2px 6px;
  border-radius: 4px;
  color: #a1887f;
}

.rating-btns button:hover {
  background: #f0ddd0;
}

.rating-btns button.active {
  color: #e07b5a;
  background: #fef3ed;
}

.input-area {
  display: flex;
  gap: 10px;
  margin-bottom: 28px;
}

.question-input {
  flex: 1;
}

.ask-btn {
  background: #e07b5a;
  border-color: #e07b5a;
  min-width: 80px;
}

.ask-btn:hover {
  background: #c96a4d;
  border-color: #c96a4d;
}

.kb-section {
  background: #fff;
  border: 1px solid #f0ddd0;
  border-radius: 12px;
  padding: 16px;
}

.kb-hint {
  margin: 0 0 12px;
  font-size: 13px;
  color: #a1887f;
}

.kb-table {
  cursor: pointer;
}

.kb-table :deep(tbody tr:hover) {
  background: #fef3ed;
}

.kb-pagination {
  display: flex;
  justify-content: center;
  margin-top: 12px;
}
</style>
