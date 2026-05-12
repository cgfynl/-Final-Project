<template>
  <section>
    <div v-if="!compact" class="page-title">
      <h1>商品列表</h1>
    </div>
    <div class="toolbar">
      <el-select v-model="categoryId" clearable placeholder="全部分类" style="width: 160px" @change="load">
        <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
      </el-select>
      <el-input v-model="keyword" clearable placeholder="搜索商品" style="width: 220px" @keyup.enter="load" />
      <el-select v-model="sort" style="width: 160px" @change="load">
        <el-option label="默认排序" value="" />
        <el-option label="价格升序" value="priceAsc" />
        <el-option label="价格降序" value="priceDesc" />
        <el-option label="销量优先" value="sales" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <div class="product-grid">
      <article v-for="product in products" :key="product.id" class="product-card">
        <img :src="product.imageUrl || fallbackImage" :alt="product.name" @error="onImageError" />
        <div class="product-body">
          <p class="product-name">{{ product.name }}</p>
          <div style="display:flex; justify-content:space-between; align-items:center;">
            <span class="price">￥{{ product.price }}</span>
            <span class="muted">销量 {{ product.sales }}</span>
          </div>
          <el-button type="primary" plain style="width:100%; margin-top: 12px;" @click="$router.push(`/products/${product.id}`)">查看详情</el-button>
        </div>
      </article>
    </div>
    <el-pagination
      v-if="!compact"
      v-model:current-page="page"
      :page-size="size"
      :total="total"
      layout="prev, pager, next"
      style="margin-top: 20px; justify-content: center;"
      @current-change="load"
    />
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { http } from '../api/http'
import { fallbackImage, onImageError } from '../utils/image'

defineProps<{ compact?: boolean }>()

const categories = ref<any[]>([])
const products = ref<any[]>([])
const categoryId = ref<number>()
const keyword = ref('')
const sort = ref('')
const page = ref(1)
const size = ref(8)
const total = ref(0)

async function loadCategories() {
  categories.value = await http.get('/categories')
}

async function load() {
  const data = await http.get<any, any>('/products', {
    params: { categoryId: categoryId.value, keyword: keyword.value, sort: sort.value, page: page.value, size: size.value }
  })
  products.value = data.records
  total.value = data.total
}

onMounted(async () => {
  await loadCategories()
  await load()
})
</script>
