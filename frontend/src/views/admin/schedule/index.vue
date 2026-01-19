<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-6">
      <div>
        <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">诊疗事务排程中心</h3>
        <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">复诊计划 · 随访任务 · 出诊排班</p>
      </div>
      <button
        class="px-5 py-3 rounded-2xl bg-blue-600 text-white text-xs font-black shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95 cursor-pointer"
        @click="refreshAll"
      >
        <RefreshCw class="w-4 h-4 inline-block mr-2" />
        刷新全部数据
      </button>
    </div>

    <!-- Summary Cards -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm group hover:shadow-md transition-all duration-300">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">待复诊</p>
            <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ pendingAppointments }}</p>
            <p class="text-xs font-bold text-gray-400 mt-1">计划处理中</p>
          </div>
          <div class="p-4 rounded-2xl bg-blue-50 text-blue-600">
            <CalendarCheck class="w-7 h-7" />
          </div>
        </div>
      </div>
      <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm group hover:shadow-md transition-all duration-300">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">待随访</p>
            <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ pendingFollowups }}</p>
            <p class="text-xs font-bold text-gray-400 mt-1">任务执行中</p>
          </div>
          <div class="p-4 rounded-2xl bg-emerald-50 text-emerald-600">
            <ClipboardList class="w-7 h-7" />
          </div>
        </div>
      </div>
      <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm group hover:shadow-md transition-all duration-300">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">剩余号源</p>
            <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ availableSlots }}</p>
            <p class="text-xs font-bold text-gray-400 mt-1">出诊排班余量</p>
          </div>
          <div class="p-4 rounded-2xl bg-orange-50 text-orange-600">
            <Stethoscope class="w-7 h-7" />
          </div>
        </div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="bg-white p-2 rounded-3xl border border-gray-100 shadow-sm">
      <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 px-4 py-3">
        <div class="flex bg-gray-100 p-1.5 rounded-2xl gap-1">
          <button
            class="px-5 py-2 rounded-xl text-xs font-black transition-all cursor-pointer"
            :class="activeTab === 'appointments' ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-400 hover:text-gray-600'"
            @click="activeTab = 'appointments'"
          >
            复诊计划
          </button>
          <button
            class="px-5 py-2 rounded-xl text-xs font-black transition-all cursor-pointer"
            :class="activeTab === 'followups' ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-400 hover:text-gray-600'"
            @click="activeTab = 'followups'"
          >
            随访任务
          </button>
          <button
            class="px-5 py-2 rounded-xl text-xs font-black transition-all cursor-pointer"
            :class="activeTab === 'schedules' ? 'bg-white text-blue-600 shadow-sm' : 'text-gray-400 hover:text-gray-600'"
            @click="activeTab = 'schedules'"
          >
            出诊排班
          </button>
        </div>
        <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
          确保计划、任务、排班三线协同
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-5 gap-8">
      <!-- Left: Forms -->
      <div class="lg:col-span-2 space-y-6">
        <!-- Appointment Form -->
        <div v-if="activeTab === 'appointments'" class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between mb-6">
            <div>
              <h3 class="text-lg font-extrabold text-gray-900">安排复诊计划</h3>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Appointment Plan</p>
            </div>
            <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
              <CalendarDays class="w-5 h-5" />
            </div>
          </div>
          <div class="space-y-4">
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">患者</label>
              <select v-model="appointmentForm.patientId" class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer">
                <option value="">选择患者</option>
                <option v-for="p in patients" :key="p.id" :value="String(p.id)">
                  {{ p.name || `患者${p.id}` }}
                </option>
              </select>
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">医生</label>
              <select v-model="appointmentForm.doctorId" class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer">
                <option value="">选择医生</option>
                <option v-for="d in doctors" :key="d.id" :value="String(d.id)">
                  {{ d.username || `医生${d.id}` }}
                </option>
              </select>
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">复诊时间</label>
              <input
                v-model="appointmentForm.appointmentTime"
                type="datetime-local"
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">排班号源 (可选)</label>
              <input
                v-model="appointmentForm.scheduleId"
                type="number"
                placeholder="排班ID"
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
          </div>
          <button
            class="mt-6 w-full px-5 py-3 rounded-2xl bg-blue-600 text-white text-xs font-black shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95 cursor-pointer"
            @click="submitAppointment"
          >
            <Plus class="w-4 h-4 inline-block mr-2" />
            创建复诊计划
          </button>
        </div>

        <!-- Followup Form -->
        <div v-if="activeTab === 'followups'" class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between mb-6">
            <div>
              <h3 class="text-lg font-extrabold text-gray-900">新建随访任务</h3>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Followup Task</p>
            </div>
            <div class="p-2 bg-emerald-50 text-emerald-600 rounded-xl">
              <ClipboardList class="w-5 h-5" />
            </div>
          </div>
          <div class="space-y-4">
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">患者</label>
              <select v-model="followupForm.patientId" class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-emerald-50 focus:border-emerald-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer">
                <option value="">选择患者</option>
                <option v-for="p in patients" :key="p.id" :value="String(p.id)">
                  {{ p.name || `患者${p.id}` }}
                </option>
              </select>
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">负责医生</label>
              <select v-model="followupForm.doctorId" class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-emerald-50 focus:border-emerald-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer">
                <option value="">选择医生</option>
                <option v-for="d in doctors" :key="d.id" :value="String(d.id)">
                  {{ d.username || `医生${d.id}` }}
                </option>
              </select>
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">截止时间</label>
              <input
                v-model="followupForm.dueTime"
                type="datetime-local"
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-emerald-50 focus:border-emerald-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">任务内容</label>
              <textarea
                v-model="followupForm.content"
                rows="3"
                placeholder="输入随访要点、提醒事项..."
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-emerald-50 focus:border-emerald-200 outline-none transition-all text-sm font-bold text-gray-700 resize-none"
              ></textarea>
            </div>
          </div>
          <div class="mt-6 flex gap-3">
            <button
              class="flex-1 px-5 py-3 rounded-2xl bg-emerald-600 text-white text-xs font-black shadow-lg shadow-emerald-100 hover:bg-emerald-700 transition-all active:scale-95 cursor-pointer"
              @click="submitFollowup"
            >
              <Plus class="w-4 h-4 inline-block mr-2" />
              {{ followupEditingId ? '更新随访任务' : '创建随访任务' }}
            </button>
            <button
              v-if="followupEditingId"
              class="px-4 py-3 rounded-2xl border border-gray-200 text-xs font-black text-gray-500 hover:bg-gray-50 transition-all cursor-pointer"
              @click="resetFollowupForm"
            >
              取消编辑
            </button>
          </div>
        </div>

        <!-- Schedule Form -->
        <div v-if="activeTab === 'schedules'" class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between mb-6">
            <div>
              <h3 class="text-lg font-extrabold text-gray-900">医生出诊排班</h3>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Doctor Schedule</p>
            </div>
            <div class="p-2 bg-orange-50 text-orange-600 rounded-xl">
              <CalendarClock class="w-5 h-5" />
            </div>
          </div>
          <div class="space-y-4">
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">医生</label>
              <select v-model="scheduleForm.doctorId" class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-orange-50 focus:border-orange-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer">
                <option value="">选择医生</option>
                <option v-for="d in doctors" :key="d.id" :value="String(d.id)">
                  {{ d.username || `医生${d.id}` }}
                </option>
              </select>
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">排班日期</label>
              <input
                v-model="scheduleForm.scheduleDate"
                type="date"
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-orange-50 focus:border-orange-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">时间段</label>
              <input
                v-model="scheduleForm.timeSlot"
                type="text"
                placeholder="如 09:00-12:00 / 上午门诊"
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-orange-50 focus:border-orange-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
            <div>
              <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">总号源</label>
              <input
                v-model="scheduleForm.totalSlots"
                type="number"
                placeholder="如 20"
                class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-orange-50 focus:border-orange-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
          </div>
          <div class="mt-6 flex gap-3">
            <button
              class="flex-1 px-5 py-3 rounded-2xl bg-orange-500 text-white text-xs font-black shadow-lg shadow-orange-100 hover:bg-orange-600 transition-all active:scale-95 cursor-pointer"
              @click="submitSchedule"
            >
              <Plus class="w-4 h-4 inline-block mr-2" />
              {{ scheduleEditingId ? '更新排班' : '创建排班' }}
            </button>
            <button
              v-if="scheduleEditingId"
              class="px-4 py-3 rounded-2xl border border-gray-200 text-xs font-black text-gray-500 hover:bg-gray-50 transition-all cursor-pointer"
              @click="resetScheduleForm"
            >
              取消编辑
            </button>
          </div>
        </div>
      </div>

      <!-- Right: Lists -->
      <div class="lg:col-span-3 space-y-6">
        <!-- Appointment List -->
        <div v-if="activeTab === 'appointments'" class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
          <div class="p-6 border-b border-gray-50 bg-gray-50/30 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
            <div>
              <h3 class="text-lg font-extrabold text-gray-900">复诊计划列表</h3>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Appointments</p>
            </div>
            <div class="flex flex-col sm:flex-row sm:items-center gap-3">
              <select v-model="appointmentScope" class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="me">我的计划</option>
                <option value="patient">指定患者</option>
              </select>
              <select
                v-if="appointmentScope === 'patient'"
                v-model="appointmentPatientId"
                class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer"
              >
                <option value="">选择患者</option>
                <option v-for="p in patients" :key="p.id" :value="String(p.id)">
                  {{ p.name || `患者${p.id}` }}
                </option>
              </select>
              <select v-model="appointmentStatus" class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="ALL">全部状态</option>
                <option value="PENDING">待确认</option>
                <option value="CONFIRMED">已确认</option>
                <option value="COMPLETED">已完成</option>
                <option value="CANCELLED">已取消</option>
              </select>
              <button class="px-4 py-2 rounded-xl bg-white border border-gray-100 text-xs font-black text-gray-500 hover:text-blue-600 transition-colors cursor-pointer" @click="loadAppointments">
                刷新
              </button>
            </div>
          </div>
          <div class="overflow-x-auto p-4">
            <table class="w-full text-left border-separate border-spacing-y-3">
              <thead>
                <tr class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
                  <th class="px-5 py-2">患者</th>
                  <th class="px-5 py-2">医生</th>
                  <th class="px-5 py-2 text-center">复诊时间</th>
                  <th class="px-5 py-2 text-center">状态</th>
                  <th class="px-5 py-2 text-center">排班ID</th>
                  <th class="px-5 py-2 text-right">操作</th>
                </tr>
              </thead>
              <tbody class="text-sm">
                <tr v-for="a in filteredAppointments" :key="a.id" class="group/row hover:bg-blue-50/30 transition-all duration-300 rounded-2xl">
                  <td class="px-5 py-4 first:rounded-l-2xl font-bold text-gray-800">
                    {{ patientName(a.patientId) }}
                  </td>
                  <td class="px-5 py-4 font-bold text-gray-600">
                    {{ doctorName(a.doctorId) }}
                  </td>
                  <td class="px-5 py-4 text-center font-bold text-gray-400 tabular-nums">
                    {{ formatDateTime(a.appointmentTime) }}
                  </td>
                  <td class="px-5 py-4 text-center">
                    <span class="px-3 py-1 rounded-lg text-[9px] font-black uppercase tracking-widest"
                      :class="statusPillClass(a.status)"
                    >
                      {{ appointmentStatusText(a.status) }}
                    </span>
                  </td>
                  <td class="px-5 py-4 text-center text-xs font-bold text-gray-400">
                    {{ a.scheduleId || '-' }}
                  </td>
                  <td class="px-5 py-4 last:rounded-r-2xl text-right">
                    <div class="flex items-center justify-end gap-2">
                      <button
                        v-if="a.status === 'PENDING'"
                        class="px-3 py-1.5 rounded-lg bg-blue-600 text-white text-[10px] font-black hover:bg-blue-700 transition-colors cursor-pointer"
                        @click="updateAppointmentStatus(a, 'CONFIRMED')"
                      >
                        确认
                      </button>
                      <button
                        v-if="a.status === 'CONFIRMED'"
                        class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-[10px] font-black hover:bg-emerald-700 transition-colors cursor-pointer"
                        @click="updateAppointmentStatus(a, 'COMPLETED')"
                      >
                        完成
                      </button>
                      <button
                        v-if="a.status !== 'CANCELLED' && a.status !== 'COMPLETED'"
                        class="px-3 py-1.5 rounded-lg bg-gray-100 text-gray-500 text-[10px] font-black hover:bg-gray-200 transition-colors cursor-pointer"
                        @click="updateAppointmentStatus(a, 'CANCELLED')"
                      >
                        取消
                      </button>
                      <button
                        class="p-2 rounded-lg text-gray-300 hover:text-red-500 hover:bg-red-50 transition-colors cursor-pointer"
                        @click="deleteAppointment(a.id)"
                      >
                        <Trash2 class="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
                <tr v-if="filteredAppointments.length === 0">
                  <td colspan="6" class="px-5 py-10 text-center text-sm font-bold text-gray-400">暂无复诊计划</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Followup List -->
        <div v-if="activeTab === 'followups'" class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
          <div class="p-6 border-b border-gray-50 bg-gray-50/30 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
            <div>
              <h3 class="text-lg font-extrabold text-gray-900">随访任务列表</h3>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Followups</p>
            </div>
            <div class="flex flex-col sm:flex-row sm:items-center gap-3">
              <select v-model="followupScope" class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="me">我的任务</option>
                <option value="patient">指定患者</option>
              </select>
              <select
                v-if="followupScope === 'patient'"
                v-model="followupPatientId"
                class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer"
              >
                <option value="">选择患者</option>
                <option v-for="p in patients" :key="p.id" :value="String(p.id)">
                  {{ p.name || `患者${p.id}` }}
                </option>
              </select>
              <select v-model="followupStatus" class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="ALL">全部状态</option>
                <option value="PENDING">待执行</option>
                <option value="COMPLETED">已完成</option>
              </select>
              <button class="px-4 py-2 rounded-xl bg-white border border-gray-100 text-xs font-black text-gray-500 hover:text-emerald-600 transition-colors cursor-pointer" @click="loadFollowups">
                刷新
              </button>
            </div>
          </div>
          <div v-if="feedbackTargetId" class="p-6 border-b border-gray-50 bg-white">
            <div class="flex flex-col md:flex-row md:items-center gap-3">
              <div class="flex-1">
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">随访反馈</label>
                <input
                  v-model="feedbackText"
                  type="text"
                  placeholder="填写随访反馈..."
                  class="mt-2 w-full px-4 py-2.5 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-emerald-50 focus:border-emerald-200 outline-none transition-all text-sm font-bold text-gray-700"
                />
              </div>
              <button
                class="px-5 py-3 rounded-2xl bg-emerald-600 text-white text-xs font-black shadow-lg shadow-emerald-100 hover:bg-emerald-700 transition-all active:scale-95 cursor-pointer"
                @click="confirmCompleteFollowup"
              >
                确认完成
              </button>
              <button
                class="px-4 py-3 rounded-2xl border border-gray-200 text-xs font-black text-gray-500 hover:bg-gray-50 transition-all cursor-pointer"
                @click="cancelCompleteFollowup"
              >
                取消
              </button>
            </div>
          </div>
          <div class="overflow-x-auto p-4">
            <table class="w-full text-left border-separate border-spacing-y-3">
              <thead>
                <tr class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
                  <th class="px-5 py-2">患者</th>
                  <th class="px-5 py-2">医生</th>
                  <th class="px-5 py-2 text-center">截止时间</th>
                  <th class="px-5 py-2">内容</th>
                  <th class="px-5 py-2 text-center">状态</th>
                  <th class="px-5 py-2 text-right">操作</th>
                </tr>
              </thead>
              <tbody class="text-sm">
                <tr v-for="f in filteredFollowups" :key="f.id" class="group/row hover:bg-emerald-50/30 transition-all duration-300 rounded-2xl">
                  <td class="px-5 py-4 first:rounded-l-2xl font-bold text-gray-800">
                    {{ patientName(f.patientId) }}
                  </td>
                  <td class="px-5 py-4 font-bold text-gray-600">
                    {{ doctorName(f.doctorId) }}
                  </td>
                  <td class="px-5 py-4 text-center font-bold text-gray-400 tabular-nums">
                    {{ formatDateTime(f.dueTime) }}
                  </td>
                  <td class="px-5 py-4 text-gray-500 font-medium">
                    {{ f.content || '-' }}
                  </td>
                  <td class="px-5 py-4 text-center">
                    <span class="px-3 py-1 rounded-lg text-[9px] font-black uppercase tracking-widest"
                      :class="followupStatusClass(f.status)"
                    >
                      {{ followupStatusText(f.status) }}
                    </span>
                  </td>
                  <td class="px-5 py-4 last:rounded-r-2xl text-right">
                    <div class="flex items-center justify-end gap-2">
                      <button
                        v-if="f.status !== 'COMPLETED'"
                        class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-[10px] font-black hover:bg-emerald-700 transition-colors cursor-pointer"
                        @click="openCompleteFollowup(f)"
                      >
                        完成
                      </button>
                      <button
                        class="p-2 rounded-lg text-gray-300 hover:text-blue-600 hover:bg-blue-50 transition-colors cursor-pointer"
                        @click="editFollowup(f)"
                      >
                        <SquarePen class="w-4 h-4" />
                      </button>
                      <button
                        class="p-2 rounded-lg text-gray-300 hover:text-red-500 hover:bg-red-50 transition-colors cursor-pointer"
                        @click="deleteFollowup(f.id)"
                      >
                        <Trash2 class="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
                <tr v-if="filteredFollowups.length === 0">
                  <td colspan="6" class="px-5 py-10 text-center text-sm font-bold text-gray-400">暂无随访任务</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Schedule List -->
        <div v-if="activeTab === 'schedules'" class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
          <div class="p-6 border-b border-gray-50 bg-gray-50/30 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
            <div>
              <h3 class="text-lg font-extrabold text-gray-900">出诊排班列表</h3>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Schedules</p>
            </div>
            <div class="flex flex-col sm:flex-row sm:items-center gap-3">
              <select v-model="scheduleScope" class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="me">我的排班</option>
                <option value="doctor">指定医生</option>
              </select>
              <select
                v-if="scheduleScope === 'doctor'"
                v-model="scheduleDoctorId"
                class="px-4 py-2 rounded-xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer"
              >
                <option value="">选择医生</option>
                <option v-for="d in doctors" :key="d.id" :value="String(d.id)">
                  {{ d.username || `医生${d.id}` }}
                </option>
              </select>
              <button class="px-4 py-2 rounded-xl bg-white border border-gray-100 text-xs font-black text-gray-500 hover:text-orange-600 transition-colors cursor-pointer" @click="loadSchedules">
                刷新
              </button>
            </div>
          </div>
          <div class="overflow-x-auto p-4">
            <table class="w-full text-left border-separate border-spacing-y-3">
              <thead>
                <tr class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
                  <th class="px-5 py-2">医生</th>
                  <th class="px-5 py-2 text-center">日期</th>
                  <th class="px-5 py-2 text-center">时间段</th>
                  <th class="px-5 py-2 text-center">号源</th>
                  <th class="px-5 py-2 text-right">操作</th>
                </tr>
              </thead>
              <tbody class="text-sm">
                <tr v-for="s in schedules" :key="s.id" class="group/row hover:bg-orange-50/30 transition-all duration-300 rounded-2xl">
                  <td class="px-5 py-4 first:rounded-l-2xl font-bold text-gray-800">
                    {{ doctorName(s.doctorId) }}
                  </td>
                  <td class="px-5 py-4 text-center font-bold text-gray-400 tabular-nums">
                    {{ formatDate(s.scheduleDate) }}
                  </td>
                  <td class="px-5 py-4 text-center font-bold text-gray-600">
                    {{ s.timeSlot || '-' }}
                  </td>
                  <td class="px-5 py-4 text-center">
                    <span class="px-3 py-1 rounded-lg text-[9px] font-black uppercase tracking-widest bg-orange-100 text-orange-600">
                      {{ s.availableSlots ?? '-' }}/{{ s.totalSlots ?? '-' }}
                    </span>
                  </td>
                  <td class="px-5 py-4 last:rounded-r-2xl text-right">
                    <div class="flex items-center justify-end gap-2">
                      <button
                        class="p-2 rounded-lg text-gray-300 hover:text-blue-600 hover:bg-blue-50 transition-colors cursor-pointer"
                        @click="editSchedule(s)"
                      >
                        <SquarePen class="w-4 h-4" />
                      </button>
                      <button
                        class="p-2 rounded-lg text-gray-300 hover:text-red-500 hover:bg-red-50 transition-colors cursor-pointer"
                        @click="deleteSchedule(s.id)"
                      >
                        <Trash2 class="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
                <tr v-if="schedules.length === 0">
                  <td colspan="5" class="px-5 py-10 text-center text-sm font-bold text-gray-400">暂无出诊排班</td>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../../stores/auth'
