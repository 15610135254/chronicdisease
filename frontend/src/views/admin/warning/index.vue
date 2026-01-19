<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div>
      <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">智能预警指挥中心</h3>
      <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">智能化风险监测与调度</p>
    </div>

    <!-- Summary Widgets -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="bg-white p-8 rounded-3xl border border-red-50 shadow-sm relative overflow-hidden group">
        <div class="absolute -right-8 -bottom-8 p-12 bg-red-50 rounded-full opacity-50 group-hover:scale-125 transition-transform duration-500"></div>
        <div class="flex items-center gap-6 relative z-10">
          <div class="bg-red-500 p-5 rounded-2xl text-white shadow-lg shadow-red-200 ring-4 ring-red-50">
            <AlertTriangle class="w-8 h-8" />
          </div>
          <div>
            <div class="text-[10px] text-red-600 font-black uppercase tracking-[0.2em]">紧急预警</div>
            <div class="text-4xl font-black text-red-700 tracking-tighter mt-1">{{ summary.critical }} <span class="text-xs opacity-40 font-bold ml-1">未解决</span></div>
          </div>
        </div>
      </div>
      
      <div class="bg-white p-8 rounded-3xl border border-orange-50 shadow-sm relative overflow-hidden group">
        <div class="absolute -right-8 -bottom-8 p-12 bg-orange-50 rounded-full opacity-50 group-hover:scale-125 transition-transform duration-500"></div>
        <div class="flex items-center gap-6 relative z-10">
          <div class="bg-orange-500 p-5 rounded-2xl text-white shadow-lg shadow-orange-200 ring-4 ring-orange-50">
            <Clock class="w-8 h-8" />
          </div>
          <div>
            <div class="text-[10px] text-orange-600 font-black uppercase tracking-[0.2em]">待核实事项</div>
            <div class="text-4xl font-black text-orange-700 tracking-tighter mt-1">{{ summary.warning }} <span class="text-xs opacity-40 font-bold ml-1">待核实</span></div>
          </div>
        </div>
      </div>

      <div class="bg-white p-8 rounded-3xl border border-emerald-50 shadow-sm relative overflow-hidden group">
        <div class="absolute -right-8 -bottom-8 p-12 bg-emerald-50 rounded-full opacity-50 group-hover:scale-125 transition-transform duration-500"></div>
        <div class="flex items-center gap-6 relative z-10">
          <div class="bg-emerald-500 p-5 rounded-2xl text-white shadow-lg shadow-emerald-200 ring-4 ring-emerald-50">
            <CheckCircle class="w-8 h-8" />
          </div>
          <div>
            <div class="text-[10px] text-emerald-600 font-black uppercase tracking-[0.2em]">今日已解除</div>
            <div class="text-4xl font-black text-emerald-700 tracking-tighter mt-1">{{ summary.handled }} <span class="text-xs opacity-40 font-bold ml-1">已解除</span></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Alert List -->
    <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden group transition-all duration-500">
      <div class="p-8 border-b border-gray-50 flex flex-col sm:flex-row justify-between items-center bg-gray-50/20 gap-4">
        <div>
            <h3 class="font-extrabold text-xl text-gray-800">实时预警追踪队列</h3>
            <p class="text-[10px] font-black text-gray-400 mt-1 uppercase tracking-widest">实时风险检测动态</p>
        </div>
        <div class="flex bg-white p-1.5 rounded-2xl border border-gray-100 gap-1 ring-1 ring-gray-100">
             <button @click="filterMode = 'all'" class="px-5 py-2 rounded-xl text-xs font-black transition-all" :class="filterMode === 'all' ? 'bg-blue-600 text-white shadow-lg shadow-blue-100' : 'text-gray-400 hover:text-gray-600'">全部状态</button>
             <button @click="filterMode = 'critical'" class="px-5 py-2 rounded-xl text-xs font-black transition-all" :class="filterMode === 'critical' ? 'bg-blue-600 text-white shadow-lg shadow-blue-100' : 'text-gray-400 hover:text-gray-600'">仅看高危</button>
        </div>
      </div>
      <div class="divide-y divide-gray-50">
        <div v-for="a in filteredAlerts" :key="a.id" class="p-8 flex flex-col lg:flex-row lg:items-center justify-between gap-8 hover:bg-gray-50/50 transition-all duration-300 group/item">
          <div class="flex items-start gap-8 flex-1">
            <div class="w-2.5 h-16 rounded-full flex-shrink-0" :class="a.level === 'Critical' ? 'bg-red-500' : 'bg-orange-400'"></div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-4">
                <span class="font-black text-xl text-gray-900 tracking-tight group-hover/item:text-blue-600 transition-colors">{{ a.name }}</span>
                <span class="text-[9px] px-3 py-1 rounded-lg uppercase font-black tracking-widest" :class="a.level === 'Critical' ? 'bg-red-100 text-red-600 ring-1 ring-red-200' : 'bg-orange-100 text-orange-600 ring-1 ring-orange-200'">
                  {{ a.level === 'Critical' ? '严重' : '重要' }} 级别
                </span>
              </div>
              <div class="text-sm font-bold text-gray-500 mt-3 flex items-center gap-3">
                 <span class="text-gray-400 font-medium">监测项:</span>
                 <span class="text-gray-800">{{ a.type }}</span>
                 <span class="w-1 h-1 bg-gray-200 rounded-full"></span>
                 <span class="text-gray-400 font-medium">异常值:</span>
                 <span class="text-red-500 font-black tracking-tight">{{ a.detail }}</span>
              </div>
              <div class="text-[10px] text-gray-400 font-black mt-3 flex items-center gap-2 uppercase tracking-tight">
                <Clock class="w-3.5 h-3.5" /> 已持续检测到异常记录于 {{ a.time }}
              </div>
            </div>
          </div>
          <div class="flex items-center gap-3 w-full lg:w-auto">
            <button 
              class="flex-1 lg:flex-initial px-8 py-4 rounded-2xl text-sm font-black transition-all duration-300 active:scale-95 border-2"
              :class="a.status === '已处理' 
                ? 'bg-gray-50 border-gray-100 text-gray-400 cursor-not-allowed' 
                : 'bg-blue-600 border-blue-600 text-white hover:bg-white hover:text-blue-600 shadow-xl shadow-blue-100'"
              @click="goToSchedule(a)"
            >
              {{ a.status === '已处理' ? '√ 已处理' : '立即处理' }}
            </button>
          </div>
        </div>
      </div>
      <div class="p-8 border-t border-gray-50 bg-gray-50/20 text-center">
          <button class="text-xs font-black text-gray-400 hover:text-blue-600 uppercase tracking-[0.3em] transition-colors">加载更多记录</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import { AlertTriangle, Clock, CheckCircle } from 'lucide-vue-next'

