<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-xl w-full max-w-4xl overflow-hidden flex flex-col md:flex-row min-h-[600px]">
      <!-- Left Side: Illustration & Intro -->
      <div class="md:w-1/2 bg-blue-600 p-12 text-white flex flex-col justify-between relative overflow-hidden">
        <!-- Decorative Background Circles -->
        <div class="absolute top-0 left-0 w-64 h-64 bg-white opacity-10 rounded-full mix-blend-overlay blur-3xl -translate-x-1/2 -translate-y-1/2"></div>
        <div class="absolute bottom-0 right-0 w-80 h-80 bg-blue-400 opacity-20 rounded-full mix-blend-overlay blur-3xl translate-x-1/2 translate-y-1/2"></div>

        <div class="relative z-10">
          <div class="flex items-center gap-2 text-2xl font-bold mb-8">
            <Activity class="w-10 h-10" />
            <span>慢病智管系统</span>
          </div>
          <h1 class="text-4xl font-extrabold mb-4 leading-tight">智能化健康管理，<br/>赋能数字化医疗。</h1>
          <p class="text-blue-100 text-lg font-medium">
            面向患者与医护人员的一站式慢性病监测与预警平台，通过实时数据追踪与分析，让健康触手可及。
          </p>
        </div>
        <div class="mt-12 space-y-4 relative z-10">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-blue-500/50 flex items-center justify-center backdrop-blur-sm border border-blue-400/30">
              <ShieldCheck class="w-6 h-6" />
            </div>
            <span class="font-medium">严格遵循隐私保护协议，确保数据安全</span>
          </div>
        </div>
      </div>

      <!-- Right Side: Form -->
      <div class="md:w-1/2 p-12 flex flex-col justify-center bg-white">
        <div class="mb-10 text-center">
          <h2 class="text-2xl font-bold text-gray-800">{{ isLogin ? '欢迎回来' : '开启健康之旅' }}</h2>
          <p class="text-gray-500 mt-2">{{ isLogin ? '请输入您的账号密码进行登录' : '创建一个新账户来开始管理健康' }}</p>
        </div>

        <form @submit.prevent="handleLogin" class="space-y-6">
          <!-- Role Selection -->
          <div class="grid grid-cols-2 gap-4">
            <button
              type="button"
              @click="role = 'patient'"
              class="flex flex-col items-center gap-2 p-4 rounded-xl border-2 transition-all duration-200"
              :class="role === 'patient' 
                ? 'border-blue-600 bg-blue-50 text-blue-600 ring-4 ring-blue-50' 
                : 'border-gray-100 bg-gray-50 text-gray-500 hover:border-gray-200 hover:bg-gray-100'"
            >
              <UserIcon class="w-8 h-8" />
              <span class="font-bold">患者端</span>
            </button>
            <button
              type="button"
              @click="role = 'doctor'"
              class="flex flex-col items-center gap-2 p-4 rounded-xl border-2 transition-all duration-200"
              :class="role === 'doctor' 
                ? 'border-blue-600 bg-blue-50 text-blue-600 ring-4 ring-blue-50' 
                : 'border-gray-100 bg-gray-50 text-gray-500 hover:border-gray-200 hover:bg-gray-100'"
            >
              <ShieldCheck class="w-8 h-8" />
              <span class="font-bold">医护端</span>
            </button>
          </div>

          <div class="space-y-2">
            <label class="text-sm font-bold text-gray-700">账号</label>
            <input
              type="text"
              v-model="loginForm.username"
              placeholder="用户名/手机号/邮箱"
              class="w-full px-4 py-3 rounded-lg border border-gray-200 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all bg-gray-50 focus:bg-white"
              required
            />
          </div>

          <div class="space-y-2">
            <label class="text-sm font-bold text-gray-700">密码</label>
            <input
              type="password"
              v-model="loginForm.password"
              placeholder="请输入登录密码"
              class="w-full px-4 py-3 rounded-lg border border-gray-200 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all bg-gray-50 focus:bg-white"
              required
            />
          </div>

          <div v-if="isLogin" class="flex items-center justify-between text-sm">
            <label class="flex items-center gap-2 text-gray-600 cursor-pointer group">
              <input type="checkbox" class="w-4 h-4 rounded text-blue-600 border-gray-300 focus:ring-blue-500" />
              <span class="group-hover:text-blue-600 transition-colors">记住登录状态</span>
            </label>
            <a href="#" class="text-blue-600 font-bold hover:underline">忘记密码?</a>
          </div>

          <button
            type="submit"
            class="w-full bg-blue-600 text-white py-4 rounded-xl font-bold hover:bg-blue-700 transition-all shadow-lg shadow-blue-200 flex items-center justify-center gap-2 active:scale-[0.98]"
          >
            <LogIn v-if="isLogin" class="w-5 h-5" />
            <UserPlus v-else class="w-5 h-5" />
            {{ isLogin ? '立即登录' : '立即注册' }}
          </button>
        </form>

        <div class="mt-8 text-center text-sm text-gray-500 font-medium">
          {{ isLogin ? '还没有账号?' : '已经有账号了?' }}
          <button
            @click="isLogin = !isLogin"
            class="ml-2 text-blue-600 font-bold hover:underline"
          >
            {{ isLogin ? '点击注册' : '点击登录' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Activity, ShieldCheck, User as UserIcon, LogIn, UserPlus } from 'lucide-vue-next'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const isLogin = ref(true)
const role = ref('patient')

const loginForm = reactive({
  username: '',
  password: '',
})

const handleLogin = async () => {
  const roleMap = {
    patient: 'PATIENT',
    doctor: 'DOCTOR',
  }
  try {
    if (isLogin.value) {
      const { user } = await authStore.login({
        username: loginForm.username,
        password: loginForm.password,
      })
      if (user?.role === 'PATIENT') {
        router.push('/user/home')
      } else {
        router.push('/admin/dashboard')
      }
      return
    }
    await authStore.register({
      username: loginForm.username,
      password: loginForm.password,
      role: roleMap[role.value] || 'PATIENT',
    })
    ElMessage.success('注册成功，请登录')
    isLogin.value = true
  } catch (error) {
    const label = isLogin.value ? '登录' : '注册'
    ElMessage.error(`${label}失败：${error?.message || '请求失败'}`)
  }
}
</script>
