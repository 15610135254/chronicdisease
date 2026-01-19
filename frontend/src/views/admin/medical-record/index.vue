<template>
  <div class="grid grid-cols-1 lg:grid-cols-4 gap-8 max-w-7xl mx-auto pb-12">
    <!-- Left: Patient Directory -->
    <div class="lg:col-span-1 space-y-6">
      <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm sticky top-24">
        <h3 class="font-extrabold text-xl mb-8 flex items-center gap-3">
          <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
            <ClipboardList class="w-5 h-5" />
          </div>
          患者名录
        </h3>
        <div class="relative mb-6">
          <Search class="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4" />
          <input
            v-model="searchKey"
            type="text"
            placeholder="快速定位患者..."
            class="w-full pl-10 pr-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all font-bold text-xs"
          />
        </div>
        <div class="space-y-3 overflow-y-auto max-h-[calc(100vh-400px)] pr-1 scrollbar-thin scrollbar-thumb-gray-200">
          <button
            v-for="p in filteredPatients"
            :key="p.id"
            class="w-full text-left px-5 py-4 rounded-2xl transition-all duration-300 group relative overflow-hidden ring-1 ring-transparent"
            :class="p.id === selectedPatientId ? 'bg-blue-600 text-white shadow-lg shadow-blue-200 scale-[1.02]' : 'bg-white hover:bg-gray-50 border border-transparent hover:border-gray-100 text-gray-500 hover:text-gray-900'"
            @click="selectPatient(p)"
          >
            <div class="flex items-center gap-4 relative z-10">
              <div
                class="w-8 h-8 rounded-xl flex items-center justify-center font-black text-[10px] border-2"
                :class="p.id === selectedPatientId ? 'border-blue-400 bg-blue-500' : 'border-gray-100 bg-gray-50 text-blue-600'"
              >
                {{ p.name?.[0] || '?' }}
              </div>
              <div class="flex-1 min-w-0">
                <p class="font-black truncate text-sm tracking-tight">{{ p.name }}</p>
                <p class="text-[9px] font-black uppercase opacity-60 tracking-widest mt-0.5">ID: {{ p.id }}</p>
              </div>
              <ChevronRight class="w-4 h-4 opacity-40 group-hover:opacity-100 group-hover:translate-x-1 transition-all" />
            </div>
            <div v-if="p.id === selectedPatientId" class="absolute top-0 right-0 p-1">
              <div class="w-1.5 h-1.5 bg-red-400 rounded-full animate-ping"></div>
            </div>
          </button>
          <div v-if="filteredPatients.length === 0" class="text-xs font-bold text-gray-400 text-center py-6">暂无患者</div>
        </div>
      </div>
    </div>

    <!-- Right: Detailed Content -->
    <div class="lg:col-span-3 space-y-8">
      <!-- Profile Action Card -->
      <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-6 relative overflow-hidden group">
        <div class="absolute -top-12 -right-12 w-64 h-64 bg-blue-50/50 rounded-full blur-3xl group-hover:scale-125 transition-transform duration-700"></div>
        <div class="flex items-center gap-6 relative z-10">
          <div class="relative">
            <div class="w-20 h-20 rounded-3xl bg-gradient-to-br from-blue-500 to-indigo-600 border-4 border-white shadow-xl flex items-center justify-center text-white font-black text-2xl">
              {{ currentPatient?.name?.[0] || '?' }}
            </div>
            <div class="absolute -bottom-1 -right-1 w-6 h-6 bg-green-500 border-4 border-white rounded-full"></div>
          </div>
          <div>
            <div class="flex items-center gap-3">
              <h1 class="text-3xl font-black text-gray-900 tracking-tight">{{ currentPatient?.name || '-' }}</h1>
              <span class="px-2.5 py-1 bg-red-50 text-red-600 rounded-lg text-[10px] font-black uppercase ring-1 ring-red-100">重点关注</span>
            </div>
            <div class="flex items-center gap-4 text-xs font-black text-gray-400 mt-2 uppercase tracking-widest">
              <span>{{ currentPatient?.gender || '-' }} / {{ currentPatient?.age || '-' }} YEARS</span>
              <span class="w-1.5 h-1.5 rounded-full bg-gray-200"></span>
              <span>ID: {{ currentPatient?.id || '-' }}</span>
              <span class="w-1.5 h-1.5 rounded-full bg-gray-200"></span>
              <span>HISTORY: {{ currentPatient?.condition || '-' }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Indicators Chart -->
      <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm group">
        <div class="flex items-center justify-between mb-8">
          <div>
            <h3 class="text-lg font-black text-gray-800">生理指标动态趋势</h3>
            <p class="text-xs font-bold text-gray-400 mt-1 uppercase tracking-widest">Vitals Continuous Monitoring</p>
          </div>
          <div class="flex bg-gray-100 p-1.5 rounded-2xl gap-1">
            <button
              v-for="t in ['血压', '血糖', '心率']"
              :key="t"
              @click="selectedMetric = t; updateChart()"
              class="px-5 py-2 rounded-xl text-xs font-black transition-all cursor-pointer"
              :class="t === selectedMetric ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-400 hover:text-gray-600'"
            >
              {{ t }}
            </button>
          </div>
        </div>
        <div class="relative">
          <div class="h-80 w-full" ref="chartRef"></div>
          <div v-if="indicatorEmptyMessage" class="absolute inset-0 flex items-center justify-center text-sm font-bold text-gray-400">
            {{ indicatorEmptyMessage }}
          </div>
        </div>
      </div>

      <!-- Medical Records -->
      <div class="grid grid-cols-1 lg:grid-cols-5 gap-8">
        <div class="lg:col-span-2 space-y-6">
          <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h3 class="text-lg font-extrabold text-gray-900">病历文书录入</h3>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">诊断 · 治疗 · 用药</p>
              </div>
              <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
                <FileText class="w-5 h-5" />
              </div>
            </div>
            <div v-if="!selectedPatientId" class="mb-4 px-4 py-3 bg-orange-50 text-orange-600 text-xs font-black rounded-2xl">
              请先选择患者后录入病历
            </div>
            <div class="space-y-4" :class="!selectedPatientId ? 'opacity-60 pointer-events-none' : ''">
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">记录时间</label>
                <div class="relative mt-2">
                  <CalendarClock class="absolute left-4 top-1/2 -translate-y-1/2 text-gray-300 w-4 h-4" />
                  <input
                    v-model="recordForm.recordTime"
                    type="datetime-local"
                    class="w-full pl-10 pr-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
                  />
                </div>
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">接诊医生</label>
                <select
                  v-model="recordForm.doctorId"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer"
                >
                  <option value="">未分配</option>
                  <option v-for="d in doctors" :key="d.id" :value="String(d.id)">
                    {{ d.username || `医生${d.id}` }}
                  </option>
                </select>
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">诊断结论</label>
                <textarea
                  v-model="recordForm.diagnosis"
                  rows="2"
                  placeholder="填写主要诊断结论"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 resize-none"
                ></textarea>
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">治疗方案</label>
                <textarea
                  v-model="recordForm.treatmentPlan"
                  rows="2"
                  placeholder="填写治疗策略/处置计划"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 resize-none"
                ></textarea>
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">用药方案</label>
                <input
                  v-model="recordForm.medication"
                  type="text"
                  placeholder="如：阿卡波糖 50mg BID"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
                />
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">补充备注</label>
                <textarea
                  v-model="recordForm.notes"
                  rows="2"
                  placeholder="补充说明与医嘱"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 resize-none"
                ></textarea>
              </div>
            </div>
            <div class="mt-6 flex gap-3" :class="!selectedPatientId ? 'opacity-60 pointer-events-none' : ''">
              <button
                class="flex-1 px-5 py-3 rounded-2xl bg-blue-600 text-white text-xs font-black shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95 cursor-pointer"
                @click="saveRecord"
              >
                <Plus class="w-4 h-4 inline-block mr-2" />
                {{ recordEditingId ? '更新病历' : '保存病历' }}
              </button>
              <button
                v-if="recordEditingId"
                class="px-4 py-3 rounded-2xl border border-gray-200 text-xs font-black text-gray-500 hover:bg-gray-50 transition-all cursor-pointer"
                @click="resetForm"
              >
                取消编辑
              </button>
            </div>
          </div>
        </div>

        <div class="lg:col-span-3">
          <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
            <div class="p-6 border-b border-gray-50 bg-gray-50/20 flex flex-col md:flex-row md:items-center justify-between gap-4">
              <div>
                <h3 class="text-lg font-extrabold text-gray-900">病历文书管理</h3>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Medical Records</p>
              </div>
              <div class="text-xs font-bold text-gray-400">
                共 {{ medicalRecords.length }} 条记录
              </div>
            </div>
            <div v-if="!selectedPatientId" class="p-8 text-center text-sm font-bold text-gray-400">请选择患者后查看病历</div>
            <div v-else class="overflow-x-auto p-4">
              <table class="w-full text-left border-separate border-spacing-y-3">
                <thead>
                  <tr class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
                    <th class="px-5 py-2">记录时间</th>
                    <th class="px-5 py-2">诊断结论</th>
                    <th class="px-5 py-2">治疗方案</th>
                    <th class="px-5 py-2">用药</th>
                    <th class="px-5 py-2">医生</th>
                    <th class="px-5 py-2 text-right">操作</th>
                  </tr>
                </thead>
                <tbody class="text-sm">
                  <tr v-for="rec in medicalRecords" :key="rec.id" class="group/row hover:bg-blue-50/30 transition-all duration-300 rounded-2xl">
                    <td class="px-5 py-4 first:rounded-l-2xl font-bold text-gray-600 tabular-nums">
                      {{ formatDateTime(rec.recordTime) }}
                    </td>
                    <td class="px-5 py-4 font-bold text-gray-800">
                      {{ rec.diagnosis || '-' }}
                    </td>
                    <td class="px-5 py-4 text-gray-500 font-medium">
                      {{ rec.treatmentPlan || '-' }}
                    </td>
                    <td class="px-5 py-4 text-gray-500 font-medium">
                      {{ rec.medication || '-' }}
                    </td>
                    <td class="px-5 py-4 text-gray-500 font-bold">
                      {{ doctorName(rec.doctorId) }}
                    </td>
                    <td class="px-5 py-4 last:rounded-r-2xl text-right">
                      <div class="flex items-center justify-end gap-2">
                        <button
                          class="p-2 rounded-lg text-gray-300 hover:text-blue-600 hover:bg-blue-50 transition-colors cursor-pointer"
                          @click="editRecord(rec)"
                        >
                          <SquarePen class="w-4 h-4" />
                        </button>
                        <button
                          class="p-2 rounded-lg text-gray-300 hover:text-red-500 hover:bg-red-50 transition-colors cursor-pointer"
                          @click="deleteRecord(rec.id)"
                        >
                          <Trash2 class="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="medicalRecords.length === 0">
                    <td colspan="6" class="px-5 py-10 text-center text-sm font-bold text-gray-400">暂无病历记录</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../../../stores/auth'
import { api } from '../../../api'
import * as echarts from 'echarts'
import {
  ClipboardList,
  Search,
  ChevronRight,
  FileText,
  CalendarClock,
  Plus,
  SquarePen,
  Trash2,
} from 'lucide-vue-next'

const authStore = useAuthStore()

const chartRef = ref(null)
let chart = null
let resizeHandler = null

const patients = ref([])
const doctors = ref([])
const currentPatient = ref(null)
const selectedPatientId = ref(null)
const indicators = ref([])
const medicalRecords = ref([])
const selectedMetric = ref('血压')
const searchKey = ref('')

const recordForm = ref({
  doctorId: '',
  recordTime: '',
  diagnosis: '',
  treatmentPlan: '',
  medication: '',
  notes: '',
})
const recordEditingId = ref(null)
const defaultDoctorId = ref('')

const filteredPatients = computed(() => {
  const keyword = searchKey.value.trim()
  if (!keyword) {
    return patients.value
  }
  return patients.value.filter((p) => {
    const target = `${p.name || ''}${p.id || ''}`
    return target.includes(keyword)
  })
})

const indicatorEmptyMessage = computed(() => {
  if (!selectedPatientId.value) {
    return '请选择患者后查看趋势'
  }
  if (indicators.value.length === 0) {
    return '暂无指标数据'
  }
  return ''
})

const calcAge = (birthDate) => {
  if (!birthDate) return '-'
  const date = new Date(birthDate)
  if (Number.isNaN(date.getTime())) return '-'
  return new Date().getFullYear() - date.getFullYear()
}

const normalizePatient = (p) => ({
  id: p.id,
  name: p.name,
  gender: p.gender || '-',
  age: calcAge(p.birthDate),
  condition: p.medicalHistory || '-',
})

const formatDateTime = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '-' : date.toLocaleString()
}

