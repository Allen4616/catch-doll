<template>
  <div class="goods-quality-workbench">
    <div class="workbench-main">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <div>
              <span>编辑商品</span>
              <p>已上架商品可先保存修订；再次上架或提交前必须通过阻断项检查。</p>
            </div>
            <el-tag :type="blockingQualityItems.length ? 'danger' : 'success'">
              完整度 {{ qualitySummary.score }}%
            </el-tag>
          </div>
        </template>

        <el-form ref="formRef" :model="form" :rules="rules" class="publish-form" label-width="120px">
          <el-divider content-position="left">基础信息</el-divider>
          <el-form-item label="商品名称" prop="goodsName">
            <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
          </el-form-item>
          <el-form-item label="商品类型" prop="goodsType">
            <el-select v-model="form.goodsType" placeholder="请选择商品类型">
              <el-option label="新机整机" :value="1" />
              <el-option label="配件" :value="2" />
              <el-option label="二手设备" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="商品分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类">
              <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="品牌">
            <el-input v-model="form.brand" placeholder="例如：乐创、世宇" />
          </el-form-item>
          <el-form-item label="型号">
            <el-input v-model="form.model" placeholder="请输入型号" />
          </el-form-item>

          <el-divider content-position="left">媒体素材</el-divider>
          <el-form-item label="商品主图" prop="images">
            <el-input v-model="form.images" placeholder="请输入图片 URL，多个地址用英文逗号分隔" />
          </el-form-item>
          <el-form-item label="视频">
            <el-input v-model="form.videoUrl" placeholder="可填写商品视频或验机视频 URL" />
          </el-form-item>

          <el-divider content-position="left">交易信息</el-divider>
          <el-form-item label="售价" prop="price">
            <el-input-number v-model="form.price" :min="0" :precision="2" />
          </el-form-item>
          <el-form-item label="原价">
            <el-input-number v-model="form.originalPrice" :min="0" :precision="2" />
          </el-form-item>
          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="form.stock" :min="0" />
          </el-form-item>
          <el-form-item label="单位">
            <el-input v-model="form.unit" placeholder="例如：台、套" />
          </el-form-item>
          <el-form-item label="运费">
            <el-select v-model="form.freightType" clearable placeholder="请选择运费配置">
              <el-option label="包邮" :value="1" />
              <el-option label="固定运费" :value="2" />
              <el-option label="运费待确认" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="运费说明">
            <el-input v-model="form.freightDesc" placeholder="例如：大件物流，运费下单前确认" />
          </el-form-item>
          <el-form-item label="服务承诺">
            <el-input v-model="form.servicePromise" placeholder="例如：7 天售后响应、验机发货" />
          </el-form-item>

          <el-divider content-position="left">硬件配置</el-divider>
          <el-form-item label="灯光系统">
            <el-radio-group v-model="form.hasLights">
              <el-radio :label="1">有</el-radio>
              <el-radio :label="0">无</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="控制系统">
            <el-radio-group v-model="form.controlSystem">
              <el-radio :label="1">有</el-radio>
              <el-radio :label="0">无</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="爪力调节">
            <el-radio-group v-model="form.clawAdjust">
              <el-radio :label="1">可调节</el-radio>
              <el-radio :label="0">不可调</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-divider content-position="left">销售与适用信息</el-divider>
          <el-form-item label="支付方式">
            <el-select v-model="form.payType" placeholder="请选择支付方式">
              <el-option label="投币" value="投币" />
              <el-option label="扫码" value="扫码" />
              <el-option label="投币+扫码" value="投币+扫码" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.goodsType === 3" label="成色">
            <el-select v-model="form.conditionGrade" placeholder="请选择成色">
              <el-option label="99新" value="99新" />
              <el-option label="95新" value="95新" />
              <el-option label="9成新" value="9成新" />
              <el-option label="8成新" value="8成新" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.goodsType === 3" label="使用时长">
            <el-input-number v-model="form.usageHours" :min="0" />
          </el-form-item>
          <el-form-item label="质保天数">
            <el-input-number v-model="form.warrantyDays" :min="0" />
          </el-form-item>
          <el-form-item label="设备种类">
            <el-select v-model="form.deviceType" placeholder="请选择设备种类">
              <el-option label="抓娃娃机" value="抓娃娃机" />
              <el-option label="礼品机" value="礼品机" />
              <el-option label="弹珠机" value="弹珠机" />
              <el-option label="赛车机" value="赛车机" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>

          <el-divider content-position="left">位置与描述</el-divider>
          <el-form-item label="省份">
            <el-select v-model="form.province" placeholder="请选择省份" @change="handleProvinceChange">
              <el-option v-for="item in provinces" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="城市">
            <el-select v-model="form.city" placeholder="请选择城市" :disabled="!form.province">
              <el-option v-for="item in cities" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="商品描述">
            <el-input v-model="form.goodsDesc" type="textarea" :rows="4" placeholder="请输入商品描述" />
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <aside class="quality-side">
      <el-card shadow="never" class="quality-card">
        <template #header>
          <div class="side-title">
            <span>发布质量</span>
            <strong>{{ qualitySummary.score }}%</strong>
          </div>
        </template>
        <el-alert
          v-if="blockingQualityItems.length"
          type="error"
          :closable="false"
          show-icon
          :title="`还有 ${blockingQualityItems.length} 项必须处理后才能上架`"
        />
        <el-alert v-else type="success" :closable="false" show-icon title="阻断项已通过，可以提交上架" />

        <div class="quality-list">
          <div v-for="item in blockingQualityItems" :key="item.key" class="quality-item blocker">
            <el-tag type="danger">必须处理</el-tag>
            <div>
              <strong>{{ item.label }}</strong>
              <p>{{ item.message }}</p>
            </div>
          </div>
          <div v-for="item in riskQualityItems" :key="item.key" class="quality-item risk">
            <el-tag type="warning">风险项</el-tag>
            <div>
              <strong>{{ item.label }}</strong>
              <p>{{ item.message }}</p>
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="never" class="preview-card">
        <template #header>
          <div class="side-title">
            <span>前台预览</span>
            <el-segmented v-model="previewMode" :options="previewOptions" size="small" />
          </div>
        </template>

        <div v-if="previewMode === 'card'" class="mini-card-preview">
          <div v-if="previewImages[0]" class="preview-image" :style="{ backgroundImage: `url(${previewImages[0]})` }" />
          <div v-else class="preview-image empty">待上传主图</div>
          <div class="preview-name">{{ form.goodsName || '商品名称待完善' }}</div>
          <div class="preview-price">¥{{ normalizedPrice }}</div>
          <div class="preview-meta">库存 {{ normalizedStock }} · {{ freightText }}</div>
          <div class="preview-tags">
            <span v-if="form.servicePromise">服务承诺</span>
            <span v-if="form.conditionGrade">{{ form.conditionGrade }}</span>
            <span v-if="form.videoUrl">视频</span>
          </div>
        </div>

        <div v-else class="detail-preview">
          <div v-if="previewImages[0]" class="detail-hero" :style="{ backgroundImage: `url(${previewImages[0]})` }" />
          <div v-else class="detail-hero empty">详情首屏主图</div>
          <div class="preview-price">¥{{ normalizedPrice }}</div>
          <h3>{{ form.goodsName || '商品名称待完善' }}</h3>
          <p>{{ form.goodsDesc || '商品描述待完善，前台会影响用户理解商品状态。' }}</p>
          <div class="detail-row">库存：{{ normalizedStock }}</div>
          <div class="detail-row">运费：{{ freightText }}</div>
          <el-button type="primary" :disabled="normalizedStock <= 0">
            {{ normalizedStock <= 0 ? '缺货不可购买' : buyButtonText }}
          </el-button>
        </div>
      </el-card>
    </aside>

    <div class="form-actions">
      <el-button @click="$router.back()">返回</el-button>
      <el-button @click="handleSaveDraft">保存草稿</el-button>
      <el-button type="primary" @click="handlePublish">提交上架</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { getCategoryList, getGoodsDetail, updateGoods } from '@/api/goods'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const categories = ref([])
