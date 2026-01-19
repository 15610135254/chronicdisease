<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-6">
      <div>
        <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">数据统计与分析</h3>
        <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">群体趋势 · 预警统计 · 分析报告</p>
      </div>
      <button
        class="px-5 py-3 rounded-2xl bg-blue-600 text-white text-xs font-black shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95 cursor-pointer"
        @click="refreshStats"
      >
        <RefreshCw class="w-4 h-4 inline-block mr-2" />
        更新统计
      </button>
    </div>

    <!-- Filters -->
    <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm flex flex-col lg:flex-row lg:items-center gap-4">
      <div class="flex-1">
        <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">统计患者</label>
        <select
          v-model="selectedPatientId"
          class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer"
        >
          <option value="">全部患者</option>
          <option v-for="p in patients" :key="p.id" :value="String(p.id)">
            {{ p.name || `患者${p.id}` }}
          </option>
        </select>
      </div>
      <div class="flex-1">
        <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">开始日期</label>
        <input
          v-model="rangeStart"
          type="date"
          class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
        />
      </div>
      <div class="flex-1">
        <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">结束日期</label>
        <input
          v-model="rangeEnd"
          type="date"
          class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
        />
      </div>
    </div>

    <!-- Summary Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
      <div v-for="(stat, i) in summaryCards" :key="i" class="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-start justify-between group hover:shadow-md hover:border-blue-100 transition-all duration-300">
        <div>
          <p class="text-sm font-bold text-gray-400 uppercase tracking-wider">{{ stat.label }}</p>
          <h3 class="text-3xl font-extrabold mt-2 text-gray-800 tracking-tight group-hover:text-blue-600 transition-colors">{{ stat.value }}</h3>
          <p class="text-xs font-bold text-gray-400 mt-2">{{ stat.note }}</p>
        </div>
        <div class="p-4 rounded-2xl transform group-hover:scale-110 transition-transform duration-300" :class="[stat.bg, stat.color]">
          <component :is="stat.icon" class="w-7 h-7" />
        </div>
      </div>
    </div>

    <!-- Charts -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
      <div class="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm group">
        <div class="flex items-center justify-between mb-8">
          <div>
            <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
              <div class="w-1 h-5 bg-red-500 rounded-full"></div>
              预警趋势分析
            </h3>
            <p class="text-xs font-bold text-gray-400 mt-1 uppercase tracking-widest">Alert Trend</p>
          </div>
          <span class="text-[10px] font-black text-gray-400 uppercase">{{ rangeStart }} ~ {{ rangeEnd }}</span>
        </div>
        <div class="h-80 w-full" ref="alertChartRef"></div>
      </div>

      <div class="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm group">
        <div class="flex items-center justify-between mb-8">
          <div>
            <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
              <div class="w-1 h-5 bg-blue-500 rounded-full"></div>
              健康指标趋势
            </h3>
            <p class="text-xs font-bold text-gray-400 mt-1 uppercase tracking-widest">Indicator Trend</p>
          </div>
          <div class="flex bg-gray-100 p-1.5 rounded-2xl gap-1">
            <button
              v-for="metric in metricOptions"
              :key="metric.key"
              @click="selectedMetric = metric.key; updateIndicatorChart()"
              class="px-4 py-2 rounded-xl text-xs font-black transition-all cursor-pointer"
              :class="metric.key === selectedMetric ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-400 hover:text-gray-600'"
            >
              {{ metric.label }}
            </button>
          </div>
        </div>
        <div class="relative">
          <div class="h-80 w-full" ref="indicatorChartRef"></div>
          <div v-if="indicatorEmptyMessage" class="absolute inset-0 flex items-center justify-center text-sm font-bold text-gray-400">
            {{ indicatorEmptyMessage }}
          </div>
        </div>
      </div>
    </div>

    <!-- Report -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div class="lg:col-span-2 bg-white p-8 rounded-2xl border border-gray-100 shadow-sm">
        <div class="flex items-center justify-between mb-6">
          <div>
            <h3 class="text-lg font-bold text-gray-800">分析报告</h3>
            <p class="text-xs font-bold text-gray-400 mt-1 uppercase tracking-widest">Analysis Report</p>
          </div>
          <div class="p-3 rounded-2xl bg-blue-50 text-blue-600">
            <FileText class="w-6 h-6" />
          </div>
        </div>
        <p class="text-sm font-bold text-gray-500 leading-relaxed">
          {{ reportSummary }}
        </p>
        <div class="mt-6 flex flex-wrap gap-2">
          <span
            v-for="tag in reportTags"
            :key="tag"
            class="px-2.5 py-1 rounded-lg text-[10px] font-black uppercase tracking-widest"
            :class="tagClass(tag)"
          >
            {{ tag }}
          </span>
        </div>
      </div>
      <div class="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm">
        <h3 class="text-lg font-bold text-gray-800">预警统计摘要</h3>
        <p class="text-xs font-bold text-gray-400 mt-1 uppercase tracking-widest">Alert Overview</p>
        <div class="mt-6 space-y-4">
          <div class="flex items-center justify-between text-sm font-bold text-gray-500">
            <span>预警总量</span>
            <span class="text-gray-900">{{ alertStats.total }}</span>
          </div>
          <div class="flex items-center justify-between text-sm font-bold text-gray-500">
            <span>已处理</span>
            <span class="text-emerald-600">{{ alertStats.handled }}</span>
          </div>
          <div class="flex items-center justify-between text-sm font-bold text-gray-500">
            <span>未处理</span>
            <span class="text-red-600">{{ alertStats.unhandled }}</span>
          </div>
          <div class="pt-4 border-t border-gray-100">
            <div class="text-[10px] font-black text-gray-400 uppercase tracking-widest">处理率</div>
            <div class="mt-2 text-2xl font-extrabold text-gray-900">{{ handleRate }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import * as echarts from 'echarts'
import {
  AlertTriangle,
  CheckCircle2,
  Activity,
  TrendingUp,
  RefreshCw,
  FileText,
} from 'lucide-vue-next'

const patients = ref([])
const selectedPatientId = ref('')
const rangeStart = ref('')
const rangeEnd = ref('')

const alerts = ref([])
const indicators = ref([])

const alertStats = ref({ total: 0, handled: 0, unhandled: 0 })
const indicatorStats = ref({
  avgBloodSugar: null,
  avgSystolicPressure: null,
  avgDiastolicPressure: null,
  avgWeight: null,
})

const metricOptions = [
  { key: 'bloodSugar', label: '血糖' },
  { key: 'systolic', label: '收缩压' },
  { key: 'diastolic', label: '舒张压' },
]

const selectedMetric = ref('bloodSugar')

const alertChartRef = ref(null)
const indicatorChartRef = ref(null)
let alertChart = null
let indicatorChart = null
let resizeHandler = null

const summaryCards = computed(() => ([
  {
    label: '预警总量',
    value: alertStats.value.total ?? 0,
    note: '所选周期统计',
    icon: AlertTriangle,
    color: 'text-red-600',
    bg: 'bg-red-100/50',
  },
  {
    label: '处理率',
    value: handleRate.value,
    note: '处理效率',
    icon: CheckCircle2,
    color: 'text-emerald-600',
    bg: 'bg-emerald-100/50',
  },
  {
    label: '平均血糖',
    value: formatNumber(indicatorStats.value.avgBloodSugar),
    note: 'mmol/L',
    icon: Activity,
    color: 'text-blue-600',
    bg: 'bg-blue-100/50',
  },
  {
    label: '平均血压',
    value: averagePressure.value,
    note: 'mmHg',
    icon: TrendingUp,
    color: 'text-orange-600',
    bg: 'bg-orange-100/50',
  },
]))

const handleRate = computed(() => {
  if (!alertStats.value.total) {
    return '0%'
  }
  const rate = (alertStats.value.handled / alertStats.value.total) * 100
  return `${rate.toFixed(1)}%`
})

const averagePressure = computed(() => {
  const sys = indicatorStats.value.avgSystolicPressure
  const dia = indicatorStats.value.avgDiastolicPressure
  if (sys == null || dia == null) {
    return '-'
  }
  return `${formatNumber(sys, 0)}/${formatNumber(dia, 0)}`
})

const reportSummary = computed(() => {
  if (!selectedPatientId.value) {
    return '请选择患者与时间范围后生成个体化分析报告。'
  }
  const patient = patients.value.find((p) => String(p.id) === selectedPatientId.value)
  const name = patient?.name || `患者${selectedPatientId.value}`
  const sugar = formatNumber(indicatorStats.value.avgBloodSugar)
  return `在所选时间范围内，${name} 共记录 ${alertStats.value.total} 条预警，处理率 ${handleRate.value}。平均血糖 ${sugar} mmol/L，血压均值 ${averagePressure.value} mmHg。`
})

const reportTags = computed(() => {
  if (!selectedPatientId.value) {
    return ['等待患者选择']
  }
  const tags = []
  if (indicatorStats.value.avgBloodSugar != null && indicatorStats.value.avgBloodSugar > 7) {
    tags.push('血糖偏高')
  }
  if (indicatorStats.value.avgSystolicPressure != null && indicatorStats.value.avgSystolicPressure > 140) {
    tags.push('血压偏高')
  }
  if (alertStats.value.unhandled > 0) {
    tags.push('预警待处理')
  }
  if (tags.length === 0) {
    tags.push('状态稳定')
  }
  return tags
})

const tagClass = (tag) => {
  if (tag.includes('偏高') || tag.includes('预警')) {
    return 'bg-red-50 text-red-600'
  }
  return 'bg-emerald-50 text-emerald-600'
}

const indicatorEmptyMessage = computed(() => {
  if (!selectedPatientId.value) {
    return '请选择患者后查看趋势'
  }
  if (indicators.value.length === 0) {
    return '暂无指标数据'
  }
  return ''
})

const formatNumber = (value, digits = 1) => {
  if (value == null || Number.isNaN(value)) {
    return '-'
  }
  return Number(value).toFixed(digits)
}

const toDateInputValue = (date) => {
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

const getRangeDates = () => {
  const start = rangeStart.value ? new Date(`${rangeStart.value}T00:00:00`) : null
  const end = rangeEnd.value ? new Date(`${rangeEnd.value}T23:59:59`) : null
  if (!start || !end || Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) {
    const fallbackEnd = new Date()
    const fallbackStart = new Date()
    fallbackStart.setDate(fallbackEnd.getDate() - 6)
    return { start: fallbackStart, end: fallbackEnd }
  }
  return { start, end }
}

const buildDateLabels = (start, end) => {
  const labels = []
  const cursor = new Date(start)
  cursor.setHours(0, 0, 0, 0)
  const last = new Date(end)
  last.setHours(0, 0, 0, 0)
  while (cursor <= last) {
    labels.push(toDateInputValue(cursor))
    cursor.setDate(cursor.getDate() + 1)
  }
  return labels
}

const metricValue = (indicator) => {
  switch (selectedMetric.value) {
    case 'systolic':
      return indicator.systolicPressure
    case 'diastolic':
      return indicator.diastolicPressure
    default:
      return indicator.bloodSugar
  }
}

const computeAlertStats = (filtered) => {
  const total = filtered.length
  const handled = filtered.filter((a) => a.isHandled).length
  alertStats.value = {
    total,
    handled,
    unhandled: total - handled,
  }
}

const updateAlertChart = (filtered) => {
  if (!alertChart) {
    return
  }
  const { start, end } = getRangeDates()
  const labels = buildDateLabels(start, end)
  const countMap = {}
  labels.forEach((label) => { countMap[label] = 0 })
  filtered.forEach((alert) => {
    const time = alert.alertTime ? new Date(alert.alertTime) : null
    if (!time || Number.isNaN(time.getTime())) {
      return
    }
    const label = toDateInputValue(time)
    if (label in countMap) {
      countMap[label] += 1
    }
  })
  const data = labels.map((label) => countMap[label])
  alertChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      boxShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.1)',
      borderWidth: 0,
      padding: 12,
      textStyle: { color: '#1f2937', fontWeight: 'bold' },
    },
    grid: { top: 20, right: 10, bottom: 40, left: 40 },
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
    series: [
      {
        name: '预警',
        type: 'line',
        smooth: true,
        showSymbol: false,
        data,
        itemStyle: { color: '#ef4444' },
        lineStyle: { width: 4 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(239, 68, 68, 0.25)' },
            { offset: 1, color: 'rgba(239, 68, 68, 0)' },
          ]),
        },
      },
    ],
  })
}

