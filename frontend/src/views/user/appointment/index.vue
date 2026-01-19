<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
     <div class="flex flex-col lg:flex-row gap-8">
       <!-- Left: Booking Form -->
       <div class="flex-1 bg-white p-10 rounded-[2.5rem] border border-gray-100 shadow-sm relative overflow-hidden group">
         <div class="absolute -top-12 -left-12 w-64 h-64 bg-blue-50/50 rounded-full blur-3xl group-hover:scale-150 transition-transform duration-[2s]"></div>
         <div class="relative z-10">
            <div class="flex items-center gap-4 mb-10">
                <div class="p-4 bg-blue-600 text-white rounded-3xl shadow-xl shadow-blue-200 scale-110">
                    <Calendar class="w-7 h-7" />
                </div>
                <div>
                    <h3 class="font-black text-2xl text-gray-900 tracking-tight">智能挂号与随访预约</h3>
                    <p class="text-xs font-bold text-gray-400 uppercase tracking-widest mt-1">智慧医疗排班系统</p>
                </div>
            </div>

            <div class="space-y-10">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
                    <div class="space-y-3 flex flex-col">
                        <label class="text-[10px] font-black text-gray-400 uppercase tracking-[0.2em] ml-2">选择临床科室</label>
                        <div class="relative group/sel">
                            <select class="w-full appearance-none p-5 bg-gray-50 border-2 border-transparent rounded-[1.25rem] focus:bg-white focus:border-blue-600 focus:ring-4 focus:ring-blue-100 outline-none transition-all font-black text-base text-gray-800 cursor-pointer pr-12">
                                <option>心内科 (Cardiology)</option>
                                <option>内分泌科 (Endocrinology)</option>
                                <option>康复科 (Rehabilitation)</option>
                            </select>
                            <ChevronDown class="absolute right-5 top-1/2 -translate-y-1/2 text-gray-400 w-5 h-5 pointer-events-none group-focus-within/sel:text-blue-600 transition-colors" />
                        </div>
                    </div>
                    <div class="space-y-3 flex flex-col">
                        <label class="text-[10px] font-black text-gray-400 uppercase tracking-[0.2em] ml-2">选择医生专家</label>
                        <div class="relative group/sel">
                            <select v-model="selectedDoctorId" class="w-full appearance-none p-5 bg-gray-50 border-2 border-transparent rounded-[1.25rem] focus:bg-white focus:border-blue-600 focus:ring-4 focus:ring-blue-100 outline-none transition-all font-black text-base text-gray-800 cursor-pointer pr-12">
                                <option disabled value="">请选择医生</option>
                                <option v-for="d in doctors" :key="d.id" :value="d.id">{{ d.username }}</option>
                            </select>
                            <ChevronDown class="absolute right-5 top-1/2 -translate-y-1/2 text-gray-400 w-5 h-5 pointer-events-none group-focus-within/sel:text-blue-600 transition-colors" />
                        </div>
                    </div>
                </div>

                <div class="space-y-4">
                    <label class="text-[10px] font-black text-gray-400 uppercase tracking-[0.2em] ml-2">可预约日期排班</label>
                    <div class="flex gap-4 overflow-x-auto pb-4 scrollbar-none">
                        <button 
                            v-for="(d, i) in schedules" :key="d.id"
                            class="flex-shrink-0 px-8 py-5 rounded-[1.5rem] text-sm font-black transition-all duration-300 border-2 active:scale-95"
                            :class="d.id === selectedScheduleId
                                ? 'bg-blue-600 border-blue-600 text-white shadow-xl shadow-blue-200 scale-105' 
                                : 'bg-white text-gray-400 border-gray-100 hover:border-blue-200 hover:text-blue-600 hover:bg-blue-50 italic'"
                            @click="selectedScheduleId = d.id"
                        >
                            <span class="block text-[10px] opacity-60 font-black mb-1 uppercase tracking-tighter">{{ d.label }}</span>
                            {{ d.timeSlotLabel || '未设置' }}
                        </button>
                    </div>
                </div>

                <div class="pt-6">
                    <button @click="submitAppointment" class="w-full bg-blue-600 text-white py-6 rounded-[1.5rem] font-black text-lg hover:bg-blue-700 hover:scale-[1.01] transition-all shadow-2xl shadow-blue-200 flex items-center justify-center gap-3 group active:scale-95">
                        确认提交预约申请
                        <ChevronRight class="w-6 h-6 group-hover:translate-x-2 transition-transform" />
                    </button>
                </div>
            </div>
         </div>
       </div>

       <!-- Right: Status Panel -->
       <div class="w-full md:w-80 space-y-4">
         <div class="bg-gradient-to-br from-indigo-700 to-blue-600 p-5 rounded-2xl text-white shadow-lg relative overflow-hidden">
           <h4 class="font-bold text-base mb-1 flex items-center gap-2 relative z-10">
             <CalendarCheck class="w-5 h-5" /> 我的近期预约
           </h4>
           <p class="text-[10px] text-blue-100/70 font-medium mb-4 relative z-10">即将到来的诊疗安排</p>
           
           <div class="space-y-3 max-h-80 overflow-y-auto">
             <div v-for="appt in appointments" :key="appt.id" class="bg-white/10 backdrop-blur-sm p-4 rounded-xl border border-white/10 hover:bg-white/15 transition-all cursor-pointer">
                <div class="flex justify-between items-center mb-2">
                    <span class="px-2 py-0.5 bg-white/20 rounded text-[9px] font-bold uppercase">{{ appt.status }}</span>
                    <span class="text-[10px] text-blue-200">{{ appt.doctorName || '医生' }}</span>
                </div>
                <div class="text-xs text-blue-100 flex items-center gap-2">
                    <Clock class="w-3.5 h-3.5 opacity-70" /> {{ appt.time }}
                </div>
             </div>
             <div v-if="appointments.length === 0" class="text-center text-blue-200 text-xs py-4">暂无预约</div>
           </div>
         </div>

         <div class="bg-white p-8 rounded-[2.5rem] border border-gray-100 shadow-sm group border-l-8 border-l-blue-600">
           <h4 class="font-black text-blue-600 uppercase tracking-widest text-[10px] mb-4">特别说明 / Guidelines</h4>
           <p class="text-sm font-bold text-gray-600 leading-relaxed italic">
             预约成功后，请于预约时段前 15 分钟抵达相应诊室进行签到。如需取消，请至少提前 24 小时在系统中进行操作。
           </p>
         </div>
       </div>
     </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import { 
    ChevronRight, Calendar, ChevronDown, CalendarCheck, 
    ExternalLink, Clock, Activity 
} from 'lucide-vue-next'

