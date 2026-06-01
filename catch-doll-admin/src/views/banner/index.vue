<template>
  <div class="content-page">
    <section class="page-banner">
      <div>
        <p>内容运营</p>
        <h2>首页轮播图</h2>
        <span>维护移动端首屏图片、跳转类型和展示顺序。</span>
      </div>
      <el-button type="primary" @click="handleAdd">新增轮播图</el-button>
    </section>

    <el-card class="impact-card" shadow="never">
      <template #header>
        <div class="impact-title">影响范围</div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影响位置">小程序首页轮播、活动入口、商品跳转入口</el-descriptions-item>
        <el-descriptions-item label="影响用户">全部访问首页的用户</el-descriptions-item>
        <el-descriptions-item label="生效规则">启用后立即进入首页轮播，排序越小越靠前</el-descriptions-item>
        <el-descriptions-item label="缓存提示">图片资源可能受 CDN 或小程序缓存影响，重新进入首页后刷新</el-descriptions-item>
        <el-descriptions-item label="风险提示">错误跳转会把用户带到无效商品、分类或外链地址</el-descriptions-item>
        <el-descriptions-item label="审计信息">最后修改和生效时间无接口数据时显示“暂无记录”</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="轮播内容" min-width="260">
          <template #default="{ row }">
            <div class="banner-cell">
              <el-image v-if="row.imageUrl" :src="row.imageUrl" class="banner-image" fit="cover" />
              <div v-else class="banner-placeholder">图</div>
              <div>
                <div class="content-title">{{ row.title || '-' }}</div>
                <div class="content-meta">{{ row.linkUrl || '无跳转地址' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="前台位置" min-width="220">
          <template #default="{ row }">
            <div class="impact-copy">小程序首页轮播第 {{ row.sort ?? '-' }} 位 / {{ getLinkTypeText(row.linkType) }}跳转入口</div>
          </template>
        </el-table-column>
        <el-table-column label="链接类型" width="120">
          <template #default="{ row }">
            {{ getLinkTypeText(row.linkType) }}
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="发布状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后修改" min-width="190">
          <template #default="{ row }">
            <div>{{ auditText(row) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑轮播图' : '新增轮播图'" width="560px">
      <el-alert
        class="form-impact"
        type="warning"
        :closable="false"
        title="该轮播启用后会影响小程序首页首屏展示和跳转入口；保存前请确认图片比例、排序和跳转地址。"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="图片地址" prop="imageUrl">
          <el-input v-model="form.imageUrl" placeholder="请输入图片 URL" />
        </el-form-item>
        <el-form-item label="链接类型">
          <el-select v-model="form.linkType">
            <el-option label="无" :value="4" />
            <el-option label="商品" :value="1" />
            <el-option label="分类" :value="2" />
            <el-option label="外链" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="链接地址">
          <el-input v-model="form.linkUrl" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="已发布" inactive-text="已停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addBanner, deleteBanner, getBannerList, updateBanner } from '@/api/banner'
import { useCrudDialog } from '@/composables/useCrudDialog'

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请输入图片地址', trigger: 'blur' }]
}

const getLinkTypeText = (type) => {
  const map = {
    1: '商品',
    2: '分类',
    3: '外链',
    4: '无'
  }
  return map[type] || '未知'
}

const {
  tableData,
  dialogVisible,
  isEdit,
  formRef,
  form,
  loadData,
  handleAdd,
  handleEdit,
  handleSubmit
} = useCrudDialog({
  createDefaultForm: () => ({
    id: '',
    title: '',
    imageUrl: '',
    linkType: 4,
    linkUrl: '',
    sort: 0,
    status: 1
  }),
  loadList: getBannerList,
  createItem: addBanner,
  updateItem: updateBanner,
  deleteItem: deleteBanner,
  deleteLabel: '轮播图',
  getDeleteName: row => row.title
})

const auditText = (row) => {
  const operator = row.updateBy || row.updatedBy || row.createBy || row.publisher
  const time = row.updateTime || row.updatedTime || row.createTime || row.effectiveTime
  if (!operator && !time) return '暂无记录'
  return `${operator || '暂无记录'} / ${time || '暂无记录'}`
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(
    `删除后首页轮播将移除该图片和跳转“${row.title || '未命名轮播'}”，活动入口或商品跳转入口会同步失效。确认删除吗？`,
    '删除轮播影响确认',
    { type: 'warning' }
  )
  await deleteBanner(row.id)
  ElMessage.success('删除成功')
  await loadData()
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.content-page {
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

.page-banner span,
.content-meta,
.impact-copy {
  color: var(--cd-muted);
}

.impact-card,
.table-card {
  border: 0;
}

.impact-title {
  color: var(--cd-title);
  font-weight: 700;
}

.form-impact {
  margin-bottom: 16px;
}

.banner-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.banner-image,
.banner-placeholder {
  flex: 0 0 96px;
  width: 96px;
  height: 54px;
  border-radius: var(--cd-radius);
}

.banner-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--cd-muted);
  background: #f3f4f6;
}

.content-title {
  color: var(--cd-title);
  font-weight: 600;
}

.content-meta {
  max-width: 360px;
  margin-top: 6px;
  overflow: hidden;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
