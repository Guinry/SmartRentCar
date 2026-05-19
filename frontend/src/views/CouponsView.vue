<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Discount, RefreshLeft } from '@element-plus/icons-vue'
import { apiGet, apiPost } from '../api/http'
import type { Coupon, UserCoupon } from '../api/types'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
import { money } from '../utils/format'

const auth = useAuthStore()
const router = useRouter()
const coupons = ref<Coupon[]>([])
const myCoupons = ref<UserCoupon[]>([])

async function loadCoupons() {
  coupons.value = await apiGet<Coupon[]>('/coupons')
  if (auth.isAuthed) {
    myCoupons.value = await apiGet<UserCoupon[]>('/coupons/my')
  }
}

function hasClaimed(couponId: number) {
  return myCoupons.value.some((item) => item.couponId === couponId)
}

async function claim(coupon: Coupon) {
  if (!auth.isAuthed) {
    router.push('/login')
    return
  }
  await apiPost<UserCoupon>(`/coupons/${coupon.id}/claim`)
  ElMessage.success('领取成功，下单时可选择使用')
  loadCoupons()
}

onMounted(loadCoupons)
</script>

<template>
  <main class="coupons-page">
    <section class="page-hero compact-hero coupon-hero">
      <div>
        <p>Promotions</p>
        <h1>优惠活动</h1>
        <span>领取优惠券，在短租订单确认时抵扣租金。</span>
      </div>
    </section>
    <section class="content-section">
      <div class="section-title">
        <div>
          <p>Coupons</p>
          <h2>可领取优惠券</h2>
        </div>
        <el-button :icon="RefreshLeft" @click="loadCoupons">刷新</el-button>
      </div>
      <div class="coupon-grid">
        <article v-for="coupon in coupons" :key="coupon.id" class="coupon-card">
          <div>
            <small>满 {{ money(coupon.thresholdAmount) }} 可用</small>
            <strong>{{ money(coupon.discountAmount) }}</strong>
          </div>
          <section>
            <h3>{{ coupon.title }}</h3>
            <p>{{ coupon.description }}</p>
            <span>已领 {{ coupon.claimedQuantity }} / {{ coupon.totalQuantity }}</span>
          </section>
          <el-button type="primary" :icon="Discount" :disabled="hasClaimed(coupon.id)" @click="claim(coupon)">
            {{ hasClaimed(coupon.id) ? '已领取' : '立即领取' }}
          </el-button>
        </article>
      </div>
    </section>
  </main>
</template>
