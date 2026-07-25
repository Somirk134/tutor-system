<script>
export default {
  onLaunch() {},
  onShow() {},
  onHide() {}
}
</script>

<style>
/* ===== TutorLink 全局样式 ===== */
page {
  background-color: #F5F7FB;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  color: #1F2A44;
  font-size: 28rpx;
  -webkit-font-smoothing: antialiased;
}

view, text, image, input, textarea, button {
  box-sizing: border-box;
}

/* 主题色变量（藏蓝商务教育风） */
/* 深藏蓝 #0E1E3E / 藏蓝 #122A54 / 品牌蓝 #2B4ACB / 亮蓝 #3E6AE1 / 浅底 #F5F7FB */

/* ---- 通用布局 ---- */
.page {
  min-height: 100vh;
  background: #F5F7FB;
  padding-bottom: 140rpx;
}
.page-no-tab {
  min-height: 100vh;
  background: #F5F7FB;
  padding-bottom: 40rpx;
}
.flex {
  display: flex;
  align-items: center;
}
.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.flex-col {
  display: flex;
  flex-direction: column;
}
.flex-1 {
  flex: 1;
  min-width: 0;
}

/* ---- 卡片 ---- */
.card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx;
  margin: 0 24rpx 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(18, 42, 84, 0.04);
}

/* ---- 文字 ---- */
.t-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1F2A44;
}
.t-sub {
  font-size: 24rpx;
  color: #8A94A6;
}
.t-price {
  color: #F2622B;
  font-weight: 700;
}
.t-star {
  color: #F7A400;
}
.t-link {
  color: #3E6AE1;
}

/* ---- 标签 ---- */
.tag {
  display: inline-flex;
  align-items: center;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  font-size: 20rpx;
  margin-right: 12rpx;
}
.tag-blue {
  background: #EAF0FF;
  color: #3E6AE1;
}
.tag-navy {
  background: #E8ECF5;
  color: #122A54;
}
.tag-orange {
  background: #FFF1E8;
  color: #F2622B;
}
.tag-green {
  background: #E6F7EF;
  color: #22A06B;
}
.tag-red {
  background: #FDEBEC;
  color: #E5484D;
}
.tag-gray {
  background: #F0F2F7;
  color: #8A94A6;
}

/* ---- 按钮 ---- */
.btn-primary {
  background: #122A54;
  color: #FFFFFF;
  border-radius: 44rpx;
  height: 84rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 500;
}
.btn-blue {
  background: #2B4ACB;
  color: #FFFFFF;
  border-radius: 44rpx;
  height: 84rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 500;
}
.btn-outline {
  background: #FFFFFF;
  color: #122A54;
  border: 2rpx solid #C9D3E6;
  border-radius: 44rpx;
  height: 84rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
}

/* ---- 分割线 ---- */
.divider {
  height: 2rpx;
  background: #F0F2F7;
  margin: 24rpx 0;
}

/* ---- 徽标 ---- */
.badge-dot {
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  border-radius: 16rpx;
  background: #E5484D;
  color: #FFFFFF;
  font-size: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ---- 底部空占位 ---- */
.safe-bottom {
  height: env(safe-area-inset-bottom);
}
</style>
