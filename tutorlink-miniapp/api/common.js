/**
 * 通用接口 /mini/common/*
 */
import { get, post } from '@/utils/request.js'

export function submitTeacherApply(data) {
  return post('/mini/common/teacher-apply', data)
}

export function fetchTeacherApplyProgress() {
  return get('/mini/common/teacher-apply/progress')
}
