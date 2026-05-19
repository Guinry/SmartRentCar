<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ChatDotSquare,
  CreditCard,
  DocumentChecked,
  RefreshLeft,
  Tickets,
  Van
} from '@element-plus/icons-vue'
import { apiGet, apiPost } from '../api/http'
import type { Order, ServiceRequest } from '../api/types'
import { dateText, fullDateText, money, serviceLabel, statusLabel } from '../utils/format'

const active = ref('orders')
const orders = ref<Order[]>([])
const serviceRequests = ref<ServiceRequest[]>([])
const loading = ref(false)
const reviewVisible = ref(false)
const activeOrder = ref<Order | null>(null)
const reviewForm = reactive({
  rating: 5,
  content: '车辆整洁，取还车流程顺畅。'
})

const orderStats = computed(() => {
  const paid = orders.value.filter((item) => ['PAID', 'CONFIRMED', 'IN_USE', 'COMPLETED'].includes(item.status)).length
  const pending = orders.value.filter((item) => item.status === 'PENDING_PAYMENT').length
  const total = orders.value.reduce((sum, item) => sum + Number(item.totalAmount || 0), 0)
  return { paid, pending, total }
})

const requestStats = computed(() => ({
  open: serviceRequests.value.filter((item) => item.status === 'OPEN').length,
  processing: serviceRequests.value.filter((item) => item.status === 'PROCESSING').length
}))

async function loadAll() {
  loading.value = true
  try {
    const [orderData, requestData] = await Promise.all([
      apiGet<Order[]>('/orders'),
      apiGet<ServiceRequest[]>('/service-requests/my')
    ])
    orders.value = orderData
    serviceRequests.value = requestData
  } finally {
    loading.value = false
  }
}

async function pay(order: Order) {
  await apiPost<Order>(`/orders/${order.id}/pay`)
  ElMessage.success('模拟支付成功')
  loadAll()
}

async function cancel(order: Order) {
  await apiPost<Order>(`/orders/${order.id}/cancel`)
  ElMessage.success('订单已取消，库存已释放')
  loadAll()
}

async function refund(order: Order) {
  await apiPost<Order>(`/orders/${order.id}/refund`, { reason: '行程变化，申请退款' })
  ElMessage.success('退款已完成')
  loadAll()
}

function openReview(order: Order) {
  activeOrder.value = order
  reviewVisible.value = true
}

async function submitReview() {
  if (!activeOrder.value) return
  await apiPost('/reviews', { orderId: activeOrder.value.id, ...reviewForm })
  ElMessage.success('评价已提交')
  reviewVisible.value = false
}

onMounted(loadAll)
</script>

<template>
  <main class="workspace page-narrow orders-workspace" v-loading="loading">
    <div class="section-head">
      <div>
        <p class="eyebrow">My Trips</p>
        <h1>我的行程</h1>
        <span>短租订单、长租咨询、接送机和企业用车申请集中查看。</span>
      </div>
      <el-button :icon="RefreshLeft" @click="loadAll">刷新</el-button>
    </div>

    <section class="metric-row">
      <div><span>全部短租订单</span><strong>{{ orders.length }}</strong></div>
      <div><span>待支付</span><strong>{{ orderStats.pending }}</strong></div>
      <div><span>履约中/已完成</span><strong>{{ orderStats.paid }}</strong></div>
      <div><span>服务申请</span><strong>{{ serviceRequests.length }}</strong></div>
      <div><span>订单金额</span><strong>{{ money(orderStats.total) }}</strong></div>
    </section>

    <el-tabs v-model="active" class="workspace-tabs">
      <el-tab-pane name="orders">
        <template #label>
          <span class="tab-label"><el-icon><Tickets /></el-icon>短租订单</span>
        </template>

        <div class="order-list">
          <article v-for="order in orders" :key="order.id" class="order-item">
            <img :src="order.carImageUrl" :alt="order.carName" />
            <div class="order-main">
              <header>
                <div>
                  <el-tag effect="plain">{{ statusLabel(order.status) }}</el-tag>
                  <h3>{{ order.carName || `车辆 #${order.carId}` }}</h3>
                </div>
                <strong>{{ money(order.totalAmount) }}</strong>
              </header>
              <dl class="detail-grid small">
                <div><dt>订单号</dt><dd>{{ order.orderNo }}</dd></div>
                <div><dt>取车</dt><dd>{{ dateText(order.startTime) }}</dd></div>
                <div><dt>还车</dt><dd>{{ dateText(order.endTime) }}</dd></div>
                <div><dt>租期</dt><dd>{{ order.days }} 天</dd></div>
                <div><dt>服务</dt><dd>{{ serviceLabel(order.serviceType) }}</dd></div>
                <div><dt>保障</dt><dd>{{ order.protectionPlan || '基础保障' }}</dd></div>
                <div><dt>优惠抵扣</dt><dd>{{ money(order.discountAmount) }}</dd></div>
                <div><dt>押金</dt><dd>{{ money(order.deposit) }}</dd></div>
              </dl>
              <p class="muted-line">取车：{{ order.pickupAddress || '-' }} · 还车：{{ order.returnAddress || '-' }}</p>
              <footer class="row-actions">
                <el-button v-if="order.status === 'PENDING_PAYMENT'" type="primary" :icon="CreditCard" @click="pay(order)">支付</el-button>
                <el-button v-if="order.status === 'PENDING_PAYMENT'" @click="cancel(order)">取消</el-button>
                <el-button v-if="['PAID', 'CONFIRMED'].includes(order.status)" @click="refund(order)">退款</el-button>
                <el-button v-if="order.status === 'COMPLETED'" :icon="ChatDotSquare" @click="openReview(order)">评价</el-button>
              </footer>
            </div>
          </article>
          <el-empty v-if="!orders.length" description="暂无短租订单" />
        </div>
      </el-tab-pane>

      <el-tab-pane name="requests">
        <template #label>
          <span class="tab-label"><el-icon><DocumentChecked /></el-icon>服务申请</span>
        </template>

        <section class="request-summary">
          <div><span>待跟进</span><strong>{{ requestStats.open }}</strong></div>
          <div><span>处理中</span><strong>{{ requestStats.processing }}</strong></div>
        </section>

        <el-table :data="serviceRequests" row-key="id" class="data-table">
          <el-table-column label="服务" min-width="150">
            <template #default="{ row }">
              <span class="with-icon"><el-icon><Van /></el-icon>{{ serviceLabel(row.serviceType) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="city" label="城市" width="100" />
          <el-table-column prop="name" label="联系人" width="110" />
          <el-table-column prop="phone" label="手机号" min-width="130" />
          <el-table-column label="需求" min-width="260">
            <template #default="{ row }">
              <span>{{ row.requirements || row.routeFrom || row.companyName || '顾问电话沟通' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="预算" width="120">
            <template #default="{ row }">{{ money(row.budget) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }"><el-tag>{{ statusLabel(row.status) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="提交时间" min-width="170">
            <template #default="{ row }">{{ fullDateText(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="reviewVisible" title="车辆评价" width="420px">
      <el-form label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :icon="ChatDotSquare" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </main>
</template>
