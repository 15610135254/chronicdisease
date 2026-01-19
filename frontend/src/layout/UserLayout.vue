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
          v-for="item in menuItems"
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
          <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 font-bold border-2 border-white shadow-sm text-sm uppercase">
            {{ displayName.slice(0, 1) }}
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-bold text-gray-800 truncate">{{ displayName }}</p>
            <p class="text-[10px] font-bold text-gray-400 uppercase tracking-wider">患者用户</p>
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
                <img src="https://picsum.photos/seed/patient1/32/32" alt="avatar" />
            </div>
          </div>
        </div>
      </header>
      <div class="flex-1 overflow-y-auto p-8 relative scroll-smooth bg-gray-50/50">
        <div class="max-w-7xl mx-auto w-full">
            <router-view v-slot="{ Component }">
                <transition name="page-fade" mode="out-in">
                    <component :is="Component" />
                </transition>
            </router-view>
        </div>
      </div>

       <!-- Mobile Bottom Nav -->
        <div class="md:hidden fixed bottom-0 left-0 right-0 bg-white border-t border-gray-200 flex justify-around p-2 pb-safe z-50 shadow-lg ring-1 ring-gray-200/50">
            <router-link 
            v-for="item in menuItems.slice(0, 4)" 
            :key="item.path" 
            :to="item.path" 
            class="flex flex-col items-center p-2 rounded-xl transition-all duration-200"
            :class="$route.path.startsWith(item.path) ? 'text-blue-600 bg-blue-50/50 scale-105 font-bold' : 'text-gray-400 hover:text-gray-600'"
            >
            <component :is="item.icon" class="w-6 h-6 mb-0.5" />
            <span class="text-[10px] tracking-tight">{{ item.label }}</span>
            </router-link>
        </div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { 
  LayoutDashboard, ClipboardList, Activity, Bell, Calendar, UserCircle, LogOut 
} from 'lucide-vue-next'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const authStore = useAuthStore()

const displayName = computed(() => authStore.user?.username || '用户')

const logout = () => {
  authStore.logout()
  window.location.href = '/login'
}

const menuItems = [
  { path: '/user/home', label: '我的健康', icon: LayoutDashboard },
  { path: '/user/data', label: '指标记录', icon: Activity },
  { path: '/user/alerts', label: '预警建议', icon: Bell },
  { path: '/user/appointment', label: '诊疗预约', icon: Calendar },
  { path: '/user/profile', label: '个人中心', icon: UserCircle },
]

const currentRouteName = computed(() => {
  const current = menuItems.find(item => route.path.startsWith(item.path))
  return current ? current.label : '概览'
})
</script>

<style scoped>
.pb-safe {
  padding-bottom: env(safe-area-inset-bottom, 12px);
}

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
