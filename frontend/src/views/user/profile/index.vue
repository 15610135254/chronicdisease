<template>
  <div class="max-w-2xl mx-auto pb-12 space-y-8">
     <!-- Profile Hero Card -->
     <div class="bg-white p-10 rounded-[3rem] border border-gray-100 shadow-sm relative overflow-hidden group">
        <div class="absolute -top-24 -right-24 w-80 h-80 bg-blue-50/50 rounded-full blur-3xl group-hover:scale-125 transition-transform duration-[2s]"></div>
        <div class="flex flex-col items-center gap-6 relative z-10">
            <div class="relative">
                <div class="w-28 h-28 rounded-[2rem] bg-gradient-to-br from-blue-600 to-indigo-700 p-1 shadow-2xl shadow-blue-200">
                    <div class="w-full h-full rounded-[1.75rem] bg-white flex items-center justify-center">
                         <User class="w-12 h-12 text-blue-600" />
                    </div>
                </div>
            </div>
            <h1 class="text-3xl font-black text-gray-900 tracking-tight">{{ user?.username || '用户' }}</h1>
        </div>
     </div>

     <!-- Profile Form -->
     <div class="bg-white p-8 rounded-[2.5rem] border border-gray-100 shadow-sm">
        <h4 class="text-[10px] font-black text-gray-400 uppercase tracking-[0.3em] mb-8 ml-2">个人信息</h4>
        <div class="space-y-6">
            <div class="space-y-2">
                <label class="text-xs font-black text-gray-500 uppercase tracking-widest ml-2">昵称</label>
                <input v-model="form.username" type="text" disabled
                    class="w-full p-4 bg-gray-50 rounded-2xl border border-gray-100 font-bold text-gray-800 outline-none" />
            </div>
            <div class="space-y-2">
                <label class="text-xs font-black text-gray-500 uppercase tracking-widest ml-2">邮箱</label>
                <input v-model="form.email" type="email" placeholder="请输入邮箱"
                    class="w-full p-4 bg-gray-50 rounded-2xl border border-gray-100 font-bold text-gray-800 outline-none focus:border-blue-500 focus:bg-white transition-all" />
            </div>
            <div class="space-y-2">
                <label class="text-xs font-black text-gray-500 uppercase tracking-widest ml-2">电话</label>
                <input v-model="form.phone" type="tel" placeholder="请输入电话"
                    class="w-full p-4 bg-gray-50 rounded-2xl border border-gray-100 font-bold text-gray-800 outline-none focus:border-blue-500 focus:bg-white transition-all" />
            </div>
            <button @click="saveProfile" 
                class="w-full py-4 bg-blue-600 text-white rounded-2xl font-black text-sm hover:bg-blue-700 transition-all shadow-lg shadow-blue-100 active:scale-[0.98]">
                保存修改
            </button>
        </div>
     </div>

     <!-- Change Password -->
     <div class="bg-white p-8 rounded-[2.5rem] border border-gray-100 shadow-sm">
        <h4 class="text-[10px] font-black text-gray-400 uppercase tracking-[0.3em] mb-8 ml-2">修改密码</h4>
        <div class="space-y-6">
            <div class="space-y-2">
                <label class="text-xs font-black text-gray-500 uppercase tracking-widest ml-2">旧密码</label>
                <input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码"
                    class="w-full p-4 bg-gray-50 rounded-2xl border border-gray-100 font-bold text-gray-800 outline-none focus:border-blue-500 focus:bg-white transition-all" />
            </div>
            <div class="space-y-2">
                <label class="text-xs font-black text-gray-500 uppercase tracking-widest ml-2">新密码</label>
                <input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码"
                    class="w-full p-4 bg-gray-50 rounded-2xl border border-gray-100 font-bold text-gray-800 outline-none focus:border-blue-500 focus:bg-white transition-all" />
            </div>
            <div class="space-y-2">
                <label class="text-xs font-black text-gray-500 uppercase tracking-widest ml-2">确认新密码</label>
                <input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码"
                    class="w-full p-4 bg-gray-50 rounded-2xl border border-gray-100 font-bold text-gray-800 outline-none focus:border-blue-500 focus:bg-white transition-all" />
            </div>
            <button @click="changePassword" 
                class="w-full py-4 bg-orange-500 text-white rounded-2xl font-black text-sm hover:bg-orange-600 transition-all shadow-lg shadow-orange-100 active:scale-[0.98]">
                修改密码
            </button>
        </div>
     </div>

     <!-- Logout -->
     <button @click="logout" 
        class="w-full py-4 bg-red-50 text-red-600 rounded-2xl font-black text-sm hover:bg-red-600 hover:text-white transition-all active:scale-[0.98]">
        退出登录
     </button>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../../api'
import { useAuthStore } from '../../../stores/auth'
import { User } from 'lucide-vue-next'

const authStore = useAuthStore()
const user = ref(null)
const form = reactive({
  username: '',
  email: '',
  phone: '',
})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const loadProfile = async () => {
  try {
    user.value = await api.getMe()
    form.username = user.value.username || ''
    form.email = user.value.email || ''
    form.phone = user.value.phone || ''
  } catch (error) {
    ElMessage.error(error?.message || '加载资料失败')
  }
}

const saveProfile = async () => {
  try {
    await api.updateMe({ email: form.email, phone: form.phone })
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error(error?.message || '保存失败')
  }
}

const changePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.error('请输入旧密码和新密码')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }
  try {
    await api.updatePassword({ oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    ElMessage.error(error?.message || '密码修改失败')
  }
}

const logout = () => {
  authStore.logout()
  window.location.href = '/login'
}

onMounted(loadProfile)
</script>
