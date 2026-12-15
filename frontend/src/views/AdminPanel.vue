<template>
  <div><h2>系统管理</h2>
    <el-tabs v-model="tab">
      <el-tab-pane label="用户管理" name="users">
        <el-table :data="users" border>
          <el-table-column prop="account" label="账号" width="120"/>
          <el-table-column prop="nickname" label="昵称" width="120"/>
          <el-table-column prop="role" label="角色" width="100"/>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{row}">
              <el-tag :type="row.status===1?'success':'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{row}">
              <el-button size="small" :type="row.status===1?'danger':'success'" @click="toggle(row.id)">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="userTotal > 10" style="display:flex;justify-content:center;margin-top:12px">
          <el-pagination :total="userTotal" :page-size="10" v-model:current-page="userPage" layout="prev, pager, next"
                         @current-change="loadUsers"/>
        </div>
      </el-tab-pane>
      <el-tab-pane label="内容审核" name="review">
        <el-table :data="reviews" border>
          <el-table-column prop="content" label="评价内容"/>
          <el-table-column prop="rating" label="评分" width="80"/>
          <el-table-column prop="status" label="状态" width="100"/>
          <el-table-column label="操作" width="180">
            <template #default="{row}">
              <el-button v-if="row.status==='pending'" size="small" type="success" @click="approve(row.id)">通过
              </el-button>
              <el-button v-if="row.status==='pending'" size="small" type="danger" @click="reject(row.id)">拒绝
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="公告管理" name="ann">
        <el-button type="success" @click="showAnn=true" style="margin-bottom:12px">发布公告</el-button>
        <el-table :data="anns" border>
          <el-table-column prop="title" label="标题"/>
          <el-table-column prop="priority" label="优先级" width="80"/>
          <el-table-column label="操作" width="120">
            <template #default="{row}">
              <el-button size="small" type="danger" @click="delAnn(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    <el-dialog title="发布公告" v-model="showAnn" width="400px">
      <el-form :model="ann">
        <el-form-item label="标题">
          <el-input v-model="ann.title"/>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="ann.content" type="textarea"/>
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="ann.priority" :min="0" :max="10"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAnn=false">取消</el-button>
        <el-button type="primary" @click="pubAnn">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import {ref, onMounted, reactive} from 'vue';
import {ElMessage} from 'element-plus';
import request from '@/api/request'

const tab = ref('users'), users = ref([]), reviews = ref([]), anns = ref([]), showAnn = ref(false),
    ann = reactive({title: '', content: '', priority: 1}), userPage = ref(1), userTotal = ref(0)
const loadUsers = async () => {
  const r = await request.get('/admin/users', {params: {page: userPage.value}});
  users.value = r.data?.list || [];
  userTotal.value = r.data?.total || 0
}
const loadReviews = async () => {
  const r = await request.get('/admin/reviews');
  reviews.value = r.data?.list || []
}
const loadAnns = async () => {
  const r = await request.get('/admin/announcements');
  anns.value = r.data?.list || []
}
const toggle = async (id) => {
  await request.post(`/admin/user/${id}/toggle`);
  ElMessage.success('已切换');
  loadUsers()
}
const approve = async (id) => {
  await request.post(`/admin/review/${id}/approve`);
  ElMessage.success('审核通过');
  loadReviews()
}
const reject = async (id) => {
  await request.post(`/admin/review/${id}/reject`, {reason: '违规'});
  ElMessage.success('已拒绝');
  loadReviews()
}
const pubAnn = async () => {
  await request.post('/admin/announcement', ann);
  ElMessage.success('发布成功');
  showAnn.value = false;
  loadAnns()
}
const delAnn = async (id) => {
  await request.delete(`/admin/announcement/${id}`);
  ElMessage.success('已删除');
  loadAnns()
}
onMounted(() => {
  loadUsers();
  loadReviews();
  loadAnns()
})
</script>