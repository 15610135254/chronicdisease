import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            redirect: '/login'
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('../views/auth/Login.vue')
        },
        // Admin Routes
        {
            path: '/admin',
            component: () => import('../layout/AdminLayout.vue'),
            children: [
                {
                    path: '',
                    redirect: '/admin/access'
                },
                {
                    path: 'access',
                    component: () => import('../views/admin/access/index.vue'),
                    meta: { title: '系统权限' }
                },
                {
                    path: 'patient',
                    component: () => import('../views/admin/patient/index.vue'),
                    meta: { title: '患者管理' }
                },
                {
                    path: 'medical-record',
                    component: () => import('../views/admin/medical-record/index.vue'),
                    meta: { title: '电子病历' }
                },
                {
                    path: 'warning',
                    component: () => import('../views/admin/warning/index.vue'),
                    meta: { title: '预警中心' }
                },
                {
                    path: 'schedule',
                    component: () => import('../views/admin/schedule/index.vue'),
                    meta: { title: '诊疗事务' }
                },
                {
                    path: 'dashboard',
                    component: () => import('../views/admin/dashboard/index.vue'),
                    meta: { title: '数据统计' }
                }
            ]
        },
        // User Routes
        {
            path: '/user',
            component: () => import('../layout/UserLayout.vue'),
            children: [
                {
                    path: '',
                    redirect: '/user/home'
                },
                {
                    path: 'home',
                    component: () => import('../views/user/home/index.vue'),
                    meta: { title: '首页' }
                },
                {
                    path: 'data',
                    component: () => import('../views/user/data/index.vue'),
                    meta: { title: '健康数据' }
                },
                {
                    path: 'alerts',
                    component: () => import('../views/user/alerts/index.vue'),
                    meta: { title: '消息中心' }
                },
                {
                    path: 'appointment',
                    component: () => import('../views/user/appointment/index.vue'),
                    meta: { title: '预约挂号' }
                },
                {
                    path: 'profile',
                    component: () => import('../views/user/profile/index.vue'),
                    meta: { title: '个人中心' }
                }
            ]
        }
    ]
})

const getStoredUser = () => {
  try {
    const raw = localStorage.getItem('user')
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

router.beforeEach((to) => {
  if (to.path === '/login') {
    const token = localStorage.getItem('token')
    const user = getStoredUser()
    if (token && user?.role) {
      if (user.role === 'PATIENT') {
        return '/user/home'
      }
      if (user.role === 'ADMIN') {
        return '/admin/access'
      }
      return '/admin/schedule'
    }
    return true
  }
  const token = localStorage.getItem('token')
  if (!token) {
    return '/login'
  }
  const user = getStoredUser()
  const role = user?.role ? user.role.toUpperCase() : ''
  if (to.path.startsWith('/admin') && !['ADMIN', 'DOCTOR', 'NURSE'].includes(role)) {
    return '/login'
  }
  if (to.path.startsWith('/admin/access') && role !== 'ADMIN') {
    return '/admin/schedule'
  }
  if (to.path.startsWith('/user') && role !== 'PATIENT') {
    return '/login'
  }
  return true
})

export default router
