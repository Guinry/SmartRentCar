<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, Clock, Discount, Location, OfficeBuilding, Position, Search, Van } from '@element-plus/icons-vue'
import { apiGet } from '../api/http'
import type { HomeSummary, ServiceProduct } from '../api/types'
import { money } from '../utils/format'

const router = useRouter()
const loading = ref(false)
const summary = ref<HomeSummary>({
  serviceProducts: [],
  popularCars: [],
  stores: [],
  coupons: [],
  articles: [],
  faqs: []
})

const searchForm = reactive({
  city: '上海',
  pickupStoreId: undefined as number | undefined,
  returnStoreId: undefined as number | undefined,
  startTime: '',
  endTime: '',
  carType: ''
})

const iconMap = {
  SHORT_RENT: Van,
  LONG_RENT: Clock,
  AIRPORT_TRANSFER: Position,
  CORPORATE_RENT: OfficeBuilding
}

const cityStores = computed(() => summary.value.stores.filter((store) => store.city === searchForm.city))

function defaultDates() {
  const start = new Date(Date.now() + 24 * 60 * 60 * 1000)
  const end = new Date(Date.now() + 3 * 24 * 60 * 60 * 1000)
  searchForm.startTime = start.toISOString().slice(0, 19)
  searchForm.endTime = end.toISOString().slice(0, 19)
}

async function loadSummary() {
  loading.value = true
  try {
    summary.value = await apiGet<HomeSummary>('/home/summary')
    const firstStore = summary.value.stores.find((store) => store.city === searchForm.city) || summary.value.stores[0]
    searchForm.pickupStoreId = firstStore?.id
    searchForm.returnStoreId = firstStore?.id
  } finally {
    loading.value = false
  }
}

function searchCars() {
  router.push({
    path: '/cars',
    query: {
      city: searchForm.city,
      carType: searchForm.carType,
      pickupStoreId: searchForm.pickupStoreId,
      returnStoreId: searchForm.returnStoreId,
      startTime: searchForm.startTime,
      endTime: searchForm.endTime
    }
  })
}

function goService(product: ServiceProduct) {
  if (product.type === 'SHORT_RENT') {
    router.push('/cars')
  } else {
    router.push(`/services/${product.type}`)
  }
}

onMounted(() => {
  defaultDates()
  loadSummary()
})
</script>