const cities = ref([])
const previewMode = ref('card')
const previewOptions = [
  { label: '商品卡片', value: 'card' },
  { label: '详情首屏', value: 'detail' }
]

const provinces = ['广东', '浙江', '江苏', '四川', '河南', '山东', '湖北', '湖南', '福建', '安徽']
const cityMap = {
  广东: ['广州', '深圳', '东莞', '佛山', '珠海'],
  浙江: ['杭州', '宁波', '温州', '金华'],
  江苏: ['南京', '苏州', '无锡', '常州'],
  四川: ['成都', '绵阳', '德阳'],
  河南: ['郑州', '洛阳', '开封'],
  山东: ['济南', '青岛', '烟台'],
  湖北: ['武汉', '宜昌', '襄阳'],
  湖南: ['长沙', '株洲', '湘潭'],
  福建: ['福州', '厦门', '泉州'],
  安徽: ['合肥', '芜湖', '蚌埠']
}

const createDefaultForm = () => ({
  id: '',
  goodsName: '',
  goodsType: 1,
  categoryId: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  unit: '台',
  images: '',
  videoUrl: '',
  goodsDesc: '',
  brand: '',
  model: '',
  hasLights: 0,
  controlSystem: 0,
  clawAdjust: 0,
  payType: '',
  freightType: '',
  freightDesc: '',
  servicePromise: '',
  conditionGrade: '',
  usageHours: 0,
  warrantyDays: 0,
  deviceType: '',
  province: '',
  city: '',
  status: 0
})

