<template>
  <view class="page address-page">
    <view v-if="!editMode">
      <view class="mode-tip" :class="{ select: selectMode }">
        {{ selectMode ? '请选择收货地址，选择后返回确认订单页' : '管理常用收货地址' }}
      </view>

      <view v-if="loading" class="address-skeleton">
        <view class="skeleton-card"></view>
        <view class="skeleton-card"></view>
      </view>

      <view v-else-if="addresses.length" class="list address-list">
        <view
          v-for="item in addresses"
          :key="item.id"
          class="item address-item"
          :class="{ selected: selectMode && selectedAddressId === item.id }"
        >
          <view class="address-main" @click="selectAddress(item)">
            <view v-if="selectMode" class="select-dot" :class="{ active: selectedAddressId === item.id }"></view>
            <view class="address-content">
              <view class="address-header">
                <text class="title">{{ item.receiverName }}</text>
                <text class="phone">{{ item.receiverPhone }}</text>
                <text v-if="item.isDefault === 1" class="default-tag">默认</text>
              </view>
              <view class="muted address-detail">{{ formatAddress(item) }}</view>
            </view>
          </view>
          <view class="address-actions">
            <view class="action-link" @click.stop="editAddress(item)">编辑</view>
            <view
              v-if="item.isDefault !== 1"
              class="action-link"
              @click.stop="setDefaultAddress(item)"
            >
              设为默认
            </view>
            <view class="action-link danger" @click.stop="deleteAddress(item)">删除</view>
          </view>
        </view>
      </view>

      <view v-else class="empty-state">
        <view class="empty-icon">+</view>
        <view class="empty-title">暂无收货地址</view>
        <view class="empty-desc">
          {{ selectMode ? '请先新增地址，保存后用于本次订单' : '新增地址后，结算时可直接选择使用' }}
        </view>
        <view class="empty-actions">
          <view class="button" @click="startAddAddress">新增收货地址</view>
        </view>
      </view>
    </view>

    <view v-else class="address-editor">
      <view class="editor-title">{{ editingAddressId ? '编辑收货地址' : '新增收货地址' }}</view>
      <view class="form address-form">
        <view class="field">
          <view class="field-label">收货人</view>
          <input
            v-model.trim="form.receiverName"
            class="input"
            :class="{ error: formErrors.receiverName }"
            placeholder="请填写收货人姓名"
          />
          <view v-if="formErrors.receiverName" class="field-error">{{ formErrors.receiverName }}</view>
        </view>
        <view class="field">
          <view class="field-label">手机号</view>
          <input
            v-model.trim="form.receiverPhone"
            class="input"
            :class="{ error: formErrors.receiverPhone }"
            type="number"
            maxlength="11"
            placeholder="请填写 11 位手机号"
          />
          <view v-if="formErrors.receiverPhone" class="field-error">{{ formErrors.receiverPhone }}</view>
        </view>
        <view class="field-grid">
          <view class="field">
            <view class="field-label">省份</view>
            <input v-model.trim="form.province" class="input" :class="{ error: formErrors.province }" placeholder="省份" />
            <view v-if="formErrors.province" class="field-error">{{ formErrors.province }}</view>
          </view>
          <view class="field">
            <view class="field-label">城市</view>
            <input v-model.trim="form.city" class="input" :class="{ error: formErrors.city }" placeholder="城市" />
            <view v-if="formErrors.city" class="field-error">{{ formErrors.city }}</view>
          </view>
          <view class="field">
            <view class="field-label">区县</view>
            <input v-model.trim="form.district" class="input" :class="{ error: formErrors.district }" placeholder="区县" />
            <view v-if="formErrors.district" class="field-error">{{ formErrors.district }}</view>
          </view>
        </view>
        <view class="field">
          <view class="field-label">详细地址</view>
          <textarea
            v-model.trim="form.detailAddress"
            class="textarea"
            :class="{ error: formErrors.detailAddress }"
            placeholder="街道、门牌号等详细信息"
          />
          <view v-if="formErrors.detailAddress" class="field-error">{{ formErrors.detailAddress }}</view>
        </view>
        <view class="default-row">
          <view>
            <view class="default-title">设为默认地址</view>
            <view class="muted">默认地址会优先带入确认订单页</view>
          </view>
          <switch :checked="form.isDefault === 1" color="#ff5a1f" @change="toggleDefault" />
        </view>
      </view>

      <view class="editor-footer">
        <view class="button ghost" @click="cancelEdit">取消</view>
        <view class="button" :class="{ disabled: saving }" @click="save">
          {{ selectMode && !editingAddressId ? '保存并使用' : '保存地址' }}
        </view>
      </view>
    </view>

    <view v-if="!editMode && !loading" class="fixed-footer">
      <view class="button" @click="startAddAddress">新增收货地址</view>
    </view>
  </view>
