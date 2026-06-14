<template>
  <section v-loading="loading" class="detail-page-container">
    <!-- 1. 面包屑与返回 -->
    <div class="detail-back">
      <el-button :icon="ArrowLeft" text @click="router.back()">返回前页</el-button>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/products' }">商品列表</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product?.name || '商品详情' }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 商品不存在 -->
    <el-empty v-if="!loading && !product" description="商品不存在或已下架" />

    <template v-if="product">
      <!-- 2. 主体展示区 -->
      <section class="detail-hero-box">
        <!-- 左侧正方形主图展示 (轮播图) -->
        <div class="detail-gallery-area">
          <el-carousel trigger="click" height="400px" indicator-position="outside" class="gallery-carousel">
            <el-carousel-item v-for="(img, idx) in detailImages" :key="idx">
              <img :src="img" :alt="product.name" class="carousel-img" @error="onImageError" />
            </el-carousel-item>
          </el-carousel>
          <div class="gallery-bottom-strip">
            <el-tag size="large" type="info" effect="plain" class="cat-badge">
              🏷️ {{ categoryName }}
            </el-tag>
            <span class="view-count">🔥 {{ product.sales * 3 + 12 }}人正在看</span>
          </div>
        </div>

        <!-- 右侧商品核心数据与秒杀信息 -->
        <div class="detail-summary-area">
          <!-- 百亿补贴秒杀条 -->
          <div class="flash-banner">
            <div class="flash-title">
              <span class="flash-icon">⚡</span>
              <strong>百亿补贴 · 限时特惠</strong>
            </div>
            <div class="flash-time">
              <span>距结束仅剩</span>
              <div class="countdown-boxes">
                <span class="time-box">{{ countdown.h }}</span>:
                <span class="time-box">{{ countdown.m }}</span>:
                <span class="time-box">{{ countdown.s }}</span>
              </div>
            </div>
          </div>

          <!-- 商品价格与基本说明 -->
          <div class="summary-body">
            <h1 class="prod-title">{{ product.name }}</h1>
            <p class="prod-desc">{{ product.description || '精选商城优质好物，适合作为高品质生活或日常采购精选。' }}</p>

            <div class="price-panel-enhanced">
              <div class="price-main-row">
                <span class="price-type-tag">拼单价</span>
                <strong class="price-large">{{ formatPrice(product.price) }}</strong>
                <span class="price-original">单人价 {{ formatPrice(Number(product.price) * 1.15) }}</span>
              </div>
              <div class="price-meta-row">
                <el-tag :type="stockTagType" effect="dark" size="small">{{ stockText }}</el-tag>
                <span class="stock-num">全场包邮 · 剩余 {{ product.stock }} 件</span>
              </div>
            </div>

            <div class="coupon-strip-detail">
              <span class="coupon-strip-label">优惠</span>
              <div class="coupon-strip-list">
                <span v-for="coupon in coupons.slice(0, 3)" :key="coupon.id" class="coupon-pill">
                  {{ coupon.name }}
                </span>
              </div>
              <el-button type="danger" link size="small" @click="claimFirstCoupon">领券</el-button>
            </div>

            <!-- 真实拼单板块 -->
            <div v-if="!isSoldOut" class="group-buy-section">
              <div class="section-title-sm">
                <span>👥 {{ groupDeals.length || 1 }} 个拼单正在进行，可直接参与</span>
                <el-button type="danger" link size="small" @click="createGroupDeal">我要开团</el-button>
              </div>
              <div v-if="groupDeals.length === 0" class="group-buy-card">
                <div class="group-buy-user">
                  <div class="group-buy-avatar group-buy-avatar-text">团</div>
                  <span class="user-nickname">还没有人在拼，快来当团长</span>
                </div>
                <div class="group-buy-action-area">
                  <div class="group-buy-info">
                    <p>2 人成团</p>
                    <p class="time-remain">开团后 24 小时有效</p>
                  </div>
                  <el-button type="primary" size="small" round class="go-group-btn" @click="createGroupDeal">
                    发起拼单
                  </el-button>
                </div>
              </div>
              <div v-for="group in groupDeals" :key="group.id" class="group-buy-card">
                <div class="group-buy-user">
                  <div class="group-buy-avatar group-buy-avatar-text">{{ group.leaderNickname.slice(0, 1) }}</div>
                  <span class="user-nickname">{{ group.leaderNickname }} 的团</span>
                </div>
                <div class="group-buy-action-area">
                  <div class="group-buy-info">
                    <p>还差 <strong>{{ group.remainingPeople }}人</strong> 拼成</p>
                    <p class="time-remain">剩 {{ formatGroupRemain(group.expireAt) }}</p>
                  </div>
                  <el-button
                    type="primary"
                    size="small"
                    round
                    class="go-group-btn"
                    :disabled="group.joined"
                    @click="joinGroupDeal(group)"
                  >
                    {{ group.joined ? '已参与' : '去拼单' }}
                  </el-button>
                </div>
              </div>
            </div>

            <!-- 服务承诺 -->
            <div class="service-strip">
              <span class="service-dot">✓ 7天无理由退换</span>
              <span class="service-dot">✓ 48小时内发货</span>
              <span class="service-dot">✓ 极速退款</span>
              <span class="service-dot">✓ 退货包运费</span>
            </div>

            <!-- 购买控制栏 -->
            <div class="action-split">
              <button class="action-icon-btn" type="button" @click="handleToggleFavorite">
                <el-icon :color="isFavorite ? '#e02e24' : '#606f7b'" size="20">
                  <StarFilled v-if="isFavorite" />
                  <Star v-else />
                </el-icon>
                <span>{{ isFavorite ? '已收藏' : '收藏' }}</span>
              </button>
              
              <button class="action-icon-btn" type="button" @click="router.push('/cart')">
                <el-icon size="20"><ShoppingCart /></el-icon>
                <span>购物车</span>
              </button>

              <el-button
                class="btn-buy-single"
                :disabled="isSoldOut"
                @click="openPurchaseDrawer(false)"
              >
                单独购买<br /><span style="font-size:12px; font-weight:normal;">{{ formatPrice(Number(product.price) * 1.15) }}</span>
              </el-button>

              <el-button
                class="btn-buy-group"
                :disabled="isSoldOut"
                @click="openPurchaseDrawer(true)"
              >
                发起拼单<br /><span style="font-size:12px; font-weight:normal;">{{ formatPrice(product.price) }}</span>
              </el-button>
            </div>
          </div>
        </div>
      </section>

      <!-- 3. 图文详情区 -->
      <section class="detail-bottom-section">
        <div class="detail-tabs-wrapper">
          <el-tabs v-model="activeTab" type="border-card" class="pdd-tabs">
            <el-tab-pane label="宝贝详情" name="desc">
              <div class="宝贝详情-block">
                <h3>💡 商品亮点设计</h3>
                <ul class="highlight-list">
                  <li v-for="(feat, idx) in features" :key="idx">
                    <span class="dot">✦</span> {{ feat }}
                  </li>
                </ul>

                <h3 style="margin-top: 28px;">📷 宝贝细节大图</h3>
                <div class="detail-graphic-list">
                  <div v-for="(img, idx) in detailImages" :key="idx" class="graphic-img-wrap">
                    <img :src="img" :alt="product.name" class="graphic-img" @error="onImageError" />
                    <p class="img-caption">细节实拍展示 {{ idx + 1 }}</p>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="规格参数" name="spec">
              <table class="spec-table">
                <tbody>
                  <tr>
                    <th>商品编号</th>
                    <td>FH-{{ product.id }}</td>
                  </tr>
                  <tr>
                    <th>所属品类</th>
                    <td>{{ categoryName }}</td>
                  </tr>
                  <tr>
                    <th>累计销量</th>
                    <td>{{ product.sales }} 件</td>
                  </tr>
                  <tr>
                    <th>剩余库存</th>
                    <td>{{ product.stock }} 件</td>
                  </tr>
                  <tr>
                    <th>发货时效</th>
                    <td>付款后 48 小时以内</td>
                  </tr>
                  <tr>
                    <th>售后保障</th>
                    <td>模拟支付大作业演示支持</td>
                  </tr>
                </tbody>
              </table>
            </el-tab-pane>

            <el-tab-pane label="拼单保障" name="rule">
              <div class="rule-block">
                <h4>1. 什么是拼单？</h4>
                <p>拼单是拼多多/淘宝首创的一种购买方式。用户通过分享链接邀请好友或直接在商品下参与已有用户的拼单，以更低的价格买到商品。</p>
                <h4>2. 拼单失败了怎么办？</h4>
                <p>在模拟演示中，凡是点击发起拼单或单独购买，都会成功。若您真的想体验真实扣减库存逻辑，建议前往购物车内勾选生成订单，并在订单管理中进行模拟支付。</p>
              </div>
            </el-tab-pane>

            <el-tab-pane label="用户评价" name="reviews">
              <div class="reviews-block">
                <div class="reviews-summary">
                  <div>
                    <strong>{{ reviewSummary.averageRating || '0.0' }}</strong>
                    <span>综合评分</span>
                  </div>
                  <el-rate :model-value="Number(reviewSummary.averageRating || 0)" disabled allow-half />
                  <span class="muted">{{ reviewSummary.count || 0 }} 条真实评价</span>
                </div>
                <el-empty v-if="reviews.length === 0" description="暂无评价，确认收货后可以在订单页评价商品" />
                <div v-else class="review-list">
                  <div v-for="review in reviews" :key="review.id" class="review-card">
                    <div class="review-head">
                      <strong>{{ review.nickname }}</strong>
                      <span>{{ formatDate(review.createdAt) }}</span>
                    </div>
                    <el-rate :model-value="review.rating" disabled size="small" />
                    <p>{{ review.content }}</p>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <aside class="detail-sidebar">
          <div class="sidebar-title">🔥 猜你喜欢</div>
          <div class="sidebar-grid">
            <div v-for="item in relatedProducts" :key="item.id" class="side-card" @click="goProduct(item.id)">
              <img :src="item.imageUrl || fallbackImage" :alt="item.name" @error="onImageError" />
              <div class="side-body">
                <p class="side-name">{{ item.name }}</p>
                <strong class="side-price">{{ formatPrice(item.price) }}</strong>
              </div>
            </div>
          </div>
        </aside>
      </section>
    </template>

    <!-- 4. 拼单/购买属性选择抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="选择商品规格"
      direction="btt"
      size="360px"
      custom-class="purchase-drawer"
    >
      <div v-if="product" class="drawer-inner-body">
        <div class="drawer-header-prod">
          <img :src="product.imageUrl || fallbackImage" class="drawer-prod-img" alt="prod" />
          <div class="drawer-header-info">
            <strong class="drawer-price">{{ formatPrice(drawerIsGroup ? product.price : Number(product.price) * 1.15) }}</strong>
            <p class="drawer-stock">仅剩 {{ product.stock }} 件</p>
            <p class="drawer-selection">已选：数量 × {{ quantity }}</p>
          </div>
        </div>

        <div class="drawer-quantity-row">
          <span>购买数量</span>
          <el-input-number v-model="quantity" :min="1" :max="quantityMax" size="default" />
        </div>

        <div class="drawer-action-row">
          <el-button type="primary" size="large" class="drawer-submit-btn" :loading="submitting" @click="handleDrawerConfirm">
            确定
          </el-button>
        </div>
      </div>
    </el-drawer>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import { ArrowLeft, ShoppingCart, Star, StarFilled } from '@element-plus/icons-vue'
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

