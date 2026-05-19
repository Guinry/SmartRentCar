<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, Sort, Van } from '@element-plus/icons-vue'
import { apiGet } from '../api/http'
import type { Car, Store } from '../api/types'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const cars = ref<Car[]>([])
const stores = ref<Store[]>([])
const query = reactive({
  keyword: '',
  city: String(route.query.city || '上海'),
  carType: String(route.query.carType || ''),
  energyType: '',
  minPrice: undefined as number | undefined,
  maxPrice: undefined as number | undefined,
  seats: undefined as number | undefined,
  sort: 'priceAsc'
})

const filteredCars = computed(() => {
  const result = cars.value.filter((car) => !query.seats || car.seats >= query.seats)
  return [...result].sort((a, b) => {
    if (query.sort === 'priceDesc') return b.dailyPrice - a.dailyPrice
    if (query.sort === 'stockDesc') return (b.availableStock || 0) - (a.availableStock || 0)
    return a.dailyPrice - b.dailyPrice
  })
})

async function loadCars() {
  loading.value = true
  try {
    cars.value = await apiGet<Car[]>('/cars', {
      keyword: query.keyword,
      city: query.city,
      carType: query.carType,
      energyType: query.energyType,
      minPrice: query.minPrice,
      maxPrice: query.maxPrice
    })
  } finally {
    loading.value = false
  }
}

async function loadStores() {
  stores.value = await apiGet<Store[]>('/stores')
}

onMounted(() => {
  loadStores()
  loadCars()
})
</script>

<template>
  <main class="catalog-page">
    <section class="page-hero compact-hero">
      <div>
        <p>Self Drive</p>
        <h1>自驾租车</h1>
        <span>按城市、门店、价格、能源和座位快速筛选可租车辆。</span>
      </div>
    </section>
    <section class="catalog-layout">
      <aside class="filter-panel">
        <h2>筛选条件</h2>
        <el-form label-position="top">
          <el-form-item label="关键词">
            <el-input v-model="query.keyword" :prefix-icon="Search" placeholder="品牌、车型、标签" clearable />
          </el-form-item>
          <el-form-item label="城市">
            <el-select v-model="query.city">
              <el-option label="上海" value="上海" />
              <el-option label="北京" value="北京" />
              <el-option label="杭州" value="杭州" />
            </el-select>
          </el-form-item>
          <el-form-item label="车型">
            <el-segmented v-model="query.carType" :options="['', '轿车', 'SUV', 'MPV'].map((value) => ({ label: value || '不限', value }))" />
          </el-form-item>
          <el-form-item label="能源">
            <el-select v-model="query.energyType" clearable placeholder="不限">
              <el-option label="新能源" value="新能源" />
              <el-option label="混动" value="混动" />
              <el-option label="燃油" value="燃油" />
            </el-select>
          </el-form-item>
          <el-form-item label="日租价格">
            <div class="inline-inputs">
              <el-input-number v-model="query.minPrice" :min="0" :step="50" placeholder="最低" />
              <el-input-number v-model="query.maxPrice" :min="0" :step="50" placeholder="最高" />
            </div>
          </el-form-item>
          <el-form-item label="座位数">
            <el-input-number v-model="query.seats" :min="2" :max="9" />
          </el-form-item>
          <el-button type="primary" :icon="Search" class="wide" @click="loadCars">应用筛选</el-button>
        </el-form>
      </aside>

      <section class="catalog-main">
        <div class="catalog-toolbar">
          <div>
            <h2>{{ query.city }} 可租车辆</h2>
            <p>{{ filteredCars.length }} 辆车辆符合条件 · {{ stores.length }} 个服务网点</p>
          </div>
          <el-select v-model="query.sort" :prefix-icon="Sort">
            <el-option label="价格从低到高" value="priceAsc" />
            <el-option label="价格从高到低" value="priceDesc" />
            <el-option label="库存优先" value="stockDesc" />
          </el-select>
        </div>
        <div v-loading="loading" class="catalog-list">
          <article v-for="car in filteredCars" :key="car.id" class="catalog-car" @click="router.push(`/cars/${car.id}`)">
            <img :src="car.imageUrl" :alt="`${car.brand}${car.model}`" />
            <div class="catalog-car-body">
              <el-tag>{{ car.city }}</el-tag>
              <h3>{{ car.brand }} {{ car.model }}</h3>
              <p>{{ car.description }}</p>
              <div class="spec-row">
                <span>{{ car.carType }}</span>
                <span>{{ car.energyType }}</span>
                <span>{{ car.seats }} 座</span>
                <span>库存 {{ car.availableStock }}</span>
              </div>
            </div>
            <div class="catalog-price">
              <strong>{{ money(car.dailyPrice) }}</strong>
              <span>/日</span>
              <el-button type="primary" :icon="Van">查看并预订</el-button>
            </div>
          </article>
        </div>
      </section>
    </section>
  </main>
</template>