</template>

<script setup>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { reactive, ref } from 'vue'
import { api, requireLogin } from '@/utils/api'

const addresses = ref([])
const selectMode = ref(false)
const editMode = ref(false)
const loading = ref(false)
const saving = ref(false)
const selectedAddressId = ref(null)
const editingAddressId = ref(null)
const form = reactive({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})
const formErrors = reactive({})

const normalizeList = (data) => Array.isArray(data) ? data : (data?.list || data?.records || [])

const normalizeDefaultAddress = (list) => {
  let defaultFound = false
  return list.map((item, index) => {
    const isDefault = item.isDefault === 1 || (!defaultFound && index === 0 && !list.some(address => address.isDefault === 1))
    if (isDefault) defaultFound = true
    return { ...item, isDefault: isDefault ? 1 : 0 }
  })
}

const resetForm = () => {
  Object.assign(form, {
    receiverName: '',
    receiverPhone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: addresses.value.length ? 0 : 1
  })
  Object.keys(formErrors).forEach(key => delete formErrors[key])
}

const formatAddress = (item) => `${item.province || ''}${item.city || ''}${item.district || ''}${item.detailAddress || ''}`

const refreshSelectedAddress = () => {
  const selected = uni.getStorageSync('checkoutAddress')
  selectedAddressId.value = selected?.id || null
}

const loadData = async () => {
  if (!requireLogin()) return
  loading.value = true
  try {
    const list = normalizeList(await api.addressList())
    addresses.value = normalizeDefaultAddress(list)
    refreshSelectedAddress()
  } finally {
    loading.value = false
  }
}

const validateForm = () => {
  Object.keys(formErrors).forEach(key => delete formErrors[key])
  if (!form.receiverName) formErrors.receiverName = '请填写收货人姓名'
  if (!form.receiverPhone) {
    formErrors.receiverPhone = '请填写手机号'
  } else if (!/^1\d{10}$/.test(form.receiverPhone)) {
    formErrors.receiverPhone = '请输入 11 位手机号'
  }
  if (!form.province) formErrors.province = '请填写省份'
  if (!form.city) formErrors.city = '请填写城市'
  if (!form.district) formErrors.district = '请填写区县'
  if (!form.detailAddress) formErrors.detailAddress = '请填写详细地址'

  const firstError = Object.values(formErrors)[0]
  if (firstError) {
    uni.showToast({ title: firstError, icon: 'none' })
    return false
  }
  return true
}

const startAddAddress = () => {
  editingAddressId.value = null
  resetForm()
  editMode.value = true
}

const editAddress = (item) => {
  editingAddressId.value = item.id
  Object.assign(form, {
    receiverName: item.receiverName || '',
    receiverPhone: item.receiverPhone || '',
    province: item.province || '',
    city: item.city || '',
    district: item.district || '',
    detailAddress: item.detailAddress || '',
    isDefault: item.isDefault === 1 ? 1 : 0
  })
  Object.keys(formErrors).forEach(key => delete formErrors[key])
  editMode.value = true
}

