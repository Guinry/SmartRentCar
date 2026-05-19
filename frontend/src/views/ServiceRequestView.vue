<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Position, Tickets } from '@element-plus/icons-vue'
import { apiPost } from '../api/http'
import type { ServiceRequest, ServiceType } from '../api/types'
import { serviceLabel } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const type = computed(() => String(route.params.type || 'LONG_RENT') as ServiceType)

const meta = computed(() => {
  const map = {
    LONG_RENT: { title: '月租长租', subtitle: '适合一个月以上稳定用车，提交后由顾问跟进。', icon: Tickets },
    AIRPORT_TRANSFER: { title: '接送机预约', subtitle: '输入路线和人数，门店安排车辆接送。', icon: Position },
    CORPORATE_RENT: { title: '企业租车', subtitle: '支持合同、发票、对账与固定车型池。', icon: OfficeBuilding },
    SHORT_RENT: { title: '短租自驾', subtitle: '按天租车，请前往车辆列表选择。', icon: Tickets }
  }
  return map[type.value] || map.LONG_RENT
})

const form = reactive({
  serviceType: type.value,
  name: '张先生',
  phone: '13900000000',
  city: '上海',
  startTime: '',
  endTime: '',
  passengers: 4,
  budget: 5000,
  companyName: '',
  routeFrom: '',
  routeTo: '',
  requirements: ''
})

async function submit() {
  loading.value = true
  try {
    form.serviceType = type.value
    await apiPost<ServiceRequest>('/service-requests', form)
    ElMessage.success('申请已提交，顾问会尽快联系你')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="service-page">
    <section class="page-hero compact-hero">
      <div>
        <p>{{ serviceLabel(type) }}</p>
        <h1>{{ meta.title }}</h1>
        <span>{{ meta.subtitle }}</span>
      </div>
    </section>
    <section class="service-form-layout">
      <div class="service-copy">
        <el-icon><component :is="meta.icon" /></el-icon>
        <h2>提交需求即可进入后台处理</h2>
        <p>长租、企业租车和接送机先进入预约/询价流程，不直接扣车辆库存。商家和管理员可在工作台跟进状态。</p>
      </div>
      <el-form class="service-form" label-position="top">
        <el-form-item label="联系人"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item v-if="type === 'CORPORATE_RENT'" label="公司名称"><el-input v-model="form.companyName" /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
        <el-form-item label="人数"><el-input-number v-model="form.passengers" :min="1" :max="20" /></el-form-item>
        <el-form-item label="预算"><el-input-number v-model="form.budget" :min="0" :step="500" /></el-form-item>
        <el-form-item v-if="type === 'AIRPORT_TRANSFER'" label="出发地"><el-input v-model="form.routeFrom" /></el-form-item>
        <el-form-item v-if="type === 'AIRPORT_TRANSFER'" label="目的地"><el-input v-model="form.routeTo" /></el-form-item>
        <el-form-item class="form-span" label="具体需求"><el-input v-model="form.requirements" type="textarea" :rows="4" /></el-form-item>
        <el-button type="primary" :loading="loading" class="wide" @click="submit">提交申请</el-button>
      </el-form>
    </section>
  </main>
</template>
