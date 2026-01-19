<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div class="flex flex-col md:flex-row md:items-end justify-between gap-6">
      <div>
        <p class="text-[10px] font-black text-blue-600 uppercase tracking-[0.2em] mb-2">欢迎回来</p>
        <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">下午好，{{ username }}先生</h3>
        <p class="text-sm font-bold text-gray-400 mt-2">今天是 {{ today }}。坚持每日记录，守护您的健康。</p>
      </div>
      <button 
        @click="$router.push('/user/data')"
        class="flex items-center gap-2.5 bg-blue-600 text-white px-6 py-4 rounded-2xl font-black text-sm hover:bg-blue-700 transition-all shadow-lg shadow-blue-200 active:scale-95 group"
      >
        <div class="bg-white/20 p-1 rounded-lg group-hover:rotate-90 transition-transform">
            <Plus class="w-4 h-4" />
        </div>
        <span>添加健康记录</span>
      </button>
    </div>

    <!-- Current Vitals -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="(item, i) in vitals" :key="i" class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm flex flex-col justify-between group hover:border-blue-100/50 hover:shadow-md transition-all duration-300">
        <div class="flex items-start justify-between">
          <div class="p-4 rounded-2xl group-hover:scale-110 transition-transform duration-300" :class="[item.bg, item.color]">
            <component :is="item.icon" class="w-7 h-7" />
          </div>
          <div class="text-right">
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">{{ item.label }}</p>
            <p class="text-xs font-black mt-1" :class="item.status === '正常' ? 'text-emerald-500' : 'text-red-500'">{{ item.status }}</p>
          </div>
        </div>
        <div class="mt-8 flex items-baseline gap-2">
          <span class="text-4xl font-black text-gray-900 tracking-tighter">{{ item.value }}</span>
          <span class="text-gray-400 text-xs font-bold uppercase">{{ item.unit }}</span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <!-- Vital Trends -->
      <div class="lg:col-span-2 bg-white p-8 rounded-3xl border border-gray-100 shadow-sm group">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
            <div>
                <h4 class="font-extrabold text-xl text-gray-800">健康趋势分析</h4>
                <p class="text-xs font-bold text-gray-400 mt-1 uppercase tracking-widest">最近 7 天健康波动</p>
            </div>
          <div class="flex gap-4">
            <span class="flex items-center gap-2 text-[10px] font-black text-gray-400 uppercase">
                <span class="w-2.5 h-2.5 rounded-full bg-orange-500"></span> 血糖
            </span>
            <span class="flex items-center gap-2 text-[10px] font-black text-gray-400 uppercase">
                <span class="w-2.5 h-2.5 rounded-full bg-blue-500"></span> 血压(收缩)
            </span>
          </div>
        </div>
        <div class="h-80 w-full" ref="trendChartRef"></div>
      </div>

      <!-- Reminders & Schedule -->
      <div class="space-y-6">
        <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm">
          <h4 class="font-extrabold text-lg mb-6 flex items-center gap-3">
            <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
                <Bell class="w-5 h-5" />
            </div>
            医嘱建议
          </h4>
          <div class="space-y-4">
            <div class="p-4 bg-blue-50/50 rounded-2xl border-l-4 border-blue-600 relative overflow-hidden group">
              <div class="absolute top-0 right-0 p-2 opacity-10 group-hover:scale-150 transition-transform">
                  <Activity class="w-12 h-12" />
              </div>
              <p class="text-sm font-black text-blue-900">周四血糖波动提醒</p>
              <p class="text-xs text-blue-700/70 mt-2 font-bold leading-relaxed">您在周四监测到血糖偏高，建议近期注意低糖饮食，保持适量运动。</p>
            </div>
            <div class="p-4 bg-gray-50/50 rounded-2xl border-l-4 border-gray-300">
              <p class="text-sm font-black text-gray-800">每日运动目标</p>
              <p class="text-xs text-gray-500 font-bold mt-2 leading-relaxed">建议每日步行6000步，目前您平均每日4200步。</p>
            </div>
          </div>
        </div>

        <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm relative overflow-hidden">
             <div class="absolute -top-4 -right-4 w-24 h-24 bg-purple-50 rounded-full blur-2xl"></div>
          <h4 class="font-extrabold text-lg mb-6 flex items-center gap-3 relative z-10">
            <div class="p-2 bg-purple-50 text-purple-600 rounded-xl">
                <Calendar class="w-5 h-5" />
            </div>
            后续日程
          </h4>
          <div class="space-y-3 relative z-10">
            <div class="flex items-center justify-between p-3 hover:bg-gray-50 rounded-2xl cursor-pointer transition-all group border border-transparent hover:border-purple-100">
              <div class="flex items-center gap-4">
                <div class="w-12 h-12 bg-purple-100 rounded-2xl flex flex-col items-center justify-center text-purple-700 group-hover:scale-105 transition-transform">
                  <span class="text-[9px] font-black uppercase tracking-tighter">10月</span>
                  <span class="text-lg font-black tracking-tighter">24</span>
                </div>
                <div>
                  <p class="text-sm font-black text-gray-800">门诊复诊 - 王医生</p>
                  <p class="text-[10px] font-bold text-gray-400 mt-1 uppercase">上午 09:30 • 心内科</p>
                </div>
              </div>
              <ChevronRight class="w-5 h-5 text-gray-300 group-hover:text-purple-600 group-hover:translate-x-1 transition-all" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm">
        <div class="flex items-center justify-between mb-6">
          <div>
            <h4 class="font-extrabold text-lg text-gray-800">个人健康档案</h4>
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">基础信息与病史概览</p>
          </div>
          <div class="flex items-center gap-2">
            <button
              v-if="patientRecord && !isEditingRecord"
              @click="startEditRecord"
              class="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-blue-50 text-blue-600 text-[10px] font-black uppercase tracking-widest hover:bg-blue-100 transition-all"
            >
              <SquarePen class="w-4 h-4" />
              编辑档案
            </button>
            <template v-else-if="patientRecord">
              <button
                @click="savePatientRecord"
                :disabled="isSavingRecord"
                class="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-emerald-50 text-emerald-600 text-[10px] font-black uppercase tracking-widest hover:bg-emerald-100 transition-all disabled:opacity-60 disabled:cursor-not-allowed"
              >
                <Check class="w-4 h-4" />
                保存
              </button>
              <button
                @click="cancelEditRecord"
                :disabled="isSavingRecord"
                class="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-gray-100 text-gray-600 text-[10px] font-black uppercase tracking-widest hover:bg-gray-200 transition-all disabled:opacity-60 disabled:cursor-not-allowed"
              >
                <X class="w-4 h-4" />
                取消
              </button>
            </template>
            <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
              <ClipboardList class="w-5 h-5" />
            </div>
          </div>
        </div>
        <div v-if="!patientRecord" class="text-xs font-bold text-gray-400 text-center py-6">
          暂未绑定患者档案，请联系医护人员完善信息。
        </div>
        <div v-else-if="isEditingRecord" class="space-y-4">
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">姓名</label>
              <input
                v-model="recordForm.name"
                type="text"
                class="mt-2 w-full rounded-2xl border border-gray-200 px-4 py-3 text-sm font-bold text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
                placeholder="请输入姓名"
              />
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">性别</label>
              <select
                v-model="recordForm.gender"
                class="mt-2 w-full rounded-2xl border border-gray-200 px-4 py-3 text-sm font-bold text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
              >
                <option value="">未填写</option>
                <option value="男">男</option>
                <option value="女">女</option>
                <option value="其他">其他</option>
              </select>
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">出生日期</label>
              <input
                v-model="recordForm.birthDate"
                type="date"
                class="mt-2 w-full rounded-2xl border border-gray-200 px-4 py-3 text-sm font-bold text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
              />
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">联系方式</label>
              <input
                v-model="recordForm.contactInfo"
                type="text"
                class="mt-2 w-full rounded-2xl border border-gray-200 px-4 py-3 text-sm font-bold text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
                placeholder="手机号或其他联系方式"
              />
            </div>
          </div>
          <div>
            <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">病史概览</label>
            <textarea
              v-model="recordForm.medicalHistory"
              rows="3"
              class="mt-2 w-full rounded-2xl border border-gray-200 px-4 py-3 text-sm font-bold text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
              placeholder="如有慢性病史、过敏史、重大手术等"
            ></textarea>
          </div>
        </div>
        <div v-else class="space-y-4 text-xs font-black text-gray-500">
          <div class="flex items-center justify-between">
            <span>姓名</span>
            <span class="text-gray-900">{{ patientRecord.name || '-' }}</span>
          </div>
          <div class="flex items-center justify-between">
            <span>性别 / 年龄</span>
            <span class="text-gray-900">{{ patientRecord.gender || '-' }} / {{ patientAge }}</span>
          </div>
          <div class="flex items-center justify-between">
            <span>联系方式</span>
            <span class="text-gray-900">{{ patientRecord.contactInfo || '-' }}</span>
          </div>
          <div class="pt-3 border-t border-gray-100">
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">病史概览</p>
            <p class="text-xs font-bold text-gray-700 mt-2 leading-relaxed">
              {{ patientRecord.medicalHistory || '暂无记录' }}
            </p>
          </div>
        </div>
      </div>

      <div class="lg:col-span-2 bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
        <div class="px-8 py-6 border-b border-gray-50 flex items-center justify-between bg-gray-50/20">
          <div>
            <h4 class="font-extrabold text-lg text-gray-800">个人电子病历资料</h4>
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">诊断 · 治疗方案 · 用药记录</p>
          </div>
          <div class="flex items-center gap-2">
            <button
              v-if="patientRecord"
              @click="refreshMedicalRecords"
              :disabled="isRefreshingRecords"
              class="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-blue-50 text-blue-600 text-[10px] font-black uppercase tracking-widest hover:bg-blue-100 transition-all disabled:opacity-60 disabled:cursor-not-allowed"
            >
              <RefreshCw class="w-4 h-4" :class="isRefreshingRecords ? 'animate-spin' : ''" />
              刷新
            </button>
            <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
              <FileText class="w-5 h-5" />
            </div>
          </div>
        </div>
        <div v-if="!patientRecord" class="p-8 text-center text-sm font-bold text-gray-400">
          绑定患者档案后可查看电子病历
        </div>
        <div v-else-if="medicalRecords.length === 0" class="p-8 text-center text-sm font-bold text-gray-400">
          暂无病历记录
        </div>
        <div v-else class="p-8 space-y-4">
          <div v-for="record in medicalRecords" :key="record.id" class="p-6 rounded-2xl border border-gray-100 bg-gray-50/40 hover:bg-white hover:border-blue-100 transition-all">
            <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
              <div>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">记录时间</p>
                <p class="text-sm font-bold text-gray-800 mt-1">{{ formatDateTime(record.recordTime) }}</p>
              </div>
              <div class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
                接诊医生：{{ doctorLabel(record.doctorId) }}
              </div>
            </div>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-4 text-sm font-bold text-gray-800">
              <div>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">诊断结论</p>
                <p class="mt-2">{{ record.diagnosis || '-' }}</p>
              </div>
              <div>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">治疗方案</p>
                <p class="mt-2">{{ record.treatmentPlan || '-' }}</p>
              </div>
              <div>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">用药方案</p>
                <p class="mt-2">{{ record.medication || '-' }}</p>
              </div>
              <div>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">备注</p>
                <p class="mt-2 text-gray-600">{{ record.notes || '暂无备注' }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import * as echarts from 'echarts'
import { Plus, Activity, Heart, Thermometer, Bell, Calendar, ChevronRight, ClipboardList, FileText, SquarePen, Check, X, RefreshCw } from 'lucide-vue-next'

const trendChartRef = ref(null)
let chart = null

const username = ref('用户')
const today = new Date().toLocaleDateString()
const patientRecord = ref(null)
const medicalRecords = ref([])
const doctors = ref([])
const isEditingRecord = ref(false)
const isSavingRecord = ref(false)
const isRefreshingRecords = ref(false)
const recordForm = ref({
  name: '',
  gender: '',
  birthDate: '',
  contactInfo: '',
  medicalHistory: '',
})
const vitals = ref([
  { label: '空腹血糖', value: '-', unit: 'mmol/L', icon: Thermometer, color: 'text-orange-600', bg: 'bg-orange-100/50', status: '正常' },
  { label: '血压指标', value: '-', unit: 'mmHg', icon: Heart, color: 'text-red-600', bg: 'bg-red-100/50', status: '正常' },
  { label: '心率', value: '-', unit: 'bpm', icon: Activity, color: 'text-blue-600', bg: 'bg-blue-100/50', status: '正常' },
])

const patientAge = computed(() => {
  if (!patientRecord.value?.birthDate) {
    return '-'
  }
  const date = new Date(patientRecord.value.birthDate)
  if (Number.isNaN(date.getTime())) {
    return '-'
  }
  return new Date().getFullYear() - date.getFullYear()
})

const formatDateTime = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '-' : date.toLocaleString()
}