import { api } from '../../../api'
import {
  CalendarCheck,
  ClipboardList,
  Stethoscope,
  RefreshCw,
  Plus,
  CalendarDays,
  CalendarClock,
  SquarePen,
  Trash2,
} from 'lucide-vue-next'

const authStore = useAuthStore()

const activeTab = ref('appointments')
const doctors = ref([])
const patients = ref([])
const appointments = ref([])
const followups = ref([])
const schedules = ref([])

const appointmentForm = ref({
  patientId: '',
  doctorId: '',
  scheduleId: '',
  appointmentTime: '',
})

const followupForm = ref({
  patientId: '',
  doctorId: '',
  dueTime: '',
  content: '',
})

const scheduleForm = ref({
  doctorId: '',
  scheduleDate: '',
  timeSlot: '',
  totalSlots: '',
})

const appointmentScope = ref('me')
const appointmentPatientId = ref('')
const appointmentStatus = ref('ALL')

const followupScope = ref('me')
const followupPatientId = ref('')
const followupStatus = ref('ALL')

const scheduleScope = ref('me')
const scheduleDoctorId = ref('')

const followupEditingId = ref(null)
const scheduleEditingId = ref(null)
const scheduleEditingAvailableSlots = ref(null)

const feedbackTargetId = ref(null)
const feedbackText = ref('')
const defaultDoctorId = ref('')

