<template>
  <section class="cart-page-container">
    <div class="page-title">
      <h1>我的购物车</h1>
      <div v-if="cart.items.length" class="title-actions">
        <el-button type="warning" size="small" plain @click="clearInvalidItems">一键清理失效商品</el-button>
        <el-button type="danger" size="small" plain @click="cart.clear">清空购物车</el-button>
      </div>
    </div>

    <el-empty v-if="cart.items.length === 0" description="您的购物车还是空的，快去挑选商品吧~">
      <el-button type="primary" round @click="router.push('/products')">去逛逛</el-button>
    </el-empty>

    <div v-else class="cart-layout">
      <!-- 购物车商品列表表格 -->
      <div class="cart-table-panel panel">
        <el-table
          :data="cart.items"
          style="width: 100%"
          :row-class-name="getRowClassName"
        >
          <!-- 复选框列 -->
          <el-table-column width="55">
            <template #header>
              <el-checkbox
                v-model="isAllSelected"
                :indeterminate="isIndeterminate"
                @change="handleSelectAllChange"
              />
            </template>
            <template #default="{ row }">
              <el-checkbox
                v-model="selectedIds"
                :value="row.id"
                :disabled="row.status !== 'ON_SHELF'"
                @change="handleSelectChange"
              />
            </template>
          </el-table-column>

          <!-- 商品基本信息列 -->
          <el-table-column label="商品详情">
            <template #default="{ row }">
              <div class="cart-prod-detail">
                <img :src="row.imageUrl || fallbackImage" class="cart-prod-img" @error="onImageError" />
                <div class="cart-prod-info">
                  <span class="cart-prod-name">{{ row.productName }}</span>
                  <div class="cart-prod-meta">
                    <span v-if="row.status !== 'ON_SHELF'" class="status-tag tag-invalid">已下架/失效</span>
                    <span v-else-if="row.stock <= 5" class="status-tag tag-warn">仅剩 {{ row.stock }} 件</span>
                    <span v-else class="status-tag tag-ok">库存充足</span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>

          <!-- 单价列 -->
          <el-table-column label="单价" width="130">
            <template #default="{ row }">
              <strong class="unit-price">￥{{ Number(row.price).toFixed(2) }}</strong>
            </template>
          </el-table-column>

          <!-- 数量列 -->
          <el-table-column label="数量" width="160">
            <template #default="{ row }">
              <el-input-number
                :model-value="row.quantity"
                :min="1"
                :max="row.status === 'ON_SHELF' ? Math.min(row.stock, 99) : 99"
                :disabled="row.status !== 'ON_SHELF'"
                size="small"
                @change="(value: number) => handleQuantityChange(row.productId, value)"
              />
            </template>
          </el-table-column>

          <!-- 小计列 -->
          <el-table-column label="金额小计" width="130">
            <template #default="{ row }">
              <strong class="subtotal-price">￥{{ Number(row.subtotal).toFixed(2) }}</strong>
            </template>
          </el-table-column>

          <!-- 操作列 -->
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button type="danger" link @click="cart.remove(row.productId)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 底部结算悬浮条 -->
      <div class="cart-footer-bar">
        <div class="footer-left">
          <el-checkbox
            v-model="isAllSelected"
            :indeterminate="isIndeterminate"
            @change="handleSelectAllChange"
          >
            全选
          </el-checkbox>
          <span class="selected-summary">已选商品 <strong>{{ selectedIds.length }}</strong> 件</span>
        </div>
        <div class="footer-right">
          <div class="total-price-box">
            <span>合计 (不含运费)：</span>
            <strong class="footer-total">￥{{ totalSelectedAmount }}</strong>
          </div>
          <el-button
            type="primary"
            size="large"
            round
            class="submit-order-btn"
            :loading="loading"
            :disabled="selectedIds.length === 0"
            @click="createOrder"
          >
            结算选中的商品
          </el-button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { http } from '../api/http'
import { useCartStore } from '../stores/cart'
import { fallbackImage, onImageError } from '../utils/image'

const cart = useCartStore()
const router = useRouter()
const loading = ref(false)

// 选中的购物车条目 id (CartLine.id) 数组
const selectedIds = ref<number[]>([])

// 计算出可勾选的非失效商品 id 列表
const activeItemIds = computed(() => {
  return cart.items
    .filter((item) => item.status === 'ON_SHELF')
    .map((item) => item.id as number)
})

// 全选状态判定
const isAllSelected = ref(false)
const isIndeterminate = ref(false)

