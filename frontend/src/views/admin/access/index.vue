<template>
  <div class="space-y-8 max-w-7xl mx-auto pb-12">
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-6">
      <div>
        <h3 class="text-3xl font-extrabold text-gray-900 tracking-tight">系统权限管理</h3>
        <p class="text-sm font-bold text-gray-400 mt-2 uppercase tracking-widest">管理员 · 医护 · 患者角色与状态控制</p>
      </div>
      <button
        class="px-5 py-3 rounded-2xl bg-blue-600 text-white text-xs font-black shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95 cursor-pointer"
        @click="fetchUsers"
      >
        <RefreshCw class="w-4 h-4 inline-block mr-2" />
        刷新账号列表
      </button>
    </div>

    <div v-if="!isAdmin" class="bg-white p-8 rounded-3xl border border-gray-100 shadow-sm">
      <div class="flex items-center gap-4">
        <div class="p-3 bg-red-50 text-red-600 rounded-2xl">
          <ShieldAlert class="w-6 h-6" />
        </div>
        <div>
          <h3 class="text-lg font-extrabold text-gray-900">权限不足</h3>
          <p class="text-sm font-bold text-gray-400 mt-1">仅管理员可查看与管理系统权限设置。</p>
        </div>
      </div>
    </div>

    <template v-else>
      <!-- Summary -->
      <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
        <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">账户总数</p>
              <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ summary.total }}</p>
            </div>
            <div class="p-4 rounded-2xl bg-blue-50 text-blue-600">
              <Users class="w-7 h-7" />
            </div>
          </div>
        </div>
        <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">管理员</p>
              <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ summary.admin }}</p>
            </div>
            <div class="p-4 rounded-2xl bg-emerald-50 text-emerald-600">
              <ShieldCheck class="w-7 h-7" />
            </div>
          </div>
        </div>
        <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">医护账号</p>
              <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ summary.medical }}</p>
            </div>
            <div class="p-4 rounded-2xl bg-orange-50 text-orange-600">
              <Stethoscope class="w-7 h-7" />
            </div>
          </div>
        </div>
        <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest">停用账号</p>
              <p class="text-3xl font-extrabold text-gray-900 mt-2">{{ summary.disabled }}</p>
            </div>
            <div class="p-4 rounded-2xl bg-gray-100 text-gray-500">
              <UserX class="w-7 h-7" />
            </div>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-5 gap-8">
        <!-- Create User -->
        <div class="lg:col-span-2 space-y-6">
          <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h3 class="text-lg font-extrabold text-gray-900">创建账号</h3>
                <p class="text-[10px] font-black text-gray-400 uppercase tracking-widest mt-1">Role Provision</p>
              </div>
              <div class="p-2 bg-blue-50 text-blue-600 rounded-xl">
                <UserPlus class="w-5 h-5" />
              </div>
            </div>
            <div class="space-y-4">
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">用户名</label>
                <input
                  v-model="createForm.username"
                  type="text"
                  placeholder="请输入账号名"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
                />
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">密码</label>
                <input
                  v-model="createForm.password"
                  type="password"
                  placeholder="设置初始密码"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
                />
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">角色</label>
                <select v-model="createForm.role" class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700 cursor-pointer">
                  <option value="ADMIN">管理员</option>
                  <option value="DOCTOR">医生</option>
                  <option value="NURSE">护士</option>
                  <option value="PATIENT">患者</option>
                </select>
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">联系方式</label>
                <input
                  v-model="createForm.phone"
                  type="text"
                  placeholder="手机号或联系方式"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
                />
              </div>
              <div>
                <label class="text-[10px] font-black text-gray-400 uppercase tracking-widest">邮箱</label>
                <input
                  v-model="createForm.email"
                  type="email"
                  placeholder="邮箱地址"
                  class="mt-2 w-full px-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
                />
              </div>
            </div>
            <button
              class="mt-6 w-full px-5 py-3 rounded-2xl bg-blue-600 text-white text-xs font-black shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all active:scale-95 cursor-pointer"
              @click="createUser"
            >
              <Plus class="w-4 h-4 inline-block mr-2" />
              创建账号
            </button>
          </div>

          <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm">
            <h4 class="text-sm font-extrabold text-gray-900 mb-3">权限说明</h4>
            <div class="space-y-3 text-xs font-bold text-gray-500">
              <div class="flex items-center gap-2">
                <span class="px-2 py-1 rounded-lg bg-blue-50 text-blue-600 text-[10px] font-black">ADMIN</span>
                全量账号与数据权限
              </div>
              <div class="flex items-center gap-2">
                <span class="px-2 py-1 rounded-lg bg-emerald-50 text-emerald-600 text-[10px] font-black">DOCTOR</span>
                诊疗事务、患者档案、预警处理
              </div>
              <div class="flex items-center gap-2">
                <span class="px-2 py-1 rounded-lg bg-orange-50 text-orange-600 text-[10px] font-black">NURSE</span>
                随访执行与患者管理
              </div>
              <div class="flex items-center gap-2">
                <span class="px-2 py-1 rounded-lg bg-gray-100 text-gray-600 text-[10px] font-black">PATIENT</span>
                个人数据与健康管理
              </div>
            </div>
          </div>
        </div>

        <!-- User List -->
        <div class="lg:col-span-3 space-y-6">
          <div class="bg-white p-6 rounded-3xl border border-gray-100 shadow-sm flex flex-col lg:flex-row lg:items-center gap-4">
            <div class="relative flex-1 w-full">
              <Search class="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4" />
              <input
                v-model="searchKey"
                type="text"
                placeholder="搜索用户名、邮箱或手机号"
                class="w-full pl-10 pr-4 py-3 border border-gray-50 rounded-2xl bg-gray-50/50 focus:ring-4 focus:ring-blue-50 focus:border-blue-200 outline-none transition-all text-sm font-bold text-gray-700"
              />
            </div>
            <div class="flex flex-col sm:flex-row sm:items-center gap-3 w-full lg:w-auto">
              <select v-model="roleFilter" class="px-4 py-3 rounded-2xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="ALL">全部角色</option>
                <option value="ADMIN">管理员</option>
                <option value="DOCTOR">医生</option>
                <option value="NURSE">护士</option>
                <option value="PATIENT">患者</option>
              </select>
              <select v-model="statusFilter" class="px-4 py-3 rounded-2xl border border-gray-100 bg-white text-xs font-bold text-gray-600 cursor-pointer">
                <option value="ALL">全部状态</option>
                <option value="ACTIVE">启用</option>
                <option value="DISABLED">停用</option>
              </select>
            </div>
          </div>

          <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
            <div class="overflow-x-auto p-4">
              <table class="w-full text-left border-separate border-spacing-y-3">
                <thead>
                  <tr class="text-[10px] font-black text-gray-400 uppercase tracking-widest">
                    <th class="px-5 py-2">账号</th>
                    <th class="px-5 py-2">角色</th>
                    <th class="px-5 py-2">联系方式</th>
                    <th class="px-5 py-2 text-center">状态</th>
                    <th class="px-5 py-2 text-right">操作</th>
                  </tr>
                </thead>
                <tbody class="text-sm">
                  <tr v-for="u in filteredUsers" :key="u.id" class="group/row hover:bg-blue-50/30 transition-all duration-300 rounded-2xl">
                    <td class="px-5 py-4 first:rounded-l-2xl">
                      <div class="flex items-center gap-3">
                        <div class="w-9 h-9 rounded-2xl bg-gray-100 flex items-center justify-center text-blue-600 font-extrabold text-xs">
                          {{ u.username?.[0] || '?' }}
                        </div>
                        <div>
                          <p class="font-bold text-gray-900">{{ u.username }}</p>
                          <p class="text-[10px] font-black text-gray-400 uppercase">ID: {{ u.id }}</p>
                        </div>
                      </div>
                    </td>
                    <td class="px-5 py-4">
                      <span class="px-3 py-1 rounded-lg text-[9px] font-black uppercase tracking-widest" :class="roleClass(u.role)">
                        {{ roleLabel(u.role) }}
                      </span>
                    </td>
                    <td class="px-5 py-4 text-xs font-bold text-gray-500">
                      <div>{{ u.phone || '-' }}</div>
                      <div class="text-[10px] text-gray-400">{{ u.email || '-' }}</div>
                    </td>
                    <td class="px-5 py-4 text-center">
                      <span class="px-3 py-1 rounded-lg text-[9px] font-black uppercase tracking-widest" :class="statusClass(u.status)">
                        {{ u.status === 1 ? '启用' : '停用' }}
                      </span>
                    </td>
                    <td class="px-5 py-4 last:rounded-r-2xl text-right">
                      <div class="flex items-center justify-end gap-2">
                        <button
                          class="px-3 py-1.5 rounded-lg text-[10px] font-black transition-colors cursor-pointer"
                          :class="u.status === 1 ? 'bg-gray-100 text-gray-500 hover:bg-gray-200' : 'bg-emerald-600 text-white hover:bg-emerald-700'"
                          @click="toggleStatus(u)"
                        >
                          {{ u.status === 1 ? '停用' : '启用' }}
                        </button>
                        <button
                          class="px-3 py-1.5 rounded-lg bg-blue-50 text-blue-600 text-[10px] font-black hover:bg-blue-600 hover:text-white transition-colors cursor-pointer"
                          @click="resetPassword(u)"
                        >
                          重置密码
                        </button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="filteredUsers.length === 0">
                    <td colspan="5" class="px-5 py-10 text-center text-sm font-bold text-gray-400">暂无账号数据</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../../api'
