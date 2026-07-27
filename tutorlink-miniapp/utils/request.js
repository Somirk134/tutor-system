/**
 * 统一请求封装：自动携带 satoken、统一解包 {code, message, data}、401 跳登录页
 */
const BASE_URL = 'http://localhost:8080/api'

const TOKEN_KEY = 'tl_token'
const USER_KEY = 'tl_user'
const IDENTITIES_KEY = 'tl_identities'

export function getToken() {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function setToken(token) {
  uni.setStorageSync(TOKEN_KEY, token)
}

export function getUser() {
  return uni.getStorageSync(USER_KEY) || null
}

export function setUser(user) {
  uni.setStorageSync(USER_KEY, user)
}

export function getIdentities() {
  return uni.getStorageSync(IDENTITIES_KEY) || []
}

export function setIdentities(identities) {
  uni.setStorageSync(IDENTITIES_KEY, identities)
}

export function clearAuth() {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(USER_KEY)
  uni.removeStorageSync(IDENTITIES_KEY)
}

/** 各身份对应的首页路径 */
export const HOME_PAGES = {
  parent: '/pages/parent/home/index',
  student: '/pages/student/home/index',
  teacher: '/pages/teacher/home/index'
}

let redirecting = false

function toLogin() {
  if (redirecting) return
  redirecting = true
  clearAuth()
  uni.showToast({ title: '请先登录', icon: 'none' })
  setTimeout(() => {
    redirecting = false
    uni.reLaunch({ url: '/pages/index/index' })
  }, 600)
}

export function request(options) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        satoken: getToken()
      },
      success: (res) => {
        const body = res.data || {}
        if (body.code === 200) {
          resolve(body.data)
        } else if (body.code === 401 || res.statusCode === 401) {
          toLogin()
          reject(body)
        } else {
          uni.showToast({ title: body.message || '请求失败', icon: 'none' })
          reject(body)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请确认后端服务已启动', icon: 'none' })
        reject(err)
      }
    })
  })
}

export function get(url, data) {
  return request({ url, method: 'GET', data })
}

export function post(url, data) {
  return request({ url, method: 'POST', data })
}

/**
 * 文件上传（MinIO）：上传本地临时文件到 /mini/common/upload，返回 { url, name }
 * @param {string} filePath 本地临时文件路径（chooseImage/chooseMessageFile 结果）
 * @param {string} dir 业务目录：homework/cover/avatar/common
 */
export function uploadFile(filePath, dir) {
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: BASE_URL + '/mini/common/upload',
      filePath,
      name: 'file',
      formData: { dir: dir || 'common' },
      header: {
        satoken: getToken()
      },
      success: (res) => {
        let body = {}
        try {
          body = JSON.parse(res.data || '{}')
        } catch (e) {
          body = {}
        }
        if (body.code === 200) {
          resolve(body.data)
        } else if (body.code === 401 || res.statusCode === 401) {
          toLogin()
          reject(body)
        } else {
          uni.showToast({ title: body.message || '上传失败', icon: 'none' })
          reject(body)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请确认后端服务已启动', icon: 'none' })
        reject(err)
      }
    })
  })
}
