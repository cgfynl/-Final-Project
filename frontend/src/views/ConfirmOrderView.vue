<template>
  <div class="confirm-order-page">
    <div class="page-title">
      <h1>确认订单信息</h1>
    </div>

    <div v-loading="loading" class="confirm-layout">
      <!-- 左侧主要区域：地址选择 + 商品清单 -->
      <div class="confirm-main-area">
        <!-- 1. 收货地址选择板块 -->
        <div class="panel address-select-panel">
          <div class="panel-header flex-between">
            <h3>📍 选择收货地址</h3>
            <el-button type="primary" size="small" plain @click="openQuickAddressDialog">新增收货地址</el-button>
          </div>

          <div v-if="addresses.length === 0" class="empty-address-alert">
            <el-alert
              title="您还没有添加收货地址！"
              type="warning"
              description="请点击右上方按钮快速新增一个收货地址，否则无法提交订单。"
              show-icon
              :closable="false"
            />
          </div>

          <div v-else class="address-options-list">
            <div
              v-for="addr in addresses"
              :key="addr.id"
              class="address-option-card"
              :class="{ 'is-selected': selectedAddressId === addr.id }"
              @click="selectedAddressId = addr.id"
            >
              <div class="card-select-indicator">
                <el-radio :model-value="selectedAddressId" :label="addr.id">{{ '' }}</el-radio>
              </div>
              <div class="addr-card-body">
                <div class="addr-user-info">
                  <strong>{{ addr.receiverName }}</strong>
                  <span class="addr-phone">{{ addr.receiverPhone }}</span>
                  <el-tag v-if="addr.defaultAddress" size="small" type="danger" effect="dark" class="mini-tag">默认</el-tag>
                </div>
                <p class="addr-text">{{ addr.region }} {{ addr.detailAddress }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 2. 待结算商品清单 -->
        <div class="panel checkout-items-panel">
          <div class="panel-header">
            <h3>📦 结算商品清单 ({{ checkoutItems.length }}件)</h3>
          </div>
          <div class="checkout-items-list">
            <div v-for="item in checkoutItems" :key="item.id" class="checkout-item-row">
              <img :src="item.imageUrl || fallbackImage" class="item-img" @error="onImageError" />
              <div class="item-info">
                <span class="item-name">{{ item.productName }}</span>
                <span class="item-spec">FH-{{ item.productId }}</span>
              </div>
              <div class="item-price-qty">
                <strong class="item-price">￥{{ Number(item.price).toFixed(2) }}</strong>
                <span class="item-qty">× {{ item.quantity }}</span>
              </div>
              <div class="item-subtotal">
                <strong>￥{{ Number(item.subtotal).toFixed(2) }}</strong>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧悬浮区域：支付方式 + 费用结算 -->
      <aside class="confirm-sidebar-area">
        <!-- 支付方式选择 -->
        <div class="panel payment-panel">
          <div class="panel-header">
            <h3>💳 选择支付方式</h3>
          </div>
          <el-radio-group v-model="payMethod" class="payment-group">
            <el-radio value="wechat" class="payment-radio">
              <span class="pay-icon-text green-text">微信支付 (模拟)</span>
            </el-radio>
            <el-radio value="alipay" class="payment-radio">
              <span class="pay-icon-text blue-text">支付宝支付 (模拟)</span>
            </el-radio>
          </el-radio-group>
        </div>

        <div class="panel coupon-panel">
          <div class="panel-header">
            <h3>🎟️ 使用优惠券</h3>
          </div>
          <el-select v-model="selectedUserCouponId" clearable placeholder="选择可用优惠券" class="coupon-select">
            <el-option
              v-for="coupon in usableCoupons"
              :key="coupon.id"
              :label="`${coupon.name}：减 ￥${Number(coupon.discountAmount).toFixed(2)}`"
              :value="coupon.id"
            />
          </el-select>
          <p v-if="userCoupons.length === 0" class="coupon-hint">暂无已领取优惠券，可到个人中心领券。</p>
          <p v-else-if="usableCoupons.length === 0" class="coupon-hint">当前订单金额暂未满足优惠券门槛。</p>
        </div>

        <!-- 费用统计看板 -->
        <div class="panel bill-panel">
          <div class="bill-row">
            <span>商品总价</span>
            <strong>￥{{ totalGoodsAmount }}</strong>
          </div>
          <div class="bill-row">
            <span>运费 (包邮险)</span>
            <span class="green-text">￥0.00</span>
          </div>
          <div class="bill-row">
            <span>官方补贴 / 优惠</span>
            <span class="red-text">-￥{{ discountAmount }}</span>
          </div>
          <div class="bill-divider"></div>
          <div class="bill-row-total">
            <span>应付总额</span>
            <strong class="grand-total-price">￥{{ payableAmount }}</strong>
          </div>

          <el-button
            type="primary"
            size="large"
            round
            class="submit-order-btn"
            :loading="submitting"
            :disabled="submitDisabled"
            @click="handleSubmitOrder"
          >
            提交订单
          </el-button>
          <span v-if="submitWarningText" class="submit-warning-text">{{ submitWarningText }}</span>
        </div>
      </aside>
    </div>

    <!-- 快速新增地址弹窗 -->
    <el-dialog v-model="dialogVisible" title="快速新增收货地址" width="450px">
      <el-form :model="quickAddrForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="quickAddrForm.receiverName" placeholder="收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="quickAddrForm.receiverPhone" placeholder="手机号码" />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-cascader
            v-model="quickRegionValues"
            :options="cascaderRegionOptions"
            clearable
            filterable
            placeholder="请选择省 / 市 / 区县 / 街道"
            class="region-cascader"
          />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="quickAddrForm.detailAddress" type="textarea" placeholder="详细地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveQuickAddress">保存并使用</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '../stores/cart'
import { http } from '../api/http'
import { fallbackImage, onImageError } from '../utils/image'
import { cascaderRegionOptions, regionToText } from '../utils/regions'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()

const loading = ref(false)
const submitting = ref(false)
const payMethod = ref('wechat')
const userCoupons = ref<any[]>([])
const selectedUserCouponId = ref<number>()

// 收货地址
interface Address {
  id: number
  receiverName: string
  receiverPhone: string
  region: string
  detailAddress: string
  defaultAddress: boolean
}
const addresses = ref<Address[]>([])
const selectedAddressId = ref<number>()

async function loadAddresses() {
  const list = await http.get<any, Address[]>('/addresses')
  addresses.value = list

  if (list.length === 0) {
    selectedAddressId.value = undefined
    return
  }

  // 如果当前选中地址失效，默认选中 default 为 true 的地址
  if (!list.some((item) => item.id === selectedAddressId.value)) {
    const def = list.find((item) => item.defaultAddress)
    selectedAddressId.value = def ? def.id : list[0].id
  }
}

// 快速新增收货地址弹窗
const dialogVisible = ref(false)
const quickRegionValues = ref<string[]>([])
const quickAddrForm = ref({
  receiverName: '',
  receiverPhone: '',
  region: '',
  detailAddress: ''
})

function openQuickAddressDialog() {
  quickAddrForm.value = {
    receiverName: '',
    receiverPhone: '',
    region: '',
    detailAddress: ''
  }
  quickRegionValues.value = []
  dialogVisible.value = true
}

async function saveQuickAddress() {
  const form = quickAddrForm.value
  const region = regionToText(quickRegionValues.value)
  if (!form.receiverName || !form.receiverPhone || !region || !form.detailAddress) {
    ElMessage.error('请填写完整收货人信息')
    return
  }
  const newAddr = await http.post<any, Address>('/addresses', {
    ...form,
    region,
    defaultAddress: addresses.value.length === 0
  })
  await loadAddresses()
  selectedAddressId.value = newAddr.id
  dialogVisible.value = false
  ElMessage.success('收货地址添加成功')
}

// 本次待结算的购物车条目 ID 列表
const checkoutItemIds = computed(() => {
  const idsStr = route.query.ids as string
  if (!idsStr) return []
  return idsStr.split(',').map(Number).filter(Number.isFinite)
})

// 过滤出本次结算的购物车条目列表
const checkoutItems = computed(() => {
  return cart.items.filter((item) => checkoutItemIds.value.includes(item.id))
})

// 商品总价
const totalGoodsAmount = computed(() => {
  const total = checkoutItems.value.reduce((sum, item) => sum + Number(item.subtotal), 0)
  return total.toFixed(2)
})

const usableCoupons = computed(() => userCoupons.value
  .filter((coupon) => coupon.usable)
  .sort((a, b) => Number(b.discountAmount) - Number(a.discountAmount) || Number(a.thresholdAmount) - Number(b.thresholdAmount)))
const selectedCoupon = computed(() => userCoupons.value.find((coupon) => coupon.id === selectedUserCouponId.value))
const discountAmount = computed(() => {
  const discount = selectedCoupon.value ? Math.min(Number(selectedCoupon.value.discountAmount), Number(totalGoodsAmount.value)) : 0
  return discount.toFixed(2)
})
const payableAmount = computed(() => {
  return Math.max(0, Number(totalGoodsAmount.value) - Number(discountAmount.value)).toFixed(2)
})
const submitDisabled = computed(() => loading.value || checkoutItems.value.length === 0 || !selectedAddressId.value)
const submitWarningText = computed(() => {
  if (!selectedAddressId.value) return '请先添加或选择收货地址'
  if (checkoutItems.value.length === 0) return '结算商品清单为空，请返回购物车重新选择'
  return ''
})

async function loadCoupons() {
  userCoupons.value = await http.get('/coupons/mine', {
    params: { orderAmount: totalGoodsAmount.value }
  })
  if (selectedUserCouponId.value && !usableCoupons.value.some((coupon) => coupon.id === selectedUserCouponId.value)) {
    selectedUserCouponId.value = undefined
  }
  if (!selectedUserCouponId.value && usableCoupons.value.length > 0) {
    selectedUserCouponId.value = usableCoupons.value[0].id
  }
}

// 提交订单
async function handleSubmitOrder() {
  if (checkoutItems.value.length === 0) {
    ElMessage.error('结算商品清单为空')
    return
  }
  const activeAddress = addresses.value.find((a) => a.id === selectedAddressId.value)
  if (!activeAddress) {
    ElMessage.error('请选择收货人及地址')
    return
  }
  submitting.value = true
  try {
    await http.post('/orders', {
      cartItemIds: checkoutItemIds.value,
      addressId: activeAddress.id,
      receiverName: activeAddress.receiverName,
      receiverPhone: activeAddress.receiverPhone,
      receiverAddress: `${activeAddress.region} ${activeAddress.detailAddress}`,
      userCouponId: selectedUserCouponId.value
    })
    ElMessage.success('🎉 订单已成功提交，请在待付款中支付')
    // 刷新购物车 Store
    await cart.fetchCart()
    // 强制打标，让订单页自动定位到待付款
    localStorage.setItem('orders_target_tab', 'UNPAID')
    router.push('/orders')
  } catch (err) {
    // 拦截器处理
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loading.value = true
  try {
    await cart.fetchCart()
    await loadAddresses()
    await loadCoupons()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.confirm-order-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.confirm-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
}

.confirm-main-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.panel-header {
  border-bottom: 1px solid #edf2f7;
  padding-bottom: 12px;
  margin-bottom: 16px;
}

.panel-header h3 {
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

/* 地址列表 */
.empty-address-alert {
  padding: 12px 0;
}

.address-options-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.address-option-card {
  display: flex;
  align-items: center;
  background: #ffffff;
  border: 1px solid #edf2f7;
  border-radius: var(--pdd-radius-sm);
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.address-option-card:hover {
  border-color: var(--pdd-red);
}

.address-option-card.is-selected {
  border-color: var(--pdd-red);
  background: #fffbfa;
}

.card-select-indicator {
  margin-right: 16px;
}

.addr-card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.addr-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
}

.addr-user-info strong {
  color: #2d3748;
}

.addr-phone {
  color: #718096;
}

.mini-tag {
  font-size: 10px;
}

.addr-text {
  margin: 0;
  font-size: 13px;
  color: #4a5568;
}

/* 待结算清单 */
.checkout-items-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.checkout-item-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid rgba(0,0,0,0.03);
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.item-name {
  font-size: 14px;
  font-weight: 700;
  color: #2d3748;
}

.item-spec {
  font-size: 12px;
  color: #a0aec0;
}

.item-price-qty {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  width: 100px;
}

.item-price {
  font-size: 14px;
  color: #4a5568;
}

.item-qty {
  font-size: 12px;
  color: #a0aec0;
}

.item-subtotal {
  width: 110px;
  text-align: right;
  font-size: 15px;
  color: #2d3748;
}

/* 侧边栏 */
.confirm-sidebar-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.payment-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.payment-radio {
  display: flex;
  align-items: center;
  width: 100%;
}

.coupon-select {
  width: 100%;
}

.coupon-hint {
  margin: 10px 0 0;
  color: #a0aec0;
  font-size: 12px;
  line-height: 1.5;
}

.region-cascader {
  width: 100%;
}

.pay-icon-text {
  font-size: 14px;
  font-weight: 700;
}

.green-text {
  color: #38a169;
}

.blue-text {
  color: #3182ce;
}

.red-text {
  color: var(--pdd-red);
}

/* 费用汇总 */
.bill-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.bill-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #718096;
}

.bill-row strong {
  color: #2d3748;
}

.bill-divider {
  height: 1px;
  background: #edf2f7;
}

.bill-row-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  font-size: 14px;
  font-weight: 700;
  color: #2d3748;
}

.grand-total-price {
  color: var(--pdd-red);
  font-size: 26px;
  font-weight: 900;
}

.submit-order-btn {
  width: 100%;
  height: 48px;
  font-weight: 800;
  font-size: 16px;
  border-radius: 24px;
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%) !important;
  border: none !important;
  box-shadow: 0 4px 12px rgba(224, 46, 36, 0.3);
  margin-top: 8px;
}

.submit-order-btn:disabled {
  background: #cbd5e0 !important;
  box-shadow: none !important;
  cursor: not-allowed;
}

.submit-warning-text {
  display: block;
  text-align: center;
  font-size: 12px;
  color: var(--pdd-orange);
  margin-top: 8px;
  font-weight: 700;
}

@media (max-width: 900px) {
  .confirm-layout {
    grid-template-columns: 1fr;
  }
}
</style>