const patientMap = computed(() => {
  const map = {}
  patients.value.forEach((p) => {
    map[p.id] = p.name || `患者${p.id}`
  })
  return map
})

const doctorMap = computed(() => {
  const map = {}
  doctors.value.forEach((d) => {
    map[d.id] = d.username || `医生${d.id}`
  })
  return map
})

const pendingAppointments = computed(() => (
  appointments.value.filter((a) => !['COMPLETED', 'CANCELLED'].includes((a.status || '').toUpperCase())).length
))

const pendingFollowups = computed(() => (
  followups.value.filter((f) => (f.status || '').toUpperCase() !== 'COMPLETED').length
))

const availableSlots = computed(() => (
  schedules.value.reduce((sum, s) => sum + (s.availableSlots || 0), 0)
))

const filteredAppointments = computed(() => {
  if (appointmentStatus.value === 'ALL') {
    return appointments.value
  }
  return appointments.value.filter((a) => (a.status || '').toUpperCase() === appointmentStatus.value)
})

const filteredFollowups = computed(() => {
  if (followupStatus.value === 'ALL') {
    return followups.value
  }
  return followups.value.filter((f) => (f.status || '').toUpperCase() === followupStatus.value)
})

const patientName = (id) => patientMap.value[id] || (id ? `患者${id}` : '-')
const doctorName = (id) => doctorMap.value[id] || (id ? `医生${id}` : '-')

