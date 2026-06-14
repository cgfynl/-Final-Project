<template>
  <div class="home-container">
    <!-- 1. 精美大促轮播图 -->
    <el-carousel :interval="4000" type="card" height="300px" class="home-carousel">
      <el-carousel-item v-for="(banner, idx) in banners" :key="idx">
        <div class="banner-card" :style="{ backgroundImage: `linear-gradient(rgba(0,0,0,0.1), rgba(0,0,0,0.4)), url(${banner.image})` }">
          <div class="banner-content">
            <span class="banner-tag">{{ banner.tag }}</span>
            <h2>{{ banner.title }}</h2>
            <p>{{ banner.subtitle }}</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 2. 金刚区（快捷分类导航） -->
    <section class="kingkong-grid">
      <div v-for="item in kingkong" :key="item.text" class="kingkong-item" @click="handleKingkong(item.categoryId, item.sort)">
        <div class="kingkong-icon">{{ item.icon }}</div>
        <span class="kingkong-text">{{ item.text }}</span>
      </div>
    </section>

    <!-- 3. 百亿补贴 / 限时秒杀专区 -->
    <section class="flash-sale-section panel">
      <div class="flash-header">
        <div class="flash-left">
          <span class="flash-icon-badge">⚡️ 秒杀</span>
          <span class="flash-countdown-title">距结束仅剩</span>
          <div class="countdown-boxes">
            <span class="time-box">{{ countdown.h }}</span> :
            <span class="time-box">{{ countdown.m }}</span> :
            <span class="time-box">{{ countdown.s }}</span>
          </div>
        </div>
        <el-button link type="primary" @click="$router.push('/products')">更多爆款 ></el-button>
      </div>

      <div class="flash-products">
        <div v-for="prod in flashProducts" :key="prod.id" class="flash-prod-card" @click="$router.push(`/products/${prod.id}`)">
          <div class="img-wrapper">
            <img :src="prod.imageUrl || fallbackImage" :alt="prod.name" @error="onImageError" />
            <span class="subsidy-badge">补贴 ￥{{ prod.discount }}</span>
          </div>
          <p class="prod-name">{{ prod.name }}</p>
          <div class="price-info">
            <strong class="curr-price">￥{{ prod.price }}</strong>
            <span class="orig-price">￥{{ prod.originalPrice }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 4. 猜你喜欢（商品列表） -->
    <div class="section-divider">
      <span class="line"></span>
      <span class="divider-title">🔥 猜你喜欢 · 热门爆款</span>
      <span class="line"></span>
    </div>
    
    <ProductListView compact />
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import ProductListView from './ProductListView.vue'
import { fallbackImage, onImageError } from '../utils/image'

const router = useRouter()

// 轮播图数据
const banners = [
  {
    image: 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=1000',
    tag: '百亿补贴',
    title: '大牌手机狂欢购',
    subtitle: '星河 Pro 限时直降 500 元'
  },
  {
    image: 'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=1000',
    tag: '天天特卖',
    title: '品质家电 宿舍神器',
    subtitle: '精选智能空气炸锅全网低价'
  },
  {
    image: 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=1000',
    tag: '限时秒杀',
    title: '吃货大本营',
    subtitle: '多口味坚果礼盒拼单只要 89.9'
  }
]

// 金刚区导航
const kingkong = [
  { icon: '📱', text: '数码手机', categoryId: 1 },
  { icon: '🍳', text: '品质家电', categoryId: 2 },
  { icon: '🥜', text: '休闲零食', categoryId: 3 },
  { icon: '🔥', text: '热销排行', sort: 'sales' },
  { icon: '💰', text: '低价捡漏', sort: 'priceAsc' }
]

// 模拟秒杀推荐商品
const flashProducts = [
  { id: 1, name: '星河 Pro 手机', imageUrl: 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=300', price: '3199.00', originalPrice: '3699.00', discount: '500' },
  { id: 3, name: '智能空气炸锅', imageUrl: 'https://images.unsplash.com/photo-1590794056226-79ef3a8147e1?w=300', price: '369.00', originalPrice: '429.00', discount: '60' },
  { id: 5, name: '坚果礼盒', imageUrl: 'https://images.unsplash.com/photo-1599599810769-bcde5a160d32?w=300', price: '69.90', originalPrice: '89.90', discount: '20' }
]

// 倒计时逻辑
const countdown = ref({ h: '02', m: '45', s: '00' })
let timer: any = null

function updateCountdown() {
  const now = new Date()
  const target = new Date()
  target.setHours(23, 59, 59, 999) // 截止到今天深夜
  const diff = target.getTime() - now.getTime()
  if (diff <= 0) {
    countdown.value = { h: '00', m: '00', s: '00' }
    return
  }
  const h = Math.floor(diff / (1000 * 60 * 60))
  const m = Math.floor((diff / (1000 * 60)) % 60)
  const s = Math.floor((diff / 1000) % 60)
  countdown.value = {
    h: h.toString().padStart(2, '0'),
    m: m.toString().padStart(2, '0'),
    s: s.toString().padStart(2, '0')
  }
}

function handleKingkong(categoryId?: number, sort?: string) {
  const query: any = {}
  if (categoryId) query.categoryId = categoryId
  if (sort) query.sort = sort
  router.push({ path: '/products', query })
}

onMounted(() => {
  updateCountdown()
  timer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.home-carousel {
  margin-bottom: 8px;
}

.banner-card {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  border-radius: var(--pdd-radius);
  display: flex;
  align-items: flex-end;
  padding: 24px;
  color: #ffffff;
}

.banner-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.banner-tag {
  background: var(--pdd-red);
  font-size: 11px;
  font-weight: 800;
  padding: 4px 8px;
  border-radius: 4px;
  text-transform: uppercase;
}

.banner-content h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  text-shadow: 0 2px 4px rgba(0,0,0,0.5);
}

.banner-content p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
  text-shadow: 0 1px 2px rgba(0,0,0,0.5);
}

/* 秒杀专区样式 */
.flash-sale-section {
  display: flex;
  flex-direction: column;
  gap: 18px;
  background: #ffffff;
  padding: 20px;
}

.flash-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.flash-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.flash-icon-badge {
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%);
  color: #ffffff;
  padding: 6px 12px;
  border-radius: 20px;
  font-weight: 900;
  font-size: 15px;
  box-shadow: 0 3px 6px rgba(224, 46, 36, 0.2);
}

.flash-countdown-title {
  font-size: 14px;
  font-weight: 700;
  color: #4a5568;
}

.countdown-boxes {
  font-size: 14px;
  color: var(--pdd-red);
  font-weight: 800;
}

.time-box {
  background: #2d3748;
  color: #ffffff;
  padding: 3px 6px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 800;
}

.flash-products {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.flash-prod-card {
  background: #fcfcfc;
  border: 1px solid rgba(0,0,0,0.02);
  border-radius: 8px;
  padding: 12px;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.flash-prod-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.img-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 6px;
  overflow: hidden;
  background: #f8fafc;
}

.img-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.subsidy-badge {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  background: rgba(224, 46, 36, 0.95);
  color: #ffffff;
  font-size: 11px;
  font-weight: 800;
  text-align: center;
  padding: 3px 0;
}

.prod-name {
  font-size: 13px;
  font-weight: 700;
  color: #2d3748;
  margin: 8px 0 6px;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.curr-price {
  color: var(--pdd-red);
  font-size: 16px;
  font-weight: 800;
}

.orig-price {
  color: #a0aec0;
  text-decoration: line-through;
  font-size: 11px;
}

/* 模块分割线 */
.section-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin: 12px 0 4px;
}

.section-divider .line {
  flex: 1;
  height: 1px;
  background: linear-gradient(to right, transparent, rgba(0,0,0,0.06), transparent);
}

.divider-title {
  font-size: 16px;
  font-weight: 800;
  color: var(--pdd-red);
  background: #fff8f8;
  padding: 4px 16px;
  border-radius: 20px;
  border: 1px dashed rgba(224, 46, 36, 0.2);
}
</style>
