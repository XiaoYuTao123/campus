<template>
  <div class="trade-page">
    <h2 class="page-title">二手交易</h2>
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 全部商品 -->
      <el-tab-pane label="全部商品" name="all">
        <div class="toolbar">
          <div class="search-group">
            <el-input v-model="keyword" placeholder="搜索商品..." clearable class="search-input"
                      @keyup.enter="fetchItems"/>
            <el-select v-model="cat" placeholder="全部分类" clearable class="cat-select" @change="fetchItems">
              <el-option v-for="c in cats" :key="c" :label="c" :value="c"/>
            </el-select>
            <el-button type="primary" @click="fetchItems">查询</el-button>
          </div>
          <el-button type="success" @click="openPublish">发布商品</el-button>
        </div>
        <div v-if="list.length" class="card-grid">
          <div class="trade-card" v-for="(item, idx) in list" :key="item.id">
            <div class="card-thumb" :class="thumbClass(idx)">
              <img v-if="item.images" :src="imgUrl(item.images.split(',')[0].trim())" class="trade-thumb-img"/>
              <span v-else class="thumb-char">{{ item.title ? item.title.charAt(0) : '?' }}</span>
            </div>
            <div class="card-body">
              <div class="card-header">
                <h4 class="card-title" :title="item.title">{{ item.title }}</h4>
                <span v-if="isMine(item.sellerId)" class="mine-badge">我的</span>
              </div>
              <p class="card-seller">{{ item.sellerName || '匿名用户' }}</p>
              <p class="meta-text">{{ item.category }} &middot; {{ item.viewCount || 0 }} 次浏览</p>
              <p class="price-text">&yen;{{ item.price }}</p>
            </div>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="detail(item)">查看</el-button>
              <el-button v-if="!isMine(item.sellerId)" size="small" type="success" :loading="buying === item.id"
                         @click="buy(item)">购买
              </el-button>
              <el-button size="small" :type="isFaved(item.id) ? 'warning' : 'default'" @click="toggleFav(item)">
                {{ isFaved(item.id) ? '取消收藏' : '收藏' }}
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无商品，去发布第一个吧"/>
        <div v-if="total > size" class="pagination-wrap">
          <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                         v-model:current-page="page" @current-change="fetchItems"/>
        </div>
      </el-tab-pane>

      <!-- 我的发布 -->
      <el-tab-pane label="我的发布" name="sales">
        <div v-if="salesList.length" class="card-grid">
          <div class="trade-card" v-for="(item, idx) in salesList" :key="item.id">
            <div class="card-thumb" :class="thumbClass(idx)">
              <img v-if="item.images" :src="imgUrl(item.images.split(',')[0].trim())" class="trade-thumb-img"/>
              <span v-else class="thumb-char">{{ item.title ? item.title.charAt(0) : '?' }}</span>
            </div>
            <div class="card-body">
              <div class="card-header">
                <h4 class="card-title" :title="item.title">{{ item.title }}</h4>
                <el-tag :type="item.status === 'selling' ? 'success' : 'info'" size="small">
                  {{ item.status === 'selling' ? '在售' : '已售出' }}
                </el-tag>
              </div>
              <p class="meta-text">{{ item.category }} &middot; {{ item.viewCount || 0 }} 次浏览</p>
              <p class="price-text">&yen;{{ item.price }}</p>
              <p v-if="item.status === 'sold' && item.orderStatus" class="order-status">
                订单状态：<span :class="'os-' + item.orderStatus">{{ statusLabel(item.orderStatus) }}</span>
              </p>
            </div>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="detail(item)">查看</el-button>
              <el-button v-if="item.status === 'selling'" size="small" type="primary" @click="openEdit(item)">编辑
              </el-button>
              <el-button v-if="item.status === 'sold' && item.orderStatus === 'pending'" size="small" type="warning"
                         :loading="shipping === item.orderId" @click="ship(item.orderId)">发货
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无发布的商品"/>
        <div v-if="salesTotal > size" class="pagination-wrap">
          <el-pagination background layout="prev, pager, next" :total="salesTotal" :page-size="size"
                         v-model:current-page="salesPage" @current-change="fetchSales"/>
        </div>
      </el-tab-pane>

      <!-- 我的收藏 -->
      <el-tab-pane label="我的收藏" name="favorites">
        <div v-if="favList.length" class="card-grid">
          <div class="trade-card" v-for="(item, idx) in favList" :key="item.id">
            <div class="card-thumb" :class="thumbClass(idx)">
              <img v-if="item.images" :src="imgUrl(item.images.split(',')[0].trim())" class="trade-thumb-img"/>
              <span v-else class="thumb-char">{{ item.title ? item.title.charAt(0) : '?' }}</span>
            </div>
            <div class="card-body">
              <div class="card-header">
                <h4 class="card-title" :title="item.title">{{ item.title }}</h4>
                <span v-if="isMine(item.sellerId)" class="mine-badge">我的</span>
              </div>
              <p class="card-seller">{{ item.sellerName || '匿名用户' }}</p>
              <p class="meta-text">{{ item.category }} &middot; {{ item.viewCount || 0 }} 次浏览</p>
              <p class="price-text">&yen;{{ item.price }}</p>
            </div>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="detail(item)">查看</el-button>
              <el-button v-if="!isMine(item.sellerId)" size="small" type="success" :loading="buying === item.id"
                         @click="buy(item)">购买
              </el-button>
              <el-button size="small" type="warning" @click="toggleFav(item)">取消收藏</el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无收藏，去逛逛吧"/>
      </el-tab-pane>

      <!-- 我买到的 -->
      <el-tab-pane label="我买到的" name="orders">
        <el-table v-if="ordersList.length" :data="ordersList" stripe class="orders-table">
          <el-table-column prop="itemTitle" label="商品" min-width="160" show-overflow-tooltip/>
          <el-table-column label="金额" width="110">
            <template #default="{ row }"><span class="price-text-sm">&yen;{{ row.totalPrice }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="orderTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="下单时间" width="170">
            <template #default="{ row }">{{ row.createTime || '--' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button v-if="row.status === 'shipped'" size="small" type="success" :loading="confirming === row.id"
                         @click="confirmOrder(row.id)">确认收货
              </el-button>
              <span v-else class="no-action">--</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无购买记录"/>
        <div v-if="ordersTotal > size" class="pagination-wrap">
          <el-pagination background layout="prev, pager, next" :total="ordersTotal" :page-size="size"
                         v-model:current-page="ordersPage" @current-change="fetchOrders"/>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 商品详情弹窗 -->
    <el-dialog v-model="dlg" :title="cur.title" width="480px" class="detail-dialog">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="卖家">{{ cur.sellerName || '匿名用户' }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ cur.category }}</el-descriptions-item>
        <el-descriptions-item label="价格"><span class="price-text">&yen;{{ cur.price }}</span></el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="cur.status === 'selling' ? 'success' : 'info'" size="small">
            {{ cur.status === 'selling' ? '在售' : '已售出' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="浏览">{{ cur.viewCount || 0 }} 次</el-descriptions-item>
        <el-descriptions-item label="描述">{{ cur.description || '暂无描述' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="dlg = false">关闭</el-button>
        <el-button v-if="cur.status === 'selling' && !isMine(cur.sellerId)" type="primary" :loading="buying === cur.id"
                   @click="buy(cur); dlg = false">确认购买
        </el-button>
      </template>
    </el-dialog>

    <!-- 发布商品弹窗 -->
    <el-dialog title="发布商品" v-model="showPub" width="480px" class="publish-dialog">
      <el-form :model="pub" label-width="70px">
        <el-form-item label="标题">
          <el-input v-model="pub.title" placeholder="请输入商品标题" maxlength="60" show-word-limit/>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="pub.category" class="form-full-width">
            <el-option v-for="c in cats" :key="c" :label="c" :value="c"/>
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="pub.price" :min="1" :max="999999" class="form-full-width"/>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'trade', oldUrl: pub.images || '' }" :show-file-list="false"
                     :on-success="handleImageSuccess" :before-upload="beforeUpload">
            <img v-if="pub.images" :src="imgUrl(pub.images)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="pub.description" type="textarea" :rows="3" placeholder="描述一下商品成色、使用情况等"
                    maxlength="500" show-word-limit/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPub = false">取消</el-button>
        <el-button type="primary" :loading="publishing" @click="publish">确认发布</el-button>
      </template>
    </el-dialog>

    <!-- 编辑商品弹窗 -->
    <el-dialog v-model="editDlg" title="编辑商品" width="480px" class="publish-dialog">
      <el-form :model="editForm" label-width="70px">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" placeholder="请输入商品标题" maxlength="60" show-word-limit/>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editForm.category" class="form-full-width">
            <el-option v-for="c in cats" :key="c" :label="c" :value="c"/>
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="editForm.price" :min="1" :max="999999" class="form-full-width"/>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload class="img-uploader" :action="uploadUrl" :headers="uploadHeaders"
                     name="file" :data="{ category: 'trade', oldUrl: editForm.images || '' }" :show-file-list="false"
                     :on-success="handleEditImageSuccess" :before-upload="beforeUpload">
            <img v-if="editForm.images" :src="imgUrl(editForm.images)" class="upload-thumb"/>
            <el-icon v-else class="upload-icon">
              <Plus/>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="成色">
          <el-select v-model="editForm.itemCondition" class="form-full-width">
            <el-option label="全新" value="全新"/>
            <el-option label="几乎全新" value="几乎全新"/>
            <el-option label="轻微使用" value="轻微使用"/>
            <el-option label="明显使用" value="明显使用"/>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" placeholder="描述一下商品成色、使用情况等"
                    maxlength="500" show-word-limit/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDlg = false">取消</el-button>
        <el-button type="primary" :loading="editSaving" @click="saveEdit">保存修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, reactive, computed} from 'vue'
import {ElMessage} from 'element-plus'
import {Plus} from '@element-plus/icons-vue'
import request from '@/api/request'
import {useUserStore} from '@/store/userStore'

const userStore = useUserStore()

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
  if (url) pub.images = url
}
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return false
  }
  return true
}

