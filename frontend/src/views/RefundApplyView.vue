<template>
  <section class="refund-page">
    <div class="page-title">
      <h1>申请退款 / 售后</h1>
    </div>

    <div v-loading="loading" class="refund-layout">
      <div class="panel refund-main-panel">
        <div class="panel-header">
          <h3>售后申请信息</h3>
          <span>提交后等待商家审核</span>
        </div>

        <el-form :model="form" label-width="96px" class="refund-form">
          <el-form-item label="售后类型">
            <el-radio-group v-model="form.type" class="refund-type-group">
              <el-radio-button value="REFUND_ONLY">仅退款</el-radio-button>
              <el-radio-button value="RETURN_REFUND">退货退款</el-radio-button>
              <el-radio-button value="EXCHANGE">换货</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="退款原因">
            <el-select v-model="form.reason" placeholder="请选择退款原因" class="full-width">
              <el-option label="不想要了" value="不想要了" />
              <el-option label="拍错/地址填错" value="拍错/地址填错" />
              <el-option label="商品质量问题" value="商品质量问题" />
              <el-option label="少件/漏发" value="少件/漏发" />
              <el-option label="物流太慢" value="物流太慢" />
              <el-option label="与描述不符" value="与描述不符" />
            </el-select>
          </el-form-item>
          <el-form-item label="补充说明">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="5"
              maxlength="500"
              show-word-limit
              placeholder="请描述退款原因，便于商家快速审核"
            />
          </el-form-item>
        </el-form>

        <div class="refund-actions">
          <el-button @click="router.back()">返回</el-button>
          <el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
        </div>
      </div>

      <aside class="panel refund-order-panel" v-if="order">
        <div class="panel-header">
          <h3>订单信息</h3>
        </div>
        <div class="order-meta">
          <span>订单号：{{ order.orderNo }}</span>
          <span>实付款：￥{{ Number(order.payAmount || order.totalAmount).toFixed(2) }}</span>
          <span>状态：{{ getStatusText(order.status) }}</span>
        </div>
        <div class="refund-items">
          <div v-for="item in order.items" :key="item.productId" class="refund-item">
            <img :src="item.productImage || fallbackImage" @error="onImageError" />
            <div>
              <strong>{{ item.productName }}</strong>
              <p>￥{{ Number(item.price).toFixed(2) }} × {{ item.quantity }}</p>
            </div>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { http } from '../api/http'
import { fallbackImage, onImageError } from '../utils/image'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const order = ref<any>()
const form = ref({
  type: 'REFUND_ONLY',
  reason: '',
  remark: ''
})

async function load() {
  order.value = await http.get(`/orders/${route.params.id}`)
}

async function submit() {
  if (!form.value.reason) {
    ElMessage.error('请选择退款原因')
    return
  }
  submitting.value = true
  try {
    await http.post(`/orders/${route.params.id}/refund`, form.value)
    ElMessage.success('退款申请已提交，等待商家审核')
    localStorage.setItem('orders_target_tab', 'REFUND')
    router.push('/orders')
  } finally {
    submitting.value = false
  }
}

function getStatusText(status: string) {
  switch (status) {
    case 'PAID': return '已付款'
    case 'SHIPPED': return '已发货'
    case 'COMPLETED': return '已完成'
    default: return status
  }
}

onMounted(async () => {
  loading.value = true
  try {
    await load()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.refund-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.refund-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #edf2f7;
  padding-bottom: 12px;
  margin-bottom: 18px;
}

.panel-header h3 {
  margin: 0;
  color: #2d3748;
  font-size: 16px;
  font-weight: 800;
}

.panel-header span {
  color: #a0aec0;
  font-size: 12px;
}

.refund-form {
  max-width: 620px;
}

.refund-type-group {
  display: flex;
  flex-wrap: wrap;
}

.full-width {
  width: 100%;
}

.refund-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
}

.order-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #4a5568;
  font-size: 13px;
  margin-bottom: 16px;
}

.refund-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.refund-item {
  display: flex;
  gap: 12px;
  align-items: center;
  background: #fafbfc;
  border-radius: 8px;
  padding: 10px;
}

.refund-item img {
  width: 58px;
  height: 58px;
  border-radius: 6px;
  object-fit: cover;
}

.refund-item strong {
  color: #2d3748;
  font-size: 13px;
}

.refund-item p {
  margin: 6px 0 0;
  color: #718096;
  font-size: 12px;
}

@media (max-width: 900px) {
  .refund-layout {
    grid-template-columns: 1fr;
  }
}
</style>