const updateIndicatorChart = () => {
  if (!indicatorChart) {
    return
  }
  const sorted = [...indicators.value].sort((a, b) => new Date(a.recordDate) - new Date(b.recordDate))
  const { start, end } = getRangeDates()
  const labels = sorted.length
    ? sorted.map((item) => {
        const date = item.recordDate ? new Date(item.recordDate) : null
        return date && !Number.isNaN(date.getTime()) ? date.toLocaleDateString() : '-'
      })
    : buildDateLabels(start, end)
  const data = sorted.length ? sorted.map((item) => metricValue(item)) : labels.map(() => null)
  indicatorChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      boxShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.1)',
      borderWidth: 0,
      padding: 12,
      textStyle: { color: '#1f2937', fontWeight: 'bold' },
    },
    grid: { top: 20, right: 10, bottom: 40, left: 40 },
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
    series: [
      {
        name: '指标',
        type: 'line',
        smooth: true,
        showSymbol: false,
        data,
        itemStyle: { color: '#3b82f6' },
        lineStyle: { width: 4 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.25)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0)' },
          ]),
        },
      },
    ],
  })
}

const loadPatients = async () => {
  try {
    const data = await api.listPatients({ page: 0, size: 200 })
    patients.value = data?.items || []
  } catch (error) {
    ElMessage.error(error?.message || '加载患者失败')
  }
}

