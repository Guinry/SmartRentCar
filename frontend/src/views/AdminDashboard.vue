<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ChatLineRound,
  Collection,
  DataAnalysis,
  Discount,
  Document,
  Grid,
  House,
  OfficeBuilding,
  Plus,
  RefreshLeft,
  SwitchButton,
  Tickets,
  User,
  Van
} from '@element-plus/icons-vue'
import { apiGet, apiPatch, apiPost } from '../api/http'
import type {
  AdminStatistics,
  Car,
  ContentArticle,
  Coupon,
  Faq,
  Merchant,
  Order,
  ServiceProduct,
  ServiceRequest,
  User as UserInfo
} from '../api/types'
import { fullDateText, money, serviceLabel, statusLabel, userRoleLabels } from '../utils/format'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()
const active = ref('overview')
const stats = ref<AdminStatistics | null>(null)
const users = ref<UserInfo[]>([])
const merchants = ref<Merchant[]>([])
const cars = ref<Car[]>([])
const orders = ref<Order[]>([])
const serviceRequests = ref<ServiceRequest[]>([])
const coupons = ref<Coupon[]>([])
const articles = ref<ContentArticle[]>([])
const faqs = ref<Faq[]>([])
const serviceProducts = ref<ServiceProduct[]>([])
const loading = ref(false)
const couponDialog = ref(false)
const articleDialog = ref(false)
const faqDialog = ref(false)
const requestDrawer = ref(false)
const activeRequest = ref<ServiceRequest | null>(null)

const couponForm = reactive({
  title: '周中出行立减 50 元',
  description: '周一至周四短租订单满 260 元可用',
  type: 'ORDER_DISCOUNT',
  discountAmount: 50,
  thresholdAmount: 260,
  totalQuantity: 100
})
const articleForm = reactive({
  title: '春季自驾活动上线',
  category: 'ACTIVITY',
  summary: '适合周末短途出行的车型和优惠已更新。',
  coverUrl: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80'
})
const faqForm = reactive({
  question: '订单支付后还可以退款吗？',
  answer: '已支付或已确认订单可以在订单中心发起模拟退款，系统会释放车辆库存。',
  category: 'ORDER',
  sortOrder: 10
})
const requestForm = reactive({
  status: 'PROCESSING',
  remark: ''
})

const pendingReview = computed(() => ({
  merchants: merchants.value.filter((item) => item.status === 'PENDING').length,
  cars: cars.value.filter((item) => item.auditStatus === 'PENDING').length,
  requests: serviceRequests.value.filter((item) => ['OPEN', 'PROCESSING'].includes(item.status)).length
}))

async function loadAll() {
  loading.value = true
  try {
    const [
      statData,
      userData,
      merchantData,
      carData,
      orderData,
      requestData,
      couponData,
      articleData,
      faqData,
      productData
    ] = await Promise.all([
      apiGet<AdminStatistics>('/admin/statistics'),
      apiGet<UserInfo[]>('/admin/users'),
      apiGet<Merchant[]>('/admin/merchants'),
      apiGet<Car[]>('/admin/cars'),
      apiGet<Order[]>('/admin/orders'),
      apiGet<ServiceRequest[]>('/admin/service-requests'),
      apiGet<Coupon[]>('/admin/coupons'),
      apiGet<ContentArticle[]>('/admin/articles'),
      apiGet<Faq[]>('/admin/faqs'),
      apiGet<ServiceProduct[]>('/admin/service-products')
    ])
    stats.value = statData
    users.value = userData
    merchants.value = merchantData
    cars.value = carData
    orders.value = orderData
    serviceRequests.value = requestData
    coupons.value = couponData
    articles.value = articleData
    faqs.value = faqData
    serviceProducts.value = productData
  } finally {
    loading.value = false
  }
}

async function toggleUser(user: UserInfo) {
  const status = user.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await apiPatch(`/admin/users/${user.id}/status`, { status })
  ElMessage.success('用户状态已更新')
  loadAll()
}

async function changeMerchantStatus(merchant: Merchant, status: string) {
  await apiPatch(`/admin/merchants/${merchant.id}/status`, { status })
  ElMessage.success('商家状态已更新')
  loadAll()
}

