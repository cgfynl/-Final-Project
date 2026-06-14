<template>
  <section class="orders-page-container">
    <div class="page-title">
      <h1>我的订单</h1>
    </div>

    <!-- 1. 订单状态页签 -->
    <el-tabs v-model="activeTab" class="orders-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待付款" name="UNPAID" />
      <el-tab-pane label="已付款" name="PAID" />
      <el-tab-pane label="待收货" name="SHIPPED" />
      <el-tab-pane label="已完成" name="COMPLETED" />
      <el-tab-pane label="退款/售后" name="REFUND" />
      <el-tab-pane label="已取消" name="CANCELLED" />
    </el-tabs>

    <!-- 订单为空 -->
    <el-empty v-if="filteredOrders.length === 0" description="暂无相关订单" />

    <!-- 2. 订单卡片列表 -->
    <div v-else class="order-list">
      <div v-for="order in filteredOrders" :key="order.id" class="order-card panel">
        <!-- 头部信息 -->
        <div class="order-card-header">
          <div class="header-left">
            <span class="order-time">{{ formatDate(order.createdAt) }}</span>
            <span class="order-no">订单号: <strong>{{ order.orderNo }}</strong></span>
          </div>
          <el-tag :type="getStatusTagType(order.status)" effect="dark" size="small" class="status-tag">
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>

        <!-- 收件人及地址信息展示 -->
        <div v-if="order.receiverName" class="order-card-address-strip">
          <span>📍 <strong>收货人：</strong>{{ order.receiverName }} ({{ order.receiverPhone }})</span>
          <span style="margin-left: 20px;"><strong>收货地址：</strong>{{ order.receiverAddress }}</span>
          <span v-if="order.logisticsNo" style="margin-left: 20px;"><strong>物流单号：</strong>{{ order.logisticsNo }}</span>
        <span v-if="order.refundReason" style="margin-left: 20px;"><strong>售后原因：</strong>{{ order.refundReason }}</span>
        <span v-if="order.refundRejectReason" style="margin-left: 20px;"><strong>拒绝理由：</strong>{{ order.refundRejectReason }}</span>
        </div>

        <!-- 中间商品明细列表 -->
        <div class="order-card-body">
          <div v-for="(item, idx) in order.items" :key="idx" class="order-item-row">
            <img :src="item.productImage || fallbackImage" class="item-img" @error="onImageError" />
            <div class="item-info">
              <span class="item-name">{{ item.productName }}</span>
              <span class="item-spec">FH-{{ item.productId }}</span>
            </div>
            <div class="item-price-qty">
              <span class="item-price">￥{{ Number(item.price).toFixed(2) }}</span>
              <span class="item-qty">× {{ item.quantity }}</span>
            </div>
            <div class="item-subtotal">
              <strong>￥{{ Number(item.subtotal).toFixed(2) }}</strong>
            </div>
            <div class="item-review-action">
              <el-button
                v-if="order.status === 'COMPLETED'"
                size="small"
                type="danger"
                plain
                :disabled="isReviewed(order.id, item.productId)"
                @click="openReviewDialog(order, item)"
              >
                {{ isReviewed(order.id, item.productId) ? '已评价' : '评价' }}
              </el-button>
            </div>
          </div>
        </div>

        <!-- 底部汇总及操作栏 -->
        <div class="order-card-footer">
          <div class="footer-left">
            <span>共 <strong>{{ getOrderTotalQty(order) }}</strong> 件商品</span>
            <span v-if="Number(order.discountAmount || 0) > 0" class="total-amount-desc">优惠: <strong class="discount-price">-￥{{ Number(order.discountAmount).toFixed(2) }}</strong></span>
            <span class="total-amount-desc">实付款: <strong class="total-price">￥{{ Number(order.payAmount || order.totalAmount).toFixed(2) }}</strong></span>
          </div>
          <div class="footer-right">
            <el-button
              v-if="order.status === 'UNPAID'"
              size="default"
              plain
              class="cancel-btn"
              @click="cancelOrder(order.id)"
            >
              取消订单
            </el-button>
            <el-button
              v-if="order.status === 'UNPAID'"
              type="primary"
              size="default"
              class="pay-btn"
              @click="payOrder(order.id)"
            >
              立即支付 (模拟)
            </el-button>
            <el-button
              v-if="order.status === 'SHIPPED'"
              type="primary"
              size="default"
              plain
              @click="completeOrder(order.id)"
            >
              确认收货
            </el-button>
            <el-button
              v-if="['PAID', 'SHIPPED', 'COMPLETED'].includes(order.status)"
              type="warning"
              size="default"
              plain
              @click="router.push(`/orders/${order.id}/refund`)"
            >
              申请退款
            </el-button>
            <el-button
              v-if="order.status === 'COMPLETED'"
              type="success"
              size="default"
              plain
              disabled
            >
              交易已完成
            </el-button>
            <el-button
              v-if="order.status === 'REFUND_PENDING'"
              type="warning"
              size="default"
              plain
              disabled
            >
              等待商家审核
            </el-button>
            <el-button
              v-if="order.status === 'REFUND_REJECTED'"
              type="danger"
              size="default"
              plain
              disabled
            >
              退款被拒绝
            </el-button>
            <el-button
              v-if="order.status === 'REFUNDED'"
              type="info"
              size="default"
              plain
              disabled
            >
              退款成功
            </el-button>
            <el-button
              v-if="order.status === 'CANCELLED'"
              type="info"
              size="default"
              plain
              disabled
            >
              订单已关闭
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="reviewDialogVisible" title="发表商品评价" width="460px">
      <el-form :model="reviewForm" label-width="72px">
        <el-form-item label="商品">
          <span>{{ reviewTarget?.item?.productName }}</span>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            maxlength="500"
            show-word-limit
            :rows="4"
            placeholder="说说商品质量、物流体验或拼单感受"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingReview" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { http } from '../api/http'
