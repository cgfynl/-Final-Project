<template>
  <section v-loading="loading" class="detail-page">
    <div class="detail-back">
      <el-button :icon="ArrowLeft" text @click="router.back()">返回</el-button>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/products' }">商品</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product?.name || '商品详情' }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <el-empty v-if="!loading && !product" description="商品不存在或已下架" />

    <template v-if="product">
      <section class="detail-hero">
        <div class="detail-gallery">
          <img class="detail-image" :src="product.imageUrl || fallbackImage" :alt="product.name" @error="onImageError" />
          <div class="gallery-strip">
            <button class="gallery-thumb is-active" type="button" aria-label="商品主图">
              <img :src="product.imageUrl || fallbackImage" :alt="product.name" @error="onImageError" />
            </button>
            <div class="gallery-note">
              <el-icon><CollectionTag /></el-icon>
              <span>{{ categoryName }}</span>
            </div>
          </div>
        </div>

        <div class="detail-summary">
          <div class="summary-heading">
            <el-tag :type="stockTagType" effect="light">{{ stockText }}</el-tag>
            <el-tag effect="plain">销量 {{ product.sales }}</el-tag>
          </div>

          <h1>{{ product.name }}</h1>
          <p class="summary-desc">{{ product.description || '精选商城好物，适合课堂演示与日常采购场景。' }}</p>

          <div class="price-panel">
            <span class="price-label">活动价</span>
            <strong class="detail-price">{{ formatPrice(product.price) }}</strong>
            <span class="price-extra">库存 {{ product.stock }} 件</span>
          </div>

          <div class="service-list" aria-label="商品服务">
            <div v-for="item in services" :key="item.title" class="service-item">
              <el-icon><component :is="item.icon" /></el-icon>
              <div>
                <strong>{{ item.title }}</strong>
                <span>{{ item.desc }}</span>
              </div>
            </div>
          </div>

          <div class="purchase-bar">
            <span class="purchase-label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="quantityMax" :disabled="isSoldOut" />
            <el-button :icon="ShoppingCart" type="primary" size="large" :disabled="isSoldOut" :loading="adding" @click="addCart">
              加入购物车
            </el-button>
            <el-button size="large" :disabled="isSoldOut" :loading="buying" @click="buyNow">立即购买</el-button>
          </div>

          <div class="summary-metrics">
            <div>
              <span>配送</span>
              <strong>48 小时内发货</strong>
            </div>
            <div>
              <span>保障</span>
              <strong>模拟支付演示</strong>
            </div>
            <div>
              <span>分类</span>
              <strong>{{ categoryName }}</strong>
            </div>
          </div>
        </div>
      </section>

      <section class="detail-content">
        <div class="detail-main">
          <el-tabs v-model="activeTab" class="detail-tabs">
            <el-tab-pane label="商品介绍" name="detail">
              <div class="copy-block">
                <h2>商品亮点</h2>
                <p>{{ product.description || '该商品暂无详细说明，管理员可以在后台补充更完整的商品文案。' }}</p>
                <ul class="feature-list">
                  <li v-for="feature in features" :key="feature">
                    <el-icon><Check /></el-icon>
                    <span>{{ feature }}</span>
                  </li>
                </ul>
              </div>
            </el-tab-pane>
            <el-tab-pane label="规格参数" name="spec">
              <dl class="spec-grid">
                <div>
                  <dt>商品编号</dt>
                  <dd>FH-{{ product.id }}</dd>
                </div>
                <div>
                  <dt>所属分类</dt>
                  <dd>{{ categoryName }}</dd>
                </div>
                <div>
                  <dt>当前库存</dt>
                  <dd>{{ product.stock }} 件</dd>
                </div>
                <div>
                  <dt>累计销量</dt>
                  <dd>{{ product.sales }} 件</dd>
                </div>
                <div>
                  <dt>上架状态</dt>
                  <dd>{{ product.status === 'ON_SHELF' ? '在售' : '已下架' }}</dd>
                </div>
                <div>
                  <dt>更新时间</dt>
                  <dd>{{ formatDate(product.updatedAt || product.createdAt) }}</dd>
                </div>
              </dl>
            </el-tab-pane>
            <el-tab-pane label="配送与售后" name="service">
              <div class="timeline-list">
                <div v-for="item in flow" :key="item.title">
                  <span>{{ item.step }}</span>
                  <div>
                    <strong>{{ item.title }}</strong>
                    <p>{{ item.desc }}</p>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <aside class="detail-side">
          <h2>购买提示</h2>
          <p>登录后可加入购物车并生成订单，支付流程为课程演示用的模拟支付。</p>
          <div class="side-actions">
            <el-button type="primary" plain @click="router.push('/cart')">查看购物车</el-button>
            <el-button plain @click="router.push('/orders')">我的订单</el-button>
          </div>
        </aside>
      </section>

      <section v-if="relatedProducts.length" class="related-section">
        <div class="section-title">
          <h2>同类推荐</h2>
          <span>看看这些也不错</span>
        </div>
        <div class="related-grid">
          <article v-for="item in relatedProducts" :key="item.id" class="related-card" @click="goProduct(item.id)">
            <img :src="item.imageUrl || fallbackImage" :alt="item.name" @error="onImageError" />
            <div>
              <strong>{{ item.name }}</strong>
              <p>{{ formatPrice(item.price) }}</p>
            </div>
          </article>
        </div>
      </section>
    </template>
  </section>
