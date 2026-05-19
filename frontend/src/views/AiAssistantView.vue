<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Cpu, Star } from '@element-plus/icons-vue'
import { apiPost } from '../api/http'
import type { AiRecommendResponse } from '../api/types'
import { money } from '../utils/format'

const router = useRouter()
const loading = ref(false)
const result = ref<AiRecommendResponse | null>(null)
const form = reactive({
  budget: 450,
  passengers: 4,
  city: '上海',
  scene: '家庭周末自驾',
  preference: '空间宽敞、省油、驾驶轻松'
})

async function recommend() {
  loading.value = true
  try {
    result.value = await apiPost<AiRecommendResponse>('/ai/recommend', form)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="assistant-page">
    <section class="page-hero ai-hero">
      <div>
        <p>AI Assistant</p>
        <h1>说出需求，让系统先替你筛一遍车。</h1>
        <span>结合预算、同行人数、城市、出行场景和车辆标签，返回推荐理由与可预订车型。</span>
      </div>
    </section>
    <section class="assistant-layout">
      <aside class="filter-panel">
        <h2>你的用车需求</h2>
        <el-form label-position="top">
          <el-form-item label="日预算">
            <el-input-number v-model="form.budget" :min="100" :step="50" />
          </el-form-item>
          <el-form-item label="同行人数">
            <el-input-number v-model="form.passengers" :min="1" :max="9" />
          </el-form-item>
          <el-form-item label="取车城市">
            <el-input v-model="form.city" />
          </el-form-item>
          <el-form-item label="出行场景">
            <el-input v-model="form.scene" />
          </el-form-item>
          <el-form-item label="偏好">
            <el-input v-model="form.preference" type="textarea" :rows="4" />
          </el-form-item>
          <el-button type="primary" :icon="Cpu" :loading="loading" class="wide" @click="recommend">生成推荐</el-button>
        </el-form>
      </aside>
      <section class="assistant-results">
        <div class="section-title tight">
          <div>
            <p>Recommendation</p>
            <h2>推荐结果</h2>
          </div>
        </div>
        <p v-if="!result" class="empty-hint">填写需求后，系统会返回 3-5 个可预订车型。</p>
        <template v-else>
          <p class="ai-summary">{{ result.summary }}</p>
          <article v-for="item in result.recommendations" :key="item.car.id" class="recommend-card" @click="router.push(`/cars/${item.car.id}`)">
            <img :src="item.car.imageUrl" :alt="`${item.car.brand}${item.car.model}`" />
            <div>
              <span><el-icon><Star /></el-icon>{{ item.score }} 分匹配</span>
              <h3>{{ item.car.brand }} {{ item.car.model }}</h3>
              <p>{{ item.reason }}</p>
            </div>
            <strong>{{ money(item.car.dailyPrice) }}/日</strong>
          </article>
        </template>
      </section>
    </section>
  </main>
</template>
