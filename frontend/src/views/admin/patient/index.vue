<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-6">
      <div>
        <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">患者全流程管理</h3>
        <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">数字化患者档案与随访管理</p>
      </div>
    </div>

    <!-- Filters & Search -->
    <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm flex flex-col lg:flex-row items-center gap-4">
      <div class="relative flex-1 w-full lg:w-auto group">
        <Search class="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 w-5 h-5 group-focus-within:text-blue-600 transition-colors" />
        <input 
          type="text" 
          v-model="searchName"
          placeholder="搜索患者姓名、身份证、手机号..." 
          class="w-full pl-12 pr-6 py-4 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all font-bold text-sm text-gray-700 placeholder-gray-400"
          @keyup.enter="fetchPatients"
        />
      </div>
      <div class="flex items-center gap-3 w-full lg:w-auto">
        <div class="relative w-full lg:w-48">
            <select class="w-full appearance-none px-6 py-4 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all font-bold text-sm text-gray-700 cursor-pointer">
                <option>慢病类型 (全部)</option>
                <option>高血压</option>
                <option>糖尿病</option>
                <option>冠心病</option>
            </select>
            <ChevronDown class="absolute right-4 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4 pointer-events-none" />
        </div>
        <div class="relative w-full lg:w-40">
            <select class="w-full appearance-none px-6 py-4 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all font-bold text-sm text-gray-700 cursor-pointer">
                <option>风险等级 (全部)</option>
                <option class="text-red-600">极高危</option>
                <option class="text-orange-600">高危</option>
                <option class="text-yellow-600">中危</option>
                <option class="text-green-600">低危</option>
            </select>
            <ChevronDown class="absolute right-4 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4 pointer-events-none" />
        </div>
         <button class="p-4 bg-gray-100 text-gray-500 rounded-2xl hover:bg-gray-200 transition-colors group">
            <Filter class="w-5 h-5 group-hover:rotate-12 transition-transform" />
        </button>
      </div>
    </div>

    <!-- Patient Table -->
    <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden group">
      <div
        v-if="assignTarget"
        class="p-6 border-b border-gray-50 bg-blue-50/40 flex flex-col md:flex-row md:items-center gap-4"
      >
        <div class="flex-1">
          <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">分配医生</p>
          <div class="mt-2 flex flex-col sm:flex-row sm:items-center gap-3">
            <div class="font-black text-gray-800 text-sm">
              当前患者：{{ assignTarget.name || `患者${assignTarget.id}` }}
            </div>
            <select
              v-model="assignDoctorId"
              class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer"
            >
              <option value="">选择医生</option>
              <option v-for="d in doctors" :key="d.id" :value="String(d.id)">
                {{ d.username || `医生${d.id}` }}
              </option>
            </select>
          </div>
        </div>
        <div class="flex items-center gap-2">
          <button
            class="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-black shadow-sm shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95"
            @click="confirmAssign"
          >
            确认分配
          </button>
          <button
            class="px-4 py-2 rounded-xl bg-white border border-gray-100 text-xs font-black text-gray-500 hover:bg-gray-50 transition-all"
            @click="cancelAssign"
          >
            取消
          </button>
        </div>
      </div>
      <div class="overflow-x-auto p-4">
        <table class="w-full text-left border-separate border-spacing-y-4">
          <thead>
            <tr class="text-[10px] font-black text-gray-400 uppercase tracking-[0.2em] px-6">
              <th class="px-6 py-4">患者核心概览</th>
              <th class="px-6 py-4 text-center">状态标签</th>
              <th class="px-6 py-4">慢病状况</th>
              <th class="px-6 py-4 text-center">风险指标</th>
              <th class="px-6 py-4 text-center">最后随访</th>
              <th class="px-6 py-4 text-right">管理操作</th>
            </tr>
          </thead>
          <tbody class="text-sm">
            <tr v-for="p in patients" :key="p.id" class="group/row hover:bg-blue-50/30 transition-all duration-300 rounded-2xl relative">
              <td class="px-6 py-4 first:rounded-l-2xl">
                <div class="flex items-center gap-4">
                  <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-blue-500 to-indigo-600 flex items-center justify-center text-white font-extrabold text-lg shadow-lg shadow-blue-100 group-hover/row:scale-110 transition-transform">
                    {{ p.name?.[0] || '?' }}
                  </div>
                  <div>
                    <div class="font-black text-gray-900 text-base flex items-center gap-2 group-hover/row:text-blue-600 transition-all">
                        {{ p.name }}
                        <span class="text-[10px] bg-gray-100 text-gray-500 px-1.5 py-0.5 rounded-md font-bold">{{ p.gender }} / {{ p.age }}</span>
                    </div>
                    <div class="text-[10px] text-gray-400 mt-1 font-bold uppercase tracking-wider">ID: {{ p.id }} • {{ p.phone }}</div>
                  </div>
                </div>
              </td>
              <td class="px-6 py-4 text-center">
                  <span class="px-3 py-1 bg-green-50 text-green-600 rounded-lg text-[10px] font-black uppercase ring-1 ring-green-100">活跃</span>
              </td>
              <td class="px-6 py-4">
                <div class="flex flex-wrap gap-1.5">
                    <span v-for="tag in (p.condition ? p.condition.split('、') : [])" :key="tag" class="px-2 py-1 bg-gray-50 text-gray-500 rounded-md text-[10px] font-black border border-gray-100 group-hover/row:bg-white group-hover/row:border-blue-100 group-hover/row:text-blue-600 transition-all">
                        {{ tag }}
                    </span>
                </div>
              </td>
              <td class="px-6 py-4 text-center">
                <div class="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl font-black text-[10px]"
                  :class="p.risk === '极高危' ? 'bg-red-500 text-white shadow-md shadow-red-100' : 'bg-orange-500 text-white shadow-md shadow-orange-100'">
                  <AlertCircle class="w-3 h-3" />
                  {{ p.risk }}
                </div>
              </td>
              <td class="px-6 py-4 text-center font-bold text-gray-400 tabular-nums text-xs uppercase">{{ p.lastVisit || '-' }}</td>
              <td class="px-6 py-4 last:rounded-r-2xl text-right">
                <div class="flex items-center justify-end gap-2 pr-2">
                    <button @click="$router.push('/admin/medical-record')" class="px-4 py-2 bg-blue-50 text-blue-600 rounded-xl hover:bg-blue-600 hover:text-white transition-all text-xs font-bold active:scale-95">
                        查看详情
                    </button>
                    <button
                      v-if="isAdmin"
                      @click="startAssign(p)"
                      class="px-4 py-2 bg-emerald-50 text-emerald-600 rounded-xl hover:bg-emerald-600 hover:text-white transition-all text-xs font-bold active:scale-95"
                    >
                      分配医生
                    </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <!-- Pagination -->
      <div class="p-8 border-t border-gray-50 flex items-center justify-between bg-gray-50/20">
          <p class="text-xs font-bold text-gray-400 uppercase">显示第 1 至 4 名，共 1,284 名患者</p>
          <div class="flex gap-2">
            <button class="px-4 py-2 bg-white border border-gray-100 rounded-xl text-xs font-black text-gray-400 cursor-not-allowed">上一页</button>
            <button class="px-4 py-2 bg-white border border-blue-600 rounded-xl text-xs font-black text-blue-600 shadow-sm shadow-blue-50">1</button>
            <button class="px-4 py-2 bg-white border border-gray-100 rounded-xl text-xs font-black text-gray-600 hover:bg-gray-50">2</button>
            <button class="px-4 py-2 bg-white border border-gray-100 rounded-xl text-xs font-black text-gray-600 hover:bg-gray-50">下一页</button>
          </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import { useAuthStore } from '../../../stores/auth'
