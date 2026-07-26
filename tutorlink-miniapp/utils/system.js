
/**
 * 获取状态栏高度（px），用于自定义导航栏安全区适配
 */
export function getStatusBarHeight() {
  if (uni.canIUse && uni.canIUse('getWindowInfo')) {
    return uni.getWindowInfo().statusBarHeight || 20
  }
  return uni.getSystemInfoSync().statusBarHeight || 20
}