const formatDateTime = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '-' : date.toLocaleString()
}

const formatDate = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '-' : date.toLocaleDateString()
}

const toDateTimeValue = (value) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const toDateValue = (value) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

const parseNumber = (value) => (value === '' || value === null || value === undefined ? null : Number(value))

const loadDoctors = async () => {
  try {
    const data = await api.listDoctors()
    doctors.value = data || []
  } catch (error) {
    ElMessage.error(error?.message || '加载医生失败')
  }
}

const loadPatients = async () => {
  try {
    const data = await api.listPatients({ page: 0, size: 200 })
    patients.value = data?.items || []
  } catch (error) {
    ElMessage.error(error?.message || '加载患者失败')
  }
}

const loadAppointments = async () => {
  try {
    let data = []
    if (appointmentScope.value === 'patient') {
      if (!appointmentPatientId.value) {
        appointments.value = []
        return
      }
      data = await api.listAppointmentsByPatient(parseNumber(appointmentPatientId.value))
    } else {
      data = await api.listMyAppointments()
    }
    appointments.value = data || []
  } catch (error) {
    ElMessage.error(error?.message || '加载复诊计划失败')
  }
}

const loadFollowups = async () => {
  try {
    let data = []
    if (followupScope.value === 'patient') {
      if (!followupPatientId.value) {
        followups.value = []
        return
      }
      data = await api.listFollowupsByPatient(parseNumber(followupPatientId.value))
    } else {
      data = await api.listMyFollowups()
    }
    followups.value = data || []
  } catch (error) {
    ElMessage.error(error?.message || '加载随访任务失败')
  }
}