</template>

<script setup lang="ts">
import { computed, markRaw, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Check,
  CollectionTag,
  CreditCard,
  Refresh,
  ShoppingCart,
  Star,
  Van
} from '@element-plus/icons-vue'
import { http } from '../api/http'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import { fallbackImage, onImageError } from '../utils/image'

interface Product {
  id: number
  categoryId: number
  name: string
  price: number | string
  stock: number
  sales: number
  imageUrl: string
  description?: string
  status?: string
  createdAt?: string
  updatedAt?: string
}

interface Category {
  id: number
  name: string
}

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const cart = useCartStore()

const product = ref<Product>()
const categories = ref<Category[]>([])
const relatedProducts = ref<Product[]>([])
const quantity = ref(1)
const activeTab = ref('detail')
const loading = ref(false)
const adding = ref(false)
const buying = ref(false)

const services = [
  { icon: markRaw(Van), title: '快速配送', desc: '下单后尽快安排发货' },
  { icon: markRaw(CreditCard), title: '模拟支付', desc: '完整订单演示闭环' },
  { icon: markRaw(Refresh), title: '库存同步', desc: '下单后自动扣减库存' },
  { icon: markRaw(Star), title: '精选好物', desc: '适合商城系统演示' }
]

const flow = [
  { step: '01', title: '加入购物车', desc: '选择数量后加入购物车，购物车会实时计算商品小计和合计金额。' },
  { step: '02', title: '提交订单', desc: '订单由当前用户购物车生成，系统会校验库存并写入订单明细。' },
  { step: '03', title: '完成支付', desc: '点击支付后订单状态从待支付变为已支付，便于展示完整交易流程。' }
]

const categoryName = computed(() => {
  return categories.value.find((item) => item.id === product.value?.categoryId)?.name || '精选商品'
})

const quantityMax = computed(() => Math.max(1, Math.min(product.value?.stock || 1, 99)))
const isSoldOut = computed(() => !product.value || product.value.stock <= 0)
const stockText = computed(() => (isSoldOut.value ? '暂时缺货' : product.value!.stock <= 5 ? '库存紧张' : '现货在售'))
const stockTagType = computed(() => (isSoldOut.value ? 'danger' : product.value!.stock <= 5 ? 'warning' : 'success'))

