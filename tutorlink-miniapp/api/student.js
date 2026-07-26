/**
 * 学生端接口
 */
import { get, post } from '@/utils/request.js'

export function fetchStudentHome() {
  return get('/mini/student/home')
}

export function fetchStudentTeachers(keyword) {
  return get('/mini/student/teachers', keyword ? { keyword } : {})
}

export function fetchStudentTeacherDetail(id) {
  return get('/mini/student/teachers/' + id)
}

export function fetchStudentCourseDetail(id) {
  return get('/mini/student/courses/' + id)
}

export function fetchMyCourses(status) {
  return get('/mini/student/courses', status && status !== '全部' ? { status } : {})
}

export function fetchLessonSpace(lessonNo) {
  return get('/mini/student/lesson-space', lessonNo ? { lessonNo } : {})
}

export function rateLessonSpace(lessonNo, data) {
  return post('/mini/student/lesson-space/' + lessonNo + '/rate', data)
}

export function fetchHomework(lessonNo) {
  return get('/mini/student/homework', lessonNo ? { lessonNo } : {})
}

export function submitHomework(id, attachments) {
  return post('/mini/student/homework/' + id + '/submit', { attachments })
}

export function fetchMistakes(subject) {
  return get('/mini/student/mistakes', subject && subject !== '全部' ? { subject } : {})
}

export function fetchStudyCenter() {
  return get('/mini/student/study-center')
}

export function fetchStudentMessages() {
  return get('/mini/student/messages')
}

export function fetchStudentProfile() {
  return get('/mini/student/profile')
}