const loadSchedules = async () => {
  try {
    let data = []
    if (scheduleScope.value === 'doctor') {
      if (!scheduleDoctorId.value) {
        schedules.value = []
        return
      }
      data = await api.listSchedulesByDoctor(parseNumber(scheduleDoctorId.value))
    } else {
      data = await api.listMySchedules()
    }
    schedules.value = data || []
  } catch (error) {
    ElMessage.error(error?.message || '加载排班失败')
  }
}

const refreshAll = async () => {
  await Promise.all([loadAppointments(), loadFollowups(), loadSchedules()])
}

const submitAppointment = async () => {
  const payload = {
    patientId: parseNumber(appointmentForm.value.patientId),
    doctorId: parseNumber(appointmentForm.value.doctorId),
    scheduleId: parseNumber(appointmentForm.value.scheduleId),
    appointmentTime: appointmentForm.value.appointmentTime
      ? new Date(appointmentForm.value.appointmentTime)
      : null,
  }
  if (!payload.patientId || !payload.doctorId) {
    ElMessage.warning('请选择患者与医生')
    return
  }
  if (!payload.appointmentTime && !payload.scheduleId) {
    ElMessage.warning('请选择复诊时间或填写排班ID')
    return
  }
  try {
    await api.createAppointment(payload)
    ElMessage.success('复诊计划已创建')
    appointmentForm.value = { patientId: '', doctorId: defaultDoctorId.value, scheduleId: '', appointmentTime: '' }
    loadAppointments()
  } catch (error) {
    ElMessage.error(error?.message || '创建复诊计划失败')
  }
}

