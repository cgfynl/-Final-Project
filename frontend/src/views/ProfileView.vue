<template>
  <div class="profile-page">
    <!-- 1. 顶部个人资产名片卡 -->
    <section class="user-card-hero">
      <div class="user-hero-main">
        <div class="user-avatar-wrap">
          <img src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=120" class="user-avatar" alt="avatar" />
        </div>
        <div class="user-text-info">
          <h2>{{ auth.user?.nickname || '精选会员' }}</h2>
          <div class="user-badges">
            <span class="user-badge-item role-badge">🏅 {{ auth.user?.role === 'ADMIN' ? '系统管理员' : '尊贵商城会员' }}</span>
            <span class="user-badge-item status-badge">✓ 账号正常</span>
          </div>
          <p class="user-username">登录账号：{{ auth.user?.username }}</p>
        </div>
      </div>
    </section>

    <!-- 2. 下方内容栅格 -->
    <div class="profile-content-grid">
      <!-- 左侧区域：我的订单面板 + 个人资料修改 + 模拟收货地址 -->
      <div class="profile-main-area">
        <!-- 我的订单快捷看板 -->
        <div class="panel orders-dashboard-panel">
          <div class="panel-header-sm">
            <h3>👥 我的交易看板</h3>
          </div>
          <div class="orders-count-grid">
            <div class="order-count-item" @click="goOrders('all')">
              <strong>{{ orderCounts.all }}</strong>
              <span>全部订单</span>
            </div>
            <div class="order-count-item" @click="goOrders('UNPAID')">
              <strong class="highlight-orange">{{ orderCounts.unpaid }}</strong>
              <span>待支付</span>
            </div>
            <div class="order-count-item" @click="goOrders('PAID')">
              <strong class="highlight-red">{{ orderCounts.paid }}</strong>
              <span>已付款</span>
            </div>
          </div>
        </div>

        <div class="panel coupon-center-panel">
          <div class="panel-header-sm flex-between">
            <h3>🎟️ 百亿补贴领券中心</h3>
            <span class="coupon-mini-tip">先领券，下单自动抵扣</span>
          </div>
          <div class="coupon-grid">
            <div v-for="coupon in coupons" :key="coupon.id" class="coupon-card" :class="{ 'is-claimed': coupon.claimed }">
              <div class="coupon-amount">
                <span>￥</span><strong>{{ Number(coupon.discountAmount).toFixed(0) }}</strong>
              </div>
              <div class="coupon-info">
                <strong>{{ coupon.name }}</strong>
                <p>{{ Number(coupon.thresholdAmount) > 0 ? `满 ￥${Number(coupon.thresholdAmount).toFixed(0)} 可用` : '无门槛可用' }}</p>
              </div>
              <el-button size="small" :disabled="coupon.claimed" type="danger" plain @click="claimCoupon(coupon.id)">
                {{ coupon.claimed ? '已领取' : '立即领取' }}
              </el-button>
            </div>
          </div>
          <div class="my-coupon-strip">
            <span>我的可用券：<strong>{{ unusedCouponCount }}</strong> 张</span>
          </div>
        </div>

        <!-- 修改资料面板 -->
        <div class="panel edit-profile-panel">
          <div class="panel-header-sm">
            <h3>⚙️ 个人资料修改</h3>
          </div>
          <el-form :model="profileForm" label-width="80px" class="profile-form">
            <el-form-item label="修改昵称">
              <el-input v-model="profileForm.nickname" placeholder="输入新的昵称" />
            </el-form-item>
            <el-form-item label="重置密码">
              <el-input v-model="profileForm.password" type="password" show-password placeholder="不修改请留空" />
            </el-form-item>
            <el-form-item label="确认密码" v-if="profileForm.password">
              <el-input v-model="profileForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="updatingProfile" @click="handleUpdateProfile">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 模拟收货地址管理 -->
        <div class="panel address-panel">
          <div class="panel-header-sm flex-between">
            <h3>📍 收货地址管理</h3>
            <el-button type="primary" size="small" @click="openAddressDialog(null)">新增地址</el-button>
          </div>

          <div v-if="addresses.length === 0" class="empty-address">
            <span>暂无收货地址，点击右上方按钮添加。</span>
          </div>
          <div v-else class="address-grid">
            <div v-for="addr in addresses" :key="addr.id" class="address-card" :class="{ 'is-default': addr.defaultAddress }">
              <span v-if="addr.defaultAddress" class="default-badge">默认</span>
              <div class="addr-card-header">
                <strong>{{ addr.receiverName }}</strong>
                <span>{{ addr.receiverPhone }}</span>
              </div>
              <p class="addr-detail-text">{{ addr.region }} {{ addr.detailAddress }}</p>
              <div class="addr-card-actions">
                <el-button v-if="!addr.defaultAddress" link type="success" size="small" @click="setDefaultAddress(addr.id)">设为默认</el-button>
                <el-button link type="primary" size="small" @click="openAddressDialog(addr)">编辑</el-button>
                <el-button link type="danger" size="small" @click="deleteAddress(addr.id)">删除</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧区域：我的收藏夹真实联动 -->
      <aside class="profile-sidebar-area">
        <div class="panel group-panel">
          <div class="panel-header-sm">
            <h3>👥 我的拼单 ({{ myGroups.length }})</h3>
          </div>
          <div v-if="myGroups.length === 0" class="empty-favs">
            <span>暂无拼单记录，在商品详情页点击“我要开团”或“去拼单”即可体验。</span>
          </div>
          <div v-else class="group-list">
            <div v-for="group in myGroups" :key="group.id" class="group-item">
              <div>
                <strong>{{ group.productName }}</strong>
                <p>{{ group.leaderNickname }} 的团 · 已有 {{ group.joinedPeople }}/{{ group.requiredPeople }} 人</p>
              </div>
              <el-tag :type="getGroupTagType(group.status)" size="small">{{ getGroupStatusText(group.status) }}</el-tag>
            </div>
          </div>
        </div>

        <div class="panel favorites-panel">
          <div class="panel-header-sm">
            <h3>💖 我的宝贝收藏 ({{ favorites.length }})</h3>
          </div>
          <div v-if="favorites.length === 0" class="empty-favs">
            <span>您的收藏夹空空如也，在商品详情页点击星星即可收藏商品。</span>
          </div>
          <div v-else class="favs-list">
            <div v-for="fav in favorites" :key="fav.id" class="fav-item-card" @click="goProduct(fav.productId)">
              <img :src="fav.imageUrl || fallbackImage" class="fav-img" @error="onImageError" />
              <div class="fav-body">
                <p class="fav-name">{{ fav.productName }}</p>
                <div class="fav-footer">
                  <strong class="fav-price">￥{{ Number(fav.price).toFixed(2) }}</strong>
                  <el-button link type="danger" size="small" class="remove-fav-btn" @click.stop="removeFavorite(fav.productId)">
                    取消收藏
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel history-panel">
          <div class="panel-header-sm">
            <h3>👣 我的浏览足迹 ({{ histories.length }})</h3>
          </div>
          <div v-if="histories.length === 0" class="empty-favs">
            <span>浏览商品详情后，这里会自动记录足迹。</span>
          </div>
          <div v-else class="favs-list">
            <div v-for="item in histories" :key="item.id" class="fav-item-card" @click="goProduct(item.productId)">
              <img :src="item.imageUrl || fallbackImage" class="fav-img" @error="onImageError" />
              <div class="fav-body">
                <p class="fav-name">{{ item.productName }}</p>
                <div class="fav-footer">
                  <strong class="fav-price">￥{{ Number(item.price).toFixed(2) }}</strong>
                  <span class="history-time">{{ formatDate(item.viewedAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </aside>
    </div>

    <!-- 地址编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editAddrForm.id ? '编辑收货地址' : '新增收货地址'" width="450px">
      <el-form :model="editAddrForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="editAddrForm.receiverName" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="editAddrForm.receiverPhone" placeholder="11位手机号" />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-cascader
            v-model="editRegionValues"
            :options="cascaderRegionOptions"
            clearable
            filterable
            placeholder="请选择省 / 市 / 区县 / 街道"
            class="region-cascader"
          />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="editAddrForm.detailAddress" type="textarea" placeholder="街道门牌信息" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="editAddrForm.defaultAddress" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAddress">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { http } from '../api/http'
import { fallbackImage, onImageError } from '../utils/image'
import { cascaderRegionOptions, regionToText, textToRegionValues } from '../utils/regions'

const auth = useAuthStore()
const router = useRouter()

// 个人资料修改表单
const profileForm = ref({
  nickname: auth.user?.nickname || '',
  password: '',
  confirmPassword: ''
})
const updatingProfile = ref(false)

async function handleUpdateProfile() {
  if (profileForm.value.password && profileForm.value.password !== profileForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  updatingProfile.value = true
  try {
    await auth.updateProfile(profileForm.value.nickname, profileForm.value.password || undefined)
    ElMessage.success('🎉 个人资料修改成功！')
    profileForm.value.password = ''
    profileForm.value.confirmPassword = ''
  } catch (err) {
    // 由拦截器处理
  } finally {
    updatingProfile.value = false
  }
}

// 我的订单快捷分类计数
const orderCounts = ref({ all: 0, unpaid: 0, paid: 0 })

async function loadOrderCounts() {
  try {
    const data = await http.get<any, any[]>('/orders')
    orderCounts.value.all = data.length
    orderCounts.value.unpaid = data.filter((o) => o.status === 'UNPAID').length
    orderCounts.value.paid = data.filter((o) => o.status === 'PAID').length
  } catch (err) {
    // 忽略
  }
}

function goOrders(status: string) {
  // 传参数，由 orders 页签自动定位
  router.push({ path: '/orders' })
  // 通过 localStorage 给订单页打标记，通知它定位到哪一个 tab
  localStorage.setItem('orders_target_tab', status)
}

// 模拟收货地址管理
interface Address {
  id: number
  receiverName: string
  receiverPhone: string
  region: string
  detailAddress: string
  defaultAddress: boolean
}
const addresses = ref<Address[]>([])
const dialogVisible = ref(false)
const editRegionValues = ref<string[]>([])
const editAddrForm = ref<Partial<Address>>({
  id: undefined,
  receiverName: '',
  receiverPhone: '',
  region: '',
  detailAddress: '',
  defaultAddress: false
})

async function loadAddresses() {
  addresses.value = await http.get<any, Address[]>('/addresses')
}

function openAddressDialog(addr: Address | null) {
  if (addr) {
    editAddrForm.value = { ...addr }
    editRegionValues.value = textToRegionValues(addr.region)
  } else {
    editAddrForm.value = {
      id: undefined,
      receiverName: '',
      receiverPhone: '',
      region: '',
      detailAddress: '',
      defaultAddress: false
    }
    editRegionValues.value = []
  }
  dialogVisible.value = true
}

async function saveAddress() {
  const form = editAddrForm.value
  const region = regionToText(editRegionValues.value)
  if (!form.receiverName || !form.receiverPhone || !region || !form.detailAddress) {
    ElMessage.error('请填写完整地址信息')
    return
  }
  form.region = region
  if (form.id) {
    await http.put(`/addresses/${form.id}`, form)
  } else {
    await http.post('/addresses', form)
  }
  await loadAddresses()
  dialogVisible.value = false
  ElMessage.success('收货地址已保存')
}

async function setDefaultAddress(id: number) {
  await http.put(`/addresses/${id}/default`)
  await loadAddresses()
  ElMessage.success('已设为默认地址')
}

async function deleteAddress(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除该收货地址吗？', '提示', {
      type: 'warning'
    })
    await http.delete(`/addresses/${id}`)
    await loadAddresses()
    ElMessage.success('收货地址已删除')
  } catch (err) {
    // 取消
  }
}

// 我的宝贝收藏
const favorites = ref<any[]>([])
const myGroups = ref<any[]>([])
const coupons = ref<any[]>([])
const myCoupons = ref<any[]>([])
const histories = ref<any[]>([])
const unusedCouponCount = computed(() => myCoupons.value.filter((coupon) => coupon.status === 'UNUSED').length)

async function loadFavorites() {
  favorites.value = await http.get('/favorites')
}

async function removeFavorite(productId: number) {
  await http.delete(`/favorites/${productId}`)
  await loadFavorites()
  ElMessage.info('已取消收藏')
}

async function loadMyGroups() {
  myGroups.value = await http.get('/groups/mine')
}

async function loadCoupons() {
  coupons.value = await http.get('/coupons')
  myCoupons.value = await http.get('/coupons/mine')
}

async function claimCoupon(couponId: number) {
  await http.post(`/coupons/${couponId}/claim`)
  ElMessage.success('优惠券领取成功，下单时可选择使用')
  await loadCoupons()
}

async function loadHistories() {
  histories.value = await http.get('/browse-histories')
}

function getGroupStatusText(status: string) {
  switch (status) {
    case 'OPEN': return '拼单中'
    case 'SUCCESS': return '已成团'
    case 'EXPIRED': return '已失效'
    default: return status
  }
}

function getGroupTagType(status: string) {
  switch (status) {
    case 'OPEN': return 'warning'
    case 'SUCCESS': return 'success'
    case 'EXPIRED': return 'info'
    default: return 'info'
  }
}

function goProduct(id: number) {
  router.push(`/products/${id}`)
}

function formatDate(value?: string) {
  if (!value) return '刚刚'
  return value.replace('T', ' ').slice(5, 16)
}

onMounted(async () => {
  await Promise.all([
    loadOrderCounts(),
    loadAddresses(),
    loadFavorites(),
    loadMyGroups(),
    loadCoupons(),
    loadHistories()
  ])
})
</script>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 顶部个人名片 */
.user-card-hero {
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%);
  border-radius: var(--pdd-radius);
  padding: 32px;
  color: #ffffff;
  box-shadow: 0 8px 24px rgba(224, 46, 36, 0.15);
}