const cats = ref([])
const loadCategories = async () => {
  try {
    const r = await request.get('/trade/categories');
    cats.value = r.data || []
  } catch {
  }
}
const size = ref(9)
const thumbColors = ['c1', 'c2', 'c3']
const activeTab = ref('all')

// ---- 全部商品 ----
const keyword = ref('')
const cat = ref('')
const page = ref(1)
const total = ref(0)
const list = ref([])

// ---- 我的发布 ----
const salesPage = ref(1)
const salesTotal = ref(0)
const salesList = ref([])

// ---- 我的收藏 ----
const favList = ref([])
const favIds = ref(new Set())

// ---- 我买到的 ----
const ordersPage = ref(1)
const ordersTotal = ref(0)
const ordersList = ref([])

// ---- 加载状态 ----
const buying = ref(null)
const shipping = ref(null)
const confirming = ref(null)
const publishing = ref(false)

// ---- 编辑 ----
const editDlg = ref(false), editId = ref(null)
const editForm = reactive({title: '', description: '', category: '', price: 0, images: '', itemCondition: ''})
const editSaving = ref(false)

// ---- 弹窗 ----
const dlg = ref(false)
const cur = ref({})
const showPub = ref(false)
const pub = reactive({title: '', category: '数码', price: 1, images: '', description: ''})