const loadAlerts = async () => {
  try {
    let data = []
    if (selectedPatientId.value) {
      data = await api.listAlertsByPatient(Number(selectedPatientId.value))
    } else {
      data = await api.listAllAlerts()
    }
    alerts.value = data || []
    const { start, end } = getRangeDates()
    const filtered = alerts.value.filter((a) => {
      if (!a.alertTime) {
        return false
      }
      const time = new Date(a.alertTime)
      if (Number.isNaN(time.getTime())) {
        return false
      }
      return time >= start && time <= end
    })
    computeAlertStats(filtered)
    updateAlertChart(filtered)
  } catch (error) {
    ElMessage.error(error?.message || '加载预警失败')
  }
}

const loadIndicators = async () => {
  if (!selectedPatientId.value) {
    indicators.value = []
    indicatorStats.value = {
      avgBloodSugar: null,
      avgSystolicPressure: null,
      avgDiastolicPressure: null,
      avgWeight: null,
    }
    updateIndicatorChart()
    return
  }
  try {
    const { start, end } = getRangeDates()
    const params = { start: start.toISOString(), end: end.toISOString() }
    const [rangeData, statsData] = await Promise.all([
      api.getIndicatorsByRange(Number(selectedPatientId.value), params),
      api.getIndicatorStats(Number(selectedPatientId.value), params),
    ])
    indicators.value = rangeData || []
    indicatorStats.value = statsData || indicatorStats.value
    updateIndicatorChart()
  } catch (error) {
    ElMessage.error(error?.message || '加载指标失败')
  }
}

