<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Location, Phone, Timer } from '@element-plus/icons-vue'
import { apiGet } from '../api/http'
import type { Store } from '../api/types'
import { serviceLabel } from '../utils/format'

const stores = ref<Store[]>([])
const city = ref('')
const cities = computed(() => Array.from(new Set(stores.value.map((store) => store.city))))
const visibleStores = computed(() => (city.value ? stores.value.filter((store) => store.city === city.value) : stores.value))

async function loadStores() {
  stores.value = await apiGet<Store[]>('/stores')
}

onMounted(loadStores)
</script>

<template>
  <main class="stores-page">
    <section class="page-hero compact-hero">
      <div>
        <p>Stores</p>
        <h1>网点查询</h1>
        <span>查看城市门店、营业时间、自助取还车能力与联系方式。</span>
      </div>
    </section>
    <section class="content-section">
      <div class="catalog-toolbar">
        <div>
          <h2>营业网点</h2>
          <p>{{ visibleStores.length }} 个服务点可选</p>
        </div>
        <el-select v-model="city" clearable placeholder="全部城市">
          <el-option v-for="item in cities" :key="item" :label="item" :value="item" />
        </el-select>
      </div>
      <div class="store-grid">
        <article v-for="store in visibleStores" :key="store.id" class="store-card">
          <strong>{{ store.name }}</strong>
          <p><el-icon><Location /></el-icon>{{ store.city }} · {{ store.address }}</p>
          <p><el-icon><Phone /></el-icon>{{ store.phone }}</p>
          <div>
            <span v-for="service in store.services" :key="service.id">
              <el-icon><Timer /></el-icon>{{ serviceLabel(service.serviceType) }} · {{ service.businessHours }}
            </span>
          </div>
        </article>
      </div>
    </section>
  </main>
</template>
