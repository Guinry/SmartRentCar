import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import CarListView from '../views/CarListView.vue'
import CarDetailView from '../views/CarDetailView.vue'
import AiAssistantView from '../views/AiAssistantView.vue'
import ServiceRequestView from '../views/ServiceRequestView.vue'
import StoresView from '../views/StoresView.vue'
import CouponsView from '../views/CouponsView.vue'
import HelpView from '../views/HelpView.vue'
import OrdersView from '../views/OrdersView.vue'
import MerchantDashboard from '../views/MerchantDashboard.vue'
import AdminDashboard from '../views/AdminDashboard.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/cars', name: 'cars', component: CarListView },
    { path: '/cars/:id', name: 'carDetail', component: CarDetailView },
    { path: '/ai', name: 'ai', component: AiAssistantView, meta: { requiresAuth: true } },
    { path: '/services/:type', name: 'serviceRequest', component: ServiceRequestView, meta: { requiresAuth: true } },
    { path: '/stores', name: 'stores', component: StoresView },
    { path: '/coupons', name: 'coupons', component: CouponsView },
    { path: '/help', name: 'help', component: HelpView },
    { path: '/orders', name: 'orders', component: OrdersView, meta: { requiresAuth: true } },
    { path: '/merchant', name: 'merchant', component: MerchantDashboard, meta: { requiresAuth: true, roles: ['MERCHANT', 'ADMIN'] } },
    { path: '/admin', name: 'admin', component: AdminDashboard, meta: { requiresAuth: true, roles: ['ADMIN'] } }
  ],
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthed) {
    return '/login'
  }
  const roles = to.meta.roles as string[] | undefined
  if (roles && auth.user && !roles.includes(auth.user.role)) {
    return '/'
  }
  return true
})

export default router