interface GroupDeal {
  id: number
  productId: number
  productName: string
  leaderNickname: string
  requiredPeople: number
  joinedPeople: number
  remainingPeople: number
  status: string
  expireAt: string
  joined: boolean
  memberNicknames: string[]
}

interface ReviewView {
  id: number
  productId: number
  orderId: number
  rating: number
  content: string
  nickname: string
  createdAt: string
}

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const cart = useCartStore()

const product = ref<Product>()
const categories = ref<Category[]>([])
const relatedProducts = ref<Product[]>([])
const quantity = ref(1)
const activeTab = ref('desc')
const loading = ref(false)
const submitting = ref(false)
const isFavorite = ref(false)
const groupDeals = ref<GroupDeal[]>([])
const reviews = ref<ReviewView[]>([])
const reviewSummary = ref({ productId: 0, count: 0, averageRating: 0 })
const joiningGroupId = ref<number>()
const coupons = ref<any[]>([])

// 拼单参数选择抽屉
const drawerVisible = ref(false)
const drawerIsGroup = ref(true)

// 主图轮播图 + 宝贝详情细节大图集列表
const detailImages = computed(() => {
  if (!product.value) return []
  // 模拟几张 Unsplash 大图充当宝贝多张细节图
  const mainImg = product.value.imageUrl || fallbackImage
  const baseImgs = [
    'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800', // 鞋子/红色系
    'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800', // 质感白色
    'https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=800', // 眼镜黄底
    'https://images.unsplash.com/photo-1560343090-f0409e92791a?w=800'  // 棕色皮鞋
  ]
  // 用商品的 categoryId 产生一致的图片，显得不凌乱
  const offset = (product.value.id || 0) % baseImgs.length
  return [
    mainImg,
    baseImgs[offset],
    baseImgs[(offset + 1) % baseImgs.length],
    baseImgs[(offset + 2) % baseImgs.length]
  ]
})

