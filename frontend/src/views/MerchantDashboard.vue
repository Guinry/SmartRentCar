<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Box,
  Calendar,
  DocumentChecked,
  Grid,
  House,
  Money,
  Plus,
  RefreshLeft,
  SwitchButton,
  Tickets,
  Van
} from '@element-plus/icons-vue'
import { apiGet, apiPatch, apiPost } from '../api/http'
import type { Car, Order, ServiceRequest, Store } from '../api/types'
import { dateText, money, serviceLabel, statusLabel } from '../utils/format'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()
const active = ref('overview')
const cars = ref<Car[]>([])
const orders = ref<Order[]>([])
const serviceRequests = ref<ServiceRequest[]>([])
const stores = ref<Store[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const requestDrawer = ref(false)
const activeRequest = ref<ServiceRequest | null>(null)
const requestForm = reactive({
  status: 'PROCESSING',
  remark: ''
})
const carForm = reactive({
  storeId: undefined as number | undefined,
  city: '上海',
  brand: '蔚来',
  model: 'ET5',
  plateNo: '沪E·N2026',
  carType: '轿车',
  energyType: '新能源',
  seats: 5,
  dailyPrice: 459,
  deposit: 2500,
  tags: '新能源,智能座舱,舒适',
  imageUrl: 'https://images.unsplash.com/photo-1619767886558-efdc259cde1a?auto=format&fit=crop&w=1200&q=80',
  description: '适合城市出行和商务接待的智能电动车。',
  totalStock: 2
})

const metrics = computed(() => {
  const availableStock = cars.value.reduce((sum, car) => sum + Number(car.availableStock || 0), 0)
  const paidOrders = orders.value.filter((order) => ['PAID', 'CONFIRMED', 'IN_USE', 'COMPLETED'].includes(order.status))
  const revenue = paidOrders.reduce((sum, order) => sum + Number(order.totalAmount || 0), 0)
  return {
    cars: cars.value.length,
    availableStock,
    pendingOrders: orders.value.filter((order) => order.status === 'PAID').length,
    serviceRequests: serviceRequests.value.filter((item) => ['OPEN', 'PROCESSING'].includes(item.status)).length,
    revenue
  }
})

const inventoryRows = computed(() => cars.value.map((car) => ({
  ...car,
  stockState: Number(car.availableStock || 0) > 2 ? '充足' : Number(car.availableStock || 0) > 0 ? '紧张' : '无库存'
})))

async function loadAll() {
  loading.value = true
  try {
    const [carData, orderData, requestData, storeData] = await Promise.all([
      apiGet<Car[]>('/merchant/cars'),
      apiGet<Order[]>('/merchant/orders'),
      apiGet<ServiceRequest[]>('/merchant/service-requests'),
      apiGet<Store[]>('/stores')
    ])
    cars.value = carData
    orders.value = orderData
    serviceRequests.value = requestData
    stores.value = storeData
    if (!carForm.storeId && storeData.length) {
      carForm.storeId = storeData[0].id
      carForm.city = storeData[0].city
    }
  } finally {
    loading.value = false
  }
}

async function createCar() {
  await apiPost<Car>('/merchant/cars', carForm)
  ElMessage.success('车辆已发布')
  dialogVisible.value = false
  loadAll()
}

async function changeCarStatus(car: Car) {
  const status = car.status === 'ON_SHELF' ? 'OFF_SHELF' : 'ON_SHELF'
  await apiPatch(`/merchant/cars/${car.id}/status`, null, { status })
  ElMessage.success('车辆状态已更新')
  loadAll()
}

async function changeOrderStatus(order: Order, status: string) {
  await apiPatch<Order>(`/merchant/orders/${order.id}/status`, null, { status })
  ElMessage.success('订单状态已更新')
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
  await apiPatch<ServiceRequest>(`/merchant/service-requests/${activeRequest.value.id}/status`, requestForm)
  ElMessage.success('服务申请已更新')
  requestDrawer.value = false
  loadAll()
}

onMounted(loadAll)
</script>

<template>
  <main class="ops-shell" v-loading="loading">
    <aside class="ops-side">
      <div class="ops-brand">
        <span class="brand-mark">SR</span>
        <div>
          <strong>商家工作台</strong>
          <small>门店履约与车辆运营</small>
        </div>
      </div>
      <button :class="{ active: active === 'overview' }" type="button" @click="active = 'overview'"><el-icon><Grid /></el-icon>经营概览</button>
      <button :class="{ active: active === 'cars' }" type="button" @click="active = 'cars'"><el-icon><Van /></el-icon>车辆管理</button>
      <button :class="{ active: active === 'inventory' }" type="button" @click="active = 'inventory'"><el-icon><Box /></el-icon>库存监控</button>
      <button :class="{ active: active === 'orders' }" type="button" @click="active = 'orders'"><el-icon><Tickets /></el-icon>订单处理</button>
      <button :class="{ active: active === 'requests' }" type="button" @click="active = 'requests'"><el-icon><DocumentChecked /></el-icon>服务预约</button>
      <button :class="{ active: active === 'stores' }" type="button" @click="active = 'stores'"><el-icon><Calendar /></el-icon>门店服务</button>
    </aside>

    <section class="ops-main">
      <div class="ops-topbar">
        <div>
          <p class="eyebrow">Merchant Console</p>
          <h1>运营工作台</h1>
        </div>
        <div class="toolbar">
          <span class="console-user">{{ auth.user?.nickname }} · 商家</span>
          <el-button :icon="House" @click="router.push('/')">前台首页</el-button>
          <el-button :icon="RefreshLeft" @click="loadAll">刷新</el-button>
          <el-button type="primary" :icon="Plus" @click="dialogVisible = true">新增车辆</el-button>
          <el-button :icon="SwitchButton" circle @click="logout" />
        </div>
      </div>

      <section v-if="active === 'overview'" class="ops-content">
        <div class="metric-row">
          <div><span>车辆总数</span><strong>{{ metrics.cars }}</strong></div>
          <div><span>可租库存</span><strong>{{ metrics.availableStock }}</strong></div>
          <div><span>待确认订单</span><strong>{{ metrics.pendingOrders }}</strong></div>
          <div><span>待处理预约</span><strong>{{ metrics.serviceRequests }}</strong></div>
          <div><span>成交金额</span><strong>{{ money(metrics.revenue) }}</strong></div>
        </div>
        <div class="ops-grid two">
          <section class="plain-panel">
            <div class="panel-head"><h2>待处理订单</h2><span>{{ metrics.pendingOrders }} 单</span></div>
            <el-table :data="orders.filter((order) => order.status === 'PAID').slice(0, 6)" row-key="id" class="data-table compact">
              <el-table-column prop="orderNo" label="订单号" min-width="170" />
              <el-table-column prop="carName" label="车辆" min-width="150" />
              <el-table-column label="金额" width="110"><template #default="{ row }">{{ money(row.totalAmount) }}</template></el-table-column>
              <el-table-column label="操作" width="110"><template #default="{ row }"><el-button size="small" type="primary" @click="changeOrderStatus(row, 'CONFIRMED')">确认</el-button></template></el-table-column>
            </el-table>
          </section>
          <section class="plain-panel">
            <div class="panel-head"><h2>服务预约</h2><span>{{ metrics.serviceRequests }} 条</span></div>
            <el-table :data="serviceRequests.filter((item) => ['OPEN', 'PROCESSING'].includes(item.status)).slice(0, 6)" row-key="id" class="data-table compact">
              <el-table-column label="服务" width="130"><template #default="{ row }">{{ serviceLabel(row.serviceType) }}</template></el-table-column>
              <el-table-column prop="city" label="城市" width="90" />
              <el-table-column prop="phone" label="电话" min-width="120" />
              <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag>{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
            </el-table>
          </section>
        </div>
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
          <el-table-column prop="carType" label="车型" width="100" />
          <el-table-column prop="energyType" label="能源" width="110" />
          <el-table-column label="日租金" width="120"><template #default="{ row }">{{ money(row.dailyPrice) }}</template></el-table-column>
          <el-table-column prop="availableStock" label="库存" width="90" />
          <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag>{{ row.status === 'ON_SHELF' ? '上架' : '下架' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button size="small" @click="changeCarStatus(row)">{{ row.status === 'ON_SHELF' ? '下架' : '上架' }}</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section v-if="active === 'inventory'" class="ops-content">
        <el-table :data="inventoryRows" row-key="id" class="data-table">
          <el-table-column label="车辆" min-width="220"><template #default="{ row }">{{ row.brand }} {{ row.model }}</template></el-table-column>
          <el-table-column prop="city" label="城市" width="100" />
          <el-table-column prop="availableStock" label="可租库存" width="120" />
          <el-table-column label="库存状态" width="130"><template #default="{ row }"><el-tag :type="row.stockState === '充足' ? 'success' : row.stockState === '紧张' ? 'warning' : 'danger'">{{ row.stockState }}</el-tag></template></el-table-column>
          <el-table-column prop="status" label="上架状态" width="120" />
          <el-table-column prop="auditStatus" label="审核状态" width="120" />
          <el-table-column prop="tags" label="标签" min-width="220" />
        </el-table>
      </section>

      <section v-if="active === 'orders'" class="ops-content">
        <el-table :data="orders" row-key="id" class="data-table">
          <el-table-column prop="orderNo" label="订单号" min-width="190" />
          <el-table-column prop="carName" label="车辆" min-width="170" />
          <el-table-column label="时间" min-width="190"><template #default="{ row }">{{ dateText(row.startTime) }} - {{ dateText(row.endTime) }}</template></el-table-column>
          <el-table-column label="金额" width="110"><template #default="{ row }">{{ money(row.totalAmount) }}</template></el-table-column>
          <el-table-column label="状态" width="130"><template #default="{ row }"><el-tag>{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
          <el-table-column label="履约" width="260" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PAID'" size="small" type="primary" @click="changeOrderStatus(row, 'CONFIRMED')">确认</el-button>
              <el-button v-if="row.status === 'CONFIRMED'" size="small" @click="changeOrderStatus(row, 'IN_USE')">取车</el-button>
              <el-button v-if="row.status === 'IN_USE'" size="small" @click="changeOrderStatus(row, 'COMPLETED')">完成</el-button>
            </template>
          </el-table-column>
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

      <section v-if="active === 'stores'" class="ops-content store-grid compact-grid">
        <article v-for="store in stores" :key="store.id" class="store-card">
          <strong>{{ store.name }}</strong>
          <p>{{ store.city }} · {{ store.address }}</p>
          <p>{{ store.phone }}</p>
          <div>
            <span v-for="service in store.services" :key="service.id">{{ serviceLabel(service.serviceType) }} · {{ service.businessHours }}</span>
          </div>
        </article>
      </section>
    </section>

    <el-dialog v-model="dialogVisible" title="新增车辆" width="760px">
      <el-form :model="carForm" label-position="top" class="form-grid">
        <el-form-item label="所属门店">
          <el-select v-model="carForm.storeId" @change="(id: number) => { const store = stores.find((item) => item.id === id); if (store) carForm.city = store.city }">
            <el-option v-for="store in stores" :key="store.id" :label="`${store.city} · ${store.name}`" :value="store.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="城市"><el-input v-model="carForm.city" /></el-form-item>
        <el-form-item label="品牌"><el-input v-model="carForm.brand" /></el-form-item>
        <el-form-item label="车型"><el-input v-model="carForm.model" /></el-form-item>
        <el-form-item label="车牌"><el-input v-model="carForm.plateNo" /></el-form-item>
        <el-form-item label="类别"><el-select v-model="carForm.carType"><el-option label="轿车" value="轿车" /><el-option label="SUV" value="SUV" /><el-option label="MPV" value="MPV" /></el-select></el-form-item>
        <el-form-item label="能源"><el-select v-model="carForm.energyType"><el-option label="新能源" value="新能源" /><el-option label="混动" value="混动" /><el-option label="燃油" value="燃油" /></el-select></el-form-item>
        <el-form-item label="座位"><el-input-number v-model="carForm.seats" :min="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="carForm.totalStock" :min="1" /></el-form-item>
        <el-form-item label="日租金"><el-input-number v-model="carForm.dailyPrice" :min="1" /></el-form-item>
        <el-form-item label="押金"><el-input-number v-model="carForm.deposit" :min="0" /></el-form-item>
        <el-form-item label="标签"><el-input v-model="carForm.tags" /></el-form-item>
        <el-form-item class="form-span" label="图片 URL"><el-input v-model="carForm.imageUrl" /></el-form-item>
        <el-form-item class="form-span" label="描述"><el-input v-model="carForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :icon="Plus" @click="createCar">发布车辆</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="requestDrawer" title="处理服务申请" size="420px">
      <el-form label-position="top">
        <el-form-item label="当前申请">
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
        <el-button type="primary" :icon="Money" class="wide" @click="updateRequest">保存处理结果</el-button>
      </el-form>
    </el-drawer>
  </main>
</template>
