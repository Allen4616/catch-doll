<template>
  <div class="decoration-page">
    <div class="page-head">
      <div>
        <h2>首页装修</h2>
        <p>按组件搭建小程序首页，支持拖拽排序、复制删除和模块内容校验。</p>
      </div>
      <el-button type="primary" @click="openCreate()">新增模块</el-button>
    </div>

    <el-card class="impact-card" shadow="never">
      <template #header>
        <div class="card-head">
          <span>影响范围</span>
          <el-tag type="warning">有未发布修改</el-tag>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影响位置">小程序首页模块、活动入口、商品组、发布版本</el-descriptions-item>
        <el-descriptions-item label="影响用户">全部访问小程序首页的用户</el-descriptions-item>
        <el-descriptions-item label="生效规则">保存为未发布修改，发布后更新线上发布版本</el-descriptions-item>
        <el-descriptions-item label="缓存提示">小程序首页重新进入或下拉刷新后读取最新模块</el-descriptions-item>
        <el-descriptions-item label="风险提示">隐藏或删除模块会让对应首页区域、活动入口或商品组不再展示</el-descriptions-item>
        <el-descriptions-item label="审计信息">最后修改、发布时间无接口数据时显示“暂无记录”</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <div class="builder-shell">
      <aside class="component-panel">
        <el-input v-model="componentKeyword" class="component-search" clearable placeholder="搜索组件" />
        <el-tabs v-model="activeGroup" stretch>
          <el-tab-pane
            v-for="group in filteredComponentGroups"
            :key="group.key"
            :label="group.name"
            :name="group.key"
          >
            <div class="component-grid">
              <button
                v-for="item in group.items"
                :key="item.type"
                class="component-item"
                type="button"
                @click="openCreate(item.type)"
              >
                <span class="component-icon">{{ item.icon }}</span>
                <span>{{ item.name }}</span>
              </button>
            </div>
            <el-empty v-if="group.items.length === 0" description="暂无匹配组件" :image-size="60" />
          </el-tab-pane>
        </el-tabs>
      </aside>

      <main class="phone-panel">
        <div class="phone-frame">
          <div class="phone-status">9:41 AM</div>
          <div class="phone-title">深伯多喜</div>
          <div v-if="modules.length" class="phone-body">
            <section
              v-for="module in modules"
              :key="moduleKey(module)"
              class="preview-module"
              :class="{ active: currentModule && moduleKey(currentModule) === moduleKey(module) }"
              @click="selectModule(module)"
            >
              <div v-if="['HERO', 'TITLE_TEXT', 'MODULE_TITLE'].includes(module.moduleType)" class="hero-preview">
                <strong>{{ module.title || getTypeName(module.moduleType) }}</strong>
                <span>{{ module.subTitle || '标题、副标题、对齐和样式可配置' }}</span>
              </div>
              <video
                v-else-if="module.moduleType === 'VIDEO'"
                class="video-preview"
                :src="moduleContent(module).videoUrl"
                :poster="moduleContent(module).coverUrl"
                controls
              />
              <div v-else-if="['BANNER', 'IMAGE_AD'].includes(module.moduleType)" class="banner-preview">
                {{ module.title || '图片广告' }}
              </div>
              <div v-else-if="module.moduleType === 'NOTICE'" class="notice-preview">
                {{ moduleContent(module).text || module.title || '公告内容' }}
              </div>
              <div v-else-if="['GOODS_GRID', 'GOODS_GROUP', 'GOODS_LIST', 'PERSONAL_RECOMMEND'].includes(module.moduleType)" class="goods-preview">
                <div v-for="index in 4" :key="index" class="goods-tile"></div>
              </div>
              <div v-else-if="module.moduleType === 'CATEGORY_NAV'" class="category-preview">
                <span v-for="index in 4" :key="index">分类{{ index }}</span>
              </div>
              <div v-else-if="module.moduleType === 'SEARCH_BAR'" class="search-preview">搜索商品</div>
              <div v-else-if="module.moduleType === 'DIVIDER'" class="divider-preview"></div>
              <div v-else-if="module.moduleType === 'RICH_TEXT'" class="rich-text-preview">
                {{ moduleContent(module).content || '富文本内容' }}
              </div>
              <div v-else-if="isMarketingModule(module.moduleType)" class="marketing-preview">
                {{ module.title || getTypeName(module.moduleType) }}
              </div>
              <div v-else class="text-preview">{{ module.title || getTypeName(module.moduleType) }}</div>
            </section>
          </div>
          <el-empty v-else description="暂无模块" :image-size="80" />
        </div>
      </main>

      <aside class="setting-panel">
        <el-card shadow="never" class="layer-card">
          <template #header>
            <div class="card-head">
              <span>页面布局</span>
              <el-button link type="primary" @click="loadModules">刷新</el-button>
            </div>
          </template>
          <div v-if="modules.length" class="layer-list">
            <div
              v-for="(module, index) in modules"
              :key="moduleKey(module)"
              class="layer-item"
              :class="{ active: currentModule && moduleKey(currentModule) === moduleKey(module) }"
              draggable="true"
              @dragstart="handleLayerDragStart(module, $event)"
              @dragover.prevent
              @drop="handleLayerDrop(index, $event)"
              @dragend="handleLayerDragEnd"
              @click="selectModule(module)"
            >
              <span>{{ index + 1 }}</span>
              <strong>{{ module.title || getTypeName(module.moduleType) }}</strong>
              <el-tag size="small" :type="module.status === 1 ? 'success' : 'info'">
                {{ module.status === 1 ? '已发布' : '隐藏' }}
              </el-tag>
              <div class="layer-actions">
                <el-button link type="primary" :disabled="index === 0" @click.stop="moveModule(module, -1)">上移</el-button>
                <el-button link type="primary" :disabled="index === modules.length - 1" @click.stop="moveModule(module, 1)">下移</el-button>
                <el-button link type="primary" @click.stop="copyModule(module)">复制</el-button>
                <el-button link type="danger" @click.stop="removeModule(module)">删除</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无布局" :image-size="60" />
        </el-card>

        <el-card shadow="never" class="property-card">
          <template #header>
            <div class="card-head">
              <span>属性设置</span>
              <el-button v-if="currentModule" link type="primary" @click="openEdit(currentModule)">编辑</el-button>
            </div>
          </template>
          <div v-if="currentModule" class="property-list">
            <p><span>模块类型</span><strong>{{ getTypeName(currentModule.moduleType) }}</strong></p>
            <p><span>前台位置</span><strong>小程序首页第 {{ currentModule.sort || '-' }} 个模块</strong></p>
            <p><span>发布状态</span><strong>{{ currentModule.status === 1 ? '发布版本' : '未发布修改' }}</strong></p>
            <p><span>最后修改</span><strong>{{ auditText(currentModule) }}</strong></p>
          </div>
          <el-empty v-else description="请选择模块" :image-size="60" />
        </el-card>
      </aside>
    </div>

    <el-table :data="modules" border class="module-table">
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="moduleType" label="模块类型" width="150">
        <template #default="{ row }">{{ getTypeName(row.moduleType) }}</template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="前台位置" min-width="220">
        <template #default="{ row }">小程序首页模块 / {{ getTypeName(row.moduleType) }}</template>
      </el-table-column>
      <el-table-column label="发布状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '已发布' : '未发布修改' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后修改" min-width="190">
        <template #default="{ row }">{{ auditText(row) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="190" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="toggleStatus(row)">
            {{ row.status === 1 ? '隐藏' : '显示' }}
          </el-button>
          <el-button link type="danger" @click="removeModule(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑模块' : '新增模块'" width="700px">
      <el-alert
        class="form-impact"
        type="warning"
        :closable="false"
        title="保存后会形成首页装修未发布修改；发布版本更新后，小程序首页模块、活动入口或商品组会按最新配置展示。"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="模块类型" prop="moduleType">
          <el-select v-model="form.moduleType" filterable>
            <el-option v-for="item in allComponents" :key="item.type" :label="item.name" :value="item.type" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subTitle" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="已发布" inactive-text="隐藏" />
        </el-form-item>
        <el-form-item label="内容 JSON" prop="contentJson">
          <el-input
            v-model="form.contentJson"
            type="textarea"
            :rows="8"
            placeholder='例如：{"imageUrl":"/upload/banner.jpg","items":[]}'
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveModule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addHomeModule,
  copyHomeModule,
  deleteHomeModule,
  getHomeModuleList,
  sortHomeModules,
  updateHomeModule,
  updateHomeModuleStatus
} from '@/api/homeModule'