import { fallbackImage, onImageError } from '../utils/image'

const orders = ref<any[]>([])
const router = useRouter()
const activeTab = ref('all')
const reviewedKeys = ref<Set<string>>(new Set())
const reviewDialogVisible = ref(false)
const submittingReview = ref(false)
const reviewTarget = ref<{ order: any; item: any }>()
const reviewForm = ref({
  rating: 5,
  content: ''
})

// 加载订单列表
async function load() {
  orders.value = await http.get('/orders')
  await loadReviewedStates()
}

// 订单页签过滤
const filteredOrders = computed(() => {
  if (activeTab.value === 'all') {
    return orders.value
  }
  if (activeTab.value === 'REFUND') {
    return orders.value.filter((o) => ['REFUND_PENDING', 'REFUND_REJECTED', 'REFUNDED'].includes(o.status))
  }
  return orders.value.filter((o) => o.status === activeTab.value)
})

function handleTabChange() {
  // 切换页签不需要重新请求，直接前端过滤
}

function reviewKey(orderId: number, productId: number) {
  return `${orderId}-${productId}`
}

function isReviewed(orderId: number, productId: number) {
  return reviewedKeys.value.has(reviewKey(orderId, productId))
}

async function loadReviewedStates() {
  const keys = new Set<string>()
  const paidItems = orders.value
    .filter((order) => order.status === 'COMPLETED')
    .flatMap((order) => order.items.map((item: any) => ({ orderId: order.id, productId: item.productId })))
  await Promise.all(paidItems.map(async (item) => {
    const done = await http.get<any, boolean>('/reviews/check', {
      params: { orderId: item.orderId, productId: item.productId }
    })
    if (done) {
      keys.add(reviewKey(item.orderId, item.productId))
    }
  }))
  reviewedKeys.value = keys
}

function openReviewDialog(order: any, item: any) {
  reviewTarget.value = { order, item }
  reviewForm.value = {
    rating: 5,
    content: ''
  }
  reviewDialogVisible.value = true
}

async function submitReview() {
  if (!reviewTarget.value) return
  if (!reviewForm.value.content.trim()) {
    ElMessage.error('请填写评价内容')
    return
  }
  submittingReview.value = true
  try {
    await http.post('/reviews', {
      orderId: reviewTarget.value.order.id,
      productId: reviewTarget.value.item.productId,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content
    })
    reviewedKeys.value.add(reviewKey(reviewTarget.value.order.id, reviewTarget.value.item.productId))
    reviewDialogVisible.value = false
    ElMessage.success('评价发布成功，商品详情页已更新口碑')
  } finally {
    submittingReview.value = false
  }
}

