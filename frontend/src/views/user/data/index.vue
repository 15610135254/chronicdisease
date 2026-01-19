<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div>
        <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">健康指标自助监测</h3>
        <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">自助监测与历史记录追踪</p>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <!-- Input Form -->
        <div class="lg:col-span-1 space-y-6">
            <div class="bg-white p-8 rounded-[2.5rem] border border-gray-100 shadow-sm group">
                <h4 class="font-extrabold text-lg mb-8 flex items-center gap-3">
                    <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
                        <Plus class="w-5 h-5" />
                    </div>
                    录入今日数值
                </h4>
                <div class="space-y-8">
                    <div class="space-y-3">
                        <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest ml-2">血糖监测 (单位: mmol/L)</label>
                        <div class="relative group/field">
                            <input type="text" v-model="form.glucose" placeholder="mmol/L" class="w-full p-5 bg-gray-50 border-2 border-transparent rounded-2xl focus:bg-white focus:border-orange-500 focus:ring-4 focus:ring-orange-50 outline-none transition-all font-black text-lg text-gray-800" />
                            <Thermometer class="absolute right-5 top-1/2 -translate-y-1/2 text-gray-300 w-5 h-5 group-focus-within/field:text-orange-500 transition-colors" />
                        </div>
                    </div>
                    <div class="space-y-3">
                        <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest ml-2">血压数值 (单位: mmHg)</label>
                        <div class="relative group/field">
                            <input type="text" v-model="form.bp" placeholder="收缩压 / 舒张压" class="w-full p-5 bg-gray-50 border-2 border-transparent rounded-2xl focus:bg-white focus:border-red-500 focus:ring-4 focus:ring-red-50 outline-none transition-all font-black text-lg text-gray-800" />
                            <Heart class="absolute right-5 top-1/2 -translate-y-1/2 text-gray-300 w-5 h-5 group-focus-within/field:text-red-500 transition-colors" />
                        </div>
                    </div>
                    <div class="space-y-3">
                        <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest ml-2">心率监测 (单位: 次/分)</label>
                        <div class="relative group/field">
                            <input type="text" v-model="form.heartRate" placeholder="次/分" class="w-full p-5 bg-gray-50 border-2 border-transparent rounded-2xl focus:bg-white focus:border-emerald-500 focus:ring-4 focus:ring-emerald-50 outline-none transition-all font-black text-lg text-gray-800" />
                            <Activity class="absolute right-5 top-1/2 -translate-y-1/2 text-gray-300 w-5 h-5 group-focus-within/field:text-emerald-500 transition-colors" />
                        </div>
                    </div>
                    <button @click="submitIndicator" class="w-full py-5 bg-blue-600 text-white rounded-[1.25rem] font-black text-base hover:bg-blue-700 transition-all shadow-xl shadow-blue-100 active:scale-95">提交保存记录</button>
                    <p class="text-[10px] text-center text-gray-400 font-bold uppercase tracking-widest italic">点击保存后数据将立即同步至医护端</p>
                </div>
            </div>
            
            <div class="bg-gradient-to-br from-gray-900 to-gray-800 p-8 rounded-[2.5rem] text-white shadow-2xl relative overflow-hidden group">
                <div class="absolute -right-8 -bottom-8 w-48 h-48 bg-white/5 rounded-full blur-3xl group-hover:scale-150 transition-transform duration-1000"></div>
                <h4 class="font-black text-lg mb-6 flex items-center gap-3 relative z-10">
                    <History class="w-6 h-6 text-blue-400" /> 最近趋势概要
                </h4>
                <div class="space-y-4 relative z-10">
                    <div class="flex justify-between items-end border-b border-white/5 pb-4">
                        <span class="text-xs font-bold text-gray-400 uppercase">血糖平均值</span>
                        <div class="text-right">
                            <span class="text-xl font-black">6.8</span>
                            <span class="text-[9px] font-black text-emerald-400 ml-1">稳定</span>
                        </div>
                    </div>
                    <div class="flex justify-between items-end">
                        <span class="text-xs font-bold text-gray-400 uppercase">血压波动率</span>
                        <div class="text-right">
                            <span class="text-xl font-black">±4.2%</span>
                            <span class="text-[9px] font-black text-orange-400 ml-1">适中</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- History & Chart -->
        <div class="lg:col-span-2 space-y-8">
            <div class="bg-white p-8 rounded-[2.5rem] border border-gray-100 shadow-sm group">
                <div class="flex items-center justify-between mb-8">
                    <div>
                        <h4 class="font-extrabold text-xl text-gray-800">历史指标分布</h4>
                        <p class="text-[10px] font-black text-gray-400 mt-1 uppercase tracking-widest">多维度健康数据分析</p>
                    </div>
                </div>
                <div class="h-[420px] w-full" ref="historyChartRef"></div>
            </div>

            <div class="bg-white rounded-[2.5rem] border border-gray-100 shadow-sm overflow-hidden group">
                <div class="px-8 py-6 border-b border-gray-50 flex justify-between items-center bg-gray-50/10">
                    <span class="text-[10px] font-black text-gray-400 uppercase tracking-widest">详细记录日志</span>
                     <button class="p-2 hover:bg-gray-100 rounded-xl text-gray-400 transition-colors"><ExternalLink class="w-4 h-4" /></button>
                </div>
                <div class="overflow-x-auto p-4">
                    <table class="w-full text-left border-separate border-spacing-y-3">
                        <thead>
                            <tr class="text-[9px] font-black text-gray-400 uppercase tracking-[0.2em] px-6">
                                <th class="px-6 pb-2">采集日期</th>
                                <th class="px-6 pb-2">血糖 (MMOL/L)</th>
                                <th class="px-6 pb-2">血压 (MMHG)</th>
                                <th class="px-6 pb-2">心率 (BPM)</th>
                                <th class="px-6 pb-2">健康评估</th>
                            </tr>
                        </thead>
                        <tbody class="text-xs">
                            <tr v-for="(h, i) in historyData" :key="i" class="group/row hover:bg-blue-50/50 transition-all rounded-2xl">
                                <td class="px-6 py-5 first:rounded-l-2xl border-y border-transparent first:border-l font-black text-gray-700 tabular-nums uppercase">{{ h.date }}</td>
                                <td class="px-6 py-5 border-y border-transparent font-black" :class="Number(h.glucose) > 7 ? 'text-orange-600' : 'text-gray-900'">{{ h.glucose }}</td>
                                <td class="px-6 py-5 border-y border-transparent font-black text-gray-900">{{ h.bp }}</td>
                                <td class="px-6 py-5 border-y border-transparent font-black text-gray-900 font-black">{{ h.heartRate }}</td>
                                <td class="px-6 py-5 last:rounded-r-2xl border-y border-transparent last:border-r">
                                    <span class="px-2.5 py-1 rounded-lg text-[9px] font-black uppercase ring-1" 
                                        :class="h.status === '正常' ? 'bg-emerald-50 text-emerald-600 ring-emerald-100' : 'bg-orange-50 text-orange-600 ring-orange-100'">
                                        {{ h.status === '正常' ? '正常' : '异常' }}
                                    </span>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import * as echarts from 'echarts'
