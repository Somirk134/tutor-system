/**
 * 认证与身份接口 /mini/auth/*
 */
import { get, post } from '@/utils/request.js'

export function wxLogin(code) {
  return post('/mini/auth/wx-login', { code })
}

export function fetchIdentities() {
  return get('/mini/auth/identities')
}

export function chooseIdentity(roles, currentRole) {
  return post('/mini/auth/choose-identity', { roles, currentRole })
}

export function fetchChildren() {
  return get('/mini/auth/children')
}

export function chooseChild(studentId) {
  return post('/mini/auth/choose-child', { studentId })
}

export function logout() {
  return post('/mini/auth/logout')
}

export function fetchInfo() {
  return get('/mini/auth/info')
}
