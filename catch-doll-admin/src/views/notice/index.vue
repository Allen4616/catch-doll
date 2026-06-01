<template>
  <div class="content-page">
    <section class="page-banner">
      <div>
        <p>内容运营</p>
        <h2>平台公告</h2>
        <span>管理上架公告，覆盖用户侧消息触达与首页提醒。</span>
      </div>
      <el-button type="primary" @click="handleAdd">新增公告</el-button>
    </section>

    <el-card class="impact-card" shadow="never">
      <template #header>
        <div class="impact-title">影响范围</div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影响位置">小程序首页公告模块、公告列表、消息中心系统通知</el-descriptions-item>
        <el-descriptions-item label="影响用户">全部用户</el-descriptions-item>
        <el-descriptions-item label="生效规则">启用后立即对用户可见，停用后前台不再展示</el-descriptions-item>
        <el-descriptions-item label="缓存提示">前台列表刷新后生效，用户可能需要重新进入首页</el-descriptions-item>
        <el-descriptions-item label="风险提示">删除或停用会让首页公告栏和公告入口不再展示该内容</el-descriptions-item>
        <el-descriptions-item label="审计信息">最后修改、发布时间无接口数据时显示“暂无记录”</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="公告内容" min-width="300">
          <template #default="{ row }">
            <div class="notice-cell">
              <div class="notice-icon">告</div>
              <div>
                <div class="content-title">{{ row.title || '-' }}</div>
                <div class="content-meta">{{ row.content || '暂无内容' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="前台位置" min-width="220">
          <template #default>
            <div class="impact-copy">小程序首页公告模块 / 公告列表 / 消息中心系统通知</div>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '新增公告'" width="620px">
      <el-alert
        class="form-impact"
        type="warning"
        :closable="false"
        title="该公告启用后会展示在小程序首页公告模块，并可作为消息中心系统通知入口；请避免填写内部运营备注。"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" />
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
import { addNotice, deleteNotice, getNoticeList, updateNotice } from '@/api/notice'
import { useCrudDialog } from '@/composables/useCrudDialog'

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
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
    content: '',
    status: 1
  }),
  loadList: getNoticeList,
  createItem: addNotice,
  updateItem: updateNotice,
  deleteItem: deleteNotice,
  deleteLabel: '公告',
  getDeleteName: row => row.title
})

const auditText = (row) => {
  const operator = row.updateBy || row.updatedBy || row.createBy || row.publisher
  const time = row.updateTime || row.updatedTime || row.createTime || row.publishTime
  if (!operator && !time) return '暂无记录'
  return `${operator || '暂无记录'} / ${time || '暂无记录'}`
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(
    `删除后首页公告栏将不再展示“${row.title || '该公告'}”，公告列表和消息中心系统通知入口也会同步移除。确认删除吗？`,
    '删除公告影响确认',
    { type: 'warning' }
  )
  await deleteNotice(row.id)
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

.notice-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.notice-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  color: var(--cd-primary);
  font-weight: 700;
  background: var(--cd-primary-soft);
  border-radius: var(--cd-radius);
}

.content-title {
  color: var(--cd-title);
  font-weight: 600;
}

.content-meta {
  max-width: 520px;
  margin-top: 6px;
  overflow: hidden;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