// 秒杀特卖倒计时
const countdown = ref({ h: '02', m: '45', s: '00' })
let mainTimer: any = null

function updateCountdown() {
  const now = new Date()
  const target = new Date()
  target.setHours(now.getHours() + 2, 45, 0, 0)
  const diff = target.getTime() - now.getTime()
  if (diff <= 0) return
  const h = Math.floor(diff / (1000 * 60 * 60))
  const m = Math.floor((diff / (1000 * 60)) % 60)
  const s = Math.floor((diff / 1000) % 60)
  countdown.value = {
    h: h.toString().padStart(2, '0'),
    m: m.toString().padStart(2, '0'),
    s: s.toString().padStart(2, '0')
  }
}

const categoryName = computed(() => {
  return categories.value.find((item) => item.id === product.value?.categoryId)?.name || '精选商品'
})

const quantityMax = computed(() => Math.max(1, Math.min(product.value?.stock || 1, 99)))
const isSoldOut = computed(() => !product.value || product.value.stock <= 0)
const stockText = computed(() => (isSoldOut.value ? '暂时缺货' : product.value!.stock <= 5 ? '抢购紧张' : '百亿补贴现货'))
const stockTagType = computed(() => (isSoldOut.value ? 'danger' : product.value!.stock <= 5 ? 'warning' : 'danger'))

