/**
 * 教师端接口
 */
import { get, post } from '@/utils/request.js'

export function fetchTeacherHome() {
  return get('/mini/teacher/home')
}

export function fetchTeacherCourses(status) {
  return get('/mini/teacher/courses', status && status !== '全部' ? { status } : {})
}

export function publishTeacherCourse(data) {
  return post('/mini/teacher/courses', data)
}

export function changeTeacherCourseStatus(id, action) {
  return post('/mini/teacher/courses/' + id + '/status', { action })
}

export function fetchTeacherCourseData() {
  return get('/mini/teacher/course-data')
}

export function fetchTeacherOrders(status) {
  return get('/mini/teacher/orders', status && status !== '全部' ? { status } : {})
}

export function confirmTeacherOrder(id) {
  return post('/mini/teacher/orders/' + id + '/confirm')
}

export function rejectTeacherOrder(id) {
  return post('/mini/teacher/orders/' + id + '/reject')
}

export function fetchTeacherSchedule() {
  return get('/mini/teacher/schedule')
}

export function fetchLessonPrepare(lessonNo) {
  return get('/mini/teacher/lesson-prepare', lessonNo ? { lessonNo } : {})
}

export function fetchLessonRecordInfo(lessonNo) {
  return get('/mini/teacher/lesson-record', lessonNo ? { lessonNo } : {})
}

export function submitLessonRecord(data) {
  return post('/mini/teacher/lesson-record', data)
}

export function fetchTeacherStudents(status) {
  return get('/mini/teacher/students', status && status !== '全部学生' ? { status } : {})
}

export function fetchTeacherHomeworks(status) {
  return get('/mini/teacher/homeworks', status && status !== '全部' ? { status } : {})
}

export function reviewTeacherHomework(id, remark) {
  return post('/mini/teacher/homeworks/' + id + '/review', { remark })
}

export function fetchTeacherIncome() {
  return get('/mini/teacher/income')
}

export function fetchTeacherReviews() {
  return get('/mini/teacher/reviews')
}

export function replyTeacherReview(id, reply) {
  return post('/mini/teacher/reviews/' + id + '/reply', { reply })
}

export function fetchTeacherMessages() {
  return get('/mini/teacher/messages')
}

// 标记消息已读：传 id 单条，不传全部已读
export function readTeacherMessages(id) {
  return post('/mini/teacher/messages/read', id ? { id } : {})
}

export function fetchTeacherProfile() {
  return get('/mini/teacher/profile')
}