function checkAllState() {
  const selectedCount = selectedIds.value.filter(id => activeItemIds.value.includes(id)).length
  const totalActive = activeItemIds.value.length
  
  isAllSelected.value = totalActive > 0 && selectedCount === totalActive
  isIndeterminate.value = selectedCount > 0 && selectedCount < totalActive
}

// 监听全选框改变
function handleSelectAllChange(val: any) {
  if (val) {
    selectedIds.value = [...activeItemIds.value]
  } else {
    selectedIds.value = []
  }
  checkAllState()
}

// 监听单行选择框改变
function handleSelectChange() {
  checkAllState()
}

// 统计已勾选商品的总金额
const totalSelectedAmount = computed(() => {
  return cart.items
    .filter((item) => selectedIds.value.includes(item.id))
    .reduce((sum, item) => sum + Number(item.subtotal), 0)
    .toFixed(2)
})

// 数量变更防抖/校验
async function handleQuantityChange(productId: number, qty: number) {
  try {
    await cart.update(productId, qty)
  } catch (err) {
    // 数量变更报错（如超出库存），我们重新拉取最新购物车覆盖
    await cart.fetchCart()
  }
}

// 依据商品状态确定行样式
function getRowClassName({ row }: { row: any }) {
  return row.status !== 'ON_SHELF' ? 'cart-row-invalid' : ''
}

// 一键清理失效商品
async function clearInvalidItems() {
  const invalidItems = cart.items.filter((item) => item.status !== 'ON_SHELF')
  if (invalidItems.length === 0) {
    ElMessage.info('暂无失效商品')
    return
  }
  for (const item of invalidItems) {
    await cart.remove(item.productId)
  }
  ElMessage.success('已清理失效商品')
  await cart.fetchCart()
}

// 结算下单，跳转到确认订单页
function createOrder() {
  if (selectedIds.value.length === 0) return
  const idsStr = selectedIds.value.join(',')
  router.push(`/confirm-order?ids=${idsStr}`)
}

// 默认全选活跃商品
watch(() => cart.items, (newItems) => {
  if (newItems.length > 0 && selectedIds.value.length === 0) {
    selectedIds.value = [...activeItemIds.value]
    checkAllState()
  }
}, { immediate: true, deep: true })

onMounted(async () => {
  await cart.fetchCart()
  selectedIds.value = [...activeItemIds.value]
  checkAllState()
})
</script>

<style scoped>
.cart-page-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.title-actions {
  display: flex;
  gap: 12px;
}

.cart-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.cart-table-panel {
  padding: 10px;
}

/* 商品卡片信息 */
.cart-prod-detail {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-prod-img {
  width: 70px;
  height: 70px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid rgba(0,0,0,0.03);
}

.cart-prod-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.cart-prod-name {
  font-weight: 700;
  color: #2c3e50;
  font-size: 14px;
}

.cart-prod-meta {
  display: flex;
}

.status-tag {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 700;
}

.tag-invalid {
  background: #f7fafc;
  color: #a0aec0;
  border: 1px solid #edf2f7;
}

.tag-warn {
  background: #fffaf0;
  color: var(--pdd-orange);
  border: 1px solid #feebc8;
}

.tag-ok {
  background: #f0fff4;
  color: #38a169;
  border: 1px solid #c6f6d5;
}

.unit-price {
  color: #4a5568;
  font-size: 15px;
}

.subtotal-price {
  color: var(--pdd-red);
  font-size: 16px;
  font-weight: 800;
}

/* 底部结算悬浮栏 */
.cart-footer-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  padding: 16px 28px;
  border-radius: var(--pdd-radius);
  box-shadow: 0 -4px 16px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(0,0,0,0.03);
  position: sticky;
  bottom: 0;
  z-index: 90;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.selected-summary {
  font-size: 14px;
  color: #4a5568;
}

.selected-summary strong {
  color: var(--pdd-red);
  font-size: 16px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.total-price-box {
  display: flex;
  align-items: baseline;
  font-size: 14px;
  color: #4a5568;
}

.footer-total {
  color: var(--pdd-red);
  font-size: 24px;
  font-weight: 900;
}

.submit-order-btn {
  background: linear-gradient(135deg, var(--pdd-red) 0%, var(--pdd-orange) 100%) !important;
  color: #ffffff !important;
  font-weight: 800 !important;
  height: 48px !important;
  padding: 0 32px !important;
  border-radius: 24px !important;
  border: none !important;
  box-shadow: 0 4px 12px rgba(224, 46, 36, 0.3);
}

.submit-order-btn:disabled {
  background: #cbd5e0 !important;
  box-shadow: none !important;
  cursor: not-allowed;
}
</style>
