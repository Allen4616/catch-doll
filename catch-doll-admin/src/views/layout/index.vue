<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="layout-aside">
      <div class="logo">抓娃娃商城后台</div>
      <el-menu :default-active="activeMenu" router background-color="#1f2937" text-color="#cbd5e1" active-text-color="#ff8a3d">
        <el-menu-item v-if="isAdmin" index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/goods">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/category">
          <el-icon><Menu /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/shop">
          <el-icon><Shop /></el-icon>
          <span>店铺管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/order">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/banner">
          <el-icon><Picture /></el-icon>
          <span>轮播管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/home-decoration">
          <el-icon><Guide /></el-icon>
          <span>首页装修</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/notice">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/coupon">
          <el-icon><Ticket /></el-icon>
          <span>优惠券管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/certification">
          <el-icon><Checked /></el-icon>
          <span>认证管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/public-transfer">
          <el-icon><CreditCard /></el-icon>
          <span>对公转账</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/refund-arbitration">
          <el-icon><Bell /></el-icon>
          <span>售后仲裁</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/withdraw-audit">
          <el-icon><Wallet /></el-icon>
          <span>提现审核</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/freight-template">
          <el-icon><Van /></el-icon>
          <span>运费模板</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/statistics">
          <el-icon><TrendCharts /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>商家工作台</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/goods">
          <el-icon><Goods /></el-icon>
          <span>商品经营</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/orders">
          <el-icon><List /></el-icon>
          <span>订单履约</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/refunds">
          <el-icon><Bell /></el-icon>
          <span>售后处理</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/certifications">
          <el-icon><Checked /></el-icon>
          <span>认证申请</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/freight">
          <el-icon><Van /></el-icon>
          <span>运费模板</span>
        </el-menu-item>
        <el-menu-item v-if="isMerchant" index="/merchant/account">
          <el-icon><CreditCard /></el-icon>
          <span>账户结算</span>
        </el-menu-item>
        <el-menu-item v-if="isInspector" index="/inspector/tasks">
          <el-icon><Checked /></el-icon>
          <span>验机任务</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-title">{{ currentTitle }}</div>
        <div class="header-actions">
          <span class="admin-name">{{ adminName }}</span>
          <el-button type="danger" plain size="small" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearAuth, getUserInfo, getUserRole } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '后台管理')
const adminName = computed(() => getUserInfo()?.nickname || getUserInfo()?.username || '管理员')
const userRole = computed(() => getUserRole())
const isAdmin = computed(() => userRole.value === 3)
const isMerchant = computed(() => userRole.value === 2 || userRole.value === 3)
const isInspector = computed(() => userRole.value === 5 || userRole.value === 3)

const handleLogout = () => {
  clearAuth()
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background: #1f2937;
  box-shadow: 6px 0 24px rgba(15, 23, 42, 0.08);
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.layout-aside :deep(.el-menu) {
  border-right: 0;
  padding: 10px 10px 18px;
}

.layout-aside :deep(.el-menu-item) {
  height: 44px;
  margin: 4px 0;
  border-radius: 8px;
}

.layout-aside :deep(.el-menu-item.is-active) {
  color: #fff;
  background: rgba(255, 90, 31, 0.18);
  box-shadow: inset 3px 0 0 var(--cd-primary);
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 0 24px;
  border-bottom: 1px solid var(--cd-line);
  box-shadow: none;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--cd-title);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-name {
  padding: 6px 12px;
  color: var(--cd-text);
  border-radius: 999px;
  background: var(--cd-primary-soft);
}

.layout-main {
  background: var(--cd-bg);
  padding: 24px;
  overflow: auto;
}
</style>