import { Plus, Thermometer, Heart, Activity, History, ExternalLink } from 'lucide-vue-next'

const historyChartRef = ref(null)
let chart = null

const form = reactive({
  glucose: '',
  bp: '',
  heartRate: ''
})

const historyData = ref([])
const patientId = ref(null)

const toTimestamp = (value) => {
    if (!value) return Number.POSITIVE_INFINITY
    const date = new Date(value)
    return Number.isNaN(date.getTime()) ? Number.POSITIVE_INFINITY : date.getTime()
}

const toDateLabel = (value) => {
    if (!value) return '-'
    const date = new Date(value)
    if (Number.isNaN(date.getTime())) return '-'
    return date.toISOString().slice(0, 10)
}

const initChart = () => {
    if (historyChartRef.value) {
        chart = echarts.init(historyChartRef.value)
        chart.setOption({
            tooltip: { 
                trigger: 'axis',
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                borderWidth: 0,
                padding: 12,
                textStyle: { color: '#1f2937', fontWeight: 'bold' }
            },
            grid: { top: 20, right: 10, bottom: 40, left: 40 },
            xAxis: { 
                type: 'category', 
                data: ['01-13', '01-14', '01-15', '01-16', '01-17', '01-18', '01-19'],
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
                    name: '血糖指标', 
                    type: 'bar', 
                    barWidth: '35%', 
                    itemStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: '#f97316' },
                            { offset: 1, color: '#fb923c' }
                        ]),
                        borderRadius: [8, 8, 0, 0]
                    },
                    data: []
                },
                { 
                    name: '心率指标', 
                    type: 'bar', 
                    barWidth: '35%', 
                    itemStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: '#10b981' },
                            { offset: 1, color: '#34d399' }
                        ]),
                        borderRadius: [8, 8, 0, 0]
                    },
                    data: []
                }
            ]
        })
    }
}

