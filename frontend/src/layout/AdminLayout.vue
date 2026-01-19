<template>
  <div class="flex h-screen bg-gray-50 text-gray-900 font-sans overflow-hidden">
    <!-- Sidebar -->
    <aside class="w-64 bg-white border-r border-gray-200 hidden md:flex flex-col flex-shrink-0">
      <div class="p-6">
        <h1 class="text-xl font-bold text-blue-600 flex items-center gap-2">
          <Activity class="w-8 h-8" />
          <span>慢病智管系统</span>
        </h1>
      </div>
      <nav class="flex-1 px-4 space-y-1 overflow-y-auto pt-2">
        <router-link
          v-for="item in visibleMenuItems"
          :key="item.path"
          :to="item.path"
          class="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-semibold transition-all duration-200"
          :class="$route.path.startsWith(item.path) 
            ? 'bg-blue-50 text-blue-600 shadow-sm shadow-blue-100/50' 
            : 'text-gray-500 hover:bg-gray-50 hover:text-gray-900'"
        >
          <component :is="item.icon" class="w-5 h-5 transition-transform duration-200" :class="{'scale-110': $route.path.startsWith(item.path)}" />
          {{ item.label }}
        </router-link>
      </nav>
      <div class="p-4 border-t border-gray-100 mt-auto">
        <div class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl border border-gray-100">
          <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 font-bold border-2 border-white shadow-sm">
            {{ displayName.slice(0, 1) }}
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-bold text-gray-800 truncate">{{ displayName }}</p>
            <p class="text-[10px] font-bold text-gray-400 uppercase tracking-wider">{{ roleLabel }}</p>
          </div>
          <button @click="logout" class="text-gray-400 hover:text-red-500 transition-colors p-1 rounded-lg hover:bg-red-50">
            <LogOut class="w-5 h-5" />
          </button>
        </div>
      </div>
    </aside>

    <!-- Main Content -->
    <main class="flex-1 flex flex-col overflow-hidden relative">
      <header class="h-16 bg-white border-b border-gray-200 flex items-center justify-between px-8 sticky top-0 z-30">
        <h2 class="text-lg font-bold text-gray-800">
          {{ currentRouteName }}
        </h2>
        <div class="flex items-center gap-6">
          <div class="flex items-center gap-3">
            <div class="w-8 h-8 rounded-full bg-gray-100 border border-gray-200 shadow-sm overflow-hidden">
                <img src="https://picsum.photos/seed/doctor1/32/32" alt="avatar" />
            </div>
          </div>
        </div>
      </header>
      <div class="flex-1 overflow-y-auto p-8 relative scroll-smooth bg-gray-50/50">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { 
  ShieldCheck, Users, Activity, Bell, Calendar, BarChart3, LogOut
} from 'lucide-vue-next'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const authStore = useAuthStore()

const displayName = computed(() => authStore.user?.username || '用户')
const roleLabel = computed(() => {
  const role = authStore.user?.role
  if (role === 'ADMIN') return '管理员'
  if (role === 'DOCTOR') return '医护人员'
  if (role === 'NURSE') return '医护人员'
  return '医护人员'
})

const logout = () => {
  authStore.logout()
  window.location.href = '/login'
}

const allMenuItems = [
  { path: '/admin/access', label: '权限管理', icon: ShieldCheck },
  { path: '/admin/patient', label: '患者管理', icon: Users },
  { path: '/admin/medical-record', label: '病历指标', icon: Activity },
  { path: '/admin/warning', label: '预警中心', icon: Bell },
  { path: '/admin/schedule', label: '诊疗事务', icon: Calendar },
  { path: '/admin/dashboard', label: '数据统计', icon: BarChart3 },
]

const visibleMenuItems = computed(() => {
  if (authStore.user?.role === 'ADMIN') {
    return allMenuItems
  }
  return allMenuItems.filter((item) => item.path !== '/admin/access')
})

const currentRouteName = computed(() => {
  const current = allMenuItems.find(item => route.path.startsWith(item.path))
  return current ? current.label : '概览'
})
</script>

<style scoped>
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.2s cubic-bezier(0.4, 0, 0.2, 1), transform 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