const features = computed(() => {
  const name = product.value?.name || '商品'
  const cat = categoryName.value
  return [
    `【品类优选】${cat}分类精品大促，支持全场免运费包邮送达。`,
    `【智能库存】当前可售库存 ${product.value?.stock || 0} 件，累计已抢购 ${product.value?.sales || 0} 件。`,
    `【退货保障】已赠送退货包运费险，售后退款最快 1 秒钟到账。`,
    `【拼单特惠】支持多人参与，发起拼单或单独购买，展示完整交易闭环。`
  ]
})

function formatPrice(value: Product['price'] | number) {
  const amount = Number(value || 0)
  return `￥${amount.toFixed(2)}`
}

function requireLogin() {
  if (auth.isLogin) return true
  router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
  return false
}

// 收藏交互
async function handleToggleFavorite() {
  if (!product.value || !requireLogin()) return
  if (isFavorite.value) {
    await http.delete(`/favorites/${product.value.id}`)
    isFavorite.value = false
  } else {
    await http.post(`/favorites/${product.value.id}`)
    isFavorite.value = true
  }
  ElMessage({
    message: isFavorite.value ? '💖 已成功加入我的收藏夹' : '💔 已取消收藏',
    type: isFavorite.value ? 'success' : 'info'
  })
}

// 打开购买/加购属性选择抽屉
function openPurchaseDrawer(isGroup: boolean) {
  if (!requireLogin()) return
  drawerIsGroup.value = isGroup
  quantity.value = 1
  drawerVisible.value = true
}

