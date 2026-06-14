<template>
  <div class="panel admin-orders-page">
    <div class="page-title">
      <h1>订单管理</h1>
    </div>

    <el-table :data="rows" row-key="id">
      <el-table-column prop="orderNo" label="订单号" min-width="190" />
      <el-table-column label="实付金额" width="120">
        <template #default="{ row }">
          <strong class="amount">￥{{ Number(row.payAmount || row.totalAmount).toFixed(2) }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="优惠" width="100">
        <template #default="{ row }">
          <span v-if="Number(row.discountAmount || 0) > 0" class="discount">-￥{{ Number(row.discountAmount).toFixed(2) }}</span>
          <span v-else class="muted">无</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="130">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <div class="action-buttons">
            <el-button v-if="row.status === 'PAID'" type="primary" size="small" plain @click="shipOrder(row.id)">
              发货
            </el-button>
            <el-button v-if="row.status === 'REFUND_PENDING'" type="success" size="small" plain @click="approveRefund(row.id)">
              同意退款
            </el-button>
            <el-button v-if="row.status === 'REFUND_PENDING'" type="danger" size="small" plain @click="openRejectDialog(row)">
              拒绝退款
            </el-button>
            <span v-if="!['PAID', 'REFUND_PENDING'].includes(row.status)" class="muted">暂无操作</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="order-expand">
            <div class="info-grid">
              <div>
                <strong>收货信息</strong>
                <p>{{ row.receiverName || '暂无' }} {{ row.receiverPhone || '' }}</p>
                <p>{{ row.receiverAddress || '暂无收货地址' }}</p>
              </div>
              <div>
                <strong>物流信息</strong>
                <p>物流单号：{{ row.logisticsNo || '待发货' }}</p>
                <p>发货时间：{{ formatDate(row.shippedAt) }}</p>
              </div>
              <div v-if="row.refundReason || row.refundRejectReason">
                <strong>售后信息</strong>
                <p>类型：{{ getRefundTypeText(row.refundType) }}</p>
                <p>原因：{{ row.refundReason || '暂无' }}</p>
                <p v-if="row.refundRemark">说明：{{ row.refundRemark }}</p>
                <p v-if="row.refundRejectReason">拒绝理由：{{ row.refundRejectReason }}</p>
              </div>
            </div>
            <el-table :data="row.items" size="small">
              <el-table-column prop="productName" label="商品" />
              <el-table-column label="价格" width="100">
                <template #default="{ row: item }">￥{{ Number(item.price).toFixed(2) }}</template>
              </el-table-column>
              <el-table-column prop="quantity" label="数量" width="90" />
              <el-table-column label="小计" width="110">
                <template #default="{ row: item }">￥{{ Number(item.subtotal).toFixed(2) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="rejectDialogVisible" title="拒绝退款" width="420px">
      <el-form label-width="80px">
        <el-form-item label="订单号">
          <span>{{ rejectTarget?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="拒绝理由">
          <el-input v-model="rejectReason" type="textarea" :rows="4" maxlength="300" show-word-limit placeholder="请填写拒绝退款的原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingReject" @click="rejectRefund">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { http } from '../../api/http'

const rows = ref<any[]>([])
const rejectDialogVisible = ref(false)
const submittingReject = ref(false)
const rejectTarget = ref<any>()
const rejectReason = ref('')

async function load() {
  rows.value = await http.get('/admin/orders')
}

async function shipOrder(id: number) {
  await http.post(`/admin/orders/${id}/ship`)
  ElMessage.success('订单已发货，物流单号已生成')
  await load()
}

async function approveRefund(id: number) {
  await ElMessageBox.confirm('确定同意该订单的退款申请吗？', '售后审核', {
    confirmButtonText: '同意退款',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await http.post(`/admin/orders/${id}/refund/approve`)
  ElMessage.success('已同意退款')
  await load()
}

function openRejectDialog(row: any) {
  rejectTarget.value = row
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

async function rejectRefund() {
  if (!rejectTarget.value) return
  if (!rejectReason.value.trim()) {
    ElMessage.error('请填写拒绝理由')
    return
  }
  submittingReject.value = true
  try {
    await http.post(`/admin/orders/${rejectTarget.value.id}/refund/reject`, { rejectReason: rejectReason.value })
    rejectDialogVisible.value = false
    ElMessage.success('已拒绝退款申请')
    await load()
  } finally {
    submittingReject.value = false
  }
}

function getStatusText(status: string) {
  switch (status) {
    case 'UNPAID': return '待付款'
    case 'PAID': return '待发货'
    case 'SHIPPED': return '已发货'
    case 'COMPLETED': return '已完成'
    case 'REFUND_PENDING': return '退款待审核'
    case 'REFUND_REJECTED': return '退款已拒绝'
    case 'REFUNDED': return '已退款'
    case 'CANCELLED': return '已取消'
    default: return status
  }
}

function getStatusTagType(status: string) {
  switch (status) {
    case 'PAID': return 'warning'
    case 'SHIPPED': return 'primary'
    case 'COMPLETED': return 'success'
    case 'REFUND_PENDING': return 'danger'
    case 'REFUND_REJECTED': return 'warning'
    case 'REFUNDED': return 'info'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

function getRefundTypeText(type?: string) {
  switch (type) {
    case 'REFUND_ONLY': return '仅退款'
    case 'RETURN_REFUND': return '退货退款'
    case 'EXCHANGE': return '换货'
    default: return '未选择'
  }
}

function formatDate(value?: string) {
  if (!value) return '暂无'
  return value.replace('T', ' ').slice(0, 16)
}

onMounted(load)
</script>

<style scoped>
.admin-orders-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.amount {
  color: var(--pdd-red);
}

.discount {
  color: #38a169;
  font-weight: 700;
}

.muted {
  color: #a0aec0;
  font-size: 12px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.order-expand {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 8px 16px 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.info-grid strong {
  color: #2d3748;
  font-size: 13px;
}

.info-grid p {
  margin: 6px 0 0;
  color: #4a5568;
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 900px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