const cancelEdit = () => {
  editMode.value = false
  editingAddressId.value = null
  resetForm()
}

const toggleDefault = (event) => {
  form.isDefault = event.detail.value ? 1 : 0
}

const safeBackToCheckout = () => {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
    return
  }
  uni.redirectTo({ url: '/pages/order/confirm' })
}

const selectAddress = (item) => {
  if (!selectMode.value) return
  uni.setStorageSync('checkoutAddress', item)
  selectedAddressId.value = item.id
  safeBackToCheckout()
}

const saveAndUseAddress = (savedAddress) => {
  const matched = addresses.value.find(item => item.id === savedAddress?.id) ||
    addresses.value.find(item => item.receiverPhone === form.receiverPhone && item.detailAddress === form.detailAddress) ||
    savedAddress
  if (matched?.id) {
    selectAddress(matched)
  }
}

const save = async () => {
  if (saving.value || !validateForm()) return
  saving.value = true
  try {
    const payload = { ...form, isDefault: form.isDefault === 1 || !addresses.value.length ? 1 : 0 }
    let savedAddress = null
    if (editingAddressId.value) {
      savedAddress = { ...payload, id: editingAddressId.value }
      await api.updateAddress(savedAddress)
    } else {
      const result = await api.addAddress(payload)
      savedAddress = result?.id ? result : payload
    }

    uni.showToast({ title: '地址已保存', icon: 'success' })
    await loadData()

    if (payload.isDefault === 1) {
      addresses.value = addresses.value.map(item => ({ ...item, isDefault: item.id === savedAddress?.id ? 1 : 0 }))
    }

    const checkoutAddress = uni.getStorageSync('checkoutAddress')
    if (editingAddressId.value && checkoutAddress?.id === editingAddressId.value) {
      const updated = addresses.value.find(item => item.id === editingAddressId.value) || savedAddress
      uni.setStorageSync('checkoutAddress', updated)
    }

    if (selectMode.value && !editingAddressId.value) {
      saveAndUseAddress(savedAddress)
      return
    }

    editMode.value = false
    editingAddressId.value = null
    resetForm()
  } catch (err) {
    uni.showToast({ title: err?.message || '地址保存失败，请重试', icon: 'none' })
  } finally {
    saving.value = false
  }
}

const setDefaultAddress = async (item) => {
  await api.updateAddress({ ...item, isDefault: 1 })
  addresses.value = addresses.value.map(address => ({ ...address, isDefault: address.id === item.id ? 1 : 0 }))
  uni.showToast({ title: '已设为默认', icon: 'success' })
  loadData()
}

const clearDeletedCheckoutAddress = (deletedId) => {
  const selected = uni.getStorageSync('checkoutAddress')
  if (selected?.id === deletedId) {
    uni.removeStorageSync('checkoutAddress')
    selectedAddressId.value = null
  }
}

const ensureDefaultAfterDelete = async () => {
  if (!addresses.value.length || addresses.value.some(item => item.isDefault === 1)) return
  const nextDefault = addresses.value[0]
  await api.updateAddress({ ...nextDefault, isDefault: 1 })
  addresses.value = addresses.value.map(item => ({ ...item, isDefault: item.id === nextDefault.id ? 1 : 0 }))
}

const deleteAddress = (item) => {
  const content = item.isDefault === 1
    ? '删除后将使用其他地址作为默认地址，确认删除吗？'
    : '确认删除该收货地址吗？'
  uni.showModal({
    title: '删除地址',
    content,
    confirmText: '删除',
    confirmColor: '#F04438',
    success: async (res) => {
      if (!res.confirm) return
      try {
        await api.deleteAddress(item.id)
        clearDeletedCheckoutAddress(item.id)
        addresses.value = addresses.value.filter(address => address.id !== item.id)
        await ensureDefaultAfterDelete()
        uni.showToast({ title: '地址已删除', icon: 'success' })
        loadData()
      } catch (err) {
        uni.showToast({ title: err?.message || '删除失败，请重试', icon: 'none' })
      }
    }
  })
}