const formatDateInput = (value) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return ''
  }
  return date.toISOString().slice(0, 10)
}

const syncRecordForm = (record) => {
  recordForm.value = {
    name: record?.name || '',
    gender: record?.gender || '',
    birthDate: formatDateInput(record?.birthDate),
    contactInfo: record?.contactInfo || '',
    medicalHistory: record?.medicalHistory || '',
  }
}

const doctorNameMap = computed(() => {
  const map = {}
  doctors.value.forEach((doctor) => {
    map[String(doctor.id)] = doctor.username || doctor.name || `医生#${doctor.id}`
  })
  return map
})

const doctorLabel = (doctorId) => {
  if (!doctorId) return '未分配'
  return doctorNameMap.value[String(doctorId)] || `医生#${doctorId}`
}

const initChart = () => {
    if (trendChartRef.value) {
        chart = echarts.init(trendChartRef.value)
        chart.setOption({
            tooltip: { 
                trigger: 'axis',
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                boxShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.1)',
                borderWidth: 0,
                padding: 12,
                textStyle: { color: '#1f2937', fontWeight: 'bold' }
            },
            grid: { top: 10, bottom: 20, left: 30, right: 10, containLabel: true },
            xAxis: { 
                type: 'category', 
                data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], 
                boundaryGap: false,
                axisLine: { show: false },
                axisTick: { show: false },
                axisLabel: { color: '#9ca3af', fontWeight: 'bold' }
            },
            yAxis: { 
                type: 'value',
                splitLine: { lineStyle: { color: '#f3f4f6' } },
                axisLabel: { color: '#9ca3af', fontWeight: 'bold' }
            },
            series: [
                {
                    name: '血糖',
                    data: [],
                    type: 'line',
                    smooth: true,
                    showSymbol: false,
                    lineStyle: { width: 4 },
                    areaStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: 'rgba(249, 115, 22, 0.2)' },
                            { offset: 1, color: 'rgba(249, 115, 22, 0)' }
                        ])
                    },
                    itemStyle: { color: '#f97316' }
                },
                {
                    name: '血压(收缩)',
                    data: [],
                    type: 'line',
                    smooth: true,
                    showSymbol: false,
                    lineStyle: { width: 4, type: 'dashed' },
                    itemStyle: { color: '#3b82f6' }
                }
            ]
        })
    }
}