const updateChart = () => {
    if (!chart) return
    const labels = historyData.value.map((h) => h.date.slice(5))
    const glucoseValues = historyData.value.map((h) => Number(h.glucose === '-' ? 0 : h.glucose))
    const heartRateValues = historyData.value.map((h) => Number(h.heartRate === '-' ? 0 : h.heartRate))
    chart.setOption({
        xAxis: { data: labels },
        series: [
            { data: glucoseValues },
            { data: heartRateValues }
        ],
    })
}

const loadIndicators = async () => {
    if (!patientId.value) return
    try {
        const indicators = await api.getIndicatorsByPatient(patientId.value)
        const sorted = [...(indicators || [])].sort((a, b) => toTimestamp(a.recordDate) - toTimestamp(b.recordDate))
        historyData.value = sorted.map((i) => ({
            date: toDateLabel(i.recordDate),
            glucose: i.bloodSugar ?? '-',
            bp: `${i.systolicPressure ?? '-'} / ${i.diastolicPressure ?? '-'}`,
            heartRate: i.heartRate ?? '-',
            status: i.bloodSugar && i.bloodSugar > 7 ? '预警' : '正常',
        }))
        updateChart()
    } catch (error) {
        ElMessage.error(error?.message || '加载指标失败')
    }
}

const submitIndicator = async () => {
    if (!patientId.value) {
        ElMessage.error('未找到患者档案')
        return
    }
    const [systolic, diastolic] = form.bp.split('/').map((v) => Number(v.trim()))
    try {
        await api.addIndicator(patientId.value, {
            bloodSugar: form.glucose ? Number(form.glucose) : null,
            systolicPressure: Number.isNaN(systolic) ? null : systolic,
            diastolicPressure: Number.isNaN(diastolic) ? null : diastolic,
            heartRate: form.heartRate ? Number(form.heartRate) : null,
            recordDate: new Date().toISOString(),
        })
        form.glucose = ''
        form.bp = ''
        form.heartRate = ''
        ElMessage.success('记录已保存')
        loadIndicators()
    } catch (error) {
        ElMessage.error(error?.message || '保存失败')
    }
}

onMounted(() => {
    initChart()
    api.getMyPatient()
        .then((p) => {
            patientId.value = p.id
            loadIndicators()
        })
        .catch(() => {
            ElMessage.error('获取患者信息失败')
        })
    window.addEventListener('resize', () => chart && chart.resize())
})
onUnmounted(() => {
    window.removeEventListener('resize', () => chart && chart.resize())
})
</script>
