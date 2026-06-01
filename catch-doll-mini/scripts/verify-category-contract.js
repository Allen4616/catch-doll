import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const categorySource = fs.readFileSync(path.join(projectRoot, 'src/pages/category/category.vue'), 'utf8')

const checks = [
  {
    name: 'category page has a red top navigation and search entry',
    pass: categorySource.includes('category-topbar') &&
      categorySource.includes('search-bar') &&
      categorySource.includes('searchKeyword')
  },
  {
    name: 'category page renders brand information and notice strip',
    pass: categorySource.includes('brand-card') &&
      categorySource.includes('notice-strip') &&
      categorySource.includes('brandStats')
  },
  {
    name: 'category page uses a left vertical category menu',
    pass: categorySource.includes('category-layout') &&
      categorySource.includes('category-menu') &&
      categorySource.includes('activeCategoryId') &&
      categorySource.includes('selectCategory')
  },
  {
    name: 'category page loads and renders goods for the active category',
    pass: categorySource.includes('api.goodsList') &&
      categorySource.includes('visibleGoods') &&
      categorySource.includes('loadGoods') &&
      categorySource.includes("categoryId: activeCategoryId.value")
  },
  {
    name: 'category page keeps keyword and category linked in goodsList params',
    pass: categorySource.includes('buildGoodsListParams') &&
      categorySource.includes('keyword: normalizedKeyword.value') &&
      categorySource.includes('categoryId: activeCategoryId.value') &&
      categorySource.includes('status: 1') &&
      categorySource.includes('api.goodsList(buildGoodsListParams()')
  },
  {
    name: 'category page passes advanced filter params through to goodsList',
    pass: categorySource.includes('filters = ref') &&
      categorySource.includes('minPrice') &&
      categorySource.includes('maxPrice') &&
      categorySource.includes('inStock') &&
      categorySource.includes('certified') &&
      categorySource.includes('freightType') &&
      categorySource.includes('goodsType')
  },
  {
    name: 'category page supports comprehensive, price, and sales sorting params',
    pass: categorySource.includes('sortOptions') &&
      categorySource.includes('comprehensive') &&
      categorySource.includes('price_asc') &&
      categorySource.includes('price_desc') &&
      categorySource.includes('sales') &&
      categorySource.includes('sortBy: activeSort.value')
  },
  {
    name: 'category page exposes filter drawer, selected chips, and clear filter actions',
    pass: categorySource.includes('filter-drawer') &&
      categorySource.includes('selectedFilterChips') &&
      categorySource.includes('removeFilterChip') &&
      categorySource.includes('clearFilters') &&
      categorySource.includes('applyFilters')
  },
  {
    name: 'category page has safe frontend fallback filtering and sorting without fake data',
    pass: categorySource.includes('applyLocalFallback') &&
      categorySource.includes('normalizeGoods') &&
      categorySource.includes('filterByAdvancedCriteria') &&
      categorySource.includes('sortGoodsLocally') &&
      !categorySource.includes('mockGoods') &&
      !categorySource.includes('fakeGoods')
  },
  {
    name: 'category page empty state can clear filters without losing category or keyword',
    pass: categorySource.includes('hasActiveFilters') &&
      categorySource.includes('@click="clearFilters"') &&
      categorySource.includes('清空筛选') &&
      categorySource.includes('clearFilters = async ()')
  },
  {
    name: 'category page supports goods detail and cart quick actions',
    pass: categorySource.includes("'/pages/goods/detail?id='") &&
      categorySource.includes("'/pages/cart/cart'") &&
      categorySource.includes('cart-fab') &&
      categorySource.includes('addToCart')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} mini-program category page contract checks.`)