import { 
    Search, Filter, Plus, UserPlus, ExternalLink, Trash2, 
    ChevronDown, AlertCircle, Download, FileText 
} from 'lucide-vue-next'

const patients = ref([])
const searchName = ref('')
const doctors = ref([])
const assignTarget = ref(null)
const assignDoctorId = ref('')
const authStore = useAuthStore()
const isAdmin = computed(() => authStore.user?.role === 'ADMIN')

const calcAge = (birthDate) => {
  if (!birthDate) return '-'
  const date = new Date(birthDate)
  if (Number.isNaN(date.getTime())) return '-'
  return new Date().getFullYear() - date.getFullYear()
}

const normalizePatient = (p) => {
  const condition = p.medicalHistory || ''
  let risk = '中危'
  if (condition.includes('糖') || condition.includes('高血压')) {
    risk = '高危'
  }
  return {
    id: p.id,
    name: p.name,
    gender: p.gender || '-',
    age: calcAge(p.birthDate),
    condition,
    phone: p.contactInfo || '-',
    lastVisit: '-',
    risk,
  }
}

const fetchPatients = async () => {
  try {
    const data = await api.listPatients({ page: 0, size: 20, name: searchName.value || undefined })
    patients.value = (data.items || []).map(normalizePatient)
  } catch (error) {
    ElMessage.error(error?.message || '加载患者失败')
  }
}

const fetchDoctors = async () => {
  try {
    doctors.value = await api.listDoctors()
  } catch (error) {
    ElMessage.error(error?.message || '加载医生失败')
  }
}

const startAssign = (patient) => {
  assignTarget.value = patient
  assignDoctorId.value = ''
}

const cancelAssign = () => {
  assignTarget.value = null
  assignDoctorId.value = ''
}

const confirmAssign = async () => {
  if (!assignTarget.value || !assignDoctorId.value) {
    ElMessage.warning('请选择要分配的医生')
    return
  }
  try {
    await api.assignDoctor(assignTarget.value.id, assignDoctorId.value)
    ElMessage.success('分配成功')
    cancelAssign()
    fetchPatients()
  } catch (error) {
    ElMessage.error(error?.message || '分配失败')
  }
}

const deletePatient = async (id) => {
  try {
    await api.deletePatient(id)
    ElMessage.success('删除成功')
    fetchPatients()
  } catch (error) {
    ElMessage.error(error?.message || '删除失败')
  }
}

onMounted(fetchPatients)
onMounted(() => {
  if (isAdmin.value) {
    fetchDoctors()
  }
})
</script>