.user-hero-main {
  display: flex;
  align-items: center;
  gap: 24px;
}

.user-avatar-wrap {
  border: 4px solid rgba(255, 255, 255, 0.25);
  border-radius: 50%;
  overflow: hidden;
  width: 90px;
  height: 90px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-text-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-text-info h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 850;
  text-shadow: 0 2px 4px rgba(0,0,0,0.15);
}

.user-badges {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.user-badge-item {
  font-size: 12px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 20px;
  backdrop-filter: blur(4px);
}

.role-badge {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #ffffff;
}

.status-badge {
  background: rgba(56, 161, 105, 0.2);
  border: 1px solid rgba(56, 161, 105, 0.4);
  color: #c6f6d5;
}

.user-username {
  margin: 4px 0 0;
  opacity: 0.85;
  font-size: 14px;
}

/* 内容布局网格 */
.profile-content-grid {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
}

.profile-main-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.panel-header-sm {
  border-bottom: 1px solid #edf2f7;
  padding-bottom: 12px;
  margin-bottom: 16px;
}

.panel-header-sm h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
  color: #2d3748;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 订单资产看板 */
.orders-count-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  text-align: center;
}

.coupon-mini-tip {
  color: #a0aec0;
  font-size: 12px;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}

.coupon-card {
  display: grid;
  grid-template-columns: 82px 1fr auto;
  align-items: center;
  gap: 12px;
  border: 1px solid rgba(224, 46, 36, 0.12);
  background: #fff8f7;
  border-radius: 8px;
  padding: 14px;
}

