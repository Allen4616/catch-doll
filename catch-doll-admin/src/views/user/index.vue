<template>
  <div class="user-page">
    <section class="page-banner">
      <div>
        <p>用户运营</p>
        <h2>用户管理</h2>
        <span>快速检索买家、商家和管理员账号，维护联系方式与账号状态。</span>
      </div>
      <div class="banner-count">
        <strong>{{ tableData.length }}</strong>
        <span>本页用户</span>
      </div>
    </section>

    <el-card class="filter-card" shadow="never">
      <div class="toolbar">
        <el-input
          v-model="searchParams.keyword"
          clearable
          placeholder="搜索用户名/昵称/手机号"
          style="width: 260px"
          @change="handleSearch"
        />
        <el-select v-model="searchParams.userType" clearable placeholder="用户类型" style="width: 140px" @change="handleSearch">
          <el-option label="买家" :value="1" />
          <el-option label="商家" :value="2" />
          <el-option label="管理员" :value="3" />
        </el-select>
        <el-select v-model="searchParams.status" clearable placeholder="状态" style="width: 120px" @change="handleSearch">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="用户信息" min-width="220">
        <template #default="{ row }">
          <div class="user-cell">
            <div class="user-avatar">{{ (row.nickname || row.username || '用').slice(0, 1) }}</div>
            <div>
              <div class="user-name">{{ row.nickname || row.username || '-' }}</div>
              <div class="user-account">{{ row.username || '-' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column label="用户类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getUserTypeTag(row.userType)">
            {{ getUserTypeText(row.userType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="180" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
      </el-table>
    </el-card>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="编辑用户" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="用户类型">
          <el-select v-model="form.userType">
            <el-option label="买家" :value="1" />
            <el-option label="商家" :value="2" />
            <el-option label="管理员" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { getUserList, updateUser, updateUserStatus } from '@/api/user'

const tableData = ref([])
const dialogVisible = ref(false)
const searchParams = reactive({
  keyword: '',
  userType: null,
  status: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})
const form = reactive({
  id: '',
  nickname: '',
  phone: '',
  email: '',
  userType: 1
})

const getUserTypeText = (type) => {
  const map = {
    1: '买家',
    2: '商家',
    3: '管理员'
  }
  return map[type] || '未知'
}

const getUserTypeTag = (type) => {
  const map = {
    1: 'info',
    2: 'warning',
    3: 'danger'
  }
  return map[type] || 'info'
}

const loadData = async () => {
  const res = await getUserList({
    page: pagination.page,
    size: pagination.size,
    ...searchParams
  })

  tableData.value = res.data?.records || []
  pagination.total = res.data?.total || 0
}

const handleSearch = () => {
  pagination.page = 1
  loadData().catch(() => {})
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    nickname: row.nickname,
    phone: row.phone,
    email: row.email,
    userType: row.userType
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await updateUser({ ...form })
  ElMessage.success('用户信息已更新')
  dialogVisible.value = false
  loadData()
}

const handleStatusChange = async (row) => {
  await updateUserStatus({ id: row.id, status: row.status })
  ElMessage.success(row.status === 1 ? '用户已启用' : '用户已禁用')
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.user-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 22px 24px;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.page-banner p {
  margin-bottom: 8px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.page-banner h2 {
  margin: 0 0 8px;
  color: var(--cd-title);
  font-size: 24px;
}

.page-banner span {
  color: var(--cd-muted);
}

.banner-count {
  min-width: 120px;
  padding: 14px 18px;
  text-align: center;
  background: var(--cd-primary-soft);
  border: 1px solid #ffd7c2;
  border-radius: var(--cd-radius);
}

.banner-count strong {
  display: block;
  color: var(--cd-primary);
  font-size: 28px;
}

.filter-card,
.table-card {
  border: 0;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  color: #fff;
  font-weight: 700;
  background: var(--cd-primary);
  border-radius: 50%;
}

.user-name {
  color: var(--cd-title);
  font-weight: 600;
}

.user-account {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