const refreshStats = async () => {
  await Promise.all([loadAlerts(), loadIndicators()])
}

const initCharts = () => {
  if (alertChartRef.value) {
    alertChart = echarts.init(alertChartRef.value)
  }
  if (indicatorChartRef.value) {
    indicatorChart = echarts.init(indicatorChartRef.value)
  }
}

onMounted(async () => {
  const today = new Date()
  const start = new Date()
  start.setDate(today.getDate() - 6)
  rangeStart.value = toDateInputValue(start)
  rangeEnd.value = toDateInputValue(today)
  initCharts()
  await loadPatients()
  await refreshStats()
  await nextTick()
  if (alertChart) {
    alertChart.resize()
  }
  if (indicatorChart) {
    indicatorChart.resize()
  }
  resizeHandler = () => {
    if (alertChart) {
      alertChart.resize()
    }
    if (indicatorChart) {
      indicatorChart.resize()
    }
  }
  window.addEventListener('resize', resizeHandler)
})

watch([selectedPatientId, rangeStart, rangeEnd], ([patientId, startValue, endValue]) => {
  if (!startValue || !endValue) {
    return
  }
  refreshStats()
})

onUnmounted(() => {
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler)
  }
  if (alertChart) {
    alertChart.dispose()
    alertChart = null
  }
  if (indicatorChart) {
    indicatorChart.dispose()
    indicatorChart = null
  }
})
</script>