const toDateTimeValue = (value) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const parseNumber = (value) => (value === '' || value === null || value === undefined ? null : Number(value))

const doctorName = (doctorId) => {
  if (!doctorId) return '未分配'
  const doctor = doctors.value.find((d) => d.id === doctorId)
  return doctor?.username || `医生${doctorId}`
}

const initChart = () => {
  if (chartRef.value) {
    chart = echarts.init(chartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.9)', borderWidth: 0, padding: 12 },
      grid: { top: 20, right: 10, bottom: 20, left: 40 },
      xAxis: {
        type: 'category',
        data: [],
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#9ca3af', fontWeight: 'bold' },
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: '#f3f4f6' } },
        axisLabel: { color: '#9ca3af', fontWeight: 'bold' },
      },
      series: [],
    })
  }
}

const updateChart = () => {
  if (!chart) return
  const sorted = [...indicators.value].sort((a, b) => new Date(a.recordDate) - new Date(b.recordDate))
  const labels = sorted.map((i) => new Date(i.recordDate).toLocaleDateString())

  let seriesData = []
  if (selectedMetric.value === '血压') {
    seriesData = [
      { data: sorted.map((i) => i.systolicPressure ?? null), name: '收缩压', itemStyle: { color: '#ef4444' }, lineStyle: { width: 4 } },
      { data: sorted.map((i) => i.diastolicPressure ?? null), name: '舒张压', itemStyle: { color: '#3b82f6' }, lineStyle: { width: 4 } },
    ]
  } else if (selectedMetric.value === '血糖') {
    seriesData = [
      { data: sorted.map((i) => i.bloodSugar ?? null), name: '血糖', itemStyle: { color: '#f97316' }, lineStyle: { width: 4 } },
    ]
  } else {
    seriesData = [
      { data: sorted.map((i) => i.heartRate ?? null), name: '心率', itemStyle: { color: '#10b981' }, lineStyle: { width: 4 } },
    ]
  }

  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.9)', borderWidth: 0, padding: 12 },
    grid: { top: 20, right: 10, bottom: 20, left: 40 },
    xAxis: {
      type: 'category',
      data: labels,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#9ca3af', fontWeight: 'bold' },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#9ca3af', fontWeight: 'bold' },
    },
    series: seriesData.map((s) => ({
      ...s,
      type: 'line',
      smooth: true,
      showSymbol: false,
    })),
  }, { notMerge: true })
}

