<template>
  <div class="category-page">
    <section class="page-head">
      <div>
        <p>分类运营</p>
        <h2>按层级、图标和前台影响管理分类</h2>
      </div>
      <el-button type="primary" @click="handleAdd">新增分类</el-button>
    </section>

    <el-card class="impact-card" shadow="never">
      <template #header>
        <div class="impact-title">影响范围</div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影响位置">小程序分类页、首页分类导航、商品筛选条件</el-descriptions-item>
        <el-descriptions-item label="影响用户">全部浏览分类和筛选商品的用户</el-descriptions-item>
        <el-descriptions-item label="生效规则">启用后立即进入分类树，停用后前台隐藏该分类</el-descriptions-item>
        <el-descriptions-item label="缓存提示">小程序分类页重新进入或下拉刷新后生效</el-descriptions-item>
        <el-descriptions-item label="风险提示">删除顶级分类会影响子分类、商品筛选条件和首页分类导航</el-descriptions-item>
        <el-descriptions-item label="审计信息">最后修改无接口数据时显示“暂无记录”</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-table :data="tableData" border row-key="id" default-expand-all>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="分类" min-width="260">
        <template #default="{ row }">
          <div class="category-cell">
            <div class="category-icon">
              <img v-if="row.icon" :src="row.icon" alt="" />
              <span v-else>{{ (row.name || '类').slice(0, 1) }}</span>
            </div>
            <div>
              <div class="category-name">{{ row.name }}</div>
              <div class="category-path">{{ getParentPath(row) }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="前台位置" min-width="230">
        <template #default="{ row }">
          <div class="impact-copy">{{ getFrontendImpact(row) }}</div>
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
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="520px">
      <el-alert
        class="form-impact"
        type="warning"
        :closable="false"
        title="分类启用后会影响小程序分类页、首页分类导航和商品筛选条件；请确认层级、图标和排序。"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="父级分类">
          <el-select v-model="form.parentId" placeholder="请选择父级分类">
            <el-option label="顶级分类" :value="0" />
            <el-option v-for="item in parentOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标地址">
          <el-input v-model="form.icon" placeholder="请输入图标 URL" />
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
import { computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addCategory, deleteCategory, getCategoryTree, updateCategory } from '@/api/category'
import { useCrudDialog } from '@/composables/useCrudDialog'

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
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
    name: '',
    parentId: 0,
    icon: '',
    sort: 0,
    status: 1
  }),
  loadList: getCategoryTree,
  createItem: addCategory,
  updateItem: updateCategory,
  deleteItem: deleteCategory,
  deleteLabel: '分类',
  getDeleteName: row => row.name,
  beforeSubmit: ({ form }) => {
    delete form.children
  }
})

const flattenCategories = (items, level = 0, result = []) => {
  items.forEach(item => {
    result.push({
      ...item,
      label: `${'　'.repeat(level)}${level > 0 ? '└ ' : ''}${item.name}`,
      level
    })
    if (Array.isArray(item.children) && item.children.length) {
      flattenCategories(item.children, level + 1, result)
    }
  })
  return result
}

const getDescendantIds = (category) => {
  const children = Array.isArray(category.children) ? category.children : []
  return children.flatMap(child => [Number(child.id), ...getDescendantIds(child)])
}

const flatCategories = computed(() => flattenCategories(tableData.value))

const parentOptions = computed(() => {
  const current = flatCategories.value.find(item => Number(item.id) === Number(form.id))
  const excludedIds = new Set([Number(form.id), ...(current ? getDescendantIds(current) : [])])
  return flatCategories.value.filter(item => !excludedIds.has(Number(item.id)))
})

const getParentPath = (row) => {
  if (Number(row.parentId) === 0) return '顶级分类'
  const parent = flatCategories.value.find(item => Number(item.id) === Number(row.parentId))
  return parent ? `${parent.name} / ${row.name}` : row.name
}

const getFrontendImpact = (row) => {
  if (Number(row.parentId) === 0) return '首页分类导航 / 小程序分类页一级入口'
  return '小程序分类页二级分类 / 商品筛选条件'
}

const auditText = (row) => {
  const operator = row.updateBy || row.updatedBy || row.createBy
  const time = row.updateTime || row.updatedTime || row.createTime
  if (!operator && !time) return '暂无记录'
  return `${operator || '暂无记录'} / ${time || '暂无记录'}`
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(
    `删除后分类页和筛选项将不再展示“${row.name || '该分类'}”，首页分类导航及子分类也可能受影响。确认删除吗？`,
    '删除分类影响确认',
    { type: 'warning' }
  )
  await deleteCategory(row.id)
  ElMessage.success('删除成功')
  await loadData()
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.category-page {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 16px;
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 22px;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
}

.page-head p {
  margin-bottom: 6px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.page-head h2 {
  margin: 0;
  color: var(--cd-title);
  font-size: 20px;
}

.impact-card {
  border: 0;
}

.impact-title {
  color: var(--cd-title);
  font-weight: 700;
}

.form-impact {
  margin-bottom: 16px;
}

.impact-copy {
  color: var(--cd-muted);
}

.category-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  overflow: hidden;
  color: var(--cd-primary);
  background: var(--cd-primary-soft);
  border-radius: 8px;
  font-weight: 800;
}

.category-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-name {
  color: var(--cd-title);
  font-weight: 700;
}

.category-path {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
}
</style>
