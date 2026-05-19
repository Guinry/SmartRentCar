<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiGet } from '../api/http'
import type { HomeSummary } from '../api/types'

const summary = ref<HomeSummary | null>(null)
const activeCategory = ref('')
const faqs = computed(() => summary.value?.faqs || [])
const categories = computed(() => Array.from(new Set(faqs.value.map((faq) => faq.category || 'GENERAL'))))
const visibleFaqs = computed(() => activeCategory.value ? faqs.value.filter((faq) => (faq.category || 'GENERAL') === activeCategory.value) : faqs.value)

async function load() {
  summary.value = await apiGet<HomeSummary>('/home/summary')
}

onMounted(load)
</script>

<template>
  <main class="help-page">
    <section class="page-hero compact-hero">
      <div>
        <p>Help Center</p>
        <h1>帮助中心</h1>
        <span>证件、费用、优惠券、长租与企业服务问题集中查看。</span>
      </div>
    </section>
    <section class="content-section">
      <div class="help-layout">
        <aside class="filter-panel">
          <h2>问题分类</h2>
          <button type="button" :class="{ active: !activeCategory }" @click="activeCategory = ''">全部问题</button>
          <button v-for="category in categories" :key="category" type="button" :class="{ active: activeCategory === category }" @click="activeCategory = category">
            {{ category }}
          </button>
        </aside>
        <el-collapse class="help-faq">
          <el-collapse-item v-for="faq in visibleFaqs" :key="faq.id" :title="faq.question">
            {{ faq.answer }}
          </el-collapse-item>
        </el-collapse>
      </div>
    </section>
  </main>
</template>