const componentGroups = [
  {
    key: 'common',
    name: '常用组件',
    items: [
      { type: 'TITLE_TEXT', name: '标题文本', icon: 'T' },
      { type: 'IMAGE_AD', name: '图片广告', icon: '图' },
      { type: 'DIVIDER', name: '辅助分割', icon: '线' },
      { type: 'SEARCH_BAR', name: '商品搜索', icon: '搜' },
      { type: 'GOODS_GRID', name: '商品', icon: '商' },
      { type: 'GOODS_GROUP', name: '商品分组', icon: '组' },
      { type: 'COUPON', name: '优惠券', icon: '券' },
      { type: 'LIMITED_DISCOUNT', name: '限时折扣', icon: '折' },
      { type: 'GROUP_BUY', name: '拼团', icon: '团' },
      { type: 'RICH_TEXT', name: '富文本', icon: '文' },
      { type: 'CONTENT_CARD', name: '内容卡片', icon: '卡' },
      { type: 'FANS_GROWTH', name: '涨粉', icon: '粉' },
      { type: 'PERSONAL_RECOMMEND', name: '个性化推荐', icon: '荐' }
    ]
  },
  {
    key: 'basic',
    name: '基础组件',
    items: [
      { type: 'HERO', name: '头图模块', icon: '首' },
      { type: 'VIDEO', name: '视频模块', icon: '播' },
      { type: 'BANNER', name: '轮播模块', icon: '轮' },
      { type: 'NOTICE', name: '公告模块', icon: '告' },
      { type: 'CATEGORY_NAV', name: '分类导航', icon: '类' },
      { type: 'NAV_BAR', name: '个性导航', icon: '导' },
      { type: 'MODULE_TITLE', name: '模块标题', icon: '标' },
      { type: 'GOODS_LIST', name: '商品列表', icon: '列' }
    ]
  },
  {
    key: 'advanced',
    name: '高级组件',
    items: [
      { type: 'SECKILL', name: '秒杀模块', icon: '秒' },
      { type: 'LIVE', name: '直播讲解', icon: '直' },
      { type: 'MEMBER_CARD', name: '会员卡', icon: '会' },
      { type: 'CUSTOM_FORM', name: '表单组件', icon: '表' },
      { type: 'STORE_SERVICE', name: '联系服务商', icon: '服' }
    ]
  }
]