const submitFollowup = async () => {
  const payload = {
    patientId: parseNumber(followupForm.value.patientId),
    doctorId: parseNumber(followupForm.value.doctorId),
    dueTime: followupForm.value.dueTime ? new Date(followupForm.value.dueTime) : null,
    content: followupForm.value.content?.trim(),
  }
  if (!payload.patientId || !payload.doctorId || !payload.dueTime || !payload.content) {
    ElMessage.warning('请完整填写随访信息')
    return
  }
  try {
    if (followupEditingId.value) {
      await api.updateFollowup(followupEditingId.value, payload)
      ElMessage.success('随访任务已更新')
    } else {
      await api.createFollowup(payload)
      ElMessage.success('随访任务已创建')
    }
    resetFollowupForm()
    loadFollowups()
  } catch (error) {
    ElMessage.error(error?.message || '保存随访任务失败')
  }
}

const submitSchedule = async () => {
  const payload = {
    doctorId: parseNumber(scheduleForm.value.doctorId),
    scheduleDate: scheduleForm.value.scheduleDate ? new Date(scheduleForm.value.scheduleDate) : null,
    timeSlot: scheduleForm.value.timeSlot?.trim(),
    totalSlots: parseNumber(scheduleForm.value.totalSlots),
  }
  if (!payload.doctorId || !payload.scheduleDate || !payload.timeSlot || !payload.totalSlots) {
    ElMessage.warning('请完整填写排班信息')
    return
  }
  try {
    if (scheduleEditingId.value) {
      if (scheduleEditingAvailableSlots.value !== null) {
        payload.availableSlots = scheduleEditingAvailableSlots.value
      }
      await api.updateSchedule(scheduleEditingId.value, payload)
      ElMessage.success('排班已更新')
    } else {
      await api.createSchedule(payload)
      ElMessage.success('排班已创建')
    }
    resetScheduleForm()
    loadSchedules()
  } catch (error) {
    ElMessage.error(error?.message || '保存排班失败')
  }
}

