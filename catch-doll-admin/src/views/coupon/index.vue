<template>
  <div class="coupon-page">
    <section class="page-head">
      <div>
        <p>营销券包</p>
        <h2>快速判断券力度、门槛和剩余库存</h2>
      </div>
      <el-button type="primary" @click="openAddDialog">新增优惠券</el-button>
    </section>

    <el-table :data="tableData" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="优惠券" min-width="260">
        <template #default="{ row }">
          <div class="coupon-cell">
            <div class="coupon-value">{{ formatCouponValue(row) }}</div>
            <div>
              <div class="coupon-name">{{ row.couponName }}</div>
              <el-tag :type="getCouponTypeTag(row.couponType)">{{ getCouponTypeText(row.couponType) }}</el-tag>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="门槛" width="120">
        <template #default="{ row }">
          {{ Number(row.minAmount || 0) > 0 ? `满 ${row.minAmount}` : '无门槛' }}
        </template>
      </el-table-column>
      <el-table-column label="库存" width="150">
        <template #default="{ row }">
          <div class="stock-text">剩余 {{ row.remainCount }}</div>
          <div class="muted-text">总量 {{ row.totalCount }}</div>
        </template>
      </el-table-column>
      <el-table-column label="有效期" min-width="220">
        <template #default="{ row }">
          {{ formatDate(row.startTime) }} 至 {{ formatDate(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEditDialog(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑优惠券' : '新增优惠券'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="优惠券名称" prop="couponName">
          <el-input v-model="form.couponName" />
        </el-form-item>
        <el-form-item label="优惠券类型" prop="couponType">
          <el-select v-model="form.couponType">
            <el-option label="满减券" :value="1" />
            <el-option label="折扣券" :value="2" />
            <el-option label="无门槛券" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="面值/折扣" prop="couponValue">
          <el-input-number v-model="form.couponValue" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="最低消费">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="发放总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { addCoupon, deleteCoupon, getCouponList, updateCoupon, updateCouponStatus } from '@/api/coupon'
import { useCrudDialog } from '@/composables/useCrudDialog'

const dateRange = ref([])

const rules = {
  couponName: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  couponType: [{ required: true, message: '请选择优惠券类型', trigger: 'change' }],
  couponValue: [{ required: true, message: '请输入面值或折扣', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入发放总量', trigger: 'blur' }]
}

const getCouponTypeText = (type) => {
  const map = {
    1: '满减券',
    2: '折扣券',
    3: '无门槛券'
  }
  return map[type] || '未知'
}

const getCouponTypeTag = (type) => {
  const map = {
    1: 'danger',
    2: 'warning',
    3: 'success'
  }
  return map[type] || 'info'
}

const formatCouponValue = (row) => {
  if (Number(row.couponType) === 2) {
    return `${row.couponValue} 折`
  }
  return `${row.couponValue} 元`
}

const formatDate = (value) => value || '-'

const {
  tableData,
  dialogVisible,
  isEdit,
  formRef,
  form,
  loadData,
  handleAdd,
  handleEdit,
  handleDelete,
  handleSubmit
} = useCrudDialog({
  createDefaultForm: () => ({
    id: '',
    couponName: '',
    couponType: 1,
    couponValue: 0,
    minAmount: 0,
    totalCount: 100,
    remainCount: 100,
    startTime: '',
    endTime: '',
    status: 1
  }),
  loadList: getCouponList,
  createItem: addCoupon,
  updateItem: updateCoupon,
  deleteItem: deleteCoupon,
  deleteLabel: '优惠券',
  getDeleteName: row => row.couponName,
  beforeSubmit: ({ form, isEdit }) => {
    if (!form.startTime || !form.endTime) {
      ElMessage.warning('请选择优惠券有效期')
      throw new Error('missing-date-range')
    }
    if (!isEdit) {
      form.remainCount = form.totalCount
    }
  }
})

const handleDateChange = (value) => {
  if (!value) {
    form.startTime = ''
    form.endTime = ''
    return
  }

  form.startTime = value[0]
  form.endTime = value[1]
}

const openAddDialog = () => {
  handleAdd()
  dateRange.value = []
}

const openEditDialog = (row) => {
  handleEdit(row)
  dateRange.value = row.startTime && row.endTime ? [row.startTime, row.endTime] : []
}

const handleStatusChange = async (row) => {
  await updateCouponStatus({ id: row.id, status: row.status })
  ElMessage.success(row.status === 1 ? '优惠券已启用' : '优惠券已禁用')
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.coupon-page {
  min-width: 0;
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 22px;
  margin-bottom: 16px;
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

.coupon-cell {
  display: flex;
  align-items: center;
  gap: 14px;
}

.coupon-value {
  min-width: 84px;
  padding: 10px 12px;
  color: var(--cd-primary);
  text-align: center;
  background: var(--cd-primary-soft);
  border-radius: 8px;
  font-size: 22px;
  font-weight: 800;
}

.coupon-name {
  margin-bottom: 8px;
  color: var(--cd-title);
  font-weight: 700;
}

.stock-text {
  color: var(--cd-title);
  font-weight: 700;
}

.muted-text {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
}
</style>