onLoad((options) => {
  selectMode.value = options?.select === '1' || options?.from === 'checkout'
  refreshSelectedAddress()
})

onShow(() => {
  editMode.value = false
  loadData()
})
</script>

<style scoped>
.address-page {
  padding-bottom: 140rpx;
}

.mode-tip {
  margin-bottom: 20rpx;
  padding: 18rpx 22rpx;
  color: #4b5563;
  font-size: 26rpx;
  line-height: 38rpx;
  background: #ffffff;
  border: 1rpx solid #edf0f5;
  border-radius: 16rpx;
}

.mode-tip.select {
  color: #92400e;
  background: #fff7ed;
  border-color: #fed7aa;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.address-item {
  padding: 22rpx;
}

.address-item.selected {
  border-color: #ff5a1f;
}

.address-main {
  display: flex;
  gap: 18rpx;
}

.select-dot {
  flex: 0 0 auto;
  width: 34rpx;
  height: 34rpx;
  margin-top: 8rpx;
  border: 2rpx solid #d0d5dd;
  border-radius: 50%;
  box-sizing: border-box;
}

.select-dot.active {
  border: 10rpx solid #ff5a1f;
}

.address-content {
  flex: 1;
  min-width: 0;
}

.address-header {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx;
}

.phone {
  color: #667085;
  font-size: 26rpx;
}

.default-tag {
  padding: 4rpx 12rpx;
  color: #ff5a1f;
  font-size: 22rpx;
  background: #fff1e8;
  border-radius: 999rpx;
}

.address-detail {
  margin-top: 10rpx;
  line-height: 38rpx;
}

.address-actions {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-top: 20rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #edf0f5;
}

.action-link {
  color: #4b5563;
  font-size: 26rpx;
}

.action-link.danger {
  color: #f04438;
}

.address-skeleton {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.skeleton-card {
  height: 168rpx;
  background: #eef2f6;
  border-radius: 16rpx;
}

.empty-icon {
  width: 76rpx;
  height: 76rpx;
  margin: 0 auto 16rpx;
  color: #ff5a1f;
  line-height: 72rpx;
  text-align: center;
  font-size: 48rpx;
  background: #fff1e8;
  border-radius: 50%;
}

.address-editor {
  padding-bottom: 130rpx;
}

.editor-title {
  margin-bottom: 20rpx;
  color: #1d2939;
  font-size: 34rpx;
  font-weight: 900;
}

.address-form {
  padding: 24rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 16rpx;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.field {
  margin-bottom: 18rpx;
}

.field-label {
  margin-bottom: 10rpx;
  color: #344054;
  font-size: 26rpx;
  font-weight: 700;
}

.input.error,
.textarea.error {
  border: 1rpx solid #f04438;
}

.textarea {
  width: 100%;
  min-height: 144rpx;
  padding: 18rpx;
  color: #1d2939;
  font-size: 28rpx;
  background: #f8fafc;
  border: 1rpx solid transparent;
  border-radius: 8rpx;
  box-sizing: border-box;
}

.field-error {
  margin-top: 8rpx;
  color: #f04438;
  font-size: 22rpx;
}

.field-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12rpx;
}

.default-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #edf0f5;
}

.default-title {
  color: #1d2939;
  font-size: 28rpx;
  font-weight: 800;
}

.editor-footer,
.fixed-footer {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 10;
  display: flex;
  gap: 16rpx;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #edf0f5;
}

.editor-footer .button,
.fixed-footer .button {
  flex: 1;
}

.button.ghost {
  color: #4b5563;
  background: #f3f4f6;
}

.button.disabled {
  color: #98a2b3;
  background: #eaecf0;
}
</style>