// 工具函数
function thumbClass(idx) {
  return thumbColors[idx % thumbColors.length]
}

function isMine(sellerId) {
  return userStore.user && userStore.user.id === sellerId
}

function statusLabel(s) {
  const m = {pending: '待发货', shipped: '已发货', completed: '已完成'};
  return m[s] || s
}

function orderTagType(s) {
  const m = {pending: 'warning', shipped: 'primary', completed: 'success'};
  return m[s] || 'info'
}

function isFaved(id) {
  return favIds.value.has(id)
}

function detail(item) {
  cur.value = item;
  dlg.value = true
}

function ensureAuth() {
  if (!userStore.token) {
    ElMessage.warning('请先登录后再操作');
    return false
  }
  return true
}

// 全部商品
async function fetchItems() {
  try {
    const r = await request.get('/trade/items', {
      params: {
        page: page.value, size: size.value,
        category: cat.value || undefined, keyword: keyword.value || undefined
      }
    })
    if (r.data) {
      list.value = r.data.list || [];
      total.value = r.data.total || 0
    }
  } catch {
  }
}

async function buy(item) {
  if (!ensureAuth()) return
  if (buying.value) return
  buying.value = item.id
  try {
    await request.post(`/trade/order/${item.id}`, {remark: ''})
    ElMessage.success('购买成功，请等待卖家发货')
    fetchItems();
    fetchFavorites()
  } catch {
  } finally {
    buying.value = null
  }
}

