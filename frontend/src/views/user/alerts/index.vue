<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div>
            <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">预警通知与健康建议</h3>
            <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">健康深度洞察与消息中心</p>
        </div>
    </div>

    <div class="bg-white rounded-[2.5rem] border border-gray-100 shadow-sm overflow-hidden group">
      <div class="divide-y divide-gray-50">
        <div v-for="msg in messages" :key="msg.id" class="p-8 flex flex-col md:flex-row gap-8 hover:bg-gray-50/50 transition-all duration-300 group/item cursor-pointer">
          <div class="flex-shrink-0">
              <div class="w-16 h-16 rounded-[1.5rem] flex items-center justify-center shadow-lg transition-transform group-hover/item:rotate-12 group-hover/item:scale-110" 
                :class="msg.type === 'warning' ? 'bg-red-500 text-white shadow-red-100' : 'bg-blue-600 text-white shadow-blue-100'">
                 <component :is="msg.type === 'warning' ? AlertTriangle : Zap" class="w-7 h-7" />
              </div>
          </div>
          <div class="flex-1 min-w-0">
            <div class="flex items-center justify-between gap-4">
              <div class="flex items-center gap-4">
                <span class="font-black text-xl text-gray-900 tracking-tight group-hover/item:text-blue-600 transition-colors">{{ msg.title }}</span>
                <span class="text-[9px] px-2.5 py-1 rounded-lg uppercase font-black tracking-widest bg-gray-100 text-gray-500 group-hover/item:bg-blue-100 group-hover/item:text-blue-600 transition-all">最新</span>
              </div>
              <span class="text-[10px] font-black text-gray-400 uppercase tracking-tighter tabular-nums">{{ msg.time }}</span>
            </div>
            <p class="text-sm font-bold text-gray-500 mt-3 leading-relaxed group-hover/item:text-gray-700 transition-colors">
                {{ msg.content }}
            </p>
            <div class="mt-6 flex items-center gap-6">
                <div class="flex items-center gap-2 text-[9px] font-black text-gray-400 uppercase tracking-widest">
                    <User class="w-3.5 h-3.5" /> 发送人: {{ msg.sender }}
                </div>
            </div>
          </div>
        </div>
      </div>
      <div class="p-8 border-t border-gray-50 bg-gray-50/20 text-center">
          <button class="text-xs font-black text-gray-400 hover:text-blue-600 uppercase tracking-[0.4em] transition-colors">归档所有历史通知</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import { AlertTriangle, Zap, User, ArrowRight } from 'lucide-vue-next'

const messages = ref([])
const patientId = ref(null)

const formatTime = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '-' : date.toLocaleString()
}

const loadAlerts = async () => {
  if (!patientId.value) return
  try {
    const alerts = await api.listAlertsByPatient(patientId.value)
    messages.value = (alerts || []).map((a) => ({
      id: a.id,
      title: a.alertType || '健康预警',
      type: a.isHandled ? 'advice' : 'warning',
      content: a.alertMessage || '暂无描述',
      sender: a.handler || '系统',
      time: formatTime(a.alertTime),
    }))
  } catch (error) {
    ElMessage.error(error?.message || '加载预警失败')
  }
}

onMounted(() => {
  api.getMyPatient()
    .then((p) => {
      patientId.value = p.id
      loadAlerts()
    })
    .catch(() => ElMessage.error('获取患者信息失败'))
})
</script>