// 模拟支付
async function payOrder(id: number) {
  try {
    await http.post(`/orders/${id}/pay`)
    ElMessage.success('🎉 模拟支付成功，订单已更新为已付款状态')
    await load()
  } catch (err) {
    // 报错已由 http 拦截器处理
  }
}

// 取消订单并返还库存
async function cancelOrder(id: number) {
  try {
    await ElMessageBox.confirm('您确定要取消此订单吗？取消后库存将自动退回商品池。', '提示', {
      confirmButtonText: '确定取消',
      cancelButtonText: '点错了',
      type: 'warning'
    })
    await http.post(`/orders/${id}/cancel`)
    ElMessage.success('🍂 订单已成功取消，扣减的商品库存已退回')
    await load()
  } catch (err) {
    if (err !== 'cancel') {
      // 报错已由 http 拦截器处理
    }
  }
}

// 辅助方法
function getOrderTotalQty(order: any) {
  return order.items.reduce((sum: number, item: any) => sum + item.quantity, 0)
}

function getStatusText(status: string) {
  switch (status) {
    case 'UNPAID': return '待付款'
    case 'PAID': return '已付款'
    case 'SHIPPED': return '已发货'
    case 'COMPLETED': return '已完成'
    case 'REFUND_PENDING': return '售后待审核'
    case 'REFUND_REJECTED': return '退款被拒绝'
    case 'REFUNDED': return '退款成功'
    case 'CANCELLED': return '已取消'
    default: return status
  }
}

function getStatusTagType(status: string) {
  switch (status) {
    case 'UNPAID': return 'warning'
    case 'PAID': return 'success'
    case 'SHIPPED': return 'primary'
    case 'COMPLETED': return 'success'
    case 'REFUND_PENDING': return 'warning'
    case 'REFUND_REJECTED': return 'danger'
    case 'REFUNDED': return 'info'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

async function completeOrder(id: number) {
  await http.post(`/orders/${id}/complete`)
  ElMessage.success('确认收货成功，交易已完成')
  await load()
}

function formatDate(value?: string) {
  if (!value) return '暂无'
  return value.replace('T', ' ').slice(0, 16)
}

onMounted(async () => {
  await load()
  const targetTab = localStorage.getItem('orders_target_tab')
  if (targetTab) {
    activeTab.value = targetTab
    localStorage.removeItem('orders_target_tab')
  }
})
</script>

<style scoped>
.orders-page-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.orders-tabs {
  margin-bottom: 8px;
}

/* 订单卡片列表 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  border: 1px solid rgba(0,0,0,0.02);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.04);
}

.order-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #edf2f7;
  padding-bottom: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: #718096;
}

.order-no strong {
  color: #2d3748;
}

/* 商品列表明细 */
.order-card-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.order-item-row {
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

.item-review-action {
  width: 76px;
  text-align: right;
}

/* 底部汇总及操作栏 */
.order-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #edf2f7;
  padding-top: 14px;
  margin-top: 4px;
}

.footer-left {
  font-size: 13px;
  color: #718096;
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.footer-left strong {
  color: #2d3748;
}

.total-amount-desc {
  font-size: 14px;
}

.total-price {
  color: var(--pdd-red) !important;
  font-size: 20px;
  font-weight: 900;
}

.discount-price {
  color: #38a169 !important;
  font-weight: 800;
}

.footer-right {
  display: flex;
  gap: 12px;
}

.pay-btn {
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%) !important;
  color: #ffffff !important;
  font-weight: 800 !important;
  border: none !important;
  border-radius: 20px !important;
}

.cancel-btn {
  border-radius: 20px !important;
}

.order-card-address-strip {
  background: #f7fafc;
  padding: 10px 16px;
  border-radius: 6px;
  font-size: 13px;
  color: #4a5568;
  border-left: 3px solid var(--pdd-red);
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
}
</style>