async function createGroupDeal() {
  if (!requireLogin()) return
  if (!product.value) return
  const group = await http.post<any, GroupDeal>(`/groups/products/${product.value.id}`)
  await cart.add(product.value.id, 1)
  await loadGroupDeals(product.value.id)
  ElNotification({
    title: '开团成功',
    message: `你已成为团长，还差 ${group.remainingPeople} 人成团。商品已加入购物车，可继续结算。`,
    type: 'success',
    duration: 4500,
    position: 'bottom-right'
  })
}

async function joinGroupDeal(group: GroupDeal) {
  if (!requireLogin()) return
  if (!product.value || joiningGroupId.value) return
  joiningGroupId.value = group.id
  try {
    const updated = await http.post<any, GroupDeal>(`/groups/${group.id}/join`)
    await cart.add(product.value.id, 1)
    await loadGroupDeals(product.value.id)
    ElNotification({
      title: updated.status === 'SUCCESS' ? '拼单成功，已成团' : '参与拼单成功',
      message: updated.status === 'SUCCESS'
        ? `你参与的 ${updated.leaderNickname} 团已满 ${updated.requiredPeople} 人，商品已加入购物车。`
        : `已加入 ${updated.leaderNickname} 的团，还差 ${updated.remainingPeople} 人成团。`,
      type: 'success',
      duration: 5000,
      position: 'bottom-right'
    })
  } finally {
    joiningGroupId.value = undefined
  }
}

// 抽屉确认提交
async function handleDrawerConfirm() {
  if (!product.value) return
  submitting.value = true
  try {
    await cart.add(product.value.id, quantity.value)
    drawerVisible.value = false
    
    // 渲染拼多多拼单成功的弹窗
    const title = drawerIsGroup.value ? '🎉 拼单成功 / 加购成功' : '🛒 单人购买 / 加购成功'
    const desc = drawerIsGroup.value 
      ? `恭喜！您已成功参与拼单拼得 【${product.value.name}】 × ${quantity.value}件！已加入购物车，快去购物车结算吧。`
      : `您已将 【${product.value.name}】 × ${quantity.value}件 成功加入购物车，可随时下单。`
      
    ElNotification({
      title: title,
      message: desc,
      type: 'success',
      duration: 5000,
      position: 'bottom-right'
    })
  } finally {
    submitting.value = false
  }
}

async function loadRelated(current: Product) {
  const data = await http.get<any, { records: Product[] }>('/products', {
    params: { categoryId: current.categoryId, size: 5 }
  })
  relatedProducts.value = data.records.filter((item) => item.id !== current.id).slice(0, 4)
}

async function loadGroupDeals(productId: number) {
  groupDeals.value = await http.get<any, GroupDeal[]>(`/groups/products/${productId}`)
}

async function loadReviews(productId: number) {
  const data = await http.get<any, { summary: any; reviews: ReviewView[] }>(`/reviews/products/${productId}`)
  reviews.value = data.reviews
  reviewSummary.value = data.summary
}

async function loadCoupons() {
  coupons.value = await http.get('/coupons')
}

async function claimFirstCoupon() {
  if (!requireLogin()) return
  const coupon = coupons.value.find((item) => !item.claimed)
  if (!coupon) {
    ElMessage.info('当前可领优惠券都已经领取过了')
    return
  }
  await http.post(`/coupons/${coupon.id}/claim`)
  ElMessage.success('优惠券领取成功，下单时可抵扣')
  await loadCoupons()
}

async function loadFavoriteState(productId: number) {
  if (!auth.isLogin) {
    isFavorite.value = false
    return
  }
  const data = await http.get<any, { favorite: boolean }>(`/favorites/${productId}`)
  isFavorite.value = data.favorite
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
    
    await Promise.all([
      loadRelated(detailData),
      loadGroupDeals(detailData.id),
      loadReviews(detailData.id),
      loadFavoriteState(detailData.id),
      loadCoupons()
    ])
  } finally {
    loading.value = false
  }
}

function goProduct(id: number) {
  router.push(`/products/${id}`)
}