const activeGroup = ref('common')
const componentKeyword = ref('')
const modules = ref([])
const currentModule = ref(null)
const draggingKey = ref('')
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive(defaultForm())

const allComponents = computed(() => componentGroups.flatMap((group) => group.items))
const typeNameMap = computed(() => Object.fromEntries(allComponents.value.map((item) => [item.type, item.name])))
const filteredComponentGroups = computed(() => {
  const keyword = componentKeyword.value.trim().toLowerCase()
  if (!keyword) return componentGroups
  return componentGroups.map((group) => ({
    ...group,
    items: group.items.filter((item) =>
      item.name.toLowerCase().includes(keyword) || item.type.toLowerCase().includes(keyword)
    )
  }))
})

const rules = {
  moduleType: [{ required: true, message: '请选择模块类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入模块标题', trigger: 'blur' }],
  contentJson: [{ validator: validateContentJson, trigger: 'blur' }]
}

function defaultForm(moduleType = 'BANNER') {
  return {
    id: undefined,
    moduleCode: '',
    moduleType,
    title: '',
    subTitle: '',
    contentJson: '{}',
    sort: 0,
    status: 1
  }
}

function validateContentJson(rule, value, callback) {
  try {
    const content = JSON.parse(value || '{}')
    const error = validateModuleConfig(form.moduleType, content)
    if (error) {
      callback(new Error(error))
      return
    }
    callback()
  } catch (error) {
    callback(new Error('请输入合法 JSON'))
  }
}

function validateModuleConfig(moduleType, content) {
  if (moduleType === 'VIDEO' && !content.videoUrl) return '视频模块需要配置 videoUrl'
  if (['IMAGE_AD', 'BANNER'].includes(moduleType) && !content.imageUrl && !hasItems(content)) {
    return '图片广告需要配置 imageUrl 或 items'
  }
  if (['LIMITED_DISCOUNT', 'GROUP_BUY', 'SECKILL'].includes(moduleType) && !content.activityId && !hasItems(content)) {
    return '活动模块需要配置 activityId 或 items'
  }
  if (moduleType === 'COUPON' && !content.couponId && !hasItems(content)) return '优惠券模块需要配置 couponId 或 items'
  if (moduleType === 'RICH_TEXT' && !content.content) return '富文本模块需要配置 content'
  return ''
}

