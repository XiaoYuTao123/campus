<template>
  <div class="menu-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">食堂点餐</h2>
      <p class="page-subtitle">Campus Canteen</p>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="toolbar">
      <el-input
          v-model="keyword"
          placeholder="搜索菜品..."
          clearable
          class="search-input"
          @keyup.enter="fetchMenu"
      >
        <template #prefix>
          <el-icon>
            <Search/>
          </el-icon>
        </template>
      </el-input>
      <el-select
          v-model="category"
          placeholder="分类筛选"
          clearable
          class="cat-select"
          @change="fetchMenu"
      >
        <el-option
            v-for="c in categories"
            :key="c"
            :label="c"
            :value="c"
        />
      </el-select>
      <el-button type="primary" class="search-btn" @click="fetchMenu">
        <el-icon>
          <Search/>
        </el-icon>
        搜索
      </el-button>
      <el-button type="warning" class="ai-btn" @click="fetchRecommend">
        🤖 AI 智能推荐
      </el-button>
    </div>

    <!-- AI 推荐区域 -->
    <div v-if="recommended.length > 0" class="recommend-section">
      <div class="recommend-header">
        <span class="recommend-icon">✨</span>
        <span class="recommend-label">为你推荐</span>
        <span class="recommend-badge">AI 精选</span>
      </div>
      <div class="card-grid">
        <div
            v-for="item in recommended"
            :key="'rec-' + item.id"
            class="menu-card recommended-card"
            @click="showDetail(item)"
        >
          <div
              class="card-thumb"
              :style="{ background: getGradient(item.category) }"
          >
            <img v-if="item.image" :src="imgUrl(item.image)" class="thumb-img"/>
            <span v-else class="thumb-emoji">{{ getEmoji(item.category) }}</span>
            <span class="thumb-badge">推荐</span>
          </div>
          <div class="card-body">
            <h4 class="card-name">{{ item.name }}</h4>
            <div class="card-meta">
              <el-tag size="small" type="warning">{{ item.category }}</el-tag>
            </div>
            <div class="card-footer">
              <span class="card-price">&yen;{{ item.price }}</span>
              <span class="card-sales">已售 {{ item.salesCount || 0 }}</span>
            </div>
            <el-button
                size="small"
                type="warning"
                class="card-btn"
                @click.stop="quickOrder(item)"
            >
              下单
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 全部菜品 -->
    <div class="section-header">
      <h3>全部菜品</h3>
      <span class="section-total">共 {{ total }} 道</span>
    </div>
    <div class="card-grid">
      <div
          v-for="item in list"
          :key="item.id"
          class="menu-card"
          @click="showDetail(item)"
      >
        <div
            class="card-thumb"
            :style="{ background: getGradient(item.category) }"
        >
          <img v-if="item.image" :src="imgUrl(item.image)" class="thumb-img"/>
          <span v-else class="thumb-emoji">{{ getEmoji(item.category) }}</span>
        </div>
        <div class="card-body">
          <h4 class="card-name">{{ item.name }}</h4>
          <div class="card-meta">
            <el-tag size="small">{{ item.category }}</el-tag>
          </div>
          <div class="card-footer">
            <span class="card-price">&yen;{{ item.price }}</span>
            <span class="card-sales">已售 {{ item.salesCount || 0 }}</span>
          </div>
          <el-button
              size="small"
              type="primary"
              class="card-btn"
              @click.stop="quickOrder(item)"
          >
            下单
          </el-button>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && list.length === 0 && recommended.length === 0" description="暂无菜品"/>

    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination-wrap">
      <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="page"
          @current-change="fetchMenu"
      />
    </div>

    <!-- 下单 / 详情弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="currentItem.name || '菜品详情'"
        width="480px"
        class="order-dialog"
        destroy-on-close
    >
      <div class="dialog-content">
        <div
            class="dialog-thumb"
            :style="{ background: getGradient(currentItem.category) }"
        >
          <img v-if="currentItem.image" :src="imgUrl(currentItem.image)" class="dialog-img"/>
          <span v-else class="dialog-emoji">{{ getEmoji(currentItem.category) }}</span>
        </div>
        <div class="dialog-info">
          <div class="dialog-field">
            <span class="field-label">分类</span>
            <el-tag size="small">{{ currentItem.category }}</el-tag>
          </div>
          <div class="dialog-field">
            <span class="field-label">价格</span>
            <span class="field-value price-highlight">&yen;{{ currentItem.price }}</span>
          </div>
          <div class="dialog-field">
            <span class="field-label">描述</span>
            <span class="field-value">{{ currentItem.description || '暂无描述' }}</span>
          </div>
        </div>
        <div class="dialog-order">
          <div class="order-row">
            <span class="order-label">数量</span>
            <el-input-number
                v-model="quantity"
                :min="1"
                :max="10"
                size="small"
            />
          </div>
          <div class="order-row">
            <span class="order-label">备注</span>
            <el-input
                v-model="remark"
                placeholder="口味、忌口等..."
                maxlength="100"
                show-word-limit
            />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="placeOrder">确认下单</el-button>
      </template>
    </el-dialog>

    <!-- 支付确认弹窗 -->
    <el-dialog
        v-model="payDialogVisible"
        title="确认支付"
        width="360px"
        class="pay-dialog"
    >
      <div class="pay-content">
        <p class="pay-text">确定要支付该订单吗？</p>
        <p class="pay-order-id">订单号：{{ payingOrderId }}</p>
      </div>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>

    <!-- 我的订单 -->
    <div class="orders-section">
      <div class="section-header">
        <h3>我的订单</h3>
        <el-button size="small" text @click="loadOrders">刷新</el-button>
      </div>
      <el-table :data="orders" border class="orders-table" empty-text="暂无订单">
        <el-table-column prop="id" label="订单号" width="80"/>
        <el-table-column prop="itemName" label="菜品" min-width="120"/>
        <el-table-column prop="totalPrice" label="金额" width="100">
          <template #default="{ row }">
            <span class="order-price">&yen;{{ row.totalPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
                :type="row.status === 'paid' ? 'success' : 'warning'"
                size="small"
            >
              {{ row.status === 'paid' ? '已支付' : '待支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="100"/>
        <el-table-column prop="createTime" label="时间" width="170"/>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
                v-if="row.status !== 'paid'"
                size="small"
                type="success"
                @click="openPayDialog(row.id)"
            >
              支付
            </el-button>
            <el-button
                v-if="row.status === 'paid'"
                size="small"
                type="danger"
                style="margin-left:6px"
                @click="deleteOrder(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {ElMessage} from 'element-plus'
import {Search} from '@element-plus/icons-vue'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const userStore = useUserStore()

const imgBase = 'http://localhost:8081'
const imgUrl = (path) => path ? (path.startsWith('http') ? path : imgBase + path) : imgBase + '/images/default/default.png'

// ---- 分类数据 ----
const categories = ref([])
const loadCategories = async () => {
  try {
    const r = await request.get('/menu/categories');
    categories.value = r.data || []
  } catch {
  }
}

const emojiMap = {
  中式快餐: '🍖', 面食: '🍜', 甜品: '🍰', 饮品: '🧋',
  热菜: '🍖', 汤类: '🍲', 小吃: '🍢', 主食: '🍚', 素菜: '🥬',
}

const gradientMap = {
  中式快餐: 'linear-gradient(135deg, #fef0e6 0%, #fde2c4 50%, #f5cba0 100%)',
  面食: 'linear-gradient(135deg, #fff8e1 0%, #ffecb3 50%, #ffe082 100%)',
  甜品: 'linear-gradient(135deg, #fce4ec 0%, #f8bbd0 50%, #f48fb1 100%)',
  饮品: 'linear-gradient(135deg, #e0f2f1 0%, #b2dfdb 50%, #80cbc4 100%)',
  热菜: 'linear-gradient(135deg, #fef0e6 0%, #fde2c4 50%, #f5cba0 100%)',
  汤类: 'linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%)',
  小吃: 'linear-gradient(135deg, #fff8e1 0%, #ffecb3 50%, #ffe082 100%)',
  主食: 'linear-gradient(135deg, #fce4ec 0%, #f8bbd0 50%, #f48fb1 100%)',
  素菜: 'linear-gradient(135deg, #e0f2f1 0%, #b2dfdb 50%, #80cbc4 100%)',
}

const getEmoji = (cat) => emojiMap[cat] || '🍽️'
const getGradient = (cat) => gradientMap[cat] || 'linear-gradient(135deg, #f5f5f5 0%, #e0e0e0 50%, #cecece 100%)'

// ---- 菜品列表 ----
const keyword = ref('')
const category = ref('')
const page = ref(1)
const pageSize = 8
const total = ref(0)
const list = ref([])
const loading = ref(false)

const fetchMenu = async () => {
  loading.value = true
  try {
    const params = {page: page.value, size: pageSize}
    if (category.value) params.category = category.value
    if (keyword.value) params.keyword = keyword.value
    const r = await request.get('/menu/list', {params})
    if (r.data) {
      list.value = r.data.list || []
      total.value = r.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

// ---- AI 推荐 ----
const recommended = ref([])

const fetchRecommend = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后使用AI推荐')
    return
  }
  try {
    const r = await request.get('/menu/recommend')
    if (r.data) {
      recommended.value = Array.isArray(r.data) ? r.data : (r.data.list || [])
      ElMessage.success('AI 推荐加载完成')
    }
  } catch {
    // 已在拦截器中提示
  }
}

// ---- 下单 / 详情 ----
const dialogVisible = ref(false)
const currentItem = ref({})
const quantity = ref(1)
const remark = ref('')

const showDetail = (item) => {
  currentItem.value = item
  quantity.value = 1
  remark.value = ''
  dialogVisible.value = true
}

const quickOrder = (item) => {
  showDetail(item)
}

const placeOrder = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后下单')
    return
  }
  try {
    await request.post('/menu/order', {
      itemId: currentItem.value.id,
      quantity: quantity.value,
      remark: remark.value,
    })
    ElMessage.success('下单成功')
    dialogVisible.value = false
    loadOrders()
  } catch {
    // 已在拦截器中提示
  }
}

// ---- 我的订单 ----
const orders = ref([])

const loadOrders = async () => {
  try {
    const r = await request.get('/menu/orders', {params: {page: 1}})
    orders.value = r.data?.list || []
  } catch {
    // 已在拦截器中提示
  }
}

// ---- 支付 ----
const payDialogVisible = ref(false)
const payingOrderId = ref(null)

const openPayDialog = (orderId) => {
  payingOrderId.value = orderId
  payDialogVisible.value = true
}

const confirmPay = async () => {
  try {
    await request.post(`/menu/pay/${payingOrderId.value}`)
    ElMessage.success('支付成功')
    payDialogVisible.value = false
    loadOrders()
  } catch {
    // 已在拦截器中提示
  }
}

const deleteOrder = async (id) => {
  try {
    await request.delete(`/menu/order/${id}`)
    ElMessage.success('订单已删除')
    loadOrders()
  } catch {
  }
}

// ---- 初始化 ----
onMounted(() => {
  loadCategories()
  fetchMenu()
  loadOrders()
})
</script>

<style scoped>
/* 页面容器 */
.menu-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}

/* 页面标题 */
.page-header {
  margin-bottom: 24px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #4a3728;
}

.page-subtitle {
  margin: 4px 0 0;
  font-size: 13px;
  color: #b0a090;
  letter-spacing: 2px;
  text-transform: uppercase;
}

/* 工具栏 */
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.search-input {
  width: 240px;
}

.cat-select {
  width: 140px;
}

.search-btn {
  background: #c49a4c;
  border-color: #c49a4c;
}

.search-btn:hover {
  background: #b0883e;
  border-color: #b0883e;
}

.ai-btn {
  margin-left: auto;
  font-weight: 600;
  padding: 8px 20px;
  font-size: 14px;
  background: linear-gradient(135deg, #e08070, #d46a5a);
  border-color: transparent;
  box-shadow: 0 2px 8px rgba(224, 128, 112, 0.3);
}

.ai-btn:hover {
  background: linear-gradient(135deg, #d46a5a, #c85a4a);
  border-color: transparent;
}

/* 推荐区域 */
.recommend-section {
  margin-bottom: 32px;
  padding: 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fff9f0, #fff3e0);
  border: 1px solid #fde0c0;
}

.recommend-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.recommend-icon {
  font-size: 20px;
}

.recommend-label {
  font-size: 18px;
  font-weight: 700;
  color: #b87333;
}

.recommend-badge {
  font-size: 12px;
  background: linear-gradient(135deg, #e08070, #d46a5a);
  color: #fff;
  padding: 2px 10px;
  border-radius: 10px;
  font-weight: 600;
}

/* 区块标题 */
.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #4a3728;
}

.section-total {
  font-size: 13px;
  color: #a09080;
}

/* 卡片网格 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

@media (max-width: 1100px) {
  .card-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 800px) {
  .card-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 500px) {
  .card-grid {
    grid-template-columns: 1fr;
  }
}

/* 菜单卡片 */
.menu-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  border: 1px solid #f0ebe0;
}

.menu-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}

.menu-card.recommended-card {
  border-color: #f5cba0;
  box-shadow: 0 2px 10px rgba(224, 128, 112, 0.12);
}

/* 卡片缩略图 */
.card-thumb {
  width: 100%;
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.thumb-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb-emoji {
  font-size: 48px;
  line-height: 1;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.thumb-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 11px;
  background: #e08070;
  color: #fff;
  padding: 2px 8px;
  border-radius: 8px;
  font-weight: 600;
}

/* 卡片内容 */
.card-body {
  padding: 12px 14px 14px;
}

.card-name {
  margin: 0 0 8px;
  font-size: 15px;
  font-weight: 600;
  color: #4a3728;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-meta {
  margin-bottom: 10px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.card-price {
  font-size: 20px;
  font-weight: 700;
  color: #e08070;
}

.card-sales {
  font-size: 12px;
  color: #b0a090;
}

.card-btn {
  width: 100%;
}

/* 分页 */
.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

/* 下单弹窗 */
.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-thumb {
  width: 100%;
  height: 120px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dialog-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
}

.dialog-emoji {
  font-size: 52px;
  line-height: 1;
}

.dialog-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.dialog-field {
  display: flex;
  align-items: center;
  gap: 12px;
}

.field-label {
  width: 48px;
  font-size: 13px;
  color: #a09080;
  flex-shrink: 0;
}

.field-value {
  font-size: 14px;
  color: #5a4a38;
}

.price-highlight {
  font-size: 18px;
  font-weight: 700;
  color: #e08070;
}

.dialog-order {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0ebe0;
}

.order-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.order-label {
  width: 48px;
  font-size: 13px;
  color: #a09080;
  flex-shrink: 0;
}

.order-row .el-input {
  flex: 1;
}

/* 支付弹窗 */
.pay-content {
  text-align: center;
  padding: 12px 0;
}

.pay-text {
  font-size: 15px;
  color: #4a3728;
  margin: 0 0 8px;
}

.pay-order-id {
  font-size: 13px;
  color: #a09080;
  margin: 0;
  font-family: 'Courier New', monospace;
}

/* 订单区域 */
.orders-section {
  margin-top: 40px;
}

.orders-table {
  border-radius: 8px;
  overflow: hidden;
}

.order-price {
  font-weight: 600;
  color: #e08070;
}
</style>