.coupon-card.is-claimed {
  opacity: 0.68;
  background: #fafbfc;
}

.coupon-amount {
  color: var(--pdd-red);
  white-space: nowrap;
}

.coupon-amount span {
  font-size: 14px;
  font-weight: 800;
}

.coupon-amount strong {
  font-size: 30px;
  font-weight: 900;
}

.coupon-info strong {
  display: block;
  color: #2d3748;
  font-size: 14px;
  margin-bottom: 4px;
}

.coupon-info p {
  margin: 0;
  color: #718096;
  font-size: 12px;
}

.my-coupon-strip {
  margin-top: 14px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #f7fafc;
  color: #4a5568;
  font-size: 13px;
}

.my-coupon-strip strong {
  color: var(--pdd-red);
  font-size: 18px;
}

.order-count-item {
  background: #fafbfc;
  border-radius: var(--pdd-radius-sm);
  padding: 16px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 6px;
  border: 1px solid rgba(0,0,0,0.02);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.order-count-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.04);
}

.order-count-item strong {
  font-size: 26px;
  font-weight: 850;
  color: #2d3748;
}

.highlight-orange {
  color: var(--pdd-orange) !important;
}

.highlight-red {
  color: var(--pdd-red) !important;
}

.order-count-item span {
  font-size: 13px;
  color: #718096;
}