const router = useRouter()

const alerts = ref([])
const filterMode = ref('all')
const summary = ref({ critical: 0, warning: 0, handled: 0 })

const filteredAlerts = computed(() => {
  if (filterMode.value === 'critical') {
    return alerts.value.filter(a => a.level === 'Critical')
  }
  return alerts.value
})

const formatTime = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '-' : date.toLocaleString()
}

const normalizeAlerts = (items) => {
  const mapped = items.map((a) => {
    const level = a.level && a.level.toUpperCase().includes('HIGH') ? 'Critical' : 'Warning'
    return {
      id: a.id,
      name: a.patientName || `患者${a.patientId || ''}`,
      type: a.alertType || '指标异常',
      detail: a.alertMessage || '-',
      time: formatTime(a.alertTime),
      level,
      status: a.isHandled ? '已处理' : '未处理',
    }
  })
  summary.value = {
    critical: mapped.filter((a) => a.level === 'Critical' && a.status !== '已处理').length,
    warning: mapped.filter((a) => a.level !== 'Critical' && a.status !== '已处理').length,
    handled: mapped.filter((a) => a.status === '已处理').length,
  }
  alerts.value = mapped
}

const fetchAlerts = async () => {
  try {
    const data = await api.listAllAlerts()
    normalizeAlerts(data || [])
  } catch (error) {
    ElMessage.error(error?.message || '加载预警失败')
  }
}

const goToSchedule = async (alert) => {
  if (alert.status === '已处理') {
    return
  }
  try {
    await api.handleAlert(alert.id, '系统')
    ElMessage.success('已标记为处理，跳转诊疗事务')
    router.push('/admin/schedule')
  } catch (error) {
    ElMessage.error(error?.message || '处理失败')
  }
}

onMounted(fetchAlerts)
</script>