function formatGroupRemain(expireAt: string) {
  const diff = new Date(expireAt).getTime() - Date.now()
  if (diff <= 0) return '已结束'
  const h = Math.floor(diff / (1000 * 60 * 60))
  const m = Math.floor((diff / (1000 * 60)) % 60)
  const s = Math.floor((diff / 1000) % 60)
  return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function formatDate(value?: string) {
  if (!value) return '刚刚'
  return value.replace('T', ' ').slice(0, 16)
}

onMounted(() => {
  loadDetail()
  updateCountdown()
  mainTimer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (mainTimer) clearInterval(mainTimer)
})

watch(() => route.params.id, loadDetail)
</script>

<style scoped>
.detail-page-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-back {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  padding: 12px 20px;
  border-radius: var(--pdd-radius-sm);
  box-shadow: var(--pdd-card-shadow);
}

.detail-hero-box {
  display: grid;
  grid-template-columns: minmax(320px, 420px) 1fr;
  gap: 32px;
  background: #ffffff;
  padding: 28px;
  border-radius: var(--pdd-radius);
  box-shadow: var(--pdd-card-shadow);
}

/* 左侧正方形主图区域 */
.detail-gallery-area {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.gallery-carousel {
  border-radius: var(--pdd-radius-sm);
  overflow: hidden;
  border: 1px solid rgba(0,0,0,0.03);
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.gallery-bottom-strip {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cat-badge {
  font-weight: 700;
  border-radius: 20px;
}

.view-count {
  font-size: 13px;
  color: #a0aec0;
  font-weight: 500;
}

/* 右侧商品核心数据与秒杀信息 */
.detail-summary-area {
  display: flex;
  flex-direction: column;
  border-radius: var(--pdd-radius);
  overflow: hidden;
  border: 1px solid rgba(224, 46, 36, 0.08);
}

.summary-body {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.prod-title {
  margin: 0;
  font-size: 24px;
  font-weight: 850;
  color: #1a202c;
  line-height: 1.35;
}

.prod-desc {
  margin: 0;
  color: #718096;
  font-size: 14px;
  line-height: 1.6;
}

/* 增强秒杀价格面板 */
.price-panel-enhanced {
  background: #fff5f5;
  border: 1px dashed rgba(224, 46, 36, 0.15);
  border-radius: 8px;
  padding: 16px 20px;
}

.price-main-row {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 12px;
}

.price-type-tag {
  background: var(--pdd-red);
  color: #ffffff;
  font-size: 11px;
  font-weight: 800;
  padding: 2px 6px;
  border-radius: 4px;
}

.price-large {
  color: var(--pdd-red);
  font-size: 32px;
  font-weight: 900;
}

.price-original {
  color: #a0aec0;
  text-decoration: line-through;
  font-size: 13px;
}

.price-meta-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 10px;
}

.coupon-strip-detail {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fff8f7;
  border: 1px solid rgba(224, 46, 36, 0.08);
  border-radius: 8px;
  padding: 10px 12px;
}

.coupon-strip-label {
  color: var(--pdd-red);
  font-size: 13px;
  font-weight: 900;
}

.coupon-strip-list {
  display: flex;
  gap: 8px;
  flex: 1;
  overflow: hidden;
}

.coupon-pill {
  border: 1px solid var(--pdd-red);
  color: var(--pdd-red);
  background: #ffffff;
  border-radius: 4px;
  padding: 2px 6px;
  font-size: 12px;
  white-space: nowrap;
}

.stock-num {
  font-size: 13px;
  color: #718096;
  font-weight: 500;
}

/* 正在拼单区域 */
.group-buy-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.section-title-sm {
  font-size: 13px;
  font-weight: 700;
  color: #4a5568;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.group-buy-action-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-nickname {
  font-size: 13px;
  font-weight: 700;
  color: #4a5568;
}

.time-remain {
  font-size: 11px !important;
  color: #a0aec0;
}

.go-group-btn {
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%);
  border: none;
  font-weight: 800;
  box-shadow: 0 2px 6px rgba(224, 46, 36, 0.2);
}

/* 服务承诺 */
.service-strip {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  background: #f7fafc;
  padding: 10px 16px;
  border-radius: 6px;
}

.service-dot {
  font-size: 12px;
  color: #718096;
  font-weight: 700;
}

/* 图文详情区两栏布局 */
.detail-bottom-section {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
}

.highlight-list {
  list-style: none;
  padding: 0;
  margin: 16px 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.highlight-list li {
  font-size: 14px;
  color: #4a5568;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.highlight-list li .dot {
  color: var(--pdd-red);
  font-weight: 900;
}

/* 图文列表 */
.detail-graphic-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 16px;
}

.graphic-img-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #fafbfc;
  border-radius: var(--pdd-radius-sm);
  overflow: hidden;
  border: 1px solid rgba(0,0,0,0.02);
}

.graphic-img {
  width: 100%;
  max-width: 600px;
  object-fit: cover;
  display: block;
}

.img-caption {
  font-size: 12px;
  color: #a0aec0;
  margin: 10px 0;
}

.spec-table {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.spec-table th,
.spec-table td {
  border: 1px solid #edf2f7;
  padding: 12px 16px;
  font-size: 14px;
}

.spec-table th {
  background: #f7fafc;
  color: #4a5568;
  width: 150px;
  text-align: left;
}

.spec-table td {
  color: #2d3748;
}

.rule-block {
  padding: 10px;
}

.rule-block h4 {
  margin: 16px 0 8px;
  color: var(--pdd-red);
}

.rule-block p {
  font-size: 13px;
  color: #718096;
  line-height: 1.6;
}

.reviews-block {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.reviews-summary {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff8f7;
  border: 1px solid rgba(224, 46, 36, 0.08);
  border-radius: var(--pdd-radius-sm);
  padding: 16px;
}

.reviews-summary strong {
  color: var(--pdd-red);
  font-size: 28px;
  font-weight: 900;
  margin-right: 6px;
}

.reviews-summary span {
  font-size: 13px;
  color: #718096;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.review-card {
  border-bottom: 1px solid #edf2f7;
  padding: 12px 0 16px;
}

.review-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.review-head strong {
  color: #2d3748;
  font-size: 14px;
}

.review-head span {
  color: #a0aec0;
  font-size: 12px;
}

.review-card p {
  margin: 8px 0 0;
  color: #4a5568;
  line-height: 1.7;
  font-size: 14px;
}

/* 侧边栏猜你喜欢 */
.detail-sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 800;
  color: #1a202c;
  padding-left: 10px;
  border-left: 4px solid var(--pdd-red);
}

.sidebar-grid {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.side-card {
  background: #ffffff;
  border-radius: var(--pdd-radius-sm);
  overflow: hidden;
  box-shadow: var(--pdd-card-shadow);
  border: 1px solid rgba(0,0,0,0.02);
  cursor: pointer;
  transition: transform 0.2s ease;
}

.side-card:hover {
  transform: translateY(-2px);
}

.side-card img {
  width: 100%;
  aspect-ratio: 1.2 / 1;
  object-fit: cover;
  background: #f7fafc;
}

.side-body {
  padding: 10px 12px;
}

.side-name {
  font-size: 13px;
  margin: 0 0 6px;
  font-weight: 600;
  color: #2d3748;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.side-price {
  color: var(--pdd-red);
  font-size: 14px;
  font-weight: 800;
}

/* 抽屉弹出层样式 */
.drawer-inner-body {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.drawer-header-prod {
  display: flex;
  gap: 16px;
  align-items: center;
}

.drawer-prod-img {
  width: 90px;
  height: 90px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid rgba(0,0,0,0.05);
}

.drawer-header-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.drawer-price {
  color: var(--pdd-red);
  font-size: 24px;
  font-weight: 900;
}

.drawer-stock {
  font-size: 13px;
  color: #a0aec0;
  margin: 0;
}

.drawer-selection {
  font-size: 13px;
  color: #4a5568;
  margin: 0;
  font-weight: 700;
}

.drawer-quantity-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  font-weight: 700;
  color: #2d3748;
}

.drawer-submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 24px;
  font-weight: 800;
  font-size: 16px;
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(224, 46, 36, 0.3);
}

@media (max-width: 900px) {
  .detail-hero-box {
    grid-template-columns: 1fr;
  }
  .detail-bottom-section {
    grid-template-columns: 1fr;
  }
}
</style>