const features = computed(() => {
  const name = product.value?.name || '商品'
  const category = categoryName.value
  return [
    `${category}分类精选，适合快速浏览、加购、下单的演示场景。`,
    `当前库存 ${product.value?.stock || 0} 件，销量 ${product.value?.sales || 0} 件，便于展示库存与销量联动。`,
    `${name}支持购物车数量调整，下单后自动同步订单与商品数据。`
  ]
})

function formatPrice(value: Product['price']) {
  const amount = Number(value || 0)
  return `￥${amount.toFixed(2)}`
}

function formatDate(value?: string) {
  if (!value) return '暂无'
  return value.replace('T', ' ').slice(0, 16)
}

function requireLogin() {
  if (auth.isLogin) return true
  router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
  return false
}

async function addCart() {
  if (!product.value || !requireLogin()) return
  adding.value = true
  try {
    await cart.add(product.value.id, quantity.value)
    ElMessage.success('已加入购物车')
  } finally {
    adding.value = false
  }
}

async function buyNow() {
  if (!product.value || !requireLogin()) return
  buying.value = true
  try {
    await cart.add(product.value.id, quantity.value)
    ElMessage.success('已加入购物车，请确认订单')
    router.push('/cart')
  } finally {
    buying.value = false
  }
}

async function loadRelated(current: Product) {
  const data = await http.get<any, { records: Product[] }>('/products', {
    params: { categoryId: current.categoryId, size: 5 }
  })
  relatedProducts.value = data.records.filter((item) => item.id !== current.id).slice(0, 4)
}

async function loadDetail() {
  loading.value = true
  try {
    const [categoryData, detailData] = await Promise.all([
      http.get<any, Category[]>('/categories'),
      http.get<any, Product>(`/products/${route.params.id}`)
    ])
    categories.value = categoryData
    product.value = detailData
    quantity.value = 1
    activeTab.value = 'detail'
    await loadRelated(detailData)
  } finally {
    loading.value = false
  }
}

function goProduct(id: number) {
  router.push(`/products/${id}`)
}

onMounted(loadDetail)
watch(() => route.params.id, loadDetail)
</script>

<style scoped>
.detail-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-back {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.detail-hero,
.detail-content,
.related-section {
  background: #ffffff;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
}

.detail-hero {
  display: grid;
  grid-template-columns: minmax(280px, 480px) 1fr;
  gap: 30px;
  padding: 24px;
}

.detail-gallery {
  min-width: 0;
}

.detail-image {
  border-radius: 8px;
  border: 1px solid #edf1f6;
}

.gallery-strip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-top: 14px;
}

.gallery-thumb {
  width: 76px;
  height: 58px;
  padding: 0;
  overflow: hidden;
  cursor: pointer;
  background: #ffffff;
  border: 2px solid #1167b1;
  border-radius: 8px;
}

.gallery-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.gallery-note {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #56657a;
  font-size: 14px;
}

.detail-summary {
  min-width: 0;
}

.summary-heading {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}

.detail-summary h1 {
  margin: 0;
  color: #172033;
  font-size: 30px;
  line-height: 1.25;
}

.summary-desc {
  margin: 14px 0 18px;
  color: #56657a;
  line-height: 1.8;
}

.price-panel {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 12px;
  padding: 16px;
  background: #fff6f4;
  border-radius: 8px;
}

.price-label {
  color: #8a4d43;
  font-weight: 700;
}

.detail-price {
  color: #d04437;
  font-size: 32px;
}

.price-extra {
  color: #718096;
}

.service-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 18px 0;
}

.service-item {
  display: flex;
  gap: 10px;
  padding: 12px;
  background: #f7f9fc;
  border-radius: 8px;
}

.service-item .el-icon {
  flex: 0 0 auto;
  margin-top: 3px;
  color: #1167b1;
  font-size: 18px;
}

.service-item strong,
.service-item span {
  display: block;
}

.service-item strong {
  color: #243042;
  font-size: 14px;
}

.service-item span {
  margin-top: 4px;
  color: #718096;
  font-size: 13px;
}

.purchase-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  padding-top: 4px;
}

