<template>
  <div>
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :md="6" v-for="item in accountCards" :key="item.label">
        <el-card shadow="never" class="account-card">
          <div class="account-value">¥{{ item.value }}</div>
          <div class="account-label">{{ item.label }}</div>
          <div class="account-note">{{ item.note }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="withdraw">
      <template #header>提现申请</template>
      <el-form :model="form" inline>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :min="100" /></el-form-item>
        <el-form-item label="开户行"><el-input v-model="form.bankName" /></el-form-item>
        <el-form-item label="银行卡号"><el-input v-model="form.bankAccount" /></el-form-item>
        <el-form-item label="户名"><el-input v-model="form.accountName" /></el-form-item>
        <el-form-item><el-button type="primary" @click="submit">提交</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-table :data="flowData" border class="flow-table">
      <el-table-column label="金额" width="120">
        <template #default="{ row }">
          <span class="price">¥{{ row.amount || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="说明" min-width="180" />
      <el-table-column prop="createTime" label="时间" width="180" />
    </el-table>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { applyMerchantWithdraw, getMerchantAccount, getMerchantAccountFlow } from '@/api/merchant'
import { useMerchantShop } from './shared'

const { loadShop } = useMerchantShop()
const shopId = ref(null)
const account = ref({})
const flowData = ref([])
const form = reactive({ amount: 100, bankName: '', bankAccount: '', accountName: '' })
const accountCards = computed(() => [
  { label: '账户余额', value: account.value.balance || 0, note: '可用于提现' },
  { label: '冻结金额', value: account.value.frozenAmount || 0, note: '待审核提现' },
  { label: '累计收入', value: account.value.totalIncome || 0, note: '历史经营收入' },
  { label: '累计提现', value: account.value.totalWithdraw || 0, note: '历史提现金额' }
])

const loadData = async () => {
  const [accountRes, flowRes] = await Promise.all([
    getMerchantAccount(shopId.value),
    getMerchantAccountFlow({ shopId: shopId.value, page: 1, size: 50 })
  ])
  account.value = accountRes.data || {}
  flowData.value = flowRes.data?.records || []
}

const submit = async () => {
  await applyMerchantWithdraw({ ...form, shopId: shopId.value })
  ElMessage.success('提现申请已提交')
  loadData()
}

onMounted(async () => {
  const shop = await loadShop()
  if (!shop) return
  shopId.value = shop.id
  loadData()
})
</script>

<style scoped>
.account-card {
  min-height: 118px;
}

.account-value {
  color: var(--cd-primary);
  font-size: 28px;
  font-weight: 800;
}

.account-label {
  margin-top: 6px;
  color: var(--cd-title);
  font-weight: 700;
}

.account-note {
  margin-top: 8px;
  color: var(--cd-muted);
  font-size: 12px;
}

.withdraw { margin: 16px 0; }

.flow-table {
  background: #fff;
}

.price {
  color: var(--cd-primary);
  font-weight: 800;
}
</style>