function hasItems(content) {
  return Array.isArray(content.items) && content.items.length > 0
}

function moduleContent(module) {
  try {
    return JSON.parse(module.contentJson || '{}')
  } catch (error) {
    return {}
  }
}

function moduleKey(module) {
  return module.id || module.moduleCode || `${module.moduleType}-${module.sort}`
}

function getTypeName(type) {
  return typeNameMap.value[type] || type
}

function auditText(row) {
  const operator = row.updateBy || row.updatedBy || row.createBy || row.publisher
  const time = row.updateTime || row.updatedTime || row.createTime || row.publishTime
  if (!operator && !time) return '暂无记录'
  return `${operator || '暂无记录'} / ${time || '暂无记录'}`
}

function isMarketingModule(type) {
  return [
    'COUPON',
    'LIMITED_DISCOUNT',
    'GROUP_BUY',
    'SECKILL',
    'LIVE',
    'MEMBER_CARD',
    'CUSTOM_FORM',
    'STORE_SERVICE',
    'FANS_GROWTH',
    'CONTENT_CARD'
  ].includes(type)
}

async function loadModules() {
  const res = await getHomeModuleList({})
  const data = res.data || res
  modules.value = data.records || data.list || data || []
  currentModule.value = currentModule.value
    ? modules.value.find((item) => moduleKey(item) === moduleKey(currentModule.value)) || modules.value[0] || null
    : modules.value[0] || null
}

function selectModule(module) {
  currentModule.value = module
}

function openCreate(moduleType = 'BANNER') {
  Object.assign(form, defaultForm(moduleType))
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    moduleCode: row.moduleCode,
    moduleType: row.moduleType,
    title: row.title || '',
    subTitle: row.subTitle || '',
    contentJson: row.contentJson || '{}',
    sort: row.sort || 0,
    status: row.status ?? 1
  })
  dialogVisible.value = true
}

async function saveModule() {
  await formRef.value?.validate()
  const payload = { ...form }
  if (payload.id) {
    await updateHomeModule(payload)
  } else {
    await addHomeModule(payload)
  }
  ElMessage.success('保存成功，当前为未发布修改')
  dialogVisible.value = false
  await loadModules()
}

async function toggleStatus(row) {
  if (row.status === 1) {
    await ElMessageBox.confirm(
      `隐藏后小程序首页将不再展示“${row.title || getTypeName(row.moduleType)}”模块，相关活动入口或商品组会同步移除。确认隐藏吗？`,
      '隐藏模块影响确认',
      { type: 'warning' }
    )
  }
  await updateHomeModuleStatus({ id: row.id, status: row.status === 1 ? 0 : 1 })
  await loadModules()
}

async function copyModule(row) {
  if (row.id) {
    await copyHomeModule(row.id)
  } else {
    const payload = {
      ...row,
      id: undefined,
      moduleCode: '',
      title: `${row.title || getTypeName(row.moduleType)}副本`,
      sort: Number(row.sort || 0) + 1
    }
    await addHomeModule(payload)
  }
  ElMessage.success('复制成功')
  await loadModules()
}

async function removeModule(row) {
  await ElMessageBox.confirm(
    `删除后小程序首页将移除该模块“${row.title || getTypeName(row.moduleType)}”，发布版本不会再展示对应区域。确认删除吗？`,
    '删除模块影响确认',
    { type: 'warning' }
  )
  await deleteHomeModule(row.id)
  ElMessage.success('删除成功')
  await loadModules()
}

async function moveModule(row, direction) {
  const index = modules.value.findIndex((item) => moduleKey(item) === moduleKey(row))
  const targetIndex = index + direction
  if (index < 0 || targetIndex < 0 || targetIndex >= modules.value.length) return
  const nextModules = [...modules.value]
  const [moved] = nextModules.splice(index, 1)
  nextModules.splice(targetIndex, 0, moved)
  await persistModuleOrder(nextModules)
}

function handleLayerDragStart(module, event) {
  draggingKey.value = moduleKey(module)
  event.dataTransfer?.setData('text/plain', draggingKey.value)
}

async function handleLayerDrop(index, event) {
  const key = event.dataTransfer?.getData('text/plain') || draggingKey.value
  const fromIndex = modules.value.findIndex((item) => String(moduleKey(item)) === String(key))
  if (fromIndex < 0 || fromIndex === index) return
  const nextModules = [...modules.value]
  const [moved] = nextModules.splice(fromIndex, 1)
  nextModules.splice(index, 0, moved)
  await persistModuleOrder(nextModules)
}

