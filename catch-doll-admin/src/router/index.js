import { createRouter, createWebHistory } from 'vue-router'
import { clearAuth, getToken, getUserRole } from '@/utils/auth'

const adminMeta = (title) => ({ title, roles: [3] })
const merchantMeta = (title) => ({ title, roles: [2, 3] })
const inspectorMeta = (title) => ({ title, roles: [5, 3] })

const getDefaultPath = () => {
  const role = getUserRole()
  if (role === 2) return '/merchant/dashboard'
  if (role === 5) return '/inspector/tasks'
  return '/dashboard'
}

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue')
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: () => getDefaultPath(),
    meta: { requiresAuth: true },
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: adminMeta('首页')
      },
      {
        path: '/goods',
        name: 'Goods',
        component: () => import('@/views/goods/index.vue'),
        meta: adminMeta('商品列表')
      },
      {
        path: '/goods/add',
        name: 'GoodsAdd',
        component: () => import('@/views/goods/add.vue'),
        meta: adminMeta('新增商品')
      },
      {
        path: '/goods/edit/:id',
        name: 'GoodsEdit',
        component: () => import('@/views/goods/edit.vue'),
        meta: adminMeta('编辑商品')
      },
      {
        path: '/category',
        name: 'Category',
        component: () => import('@/views/category/index.vue'),
        meta: adminMeta('分类管理')
      },
      {
        path: '/shop',
        name: 'Shop',
        component: () => import('@/views/shop/index.vue'),
        meta: adminMeta('店铺管理')
      },
      {
        path: '/order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: adminMeta('订单管理')
      },
      {
        path: '/user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: adminMeta('用户管理')
      },
      {
        path: '/banner',
        name: 'Banner',
        component: () => import('@/views/banner/index.vue'),
        meta: adminMeta('轮播管理')
      },
      {
        path: '/home-decoration',
        name: 'HomeDecoration',
        component: () => import('@/views/home-decoration/index.vue'),
        meta: adminMeta('首页装修')
      },
      {
        path: '/notice',
        name: 'Notice',
        component: () => import('@/views/notice/index.vue'),
        meta: adminMeta('公告管理')
      },
      {
        path: '/coupon',
        name: 'Coupon',
        component: () => import('@/views/coupon/index.vue'),
        meta: adminMeta('优惠券管理')
      },
      {
        path: '/certification',
        name: 'Certification',
        component: () => import('@/views/certification/index.vue'),
        meta: adminMeta('认证管理')
      },
      {
        path: '/public-transfer',
        name: 'PublicTransfer',
        component: () => import('@/views/public-transfer/index.vue'),
        meta: adminMeta('对公转账管理')
      },
      {
        path: '/refund-arbitration',
        name: 'RefundArbitration',
        component: () => import('@/views/refund-arbitration/index.vue'),
        meta: adminMeta('售后仲裁')
      },
      {
        path: '/withdraw-audit',
        name: 'WithdrawAudit',
        component: () => import('@/views/withdraw-audit/index.vue'),
        meta: adminMeta('提现审核')
      },
      {
        path: '/freight-template',
        name: 'FreightTemplate',
        component: () => import('@/views/freight-template/index.vue'),
        meta: adminMeta('运费模板管理')
      },
      {
        path: '/statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: adminMeta('数据统计')
      },
      {
        path: '/merchant/dashboard',
        name: 'MerchantDashboard',
        component: () => import('@/views/merchant/dashboard.vue'),
        meta: merchantMeta('商家工作台')
      },
      {
        path: '/merchant/goods',
        name: 'MerchantGoods',
        component: () => import('@/views/merchant/goods.vue'),
        meta: merchantMeta('商家商品')
      },
      {
        path: '/merchant/orders',
        name: 'MerchantOrders',
        component: () => import('@/views/merchant/orders.vue'),
        meta: merchantMeta('商家订单')
      },
      {
        path: '/merchant/refunds',
        name: 'MerchantRefunds',
        component: () => import('@/views/merchant/refunds.vue'),
        meta: merchantMeta('商家售后')
      },
      {
        path: '/merchant/certifications',
        name: 'MerchantCertifications',
        component: () => import('@/views/merchant/certifications.vue'),
        meta: merchantMeta('认证申请')
      },
      {
        path: '/merchant/freight',
        name: 'MerchantFreight',
        component: () => import('@/views/merchant/freight.vue'),
        meta: merchantMeta('运费模板')
      },
      {
        path: '/merchant/account',
        name: 'MerchantAccount',
        component: () => import('@/views/merchant/account.vue'),
        meta: merchantMeta('商家账户')
      },
      {
        path: '/inspector/tasks',
        name: 'InspectorTasks',
        component: () => import('@/views/inspector/tasks.vue'),
        meta: inspectorMeta('验机任务')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = getToken()
  const userRole = getUserRole()

  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  if (to.path === '/login' && token) {
    next(getDefaultPath())
    return
  }

  if (to.meta.roles?.length && !to.meta.roles.includes(userRole)) {
    clearAuth()
    next('/login')
    return
  }

  next()
})

export default router
