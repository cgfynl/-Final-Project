<template>
  <section class="products-container">
    <!-- 1. 淘宝/拼多多式大搜索框 -->
    <div v-if="!compact" class="search-banner-area">
      <div class="search-wrap">
        <el-input
          v-model="keyword"
          clearable
          placeholder="百亿补贴：输入您心仪的爆款商品..."
          class="large-search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
      </div>
    </div>

    <!-- 2. 分类筛选 & 排序栏 -->
    <div v-if="!compact" class="toolbar-enhanced">
      <div class="filter-group">
        <span class="filter-label">商品分类：</span>
        <el-radio-group v-model="categoryId" size="default" @change="handleFilterChange">
          <el-radio-button :value="undefined">全部分类</el-radio-button>
          <el-radio-button v-for="cat in categories" :key="cat.id" :value="cat.id">
            {{ cat.name }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="sort-group">
        <span class="filter-label">排序方式：</span>
        <el-radio-group v-model="sort" size="default" @change="handleFilterChange">
          <el-radio-button value="">默认</el-radio-button>
          <el-radio-button value="sales">🔥 销量优先</el-radio-button>
          <el-radio-button value="priceAsc">￥ 价格从低到高</el-radio-button>
          <el-radio-button value="priceDesc">￥ 价格从高到低</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 3. 商品列表展示 -->
    <div v-if="products.length === 0" class="empty-panel panel">
      <el-empty description="没有找到相关商品，换个关键词搜搜看吧~" />
    </div>
    
    <div v-else class="product-grid">
      <article v-for="product in products" :key="product.id" class="product-card" @click="$router.push(`/products/${product.id}`)">
        <div class="card-img-container">
          <img :src="product.imageUrl || fallbackImage" :alt="product.name" @error="onImageError" />
          <span v-if="product.sales > 100" class="hot-badge">爆款</span>
        </div>
        <div class="product-body">
          <div class="product-tags">
            <span class="pdd-tag pdd-tag-subsidy">百亿补贴</span>
            <span class="pdd-tag pdd-tag-ship">包邮</span>
          </div>
          <p class="product-name">{{ product.name }}</p>
          <div class="card-footer">
            <span class="price">{{ product.price }}</span>
            <span class="muted">已拼 {{ product.sales }} 件</span>
          </div>
          <div class="card-action-bar">
            <span class="group-btn-mock">去拼单 ></span>
          </div>
        </div>
      </article>
    </div>

    <!-- 分页 -->
    <el-pagination
      v-if="!compact && products.length > 0"
      v-model:current-page="page"
      :page-size="size"
      :total="total"
      background
      layout="prev, pager, next"
      class="pdd-pagination"
      @current-change="load"
    />
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { http } from '../api/http'
import { fallbackImage, onImageError } from '../utils/image'

const props = defineProps<{ compact?: boolean }>()
const route = useRoute()

const categories = ref<any[]>([])
const products = ref<any[]>([])
const categoryId = ref<number>()
const keyword = ref('')
const sort = ref('')
const page = ref(1)
const size = ref(props.compact ? 8 : 12) // 紧凑版显示 8 条，完整版显示 12 条
const total = ref(0)

async function loadCategories() {
  categories.value = await http.get('/categories')
}

async function load() {
  const data = await http.get<any, any>('/products', {
    params: {
      categoryId: categoryId.value,
      keyword: keyword.value || undefined,
      sort: sort.value || undefined,
      page: page.value,
      size: size.value
    }
  })
  products.value = data.records
  total.value = data.total
}

function handleSearch() {
  page.value = 1
  load()
}

function handleFilterChange() {
  page.value = 1
  load()
}

// 监听路由参数变化，实现首页金刚区跳转触发加载
watch(
  () => route.query,
  (newQuery) => {
    if (props.compact) return // 首页紧凑版不受此影响
    categoryId.value = newQuery.categoryId ? Number(newQuery.categoryId) : undefined
    sort.value = (newQuery.sort as string) || ''
    page.value = 1
    load()
  },
  { deep: true }
)

onMounted(async () => {
  // 首次进入时，将路由的 query 参数同步至本地
  if (!props.compact) {
    categoryId.value = route.query.categoryId ? Number(route.query.categoryId) : undefined
    sort.value = (route.query.sort as string) || ''
  }
  await loadCategories()
  await load()
})
</script>

<style scoped>
.products-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 淘宝大搜索框样式 */
.search-banner-area {
  display: flex;
  justify-content: center;
  padding: 32px 0 16px;
  background: linear-gradient(180deg, #fff2f0 0%, var(--pdd-bg) 100%);
  border-radius: var(--pdd-radius);
}

.search-wrap {
  display: flex;
  width: 100%;
  max-width: 650px;
  box-shadow: 0 4px 20px rgba(224, 46, 36, 0.08);
  border-radius: 30px;
  overflow: hidden;
}

.large-search-input :deep(.el-input__wrapper) {
  height: 50px;
  font-size: 16px;
  border: 2px solid var(--pdd-red);
  border-right: none;
  border-radius: 30px 0 0 30px;
  padding-left: 20px;
}

.large-search-input :deep(.el-input__wrapper).is-focus {
  box-shadow: none !important;
}

.search-btn {
  height: 50px;
  width: 100px;
  font-size: 16px;
  font-weight: 800;
  border-radius: 0 30px 30px 0;
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%);
  border: none;
}

/* 增强筛选栏 */
.toolbar-enhanced {
  background: #ffffff;
  padding: 20px;
  border-radius: var(--pdd-radius);
  box-shadow: var(--pdd-card-shadow);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-group,
.sort-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-label {
  font-size: 14px;
  font-weight: 700;
  color: #4a5568;
  min-width: 80px;
}

.empty-panel {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}

/* 商品卡片内部元素 */
.card-img-container {
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1;
  overflow: hidden;
}

.hot-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #ffaa00 0%, #ff5000 100%);
  color: #ffffff;
  font-size: 11px;
  font-weight: 800;
  padding: 3px 6px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.product-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.card-action-bar {
  margin-top: 12px;
  text-align: right;
}

.group-btn-mock {
  display: inline-block;
  background: var(--pdd-red);
  color: #ffffff;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 10px;
  border-radius: 12px;
  box-shadow: 0 2px 6px rgba(224, 46, 36, 0.2);
}

.pdd-pagination {
  margin-top: 32px;
  justify-content: center;
}
</style>