async function toggleFav(item) {
  if (!ensureAuth()) return
  try {
    if (isFaved(item.id)) {
      await request.delete(`/trade/favorite/${item.id}`)
      ElMessage.success('已取消收藏')
      favList.value = favList.value.filter(i => i.id !== item.id)
      const s = new Set(favIds.value);
      s.delete(item.id);
      favIds.value = s
    } else {
      await request.post(`/trade/favorite/${item.id}`)
      ElMessage.success('已收藏')
      const s = new Set(favIds.value);
      s.add(item.id);
      favIds.value = s
    }
  } catch {
  }
}

// 我的发布
async function fetchSales() {
  if (!ensureAuth()) return
  try {
    const r = await request.get('/trade/sales', {params: {page: salesPage.value, size: size.value}})
    if (r.data) {
      salesList.value = r.data.list || [];
      salesTotal.value = r.data.total || 0
    }
  } catch {
  }
}

async function ship(orderId) {
  if (!ensureAuth()) return
  shipping.value = orderId
  try {
    await request.post(`/trade/ship/${orderId}`)
    ElMessage.success('已确认发货')
    fetchSales()
  } catch {
  } finally {
    shipping.value = null
  }
}

// 我的收藏
async function fetchFavorites() {
  if (!ensureAuth()) return
  try {
    const r = await request.get('/trade/favorites')
    const items = Array.isArray(r.data) ? r.data : []
    favList.value = items
    favIds.value = new Set(items.map(i => i.id))
  } catch {
    favList.value = [];
    favIds.value = new Set()
  }
}

// 我买到的
async function fetchOrders() {
  if (!ensureAuth()) return
  try {
    const r = await request.get('/trade/orders', {params: {page: ordersPage.value, size: size.value}})
    if (r.data) {
      ordersList.value = r.data.list || [];
      ordersTotal.value = r.data.total || 0
    }
  } catch {
  }
}

async function confirmOrder(orderId) {
  if (!ensureAuth()) return
  confirming.value = orderId
  try {
    await request.post(`/trade/confirm/${orderId}`)
    ElMessage.success('已确认收货，交易完成')
    fetchOrders()
  } catch {
  } finally {
    confirming.value = null
  }
}

// 发布
function openPublish() {
  if (!ensureAuth()) return
  Object.assign(pub, {title: '', category: '数码', price: 1, images: '', description: ''})
  showPub.value = true
}

async function publish() {
  if (!pub.title.trim()) {
    ElMessage.warning('请输入商品标题');
    return
  }
  publishing.value = true
  try {
    await request.post('/trade/item', {
      title: pub.title,
      category: pub.category,
      price: pub.price,
      images: pub.images,
      description: pub.description
    })
    ElMessage.success('发布成功')
    showPub.value = false
    fetchItems()
  } catch {
  } finally {
    publishing.value = false
  }
}

