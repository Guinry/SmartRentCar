<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataAnalysis,
  Discount,
  Guide,
  House,
  Location,
  OfficeBuilding,
  QuestionFilled,
  SwitchButton,
  Tickets,
  User,
  Van
} from '@element-plus/icons-vue'
import { useAuthStore } from './stores/auth'
import { userRoleLabels } from './utils/format'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const isConsoleRoute = computed(() => route.path.startsWith('/admin') || route.path.startsWith('/merchant'))

const mainNav = [
  { label: '首页', path: '/', icon: House },
  { label: '自驾租车', path: '/cars', icon: Van },
  { label: '智能选车', path: '/ai', icon: Guide },
  { label: '网点查询', path: '/stores', icon: Location },
  { label: '优惠活动', path: '/coupons', icon: Discount },
  { label: '帮助中心', path: '/help', icon: QuestionFilled }
]

const workNav = computed(() => {
  const items = []
  if (auth.isAuthed) items.push({ label: '我的订单', path: '/orders', icon: Tickets })
  if (auth.role === 'MERCHANT' || auth.role === 'ADMIN') items.push({ label: '商家工作台', path: '/merchant', icon: OfficeBuilding })
  if (auth.role === 'ADMIN') items.push({ label: '平台控制台', path: '/admin', icon: DataAnalysis })
  return items
})

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<template>
  <div class="app-shell">
    <header v-if="!isConsoleRoute" class="site-header">
      <button class="brand" type="button" @click="router.push('/')">
        <span class="brand-mark">SR</span>
        <span>
          <strong>智行租车</strong>
          <small>SmartRentCar</small>
        </span>
      </button>
      <nav class="main-nav" aria-label="主导航">
        <button v-for="item in mainNav" :key="item.path" type="button" @click="router.push(item.path)">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </button>
        <button v-for="item in workNav" :key="item.path" type="button" @click="router.push(item.path)">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </button>
      </nav>
      <div class="account">
        <template v-if="auth.user">
          <el-icon><User /></el-icon>
          <span>{{ auth.user.nickname }}</span>
          <el-tag size="small" effect="plain">{{ userRoleLabels[auth.user.role] }}</el-tag>
          <el-button :icon="SwitchButton" circle @click="logout" />
        </template>
        <el-button v-else type="primary" @click="router.push('/login')">登录 / 注册</el-button>
      </div>
    </header>
    <router-view />
  </div>
</template>
