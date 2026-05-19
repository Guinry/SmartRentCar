<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Key, OfficeBuilding, User, Van } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import type { Role } from '../api/types'

const router = useRouter()
const auth = useAuthStore()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const form = reactive({
  username: 'user',
  password: 'demo123456',
  nickname: '演示用户',
  phone: '13900000000',
  email: '',
  role: 'USER' as Role,
  companyName: '星河智行汽车租赁有限公司'
})

const title = computed(() => (mode.value === 'login' ? '登录 SmartRentCar' : '创建演示账号'))

async function submit() {
  loading.value = true
  try {
    if (mode.value === 'login') {
      await auth.login({ username: form.username, password: form.password })
    } else {
      await auth.register(form)
    }
    ElMessage.success('已进入平台')
    if (auth.role === 'ADMIN') router.push('/admin')
    else if (auth.role === 'MERCHANT') router.push('/merchant')
    else router.push('/')
  } finally {
    loading.value = false
  }
}

function fillDemo(role: Role) {
  form.role = role
  mode.value = 'login'
  if (role === 'ADMIN') {
    form.username = 'admin'
    form.password = 'admin123456'
    form.nickname = '平台管理员'
  } else if (role === 'MERCHANT') {
    form.username = 'merchant'
    form.password = 'demo123456'
    form.nickname = '星河租车商家'
  } else {
    form.username = 'user'
    form.password = 'demo123456'
    form.nickname = '演示用户'
  }
}
</script>

<template>
  <main class="auth-page">
    <section class="auth-visual">
      <div>
        <p>SmartRentCar</p>
        <h1>一套账号，跑通租车、商家履约和平台管理。</h1>
        <span>内置用户、商家、管理员演示数据，可直接完成下单、支付、确认、评价和内容运营闭环。</span>
      </div>
    </section>

    <section class="auth-panel">
      <div class="auth-heading">
        <el-icon><Key /></el-icon>
        <div>
          <h2>{{ title }}</h2>
          <p>选择演示身份即可快速进入对应工作流。</p>
        </div>
      </div>

      <el-segmented
        v-model="mode"
        class="wide"
        :options="[
          { label: '登录', value: 'login' },
          { label: '注册', value: 'register' }
        ]"
      />

      <div class="demo-row">
        <el-button :icon="User" @click="fillDemo('USER')">用户</el-button>
        <el-button :icon="OfficeBuilding" @click="fillDemo('MERCHANT')">商家</el-button>
        <el-button :icon="Van" @click="fillDemo('ADMIN')">管理员</el-button>
      </div>

      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password autocomplete="current-password" />
        </el-form-item>

        <template v-if="mode === 'register'">
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
          <el-form-item label="注册角色">
            <el-select v-model="form.role">
              <el-option label="普通用户" value="USER" />
              <el-option label="租车商家" value="MERCHANT" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.role === 'MERCHANT'" label="公司名称">
            <el-input v-model="form.companyName" />
          </el-form-item>
        </template>

        <el-button type="primary" :loading="loading" native-type="submit" class="wide auth-submit">
          {{ mode === 'login' ? '进入平台' : '创建账号' }}
        </el-button>
      </el-form>
    </section>
  </main>
</template>