// 编辑
const handleEditImageSuccess = (res) => {
  let d = res
  if (typeof res === 'string') {
    try {
      d = JSON.parse(res)
    } catch (e) {
      d = {}
    }
  }
  const url = d?.data?.url || d?.url || ''
  if (url) editForm.images = url
}

function openEdit(item) {
  editId.value = item.id
  Object.assign(editForm, {
    title: item.title || '',
    description: item.description || '',
    category: item.category || '',
    price: item.price || 0,
    images: item.images || '',
    itemCondition: item.itemCondition || ''
  })
  editDlg.value = true
}

async function saveEdit() {
  if (!editForm.title.trim()) {
    ElMessage.warning('请输入商品标题');
    return
  }
  editSaving.value = true
  try {
    await request.put(`/trade/item/${editId.value}`, {
      title: editForm.title,
      description: editForm.description,
      category: editForm.category,
      price: editForm.price,
      images: editForm.images,
      itemCondition: editForm.itemCondition
    })
    ElMessage.success('商品已更新')
    editDlg.value = false
    fetchSales()
  } catch {
  } finally {
    editSaving.value = false
  }
}

// Tab 切换
async function handleTabChange(name) {
  switch (name) {
    case 'all':
      fetchItems();
      break
    case 'sales':
      fetchSales();
      break
    case 'favorites':
      fetchFavorites();
      break
    case 'orders':
      fetchOrders();
      break
  }
}

// 初始化
onMounted(() => {
  loadCategories()
  fetchItems()
  if (userStore.token) fetchFavorites()
})
</script>

<style scoped>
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
  flex-wrap: wrap;
}

.search-input {
  width: 200px;
}

.cat-select {
  width: 130px;
}

/* ---- 商品卡片 ---- */
.trade-card {
  background: var(--cream-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: box-shadow 0.25s ease, transform 0.2s ease;
}

.trade-card:hover {
  box-shadow: var(--shadow-warm);
  transform: translateY(-2px);
}

.card-thumb {
  height: 130px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 52px;
  font-family: var(--font-heading);
  color: #fff;
  user-select: none;
  position: relative;
  overflow: hidden;
}

.trade-thumb-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  inset: 0;
}

.thumb-char {
  font-size: 52px;
  font-family: var(--font-heading);
  color: #fff;
}

.card-thumb.c1 {
  background: linear-gradient(135deg, var(--coral), var(--coral-light));
}

.card-thumb.c2 {
  background: linear-gradient(135deg, var(--el-color-primary), var(--el-color-primary-light-3));
}

.card-thumb.c3 {
  background: linear-gradient(135deg, var(--gold), var(--gold-light));
}

.card-body {
  padding: 14px 16px 8px;
  flex: 1;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.card-title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--el-text-color-primary);
  flex: 1;
  min-width: 0;
}

.mine-badge {
  display: inline-block;
  padding: 2px 7px;
  font-size: 11px;
  color: #fff;
  background: var(--coral);
  border-radius: 4px;
  font-weight: 500;
  flex-shrink: 0;
  line-height: 1.5;
}

.card-seller {
  margin: 0 0 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.order-status {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--el-text-color-regular);
}

.os-pending {
  color: var(--el-color-warning);
  font-weight: 500;
}

.os-shipped {
  color: var(--el-color-primary);
  font-weight: 500;
}

.os-completed {
  color: var(--el-color-success);
  font-weight: 500;
}

.card-actions {
  padding: 0 16px 14px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* ---- 表格 ---- */
.orders-table {
  width: 100%;
}

.price-text-sm {
  color: var(--coral);
  font-size: 15px;
  font-weight: 600;
}

.no-action {
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}

/* ---- 分页 & 弹窗 ---- */
.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.form-full-width {
  width: 100%;
}

:deep(.detail-dialog .el-descriptions__label) {
  width: 60px;
}

/* ---- 空状态 ---- */
.trade-page :deep(.el-empty) {
  padding: 48px 0;
}

.trade-page :deep(.el-empty__description) {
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

  .search-input, .cat-select {
    width: 100%;
  }

  .card-actions {
    justify-content: flex-start;
  }
}
</style>
