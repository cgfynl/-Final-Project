import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import ProductListView from '../views/ProductListView.vue'
import ProductDetailView from '../views/ProductDetailView.vue'
import CartView from '../views/CartView.vue'
import OrdersView from '../views/OrdersView.vue'
import ProfileView from '../views/ProfileView.vue'
import ConfirmOrderView from '../views/ConfirmOrderView.vue'
import RefundApplyView from '../views/RefundApplyView.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import AdminDashboard from '../views/admin/AdminDashboard.vue'
import AdminProducts from '../views/admin/AdminProducts.vue'
import AdminCategories from '../views/admin/AdminCategories.vue'
import AdminUsers from '../views/admin/AdminUsers.vue'
import AdminOrders from '../views/admin/AdminOrders.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: HomeView },
    { path: '/login', component: LoginView },
    { path: '/products', component: ProductListView },
    { path: '/products/:id', component: ProductDetailView },
    { path: '/cart', component: CartView, meta: { requiresAuth: true } },
    { path: '/orders', component: OrdersView, meta: { requiresAuth: true } },
    { path: '/profile', component: ProfileView, meta: { requiresAuth: true } },
    { path: '/confirm-order', component: ConfirmOrderView, meta: { requiresAuth: true } },
    { path: '/orders/:id/refund', component: RefundApplyView, meta: { requiresAuth: true } },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        { path: '', component: AdminDashboard },
        { path: 'products', component: AdminProducts },
        { path: 'categories', component: AdminCategories },
        { path: 'users', component: AdminUsers },
        { path: 'orders', component: AdminOrders }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLogin) {
    return `/login?redirect=${encodeURIComponent(to.fullPath)}`
  }
  if (to.meta.requiresAdmin && !auth.isAdmin) {
    return '/'
  }
})

export default router