const updateAppointmentStatus = async (appointment, status) => {
  try {
    await api.updateAppointmentStatus(appointment.id, status)
    ElMessage.success('状态已更新')
    loadAppointments()
  } catch (error) {
    ElMessage.error(error?.message || '更新状态失败')
  }
}

const deleteAppointment = async (id) => {
  try {
    await api.deleteAppointment(id)
    ElMessage.success('复诊计划已删除')
    loadAppointments()
  } catch (error) {
    ElMessage.error(error?.message || '删除失败')
  }
}

const editFollowup = (task) => {
  followupEditingId.value = task.id
  followupForm.value = {
    patientId: task.patientId ? String(task.patientId) : '',
    doctorId: task.doctorId ? String(task.doctorId) : '',
    dueTime: toDateTimeValue(task.dueTime),
    content: task.content || '',
  }
  activeTab.value = 'followups'
}

const resetFollowupForm = () => {
  followupEditingId.value = null
  followupForm.value = { patientId: '', doctorId: defaultDoctorId.value, dueTime: '', content: '' }
}

const openCompleteFollowup = (task) => {
  feedbackTargetId.value = task.id
  feedbackText.value = ''
}

const confirmCompleteFollowup = async () => {
  if (!feedbackText.value.trim()) {
    ElMessage.warning('请填写随访反馈')
    return
  }
  try {
    await api.completeFollowup(feedbackTargetId.value, feedbackText.value.trim())
    ElMessage.success('随访任务已完成')
    feedbackTargetId.value = null
    feedbackText.value = ''
    loadFollowups()
  } catch (error) {
    ElMessage.error(error?.message || '完成随访失败')
  }
}