import { useAuthStore } from '../../../stores/auth'
import {
  ShieldCheck,
  ShieldAlert,
  Users,
  UserPlus,
  UserX,
  Stethoscope,
  Search,
  RefreshCw,
  Plus,
} from 'lucide-vue-next'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.user?.role === 'ADMIN')

const users = ref([])
const searchKey = ref('')
const roleFilter = ref('ALL')
const statusFilter = ref('ALL')

const createForm = ref({
  username: '',
  password: '',
  role: 'DOCTOR',
  phone: '',
  email: '',
})

const summary = computed(() => {
  const total = users.value.length
  const admin = users.value.filter((u) => u.role === 'ADMIN').length
  const medical = users.value.filter((u) => ['DOCTOR', 'NURSE'].includes(u.role)).length
  const disabled = users.value.filter((u) => u.status !== 1).length
  return { total, admin, medical, disabled }
})

const filteredUsers = computed(() => {
  return users.value.filter((u) => {
    const keyword = searchKey.value.trim()
    if (keyword) {
      const target = `${u.username || ''}${u.email || ''}${u.phone || ''}`
      if (!target.includes(keyword)) {
        return false
      }
    }
    if (roleFilter.value !== 'ALL' && u.role !== roleFilter.value) {
      return false
    }
    if (statusFilter.value === 'ACTIVE' && u.status !== 1) {
      return false
    }
    if (statusFilter.value === 'DISABLED' && u.status === 1) {
      return false
    }
    return true
  })
})