function handleLayerDragEnd() {
  draggingKey.value = ''
}

async function persistModuleOrder(nextModules) {
  modules.value = nextModules.map((module, index) => ({ ...module, sort: index + 1 }))
  const sortItems = modules.value.filter((module) => module.id).map((module) => ({ id: module.id, sort: module.sort }))
  if (sortItems.length) {
    await sortHomeModules(sortItems)
  } else {
    await Promise.all(modules.value.filter((module) => module.id).map((module) => updateHomeModule(module)))
  }
  currentModule.value = currentModule.value
    ? modules.value.find((module) => moduleKey(module) === moduleKey(currentModule.value)) || modules.value[0] || null
    : modules.value[0] || null
  ElMessage.success('排序已更新，当前为未发布修改')
}

onMounted(() => {
  loadModules().catch(() => {})
})
</script>

<style scoped>
.decoration-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.page-head,
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-head h2 {
  margin: 0;
  color: #111827;
}

.page-head p {
  margin: 6px 0 0;
  color: #6b7280;
}

.impact-card {
  border: 0;
}

.form-impact {
  margin-bottom: 16px;
}

.builder-shell {
  display: grid;
  grid-template-columns: 280px minmax(360px, 1fr) 360px;
  gap: 16px;
  align-items: start;
}

.component-panel,
.setting-panel,
.phone-panel {
  min-height: 640px;
}

.component-panel,
.setting-panel .el-card,
.phone-panel {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.component-panel {
  padding: 14px;
}

.component-search {
  margin-bottom: 12px;
}

.component-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  padding-top: 12px;
}

.component-item {
  height: 88px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #374151;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
}

.component-item:hover {
  color: #2563eb;
  border-color: #93c5fd;
}

.component-icon {
  font-size: 24px;
  font-weight: 800;
  color: #9ca3af;
}

.phone-panel {
  display: flex;
  justify-content: center;
  padding: 26px;
  background: #f3f4f6;
}

.phone-frame {
  width: 360px;
  min-height: 620px;
  overflow: hidden;
  background: #f8fafc;
  border: 1px solid #d1d5db;
  border-radius: 28px;
}

.phone-status,
.phone-title {
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  color: #111827;
  font-weight: 700;
}

.phone-title {
  height: 44px;
  border-bottom: 1px solid #e5e7eb;
}

.phone-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 12px;
}

.preview-module {
  overflow: hidden;
  background: #fff;
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
}

.preview-module.active {
  border-color: #2563eb;
}

.hero-preview,
.banner-preview,
.notice-preview,
.search-preview,
.rich-text-preview,
.marketing-preview,
.text-preview {
  padding: 16px;
}

.hero-preview {
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: #fff;
  background: linear-gradient(135deg, #10b981 0%, #047857 100%);
}

.video-preview {
  width: 100%;
  height: 190px;
  display: block;
  background: #111827;
}

.banner-preview {
  min-height: 130px;
  color: #fff;
  background: #16a34a;
  font-size: 24px;
  font-weight: 800;
}

.notice-preview {
  color: #92400e;
  background: #fff7ed;
}

.search-preview {
  color: #6b7280;
  background: #f3f4f6;
  border-radius: 999px;
}

.divider-preview {
  height: 18px;
  background: #f3f4f6;
}

.rich-text-preview {
  color: #374151;
  background: #f8fafc;
  line-height: 1.6;
}

.marketing-preview {
  color: #991b1b;
  background: #fee2e2;
  font-weight: 700;
}

.goods-preview,
.category-preview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  padding: 14px;
}

.goods-tile {
  height: 64px;
  background: #fee2e2;
  border-radius: 8px;
}

.category-preview span {
  display: block;
  text-align: center;
  color: #374151;
  font-size: 12px;
}

.setting-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.layer-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.layer-item {
  display: grid;
  grid-template-columns: 28px 1fr auto;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background: #f9fafb;
  border: 1px solid #edf0f5;
  border-radius: 8px;
  cursor: pointer;
}

.layer-item.active {
  background: #eff6ff;
  border-color: #93c5fd;
}

.layer-actions {
  grid-column: 1 / -1;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.property-list p {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  margin: 0 0 12px;
}

.property-list span {
  color: #6b7280;
}

.property-list strong {
  text-align: right;
}

.module-table {
  margin-top: 6px;
}
</style>
