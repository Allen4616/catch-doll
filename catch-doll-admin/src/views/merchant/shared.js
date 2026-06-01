import { ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { getMerchantProfile } from '@/api/merchant'

export const useMerchantShop = () => {
  const shop = ref(null)
  const shopLoading = ref(false)

  const loadShop = async () => {
    shopLoading.value = true
    try {
      const res = await getMerchantProfile()
      shop.value = res.data || null
      return shop.value
    } catch (error) {
      ElMessage.error(error.message || '未找到商家店铺')
      return null
    } finally {
      shopLoading.value = false
    }
  }

  return { shop, shopLoading, loadShop }
}

export const orderStatusText = {
  0: '待支付',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消',
  5: '退款中',
  6: '已退款',
  7: '待确认运费',
  8: '待确认收款'
}

export const refundStatusText = {
  0: '待处理',
  1: '商家同意',
  2: '商家拒绝',
  3: '用户撤销',
  4: '平台仲裁中',
  5: '已退款',
  6: '平台拒绝'
}