async function changeCarAudit(car: Car, status: string) {
  await apiPatch(`/admin/cars/${car.id}/audit-status`, { status })
  ElMessage.success('车辆审核状态已更新')
  loadAll()
}

async function toggleCoupon(coupon: Coupon) {
  const status = coupon.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await apiPatch(`/admin/coupons/${coupon.id}/status`, { status })
  ElMessage.success('优惠券状态已更新')
  loadAll()
}

async function toggleArticle(article: ContentArticle) {
  const status = article.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await apiPatch(`/admin/articles/${article.id}/status`, { status })
  ElMessage.success('内容状态已更新')
  loadAll()
}

async function toggleFaq(faq: Faq) {
  const status = faq.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await apiPatch(`/admin/faqs/${faq.id}/status`, { status })
  ElMessage.success('FAQ 状态已更新')
  loadAll()
}

async function toggleProduct(product: ServiceProduct) {
  const status = product.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await apiPatch(`/admin/service-products/${product.id}/status`, { status })
  ElMessage.success('服务产品状态已更新')
  loadAll()
}

async function createCoupon() {
  await apiPost<Coupon>('/admin/coupons', couponForm)
  ElMessage.success('优惠券已创建')
  couponDialog.value = false
  loadAll()
}

async function createArticle() {
  await apiPost<ContentArticle>('/admin/articles', articleForm)
  ElMessage.success('活动内容已发布')
  articleDialog.value = false
  loadAll()
}

async function createFaq() {
  await apiPost<Faq>('/admin/faqs', faqForm)
  ElMessage.success('FAQ 已新增')
  faqDialog.value = false
  loadAll()
}

function openRequest(row: ServiceRequest) {
  activeRequest.value = row
  requestForm.status = row.status === 'OPEN' ? 'PROCESSING' : row.status
  requestForm.remark = row.remark || ''
  requestDrawer.value = true
}

function logout() {
  auth.logout()
  router.push('/login')
}

async function updateRequest() {
  if (!activeRequest.value) return
  await apiPatch<ServiceRequest>(`/admin/service-requests/${activeRequest.value.id}/status`, requestForm)
  ElMessage.success('服务申请已更新')
  requestDrawer.value = false
  loadAll()
}

onMounted(loadAll)
</script>