/* 编辑资料 */
.profile-form {
  max-width: 480px;
}

.region-cascader {
  width: 100%;
}

.profile-form .el-button {
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%);
  border: none;
  font-weight: 800;
  border-radius: 20px;
  height: 40px;
  padding: 0 24px;
  box-shadow: 0 4px 12px rgba(224, 46, 36, 0.2);
}

/* 地址卡片 */
.empty-address {
  text-align: center;
  color: #a0aec0;
  font-size: 14px;
  padding: 24px;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}

.address-card {
  background: #ffffff;
  border: 1px solid #edf2f7;
  border-radius: var(--pdd-radius-sm);
  padding: 16px;
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 10px;
  transition: all 0.2s ease;
}

.address-card:hover {
  border-color: var(--pdd-red);
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.address-card.is-default {
  border-color: var(--pdd-red);
  background: #fffbfa;
}

.default-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: var(--pdd-red);
  color: #ffffff;
  font-size: 10px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 4px;
}

.addr-card-header {
  display: flex;
  gap: 10px;
  font-size: 14px;
}

.addr-card-header strong {
  color: #2d3748;
}

.addr-card-header span {
  color: #718096;
}

.addr-detail-text {
  margin: 0;
  font-size: 13px;
  color: #4a5568;
  line-height: 1.5;
  height: 38px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.addr-card-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
  justify-content: flex-end;
}