const doctors = ref([])
const schedules = ref([])
const selectedDoctorId = ref('')
const selectedScheduleId = ref('')
const appointments = ref([])

const loadDoctors = async () => {
    try {
        doctors.value = await api.listDoctors()
    } catch (error) {
        ElMessage.error(error?.message || '加载医生失败')
    }
}

const loadSchedules = async () => {
    if (!selectedDoctorId.value) {
        schedules.value = []
        return
    }
    try {
        const data = await api.listSchedulesByDoctor(selectedDoctorId.value)
        const slotMap = { 'MORNING': '上午', 'AFTERNOON': '下午', 'EVENING': '晚间' }
        schedules.value = (data || []).map((s) => ({
            ...s,
            label: s.scheduleDate ? new Date(s.scheduleDate).toLocaleDateString() : '-',
            timeSlotLabel: slotMap[s.timeSlot] || s.timeSlot,
        }))
        selectedScheduleId.value = schedules.value[0]?.id || ''
    } catch (error) {
        ElMessage.error(error?.message || '加载排班失败')
    }
}

const loadAppointments = async () => {
    try {
        const data = await api.listMyAppointments()
        const statusMap = { 'PENDING': '待确认', 'CONFIRMED': '已确认', 'CANCELLED': '已取消', 'COMPLETED': '已完成' }
        appointments.value = (data || []).map((a) => ({
            id: a.id,
            doctorId: a.doctorId,
            doctorName: doctors.value.find((d) => d.id === a.doctorId)?.username,
            time: a.appointmentTime ? new Date(a.appointmentTime).toLocaleString() : '-',
            status: statusMap[a.status] || a.status || '待确认',
        }))
    } catch (error) {
        ElMessage.error(error?.message || '加载预约失败')
    }
}

const submitAppointment = async () => {
    if (!selectedDoctorId.value || !selectedScheduleId.value) {
        ElMessage.error('请先选择医生与排班')
        return
    }
    try {
        await api.createAppointment({
            doctorId: selectedDoctorId.value,
            scheduleId: selectedScheduleId.value,
        })
        ElMessage.success('预约成功')
        loadAppointments()
    } catch (error) {
        ElMessage.error(error?.message || '预约失败')
    }
}

watch(selectedDoctorId, loadSchedules)

onMounted(async () => {
    await loadDoctors()
    if (doctors.value.length > 0) {
        selectedDoctorId.value = doctors.value[0].id
    }
    await loadAppointments()
})
</script>

<style scoped>
.scrollbar-none::-webkit-scrollbar {
  display: none;
}
.scrollbar-none {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>