const fetchPatients = async () => {
  try {
    const data = await api.listPatients({ page: 0, size: 50 })
    patients.value = (data.items || []).map(normalizePatient)
    if (patients.value.length > 0) {
      selectPatient(patients.value[0])
    }
  } catch (error) {
    ElMessage.error(error?.message || '加载患者失败')
  }
}

const fetchMedicalRecords = async (patientId) => {
  if (!patientId) {
    medicalRecords.value = []
    return
  }
  try {
    const data = await api.listMedicalRecords(patientId)
    medicalRecords.value = (data || []).sort((a, b) => new Date(b.recordTime) - new Date(a.recordTime))
  } catch (error) {
    ElMessage.error(error?.message || '加载病历失败')
  }
}

const fetchIndicators = async (patientId) => {
  if (!patientId) {
    indicators.value = []
    updateChart()
    return
  }
  try {
    indicators.value = await api.getIndicatorsByPatient(patientId)
    updateChart()
  } catch (error) {
    ElMessage.error(error?.message || '加载指标失败')
  }
}

const loadDoctors = async () => {
  try {
    doctors.value = (await api.listDoctors()) || []
  } catch (error) {
    ElMessage.error(error?.message || '加载医生失败')
  }
}

const selectPatient = (patient) => {
  currentPatient.value = patient
  selectedPatientId.value = patient.id
  fetchMedicalRecords(patient.id)
  fetchIndicators(patient.id)
  resetForm()
}