.profile-sidebar-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 右侧收藏夹 */
.empty-favs {
  color: #a0aec0;
  font-size: 13px;
  text-align: center;
  padding: 32px 0;
  line-height: 1.6;
}

.favs-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-height: 520px;
  overflow-y: auto;
}

.fav-item-card {
  display: flex;
  gap: 12px;
  background: #fbfbfc;
  border-radius: 8px;
  padding: 10px;
  border: 1px solid rgba(0,0,0,0.02);
  cursor: pointer;
  transition: all 0.2s ease;
}

.fav-item-card:hover {
  background: #ffffff;
  border-color: rgba(224, 46, 36, 0.1);
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.fav-img {
  width: 58px;
  height: 58px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid rgba(0,0,0,0.03);
}

.fav-body {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  flex: 1;
}

.fav-name {
  margin: 0;
  font-size: 13px;
  font-weight: 700;
  color: #2d3748;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.35;
}

.fav-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.fav-price {
  color: var(--pdd-red);
  font-size: 14px;
  font-weight: 800;
}

.remove-fav-btn {
  font-size: 12px;
}

.history-time {
  color: #a0aec0;
  font-size: 12px;
}

.group-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.group-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  background: #fff8f7;
  border: 1px solid rgba(224, 46, 36, 0.08);
  border-radius: 8px;
  padding: 12px;
}

.group-item strong {
  display: block;
  color: #2d3748;
  font-size: 13px;
  line-height: 1.35;
  margin-bottom: 4px;
}

.group-item p {
  margin: 0;
  color: #718096;
  font-size: 12px;
}

@media (max-width: 900px) {
  .profile-content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
