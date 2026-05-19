<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, CreditCard, Discount, Location, Van } from '@element-plus/icons-vue'
import { apiGet, apiPost } from '../api/http'
import type { Car, Coupon, Order, Store, UserCoupon } from '../api/types'
import { useAuthStore } from '../stores/auth'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const car = ref<Car | null>(null)
const stores = ref<Store[]>([])
const coupons = ref<Coupon[]>([])
const myCoupons = ref<UserCoupon[]>([])
const loading = ref(false)
const form = reactive({
  startTime: '',
  endTime: '',
  pickupCity: '上海',
  pickupStoreId: undefined as number | undefined,
  returnStoreId: undefined as number | undefined,
  pickupAddress: '',
  returnAddress: '',
  couponId: undefined as number | undefined,
  protectionPlan: '基础保障'
})

const selectedCoupon = computed(() => coupons.value.find((coupon) => coupon.id === form.couponId))
const days = computed(() => {
  if (!form.startTime || !form.endTime) return 1
  const diff = new Date(form.endTime).getTime() - new Date(form.startTime).getTime()
  return Math.max(1, Math.ceil(diff / (24 * 60 * 60 * 1000)))
})
const rentalAmount = computed(() => Number(car.value?.dailyPrice || 0) * days.value)
const discountAmount = computed(() => selectedCoupon.value && rentalAmount.value >= Number(selectedCoupon.value.thresholdAmount) ? Number(selectedCoupon.value.discountAmount) : 0)
const payableAmount = computed(() => Math.max(0, rentalAmount.value - discountAmount.value) + Number(car.value?.deposit || 0))

async function loadDetail() {
  car.value = await apiGet<Car>(`/cars/${route.params.id}`)
  form.pickupCity = car.value.city
  form.pickupAddress = `${car.value.city}服务门店`
  form.returnAddress = `${car.value.city}服务门店`
}

async function loadStores() {
  stores.value = await apiGet<Store[]>('/stores')
  const store = stores.value.find((item) => item.city === car.value?.city) || stores.value[0]
  form.pickupStoreId = store?.id
  form.returnStoreId = store?.id
  if (store) {
    form.pickupAddress = store.address
    form.returnAddress = store.address
  }
}

async function loadCoupons() {
  coupons.value = await apiGet<Coupon[]>('/coupons')
  if (auth.isAuthed) myCoupons.value = await apiGet<UserCoupon[]>('/coupons/my')
}

function defaultDates() {
  const start = new Date(Date.now() + 24 * 60 * 60 * 1000)
  const end = new Date(Date.now() + 3 * 24 * 60 * 60 * 1000)
  form.startTime = start.toISOString().slice(0, 19)
  form.endTime = end.toISOString().slice(0, 19)
}

function couponAvailable(coupon: Coupon) {
  return myCoupons.value.some((item) => item.couponId === coupon.id && item.status === 'UNUSED')
}

async function createOrder() {
  if (!auth.isAuthed) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    const order = await apiPost<Order>('/orders', {
      carId: car.value?.id,
      ...form
    })
    ElMessage.success('订单已创建，库存已锁定')
    await apiPost<Order>(`/orders/${order.id}/pay`)
    ElMessage.success('模拟支付成功')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  defaultDates()
  loadDetail()
  loadStores()
  loadCoupons()
})
</script>

<template>
  <main v-if="car" class="detail-page">
    <section class="detail-hero">
      <img :src="car.imageUrl" :alt="`${car.brand}${car.model}`" />
      <div>
        <el-tag>{{ car.city }}</el-tag>
        <h1>{{ car.brand }} {{ car.model }}</h1>
        <p>{{ car.description }}</p>
      </div>
    </section>
    <section class="detail-layout">
      <div class="detail-info">
        <div class="section-title tight">
          <div>
            <p>Vehicle</p>
            <h2>车辆信息</h2>
          </div>
        </div>
        <div class="spec-row large">
          <span>{{ car.carType }}</span>
          <span>{{ car.energyType }}</span>
          <span>{{ car.seats }} 座</span>
          <span>库存 {{ car.availableStock }}</span>
          <span v-if="car.rating">评分 {{ car.rating.toFixed(1) }}</span>
        </div>
        <p class="tags-line">{{ car.tags }}</p>

        <div class="section-title tight">
          <div>
            <p>Cost</p>
            <h2>费用明细</h2>
          </div>
        </div>
        <dl class="cost-list">
          <div><dt>租期</dt><dd>{{ days }} 天</dd></div>
          <div><dt>租金</dt><dd>{{ money(rentalAmount) }}</dd></div>
          <div><dt>优惠抵扣</dt><dd>- {{ money(discountAmount) }}</dd></div>
          <div><dt>押金</dt><dd>{{ money(car.deposit) }}</dd></div>
          <div class="total"><dt>模拟支付</dt><dd>{{ money(payableAmount) }}</dd></div>
        </dl>
      </div>
      <aside class="booking-panel pro">
        <h2>确认预订</h2>
        <el-form label-position="top">
          <el-form-item label="取车时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" :prefix-icon="Calendar" /></el-form-item>
          <el-form-item label="还车时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" :prefix-icon="Calendar" /></el-form-item>
          <el-form-item label="取车门店">
            <el-select v-model="form.pickupStoreId">
              <el-option v-for="store in stores" :key="store.id" :label="`${store.city} · ${store.name}`" :value="store.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="还车门店">
            <el-select v-model="form.returnStoreId">
              <el-option v-for="store in stores" :key="store.id" :label="`${store.city} · ${store.name}`" :value="store.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="取车地址"><el-input v-model="form.pickupAddress" :prefix-icon="Location" /></el-form-item>
          <el-form-item label="还车地址"><el-input v-model="form.returnAddress" :prefix-icon="Location" /></el-form-item>
          <el-form-item label="保障方案">
            <el-segmented v-model="form.protectionPlan" :options="['基础保障', '尊享保障', '全程无忧']" />
          </el-form-item>
          <el-form-item label="优惠券">
            <el-select v-model="form.couponId" clearable placeholder="选择已领取优惠券">
              <el-option v-for="coupon in coupons" :key="coupon.id" :disabled="!couponAvailable(coupon)" :label="`${coupon.title} - ${money(coupon.discountAmount)}`" :value="coupon.id" />
            </el-select>
          </el-form-item>
          <el-button type="primary" :icon="CreditCard" :loading="loading" class="wide" @click="createOrder">下单并模拟支付</el-button>
          <el-button :icon="Discount" class="wide ghost-button" @click="router.push('/coupons')">先去领取优惠券</el-button>
        </el-form>
      </aside>
    </section>
  </main>
</template>
