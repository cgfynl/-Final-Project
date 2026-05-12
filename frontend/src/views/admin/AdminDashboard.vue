<template>
  <section class="dashboard">
    <div class="dashboard-hero">
      <div>
        <p class="eyebrow">管理工作台</p>
        <h1>OneStop Box 后台概览</h1>
        <p class="summary">集中查看商品上架、用户状态和订单支付情况，快速进入常用管理功能。</p>
      </div>
      <el-button type="primary" size="large" @click="$router.push('/admin/products')">管理商品</el-button>
    </div>

    <div class="metric-grid">
      <div class="metric">
        <span>商品总数</span>
        <strong>{{ products.length }}</strong>
        <small>上架 {{ onShelfCount }} 件</small>
      </div>
      <div class="metric">
        <span>分类数量</span>
        <strong>{{ categories.length }}</strong>
        <small>用于商品筛选展示</small>
      </div>
      <div class="metric">
        <span>有效用户</span>
        <strong>{{ activeUserCount }}</strong>
        <small>共 {{ users.length }} 个账号</small>
      </div>
      <div class="metric">
        <span>已支付订单</span>
        <strong>{{ paidOrderCount }}</strong>
        <small>销售额 ￥{{ paidAmount }}</small>
      </div>
    </div>

    <div class="work-grid">
      <RouterLink class="work-item" to="/admin/products">
        <strong>商品运营</strong>
        <span>新增商品、调整库存、修改价格、上下架商品。</span>
      </RouterLink>
      <RouterLink class="work-item" to="/admin/categories">
        <strong>分类维护</strong>
        <span>管理前台分类筛选项和展示顺序。</span>
      </RouterLink>
      <RouterLink class="work-item" to="/admin/users">
        <strong>用户状态</strong>
        <span>查看用户账号，并对异常账号进行禁用或恢复。</span>
      </RouterLink>
      <RouterLink class="work-item" to="/admin/orders">
        <strong>订单跟踪</strong>
        <span>查看订单明细、支付状态和成交金额。</span>
      </RouterLink>
    </div>

    <div class="panel recent-panel">
      <div class="page-title">
        <h1>最近订单</h1>
      </div>
      <el-table :data="recentOrders" empty-text="暂无订单">
        <el-table-column prop="orderNo" label="订单号" min-width="190" />
        <el-table-column prop="totalAmount" label="金额" width="110" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PAID' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      </el-table>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { http } from '../../api/http'

const products = ref<any[]>([])
const categories = ref<any[]>([])
const users = ref<any[]>([])
const orders = ref<any[]>([])

const onShelfCount = computed(() => products.value.filter((item) => item.status === 'ON_SHELF').length)
const activeUserCount = computed(() => users.value.filter((item) => item.status === 'ACTIVE').length)
const paidOrderCount = computed(() => orders.value.filter((item) => item.status === 'PAID').length)
const paidAmount = computed(() =>
  orders.value
    .filter((item) => item.status === 'PAID')
    .reduce((sum, item) => sum + Number(item.totalAmount || 0), 0)
    .toFixed(2)
)
const recentOrders = computed(() => orders.value.slice(0, 5))

onMounted(async () => {
  const [productData, categoryData, userData, orderData] = await Promise.all([
    http.get<any, any[]>('/admin/products'),
    http.get<any, any[]>('/admin/categories'),
    http.get<any, any[]>('/admin/users'),
    http.get<any, any[]>('/admin/orders')
  ])
  products.value = productData
  categories.value = categoryData
  users.value = userData
  orders.value = orderData
})
</script>

<style scoped>
.dashboard {
  display: grid;
  gap: 18px;
}

.dashboard-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 26px;
  background: #ffffff;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
}

.eyebrow {
  margin: 0 0 8px;
  color: #1167b1;
  font-weight: 700;
}

.dashboard-hero h1 {
  margin: 0;
  font-size: 30px;
}

.summary {
  margin: 10px 0 0;
  color: #64748b;
}

.metric-grid,
.work-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.metric,
.work-item {
  padding: 18px;
  min-height: 124px;
  background: #ffffff;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
}

.metric span,
.work-item span {
  color: #64748b;
}

.metric strong {
  display: block;
  margin: 12px 0 8px;
  font-size: 34px;
  color: #172033;
}

.metric small {
  color: #1167b1;
}

.work-item {
  display: grid;
  align-content: start;
  gap: 10px;
}

.work-item strong {
  color: #172033;
  font-size: 18px;
}

.recent-panel {
  overflow: hidden;
}

@media (max-width: 980px) {
  .metric-grid,
  .work-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .dashboard-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .metric-grid,
  .work-grid {
    grid-template-columns: 1fr;
  }
}
</style>