<template>
  <main v-loading="loading" class="home-page">
    <section class="home-hero">
      <div class="hero-copy">
        <p>SMARTRENTCAR</p>
        <h1>从门店到目的地，把租车流程压缩到一次选择。</h1>
        <span>短租自驾、长租咨询、接送机与企业用车统一入口，库存与订单状态实时同步。</span>
      </div>
      <section class="booking-console" aria-label="租车搜索">
        <div class="console-tabs">
          <button class="active" type="button"><el-icon><Van /></el-icon>短租自驾</button>
          <button type="button" @click="router.push('/services/LONG_RENT')">月租长租</button>
          <button type="button" @click="router.push('/services/AIRPORT_TRANSFER')">接送机</button>
          <button type="button" @click="router.push('/services/CORPORATE_RENT')">企业租车</button>
        </div>
        <div class="search-grid">
          <label>
            <span>取车城市</span>
            <el-select v-model="searchForm.city">
              <el-option label="上海" value="上海" />
              <el-option label="北京" value="北京" />
              <el-option label="杭州" value="杭州" />
            </el-select>
          </label>
          <label>
            <span>取车门店</span>
            <el-select v-model="searchForm.pickupStoreId">
              <el-option v-for="store in cityStores" :key="store.id" :label="store.name" :value="store.id" />
            </el-select>
          </label>
          <label>
            <span>还车门店</span>
            <el-select v-model="searchForm.returnStoreId">
              <el-option v-for="store in cityStores" :key="store.id" :label="store.name" :value="store.id" />
            </el-select>
          </label>
          <label>
            <span>取车时间</span>
            <el-date-picker v-model="searchForm.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" :prefix-icon="Calendar" />
          </label>
          <label>
            <span>还车时间</span>
            <el-date-picker v-model="searchForm.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" :prefix-icon="Calendar" />
          </label>
          <label>
            <span>车型偏好</span>
            <el-select v-model="searchForm.carType" clearable placeholder="不限">
              <el-option label="轿车" value="轿车" />
              <el-option label="SUV" value="SUV" />
              <el-option label="MPV" value="MPV" />
            </el-select>
          </label>
          <el-button type="primary" size="large" :icon="Search" @click="searchCars">立即选车</el-button>
        </div>
      </section>
    </section>

    <section class="service-strip">
      <button v-for="product in summary.serviceProducts" :key="product.id" type="button" @click="goService(product)">
        <el-icon><component :is="iconMap[product.type]" /></el-icon>
        <strong>{{ product.name }}</strong>
        <span>{{ product.subtitle }}</span>
      </button>
    </section>

    <section class="content-section">
      <div class="section-title">
        <div>
          <p>Popular Cars</p>
          <h2>热门车型推荐</h2>
        </div>
        <el-button @click="router.push('/cars')">查看全部</el-button>
      </div>
      <div class="featured-cars">
        <article v-for="car in summary.popularCars" :key="car.id" class="car-card" @click="router.push(`/cars/${car.id}`)">
          <img :src="car.imageUrl" :alt="`${car.brand}${car.model}`" />
          <div>
            <span>{{ car.carType }} · {{ car.energyType }} · {{ car.seats }}座</span>
            <h3>{{ car.brand }} {{ car.model }}</h3>
            <p>{{ car.tags }}</p>
            <footer>
              <strong>{{ money(car.dailyPrice) }}/日</strong>
              <small>余 {{ car.availableStock }} 辆</small>
            </footer>
          </div>
        </article>
      </div>
    </section>

    <section class="benefit-band">
      <div>
        <el-icon><Clock /></el-icon>
        <strong>7×24 小时服务</strong>
        <span>预订、取车、用车、还车全程响应。</span>
      </div>
      <div>
        <el-icon><Discount /></el-icon>
        <strong>优惠券抵扣</strong>
        <span>新用户、周末自驾、新能源活动可叠加演示。</span>
      </div>
      <div>
        <el-icon><Location /></el-icon>
        <strong>多城市网点</strong>
        <span>支持门店取还与自助取还车标识。</span>
      </div>
      <div>
        <el-icon><Van /></el-icon>
        <strong>库存实时同步</strong>
        <span>下单锁车，取消和完成自动释放库存。</span>
      </div>
    </section>

    <section class="split-section">
      <div>
        <div class="section-title tight">
          <div>
            <p>Stores</p>
            <h2>营业网点</h2>
          </div>
          <el-button @click="router.push('/stores')">网点查询</el-button>
        </div>
        <div class="store-list">
          <button v-for="store in summary.stores" :key="store.id" type="button" @click="router.push('/stores')">
            <strong>{{ store.name }}</strong>
            <span>{{ store.city }} · {{ store.address }}</span>
            <small>{{ store.services?.some((item) => item.selfService) ? '支持自助取还' : '顾问服务' }}</small>
          </button>
        </div>
      </div>
      <div>
        <div class="section-title tight">
          <div>
            <p>Coupons</p>
            <h2>优惠活动</h2>
          </div>
          <el-button @click="router.push('/coupons')">去领取</el-button>
        </div>
        <div class="coupon-list">
          <article v-for="coupon in summary.coupons" :key="coupon.id">
            <strong>{{ money(coupon.discountAmount) }}</strong>
            <div>
              <h3>{{ coupon.title }}</h3>
              <p>{{ coupon.description }}</p>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="split-section bottom">
      <div>
        <div class="section-title tight">
          <div>
            <p>Guide</p>
            <h2>租车流程</h2>
          </div>
        </div>
        <ol class="process-list">
          <li><strong>选择门店与时间</strong><span>输入城市、取还车门店和租期。</span></li>
          <li><strong>筛选车型</strong><span>按预算、能源、座位和库存挑选车辆。</span></li>
          <li><strong>确认订单</strong><span>选择优惠券和保障方案，模拟支付。</span></li>
          <li><strong>取还车辆</strong><span>商家后台确认、取车、完成并释放库存。</span></li>
        </ol>
      </div>
      <div>
        <div class="section-title tight">
          <div>
            <p>Q&A</p>
            <h2>常见问题</h2>
          </div>
          <el-button @click="router.push('/help')">帮助中心</el-button>
        </div>
        <el-collapse class="faq-preview">
          <el-collapse-item v-for="faq in summary.faqs.slice(0, 4)" :key="faq.id" :title="faq.question">
            {{ faq.answer }}
          </el-collapse-item>
        </el-collapse>
      </div>
    </section>
  </main>
</template>