const updateChart = (indicators) => {
    if (!chart) return
    // 按时间从旧到新排序
    const sorted = [...indicators].sort((a, b) => new Date(a.recordDate) - new Date(b.recordDate))
    // 格式化日期为 MM-DD
    const labels = sorted.map((i) => {
        const d = new Date(i.recordDate)
        return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    })
    const sugars = sorted.map((i) => i.bloodSugar ?? null)
    const systolic = sorted.map((i) => i.systolicPressure ?? null)
    chart.setOption({
        xAxis: { data: labels },
        series: [
            { data: sugars },
            { data: systolic },
        ],
    })
}

const loadHomeData = async () => {
  try {
    const me = await api.getMe()
    username.value = me.username || '用户'
    await loadDoctors()
    const patient = await api.getMyPatient()
    patientRecord.value = patient
    syncRecordForm(patient)
    await fetchMedicalRecords(patient?.id)
    const indicators = patient?.id ? await api.getIndicatorsByPatient(patient.id) : []
    if (indicators && indicators.length > 0) {
      const latest = indicators[0]
            vitals.value = [
                { label: '空腹血糖', value: latest.bloodSugar ?? '-', unit: 'mmol/L', icon: Thermometer, color: 'text-orange-600', bg: 'bg-orange-100/50', status: latest.bloodSugar > 7 ? '异常' : '正常' },
                { label: '血压指标', value: `${latest.systolicPressure ?? '-'} / ${latest.diastolicPressure ?? '-'}`, unit: 'mmHg', icon: Heart, color: 'text-red-600', bg: 'bg-red-100/50', status: latest.systolicPressure > 140 ? '异常' : '正常' },
                { label: '心率', value: latest.heartRate ?? '-', unit: 'bpm', icon: Activity, color: 'text-blue-600', bg: 'bg-blue-100/50', status: '正常' },
            ]
            updateChart(indicators.slice(0, 7))
    }
  } catch (error) {
    ElMessage.error(error?.message || '加载首页数据失败')
  }
}