const fetchUsers = async () => {
  if (!isAdmin.value) {
    return
  }
  try {
    const data = await api.listUsers()
    users.value = (data || []).map((u) => ({
      ...u,
      role: u.role ? u.role.toUpperCase() : 'PATIENT',
    }))
  } catch (error) {
    ElMessage.error(error?.message || '加载账号失败')
  }
}

const createUser = async () => {
  if (!createForm.value.username || !createForm.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  try {
    await api.createUser({
      username: createForm.value.username,
      password: createForm.value.password,
      role: createForm.value.role,
      phone: createForm.value.phone || undefined,
      email: createForm.value.email || undefined,
    })
    ElMessage.success('账号已创建')
    createForm.value = { username: '', password: '', role: 'DOCTOR', phone: '', email: '' }
    fetchUsers()
  } catch (error) {
    ElMessage.error(error?.message || '创建账号失败')
  }
}

const toggleStatus = async (user) => {
  const nextStatus = user.status === 1 ? 0 : 1
  try {
    await api.updateUserStatus(user.id, nextStatus)
    ElMessage.success('状态已更新')
    fetchUsers()
  } catch (error) {
    ElMessage.error(error?.message || '更新状态失败')
  }
}

const resetPassword = async (user) => {
  try {
    const { value } = await ElMessageBox.prompt(`为 ${user.username} 设置新密码`, '重置密码', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputType: 'password',
      inputPlaceholder: '请输入新密码',
    })
    if (!value) {
      return
    }
    await api.resetUserPassword(user.id, value)
    ElMessage.success('密码已重置')
  } catch (error) {
    if (error !== 'cancel' && error !== 'close' && error?.message) {
      ElMessage.error(error.message || '重置失败')
    }
  }
}

const roleLabel = (role) => {
  switch ((role || '').toUpperCase()) {
    case 'ADMIN':
      return '管理员'
    case 'DOCTOR':
      return '医生'
    case 'NURSE':
      return '护士'
    default:
      return '患者'
  }
}

const roleClass = (role) => {
  switch ((role || '').toUpperCase()) {
    case 'ADMIN':
      return 'bg-blue-600 text-white'
    case 'DOCTOR':
      return 'bg-emerald-100 text-emerald-600'
    case 'NURSE':
      return 'bg-orange-100 text-orange-600'
    default:
      return 'bg-gray-100 text-gray-600'
  }
}

const statusClass = (status) => (
  status === 1 ? 'bg-emerald-100 text-emerald-600' : 'bg-gray-100 text-gray-500'
)

onMounted(fetchUsers)
</script>
