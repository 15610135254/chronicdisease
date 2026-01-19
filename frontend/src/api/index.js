import http from './http'

const unwrap = async (responsePromise) => {
  const response = await responsePromise
  const payload = response?.data
  if (!payload || payload.code !== 200) {
    const message = payload?.message || '请求失败'
    throw new Error(message)
  }
  return payload.data
}

export const api = {
  login: (data) => unwrap(http.post('/auth/login', data)),
  register: (data) => unwrap(http.post('/auth/register', data)),
  createUser: (data) => unwrap(http.post('/auth/register', data)),
  getMe: () => unwrap(http.get('/users/me')),
  updateMe: (data) => unwrap(http.put('/users/me', data)),
  updatePassword: (params) => unwrap(http.put('/users/me/password', null, { params })),
  listDoctors: () => unwrap(http.get('/users/doctors')),
  listUsers: () => unwrap(http.get('/users')),
  updateUserStatus: (id, status) => unwrap(http.put(`/users/${id}/status`, null, { params: { status } })),
  resetUserPassword: (id, newPassword) =>
    unwrap(http.put(`/users/${id}/reset-password`, null, { params: { newPassword } })),

  listPatients: (params) => unwrap(http.get('/patients', { params })),
  getMyPatient: () => unwrap(http.get('/patients/me')),
  getPatientById: (id) => unwrap(http.get(`/patients/${id}`)),
  createPatient: (data) => unwrap(http.post('/patients', data)),
  updatePatient: (id, data) => unwrap(http.put(`/patients/${id}`, data)),
  deletePatient: (id) => unwrap(http.delete(`/patients/${id}`)),
  assignDoctor: (patientId, doctorId) =>
    unwrap(http.post(`/patients/${patientId}/assign-doctor/${doctorId}`)),

  getIndicatorsByPatient: (id) => unwrap(http.get(`/health-indicators/patient/${id}`)),
  getIndicatorsByRange: (id, params) =>
    unwrap(http.get(`/health-indicators/patient/${id}/range`, { params })),
  addIndicator: (patientId, data) =>
    unwrap(http.post(`/health-indicators/patient/${patientId}`, data)),

  listAlertsByPatient: (patientId) => unwrap(http.get(`/alerts/patient/${patientId}`)),
  listUnreadAlertsByPatient: (patientId) => unwrap(http.get(`/alerts/unread/patient/${patientId}`)),
  listAllAlerts: () => unwrap(http.get('/alerts')),
  handleAlert: (id, handler) => unwrap(http.put(`/alerts/${id}/handle`, null, { params: { handler } })),
  closeAlert: (id, handler, result) =>
    unwrap(http.put(`/alerts/${id}/close`, null, { params: { handler, result } })),

  listMedicalRecords: (patientId) => unwrap(http.get(`/medical-records/patient/${patientId}`)),
  createMedicalRecord: (data) => unwrap(http.post('/medical-records', data)),
  updateMedicalRecord: (id, data) => unwrap(http.put(`/medical-records/${id}`, data)),
  deleteMedicalRecord: (id) => unwrap(http.delete(`/medical-records/${id}`)),

  listFollowupsByPatient: (patientId) => unwrap(http.get(`/followups/patient/${patientId}`)),
  listMyFollowups: () => unwrap(http.get('/followups/me')),
  createFollowup: (data) => unwrap(http.post('/followups', data)),
  updateFollowup: (id, data) => unwrap(http.put(`/followups/${id}`, data)),
  completeFollowup: (id, feedback) =>
    unwrap(http.put(`/followups/${id}/complete`, null, { params: { feedback } })),
  deleteFollowup: (id) => unwrap(http.delete(`/followups/${id}`)),

  listSchedulesByDoctor: (doctorId) => unwrap(http.get(`/schedules/doctor/${doctorId}`)),
  listMySchedules: () => unwrap(http.get('/schedules/me')),
  createSchedule: (data) => unwrap(http.post('/schedules', data)),
  updateSchedule: (id, data) => unwrap(http.put(`/schedules/${id}`, data)),
  deleteSchedule: (id) => unwrap(http.delete(`/schedules/${id}`)),

  listAppointmentsByPatient: (patientId) => unwrap(http.get(`/appointments/patient/${patientId}`)),
  listMyAppointments: () => unwrap(http.get('/appointments/me')),
  createAppointment: (data) => unwrap(http.post('/appointments', data)),
  updateAppointmentStatus: (id, status) =>
    unwrap(http.put(`/appointments/${id}/status`, null, { params: { status } })),
  deleteAppointment: (id) => unwrap(http.delete(`/appointments/${id}`)),

  getAlertStats: (params) => unwrap(http.get('/stats/alerts', { params })),
  getIndicatorStats: (patientId, params) =>
    unwrap(http.get(`/stats/indicators/patient/${patientId}`, { params })),
}