const fetchMedicalRecords = async (patientId) => {
  if (!patientId) {
    medicalRecords.value = []
    return
  }
  isRefreshingRecords.value = true
  try {
    medicalRecords.value = await api.listMedicalRecords(patientId)
  } catch (error) {
    ElMessage.error(error?.message || '加载病历失败')
  } finally {
    isRefreshingRecords.value = false
  }
}

const refreshMedicalRecords = async () => {
  if (!patientRecord.value?.id) {
    ElMessage.warning('暂无患者档案')
    return
  }
  await fetchMedicalRecords(patientRecord.value.id)
}

const loadDoctors = async () => {
  try {
    doctors.value = await api.listDoctors()
  } catch (error) {
    doctors.value = []
  }
}

const startEditRecord = () => {
  if (!patientRecord.value) return
  syncRecordForm(patientRecord.value)
  isEditingRecord.value = true
}

const cancelEditRecord = () => {
  isEditingRecord.value = false
  syncRecordForm(patientRecord.value)
}

const savePatientRecord = async () => {
  if (!patientRecord.value?.id) return
  isSavingRecord.value = true
  try {
    const payload = {
      name: recordForm.value.name?.trim() || '',
      gender: recordForm.value.gender || '',
      birthDate: recordForm.value.birthDate ? new Date(recordForm.value.birthDate).toISOString() : null,
      contactInfo: recordForm.value.contactInfo?.trim() || '',
      medicalHistory: recordForm.value.medicalHistory?.trim() || '',
    }
    const updated = await api.updatePatient(patientRecord.value.id, payload)
    patientRecord.value = updated
    syncRecordForm(updated)
    isEditingRecord.value = false
    ElMessage.success('已更新健康档案')
  } catch (error) {
    ElMessage.error(error?.message || '更新健康档案失败')
  } finally {
    isSavingRecord.value = false
  }
}

onMounted(() => {
  initChart()
  loadHomeData()
  window.addEventListener('resize', () => chart && chart.resize())
})

onUnmounted(() => {
    window.removeEventListener('resize', () => chart && chart.resize())
})
</script>