const form = reactive(createDefaultForm())

const rules = {
  goodsName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  goodsType: [{ required: true, message: '请选择商品类型', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  images: [{ required: true, message: '请至少配置 1 张商品主图', trigger: 'blur' }]
}

const previewImages = computed(() =>
  String(form.images || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
)
const normalizedPrice = computed(() => Number(form.price || 0).toFixed(2))
const normalizedStock = computed(() => Number(form.stock || 0))
const freightText = computed(() => {
  if (form.freightType === 1) return '包邮'
  if (form.freightType === 2) return form.freightDesc || '固定运费'
  if (form.freightType === 3) return form.freightDesc || '运费待确认'
  return '运费待配置'
})
const buyButtonText = computed(() => (form.freightType === 3 ? '确认运费后购买' : '立即购买'))

const blockingQualityItems = computed(() => {
  const items = []
  if (!String(form.goodsName || '').trim()) items.push({ key: 'name', label: '名称', message: '请填写商品名称。' })
  if (!form.categoryId) items.push({ key: 'category', label: '分类', message: '请选择商品分类，便于前台归类展示。' })
  if (Number(form.price || 0) <= 0) items.push({ key: 'price', label: '价格', message: '售价必须大于 0，避免前台展示为免费商品。' })
  if (Number(form.stock || 0) <= 0) items.push({ key: 'stock', label: '库存', message: '库存为 0 时不可上架，可先保存为草稿。' })
  if (!previewImages.value.length) items.push({ key: 'image', label: '主图', message: '请至少配置 1 张商品主图。' })
  return items
})

const riskQualityItems = computed(() => {
  const items = []
  if (!form.freightType) items.push({ key: 'freight', label: '运费', message: '建议配置包邮、固定运费或运费待确认说明。' })
  if (String(form.goodsDesc || '').trim().length < 20) items.push({ key: 'desc', label: '描述', message: '商品描述少于 20 字，可能影响用户理解。' })
  if (!String(form.servicePromise || '').trim()) items.push({ key: 'service', label: '服务承诺', message: '建议补充售后、验机或发货承诺。' })
  if (!String(form.videoUrl || '').trim()) items.push({ key: 'video', label: '视频', message: '建议补充视频或验机视频提升可信度。' })
  return items
})

const qualitySummary = computed(() => {
  const score = Math.max(0, 100 - blockingQualityItems.value.length * 18 - riskQualityItems.value.length * 7)
  return { score, blockers: blockingQualityItems.value.length, risks: riskQualityItems.value.length }
})

const handleProvinceChange = (value) => {
  form.city = ''
  cities.value = cityMap[value] || []
}

const loadCategories = async () => {
  const res = await getCategoryList()
  categories.value = res.data || []
}

const loadGoodsDetail = async () => {
  const res = await getGoodsDetail(route.params.id)
  Object.assign(form, createDefaultForm(), res.data || {})
  if (form.province) {
    cities.value = cityMap[form.province] || []
  }
}

const assertPublishQuality = () => {
  if (blockingQualityItems.value.length > 0) {
    ElMessage.error(`还有 ${blockingQualityItems.value.length} 项必须处理后才能上架`)
    throw new Error('GOODS_QUALITY_BLOCKED')
  }
}

const handleSaveDraft = async () => {
  await updateGoods({ ...form, status: form.status || 0 })
  ElMessage.success('保存草稿成功')
  router.push('/goods')
}

const handlePublish = async () => {
  await formRef.value.validate()
  assertPublishQuality()
  await updateGoods({ ...form, status: 1 })
  ElMessage.success('商品已提交上架')
  router.push('/goods')
}

onMounted(() => {
  Promise.all([loadCategories(), loadGoodsDetail()]).catch(() => {})
})
</script>

<style scoped>
.goods-quality-workbench {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: 16px;
  padding-bottom: 76px;
}

.card-header,
.side-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-header span {
  color: var(--cd-title);
  font-size: 20px;
  font-weight: 700;
}

.card-header p {
  margin: 6px 0 0;
  color: var(--cd-muted);
  font-size: 13px;
}

.publish-form {
  max-width: 840px;
}

:deep(.el-input),
:deep(.el-select) {
  max-width: 420px;
}

:deep(.el-textarea) {
  max-width: 620px;
}

.quality-side {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.quality-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 14px;
}

.quality-item {
  display: grid;
  grid-template-columns: 82px minmax(0, 1fr);
  gap: 10px;
  padding: 10px;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
}

.quality-item p {
  margin: 4px 0 0;
  color: var(--cd-muted);
  font-size: 12px;
  line-height: 1.5;
}

.mini-card-preview,
.detail-preview {
  border: 1px solid var(--cd-line);
  border-radius: 8px;
  background: #fff;
  overflow: hidden;
}

.preview-image,
.detail-hero {
  height: 220px;
  background-position: center;
  background-size: cover;
}

.preview-image.empty,
.detail-hero.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--cd-muted);
  background: #f2f4f7;
}

.preview-name,
.detail-preview h3 {
  margin: 12px 12px 6px;
  color: var(--cd-title);
  font-weight: 700;
  line-height: 1.4;
}

.preview-price {
  margin: 0 12px 6px;
  color: var(--cd-primary);
  font-size: 20px;
  font-weight: 800;
}

.preview-meta,
.detail-row,
.detail-preview p {
  margin: 0 12px 10px;
  color: var(--cd-muted);
  font-size: 13px;
}

.preview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin: 0 12px 12px;
}

.preview-tags span {
  padding: 3px 8px;
  border-radius: 999px;
  color: var(--cd-primary);
  background: var(--cd-primary-soft);
  font-size: 12px;
}

.detail-preview .el-button {
  width: calc(100% - 24px);
  margin: 4px 12px 12px;
}

.form-actions {
  position: fixed;
  right: 20px;
  bottom: 0;
  left: 20px;
  z-index: 5;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 14px 20px;
  background: rgba(255, 255, 255, 0.96);
  border-top: 1px solid var(--cd-line);
}
</style>