<template>
  <main class="ops-shell admin-shell" v-loading="loading">
    <aside class="ops-side admin-side">
      <div class="ops-brand">
        <span class="brand-mark">SR</span>
        <div>
          <strong>平台控制台</strong>
          <small>审核、监管与内容配置</small>
        </div>
      </div>
      <button :class="{ active: active === 'overview' }" type="button" @click="active = 'overview'"><el-icon><Grid /></el-icon>总览看板</button>
      <button :class="{ active: active === 'users' }" type="button" @click="active = 'users'"><el-icon><User /></el-icon>用户管理</button>
      <button :class="{ active: active === 'merchants' }" type="button" @click="active = 'merchants'"><el-icon><OfficeBuilding /></el-icon>商家审核</button>
      <button :class="{ active: active === 'cars' }" type="button" @click="active = 'cars'"><el-icon><Van /></el-icon>车辆审核</button>
      <button :class="{ active: active === 'orders' }" type="button" @click="active = 'orders'"><el-icon><Tickets /></el-icon>订单监管</button>
      <button :class="{ active: active === 'requests' }" type="button" @click="active = 'requests'"><el-icon><Document /></el-icon>服务预约</button>
      <button :class="{ active: active === 'coupons' }" type="button" @click="active = 'coupons'"><el-icon><Discount /></el-icon>优惠券</button>
      <button :class="{ active: active === 'content' }" type="button" @click="active = 'content'"><el-icon><Collection /></el-icon>内容与 FAQ</button>
      <button :class="{ active: active === 'products' }" type="button" @click="active = 'products'"><el-icon><ChatLineRound /></el-icon>服务产品</button>
    </aside>

    <section class="ops-main">
      <div class="ops-topbar">
        <div>
          <p class="eyebrow">Admin Console</p>
          <h1>平台管理</h1>
        </div>
        <div class="toolbar">
          <span class="console-user">{{ auth.user?.nickname }} · 管理员</span>
          <el-button :icon="House" @click="router.push('/')">前台首页</el-button>
          <el-button :icon="RefreshLeft" @click="loadAll">刷新</el-button>
          <el-button v-if="active === 'coupons'" type="primary" :icon="Plus" @click="couponDialog = true">新增优惠券</el-button>
          <el-button v-if="active === 'content'" type="primary" :icon="Plus" @click="articleDialog = true">发布活动</el-button>
          <el-button v-if="active === 'content'" :icon="Plus" @click="faqDialog = true">新增 FAQ</el-button>
          <el-button :icon="SwitchButton" circle @click="logout" />
        </div>
      </div>

      <section v-if="active === 'overview' && stats" class="ops-content">
        <section class="metric-row">
          <div><span>用户</span><strong>{{ stats.userCount }}</strong></div>
          <div><span>商家</span><strong>{{ stats.merchantCount }}</strong></div>
          <div><span>车辆</span><strong>{{ stats.carCount }}</strong></div>
          <div><span>订单</span><strong>{{ stats.orderCount }}</strong></div>
          <div><span>成交金额</span><strong>{{ money(stats.paidAmount) }}</strong></div>
        </section>
        <div class="ops-grid three">
          <section class="plain-panel alert-panel">
            <el-icon><OfficeBuilding /></el-icon>
            <span>待审核商家</span>
            <strong>{{ pendingReview.merchants }}</strong>
          </section>
          <section class="plain-panel alert-panel">
            <el-icon><Van /></el-icon>
            <span>待审核车辆</span>
            <strong>{{ pendingReview.cars }}</strong>
          </section>
          <section class="plain-panel alert-panel">
            <el-icon><DataAnalysis /></el-icon>
            <span>待处理服务</span>
            <strong>{{ pendingReview.requests }}</strong>
          </section>
        </div>
        <section class="plain-panel">
          <div class="panel-head"><h2>近期订单</h2><span>{{ orders.length }} 单</span></div>
          <el-table :data="orders.slice(0, 8)" row-key="id" class="data-table compact">
            <el-table-column prop="orderNo" label="订单号" min-width="190" />
            <el-table-column prop="carName" label="车辆" min-width="160" />
            <el-table-column label="金额" width="120"><template #default="{ row }">{{ money(row.totalAmount) }}</template></el-table-column>
            <el-table-column label="状态" width="130"><template #default="{ row }"><el-tag>{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
            <el-table-column label="创建时间" min-width="170"><template #default="{ row }">{{ fullDateText(row.createdAt) }}</template></el-table-column>
          </el-table>
        </section>
      </section>

      <section v-if="active === 'users'" class="ops-content">
        <el-table :data="users" row-key="id" class="data-table">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" min-width="140" />
          <el-table-column prop="nickname" label="昵称" min-width="140" />
          <el-table-column prop="phone" label="手机号" min-width="130" />
          <el-table-column label="角色" width="120"><template #default="{ row }"><el-tag>{{ userRoleLabels[row.role] || row.role }}</el-tag></template></el-table-column>
          <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ row.status === 'ACTIVE' ? '启用' : '禁用' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="120"><template #default="{ row }"><el-button size="small" @click="toggleUser(row)">{{ row.status === 'ACTIVE' ? '禁用' : '启用' }}</el-button></template></el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'merchants'" class="ops-content">
        <el-table :data="merchants" row-key="id" class="data-table">
          <el-table-column prop="companyName" label="公司" min-width="240" />
          <el-table-column prop="contactName" label="联系人" width="120" />
          <el-table-column prop="phone" label="电话" min-width="130" />
          <el-table-column prop="licenseNo" label="许可证" min-width="170" />
          <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag>{{ row.status }}</el-tag></template></el-table-column>
          <el-table-column label="审核操作" width="180">
            <template #default="{ row }">
              <el-button v-if="row.status !== 'APPROVED'" size="small" type="primary" @click="changeMerchantStatus(row, 'APPROVED')">通过</el-button>
              <el-button v-if="row.status !== 'REJECTED'" size="small" @click="changeMerchantStatus(row, 'REJECTED')">驳回</el-button>
              <el-button v-if="row.status === 'APPROVED'" size="small" @click="changeMerchantStatus(row, 'DISABLED')">停用</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'cars'" class="ops-content">
        <el-table :data="cars" row-key="id" class="data-table">
          <el-table-column label="车辆" min-width="260">
            <template #default="{ row }">
              <div class="table-car">
                <img :src="row.imageUrl" alt="" />
                <div><strong>{{ row.brand }} {{ row.model }}</strong><small>{{ row.plateNo }}</small></div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="city" label="城市" width="90" />
          <el-table-column label="日租金" width="120"><template #default="{ row }">{{ money(row.dailyPrice) }}</template></el-table-column>
          <el-table-column prop="status" label="上架状态" width="120" />
          <el-table-column prop="auditStatus" label="审核状态" width="120" />
          <el-table-column label="审核操作" width="180">
            <template #default="{ row }">
              <el-button v-if="row.auditStatus !== 'APPROVED'" size="small" type="primary" @click="changeCarAudit(row, 'APPROVED')">通过</el-button>
              <el-button v-if="row.auditStatus !== 'REJECTED'" size="small" @click="changeCarAudit(row, 'REJECTED')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'orders'" class="ops-content">
        <el-table :data="orders" row-key="id" class="data-table">
          <el-table-column prop="orderNo" label="订单号" min-width="190" />
          <el-table-column prop="carName" label="车辆" min-width="170" />
          <el-table-column label="金额" width="120"><template #default="{ row }">{{ money(row.totalAmount) }}</template></el-table-column>
          <el-table-column label="优惠" width="110"><template #default="{ row }">{{ money(row.discountAmount) }}</template></el-table-column>
          <el-table-column label="状态" width="130"><template #default="{ row }"><el-tag>{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
          <el-table-column label="创建时间" min-width="180"><template #default="{ row }">{{ fullDateText(row.createdAt) }}</template></el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'requests'" class="ops-content">
        <el-table :data="serviceRequests" row-key="id" class="data-table">
          <el-table-column label="服务" width="140"><template #default="{ row }">{{ serviceLabel(row.serviceType) }}</template></el-table-column>
          <el-table-column prop="city" label="城市" width="90" />
          <el-table-column prop="name" label="联系人" width="100" />
          <el-table-column prop="phone" label="电话" min-width="130" />
          <el-table-column label="预算" width="120"><template #default="{ row }">{{ money(row.budget) }}</template></el-table-column>
          <el-table-column prop="requirements" label="需求" min-width="260" />
          <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag>{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="110"><template #default="{ row }"><el-button size="small" @click="openRequest(row)">处理</el-button></template></el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'coupons'" class="ops-content">
        <el-table :data="coupons" row-key="id" class="data-table">
          <el-table-column prop="title" label="优惠券" min-width="220" />
          <el-table-column prop="description" label="说明" min-width="240" />
          <el-table-column label="抵扣" width="110"><template #default="{ row }">{{ money(row.discountAmount) }}</template></el-table-column>
          <el-table-column label="门槛" width="110"><template #default="{ row }">{{ money(row.thresholdAmount) }}</template></el-table-column>
          <el-table-column label="领取" width="130"><template #default="{ row }">{{ row.claimedQuantity }} / {{ row.totalQuantity }}</template></el-table-column>
          <el-table-column prop="status" label="状态" width="100" />
          <el-table-column label="操作" width="110"><template #default="{ row }"><el-button size="small" @click="toggleCoupon(row)">{{ row.status === 'ACTIVE' ? '停用' : '启用' }}</el-button></template></el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'content'" class="ops-content ops-grid two">
        <section class="plain-panel">
          <div class="panel-head"><h2>活动资讯</h2><span>{{ articles.length }} 篇</span></div>
          <article v-for="article in articles" :key="article.id" class="article-row">
            <img :src="article.coverUrl" alt="" />
            <div>
              <strong>{{ article.title }}</strong>
              <p>{{ article.summary }}</p>
              <small>{{ article.category }} · {{ article.status }} · {{ fullDateText(article.publishedAt) }}</small>
              <el-button size="small" text @click="toggleArticle(article)">{{ article.status === 'ACTIVE' ? '下线' : '上线' }}</el-button>
            </div>
          </article>
        </section>
        <section class="plain-panel">
          <div class="panel-head"><h2>帮助问答</h2><span>{{ faqs.length }} 条</span></div>
          <el-collapse class="help-faq">
            <el-collapse-item v-for="faq in faqs" :key="faq.id" :title="faq.question">
              {{ faq.answer }}
              <div class="collapse-actions">
                <el-tag size="small">{{ faq.status }}</el-tag>
                <el-button size="small" text @click="toggleFaq(faq)">{{ faq.status === 'ACTIVE' ? '下线' : '上线' }}</el-button>
              </div>
            </el-collapse-item>
          </el-collapse>
        </section>
      </section>

      <section v-if="active === 'products'" class="ops-content service-strip admin-products">
        <button v-for="product in serviceProducts" :key="product.id" type="button" @click="toggleProduct(product)">
          <el-icon><ChatLineRound /></el-icon>
          <strong>{{ product.name }}</strong>
          <span>{{ product.subtitle }} · {{ product.status === 'ACTIVE' ? '启用中' : '已停用' }}</span>
        </button>
      </section>
    </section>

    <el-dialog v-model="couponDialog" title="新增优惠券" width="560px">
      <el-form label-position="top" class="form-grid">
        <el-form-item label="标题"><el-input v-model="couponForm.title" /></el-form-item>
        <el-form-item label="类型"><el-input v-model="couponForm.type" /></el-form-item>
        <el-form-item label="抵扣金额"><el-input-number v-model="couponForm.discountAmount" :min="1" /></el-form-item>
        <el-form-item label="使用门槛"><el-input-number v-model="couponForm.thresholdAmount" :min="0" /></el-form-item>
        <el-form-item label="发放数量"><el-input-number v-model="couponForm.totalQuantity" :min="1" /></el-form-item>
        <el-form-item class="form-span" label="说明"><el-input v-model="couponForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="couponDialog = false">取消</el-button>
        <el-button type="primary" @click="createCoupon">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="articleDialog" title="发布活动资讯" width="640px">
      <el-form label-position="top" class="form-grid">
        <el-form-item label="标题"><el-input v-model="articleForm.title" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="articleForm.category" /></el-form-item>
        <el-form-item class="form-span" label="封面 URL"><el-input v-model="articleForm.coverUrl" /></el-form-item>
        <el-form-item class="form-span" label="摘要"><el-input v-model="articleForm.summary" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="articleDialog = false">取消</el-button>
        <el-button type="primary" @click="createArticle">发布</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="faqDialog" title="新增 FAQ" width="560px">
      <el-form label-position="top" class="form-grid">
        <el-form-item label="问题"><el-input v-model="faqForm.question" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="faqForm.category" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="faqForm.sortOrder" :min="0" /></el-form-item>
        <el-form-item class="form-span" label="回答"><el-input v-model="faqForm.answer" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="faqDialog = false">取消</el-button>
        <el-button type="primary" @click="createFaq">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="requestDrawer" title="处理服务申请" size="420px">
      <el-form label-position="top">
        <el-form-item label="申请信息">
          <div class="drawer-summary">
            <strong>{{ activeRequest ? serviceLabel(activeRequest.serviceType) : '-' }}</strong>
            <span>{{ activeRequest?.city }} · {{ activeRequest?.name }} · {{ activeRequest?.phone }}</span>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="requestForm.status">
            <el-option label="待跟进" value="OPEN" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="RESOLVED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="requestForm.remark" type="textarea" :rows="5" />
        </el-form-item>
        <el-button type="primary" class="wide" @click="updateRequest">保存</el-button>
      </el-form>
    </el-drawer>
  </main>
</template>
