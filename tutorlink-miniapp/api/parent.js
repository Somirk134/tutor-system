/**
 * 家长端接口
 */
import { get, post, request } from '@/utils/request.js'

export function fetchParentHome() {
  return get('/mini/parent/home')
}

export function fetchTeachers(keyword) {
  return get('/mini/parent/teachers', keyword ? { keyword } : {})
}

export function fetchTeacherDetail(id) {
  return get('/mini/parent/teachers/' + id)
}

export function fetchCourseDetail(id) {
  return get('/mini/parent/courses/' + id)
}

export function createOrder(data) {
  return post('/mini/parent/orders', data)
}

export function payOrder(orderId) {
  return post('/mini/parent/orders/' + orderId + '/pay')
}

export function confirmPayOrder(orderId) {
  return post('/mini/parent/orders/' + orderId + '/pay-confirm')
}

export function fetchOrders(status) {
  return get('/mini/parent/orders', status && status !== '全部' ? { status } : {})
}

export function fetchSchedule() {
  return get('/mini/parent/schedule')
}

export function fetchLessonMonitor(lessonNo) {
  return get('/mini/parent/lesson-monitor', lessonNo ? { lessonNo } : {})
}

export function rateLesson(lessonNo, data) {
  return post('/mini/parent/lesson-monitor/' + lessonNo + '/rate', data)
}

export function fetchStudyReport() {
  return get('/mini/parent/study-report')
}

export function fetchFavorites() {
  return get('/mini/parent/favorites')
}

export function addFavorite(teacherId) {
  return post('/mini/parent/favorites', { teacherId })
}

export function removeFavorite(teacherId) {
  return request({ url: '/mini/parent/favorites/' + teacherId, method: 'DELETE' })
}

export function fetchParentMessages() {
  return get('/mini/parent/messages')
}

// 标记消息已读：传 id 单条，不传全部已读
export function readParentMessages(id) {
  return post('/mini/parent/messages/read', id ? { id } : {})
}

export function fetchParentProfile() {
  return get('/mini/parent/profile')
}