const cancelCompleteFollowup = () => {
  feedbackTargetId.value = null
  feedbackText.value = ''
}

const deleteFollowup = async (id) => {
  try {
    await api.deleteFollowup(id)
    ElMessage.success('随访任务已删除')
    loadFollowups()
  } catch (error) {
    ElMessage.error(error?.message || '删除随访失败')
  }
}

const editSchedule = (schedule) => {
  scheduleEditingId.value = schedule.id
  scheduleEditingAvailableSlots.value = schedule.availableSlots ?? null
  scheduleForm.value = {
    doctorId: schedule.doctorId ? String(schedule.doctorId) : '',
    scheduleDate: toDateValue(schedule.scheduleDate),
    timeSlot: schedule.timeSlot || '',
    totalSlots: schedule.totalSlots ? String(schedule.totalSlots) : '',
  }
  activeTab.value = 'schedules'
}

const resetScheduleForm = () => {
  scheduleEditingId.value = null
  scheduleEditingAvailableSlots.value = null
  scheduleForm.value = { doctorId: defaultDoctorId.value, scheduleDate: '', timeSlot: '', totalSlots: '' }
}

const deleteSchedule = async (id) => {
  try {
    await api.deleteSchedule(id)
    ElMessage.success('排班已删除')
    loadSchedules()
  } catch (error) {
    ElMessage.error(error?.message || '删除排班失败')
  }
}

const appointmentStatusText = (status) => {
  switch ((status || '').toUpperCase()) {
    case 'CONFIRMED':
      return '已确认'
    case 'COMPLETED':
      return '已完成'
    case 'CANCELLED':
      return '已取消'
    default:
      return '待确认'
  }
}

const statusPillClass = (status) => {
  switch ((status || '').toUpperCase()) {
    case 'CONFIRMED':
      return 'bg-blue-100 text-blue-600'
    case 'COMPLETED':
      return 'bg-emerald-100 text-emerald-600'
    case 'CANCELLED':
      return 'bg-gray-100 text-gray-500'
    default:
      return 'bg-orange-100 text-orange-600'
  }
}

const followupStatusText = (status) => (
  (status || '').toUpperCase() === 'COMPLETED' ? '已完成' : '待执行'
)

const followupStatusClass = (status) => (
  (status || '').toUpperCase() === 'COMPLETED' ? 'bg-emerald-100 text-emerald-600' : 'bg-orange-100 text-orange-600'
)

onMounted(async () => {
  await Promise.all([loadDoctors(), loadPatients()])
  defaultDoctorId.value = authStore.user?.id ? String(authStore.user.id) : ''
  appointmentForm.value.doctorId = defaultDoctorId.value
  followupForm.value.doctorId = defaultDoctorId.value
  scheduleForm.value.doctorId = defaultDoctorId.value
  scheduleDoctorId.value = defaultDoctorId.value
  refreshAll()
})
</script>
