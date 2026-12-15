<template>
  <main class="user-lab-page">
    <header class="page-header">
      <p>可在列表中编辑或删除已有用户。</p>
      <div>
        <h1>用户信息管理</h1>
        <p>通过 Vue 与 Axios 调用 Spring Boot 用户 CRUD 接口</p>
      </div>
      <el-button @click="loadUsers">刷新列表</el-button>
    </header>

    <section class="form-panel">
      <h2>{{ editingId === null ? '新增用户' : `修改用户 #${editingId}` }}</h2>
      <el-form :model="form" label-width="72px" @submit.prevent="saveUser">
        <el-form-item label="姓名">
          <el-input v-model.trim="form.name" maxlength="50" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model.trim="form.email" maxlength="100" placeholder="请输入邮箱" />
        </el-form-item>
        <div class="form-actions">
          <el-button type="primary" :loading="saving" @click="saveUser">
            {{ editingId === null ? '新增' : '保存修改' }}
          </el-button>
          <el-button @click="resetForm">清空</el-button>
        </div>
      </el-form>
    </section>

    <section class="table-panel">
      <div class="section-title">
        <h2>用户列表</h2>
        <span>共 {{ users.length }} 条</span>
      </div>
      <el-table v-loading="loading" :data="users" border empty-text="暂无用户">
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="name" label="姓名" min-width="160" />
        <el-table-column prop="email" label="邮箱" min-width="240" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="editUser(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const api = axios.create({
  baseURL: 'http://localhost:8080/api/users',
  timeout: 10000,
})

const users = ref([])
const editingId = ref(null)
const loading = ref(false)
const saving = ref(false)
const form = reactive({
  name: '',
  email: '',
})

const showError = (error) => {
  const status = error.response?.status
  const message = error.response?.data?.message
  ElMessage.error(message ? `${status}：${message}` : `请求失败：${status || '网络错误'}`)
}

const loadUsers = async () => {
  loading.value = true
  try {
    const response = await api.get('')
    users.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  editingId.value = null
  form.name = ''
  form.email = ''
}

const editUser = (user) => {
  editingId.value = user.id
  form.name = user.name || ''
  form.email = user.email || ''
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const saveUser = async () => {
  if (!form.name || !form.email) {
    ElMessage.warning('姓名和邮箱不能为空')
    return
  }
  saving.value = true
  try {
    if (editingId.value === null) {
      await api.post('', { name: form.name, email: form.email })
      ElMessage.success('新增成功')
    } else {
      await api.put(`/${editingId.value}`, { name: form.name, email: form.email })
      ElMessage.success('修改成功')
    }
    resetForm()
    await loadUsers()
  } catch (error) {
    showError(error)
  } finally {
    saving.value = false
  }
}

const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确认删除用户“${user.name}”吗？`, '删除确认', {
      type: 'warning',
    })
    await api.delete(`/${user.id}`)
    ElMessage.success('删除成功')
    if (editingId.value === user.id) resetForm()
    await loadUsers()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') showError(error)
  }
}

onMounted(loadUsers)
</script>

<style scoped>
.user-lab-page {
  max-width: 1040px;
  min-height: 100vh;
  margin: 0 auto;
  padding: 36px 24px 60px;
  color: #2f2a26;
  background: #f7f4ef;
}

.page-header,
.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-header {
  margin-bottom: 22px;
}

.page-header h1,
.form-panel h2,
.section-title h2 {
  margin: 0;
}

.page-header p,
.section-title span {
  margin: 6px 0 0;
  color: #847a70;
  font-size: 13px;
}

.form-panel,
.table-panel {
  margin-bottom: 22px;
  padding: 22px;
  background: #fff;
  border: 1px solid #ddd6ce;
  border-radius: 12px;
}

.form-panel h2 {
  margin-bottom: 18px;
  font-size: 18px;
}

.form-actions {
  padding-left: 72px;
}

.section-title {
  margin-bottom: 16px;
}

.section-title h2 {
  font-size: 18px;
}
</style>