.purchase-label {
  color: #56657a;
  font-weight: 700;
}

.summary-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid #edf1f6;
}

.summary-metrics span,
.summary-metrics strong {
  display: block;
}

.summary-metrics span {
  color: #718096;
  font-size: 13px;
}

.summary-metrics strong {
  margin-top: 4px;
  color: #243042;
}

.detail-content {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
  padding: 22px 24px;
}

.detail-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.copy-block h2,
.detail-side h2,
.section-title h2 {
  margin: 0;
  color: #172033;
  font-size: 20px;
}

.copy-block p,
.detail-side p {
  color: #56657a;
  line-height: 1.8;
}

.feature-list {
  display: grid;
  gap: 12px;
  padding: 0;
  margin: 18px 0 0;
  list-style: none;
}

.feature-list li {
  display: flex;
  gap: 10px;
  color: #243042;
  line-height: 1.7;
}

.feature-list .el-icon {
  flex: 0 0 auto;
  margin-top: 4px;
  color: #27a05e;
}

.spec-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0;
  margin: 0;
  border: 1px solid #edf1f6;
  border-radius: 8px;
  overflow: hidden;
}

.spec-grid div {
  display: grid;
  grid-template-columns: 110px 1fr;
  min-height: 46px;
  border-bottom: 1px solid #edf1f6;
}

.spec-grid div:nth-last-child(-n + 2) {
  border-bottom: 0;
}

.spec-grid dt,
.spec-grid dd {
  display: flex;
  align-items: center;
  margin: 0;
  padding: 10px 12px;
}

.spec-grid dt {
  color: #718096;
  background: #f7f9fc;
}

.spec-grid dd {
  color: #243042;
}

.timeline-list {
  display: grid;
  gap: 16px;
}

.timeline-list > div {
  display: flex;
  gap: 14px;
}

.timeline-list span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  color: #1167b1;
  font-weight: 800;
  background: #e7f1fb;
  border-radius: 50%;
}

.timeline-list strong {
  color: #243042;
}

.timeline-list p {
  margin: 6px 0 0;
  color: #56657a;
  line-height: 1.7;
}

.detail-side {
  padding-left: 24px;
  border-left: 1px solid #edf1f6;
}

.side-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 16px;
}

.side-actions .el-button {
  width: 100%;
  margin-left: 0;
}

.related-section {
  padding: 22px 24px 24px;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.section-title span {
  color: #718096;
}

.related-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.related-card {
  overflow: hidden;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  transition: border-color 0.2s ease, transform 0.2s ease;
}

.related-card:hover {
  border-color: #1167b1;
  transform: translateY(-2px);
}

.related-card img {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
  background: #e9eef5;
}

.related-card div {
  padding: 12px;
}

.related-card strong {
  display: block;
  min-height: 42px;
  color: #243042;
}

.related-card p {
  margin: 8px 0 0;
  color: #d04437;
  font-weight: 800;
}

@media (max-width: 900px) {
  .detail-hero,
  .detail-content {
    grid-template-columns: 1fr;
  }

  .detail-side {
    padding-left: 0;
    border-left: 0;
    border-top: 1px solid #edf1f6;
    padding-top: 20px;
  }

  .related-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .detail-back,
  .section-title {
    align-items: flex-start;
    flex-direction: column;
  }

  .detail-hero,
  .detail-content,
  .related-section {
    padding: 16px;
  }

  .detail-summary h1 {
    font-size: 24px;
  }

  .detail-price {
    font-size: 28px;
  }

  .service-list,
  .summary-metrics,
  .spec-grid,
  .related-grid {
    grid-template-columns: 1fr;
  }

  .spec-grid div,
  .spec-grid div:nth-last-child(-n + 2) {
    border-bottom: 1px solid #edf1f6;
  }

  .spec-grid div:last-child {
    border-bottom: 0;
  }

  .purchase-bar .el-button {
    width: 100%;
    margin-left: 0;
  }
}
</style>