const saveRecord = async () => {
  if (!selectedPatientId.value) {
    ElMessage.warning('请先选择患者')
    return
  }
  if (!recordForm.value.diagnosis && !recordForm.value.treatmentPlan && !recordForm.value.medication && !recordForm.value.notes) {
    ElMessage.warning('请至少填写诊断或治疗信息')
    return
  }
  const payload = {
    patientId: selectedPatientId.value,
    doctorId: parseNumber(recordForm.value.doctorId),
    diagnosis: recordForm.value.diagnosis?.trim(),
    treatmentPlan: recordForm.value.treatmentPlan?.trim(),
    medication: recordForm.value.medication?.trim(),
    notes: recordForm.value.notes?.trim(),
    recordTime: recordForm.value.recordTime ? new Date(recordForm.value.recordTime) : new Date(),
  }
  try {
    if (recordEditingId.value) {
      await api.updateMedicalRecord(recordEditingId.value, payload)
      ElMessage.success('病历已更新')
    } else {
      await api.createMedicalRecord(payload)
      ElMessage.success('病历已保存')
    }
    fetchMedicalRecords(selectedPatientId.value)
    resetForm()
  } catch (error) {
    ElMessage.error(error?.message || '保存病历失败')
  }
}

const editRecord = (record) => {
  recordEditingId.value = record.id
  recordForm.value = {
    doctorId: record.doctorId ? String(record.doctorId) : defaultDoctorId.value,
    recordTime: toDateTimeValue(record.recordTime),
    diagnosis: record.diagnosis || '',
    treatmentPlan: record.treatmentPlan || '',
    medication: record.medication || '',
    notes: record.notes || '',
  }
}

const resetForm = () => {
  recordEditingId.value = null
  recordForm.value = {
    doctorId: defaultDoctorId.value,
    recordTime: '',
    diagnosis: '',
    treatmentPlan: '',
    medication: '',
    notes: '',
  }
}

const deleteRecord = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该病历记录？', '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.deleteMedicalRecord(id)
    ElMessage.success('病历已删除')
    fetchMedicalRecords(selectedPatientId.value)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close' && error?.message) {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(async () => {
  initChart()
  await Promise.all([fetchPatients(), loadDoctors()])
  defaultDoctorId.value = authStore.user?.id ? String(authStore.user.id) : ''
  resetForm()
  resizeHandler = () => chart && chart.resize()
  window.addEventListener('resize', resizeHandler)
})

onUnmounted(() => {
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler)
  }
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>
