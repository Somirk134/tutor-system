<template>
  <view class="tl-icon" :style="styleObj"></view>
</template>

<script>
// 线性图标库（24x24 viewBox，描边风格，与 iconfont 线性图标一致）
// {c} 占位符会被替换为图标颜色
const ICONS = {
  home: '<path d="M3 11.5L12 4l9 7.5"/><path d="M5.5 10.5V20h13v-9.5"/>',
  users: '<circle cx="9" cy="8" r="3.5"/><path d="M3 20c0-3.3 2.7-5.5 6-5.5s6 2.2 6 5.5"/><path d="M16 5.2a3.5 3.5 0 010 5.6"/><path d="M17.5 14.8c2.1.7 3.5 2.4 3.5 5.2"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4.5 20c.8-3.5 3.9-5.5 7.5-5.5s6.7 2 7.5 5.5"/>',
  calendar: '<rect x="3.5" y="5" width="17" height="15.5" rx="2.5"/><path d="M8 3v4M16 3v4M3.5 10.5h17"/>',
  'calendar-check': '<rect x="3.5" y="5" width="17" height="15.5" rx="2.5"/><path d="M8 3v4M16 3v4M3.5 10.5h17"/><path d="M9 15.5l2 2 4-4"/>',
  bell: '<path d="M6 10a6 6 0 0112 0c0 4 1.5 5.5 1.5 5.5h-15S6 14 6 10z"/><path d="M10 19a2.2 2.2 0 004 0"/>',
  book: '<path d="M5 4.5A2.5 2.5 0 017.5 2H19v17.5H7.5A2.5 2.5 0 005 22z"/><path d="M5 19.5A2.5 2.5 0 017.5 17H19"/>',
  'book-open': '<path d="M12 6c-1.5-1.3-3.5-2-6-2-1 0-2 .1-3 .4V19c1-.3 2-.4 3-.4 2.5 0 4.5.7 6 2 1.5-1.3 3.5-2 6-2 1 0 2 .1 3 .4V4.4c-1-.3-2-.4-3-.4-2.5 0-4.5.7-6 2z"/><path d="M12 6v14"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  share: '<path d="M12 3v12"/><path d="M8 7l4-4 4 4"/><path d="M5 12v7a2 2 0 002 2h10a2 2 0 002-2v-7"/>',
  search: '<circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/>',
  location: '<path d="M12 21s-7-5.5-7-11a7 7 0 0114 0c0 5.5-7 11-7 11z"/><circle cx="12" cy="10" r="2.5"/>',
  clock: '<circle cx="12" cy="12" r="8.5"/><path d="M12 7v5l3.5 2"/>',
  video: '<rect x="3" y="6" width="13" height="12" rx="2.5"/><path d="M16 10.5l5-3v9l-5-3"/>',
  play: '<circle cx="12" cy="12" r="9"/><path d="M10 8.5l6 3.5-6 3.5z"/>',
  file: '<path d="M14 2.5H6.5A1.5 1.5 0 005 4v16a1.5 1.5 0 001.5 1.5h11A1.5 1.5 0 0019 20V7.5z"/><path d="M14 2.5V7.5H19"/>',
  'file-text': '<path d="M14 2.5H6.5A1.5 1.5 0 005 4v16a1.5 1.5 0 001.5 1.5h11A1.5 1.5 0 0019 20V7.5z"/><path d="M14 2.5V7.5H19"/><path d="M9 12.5h6M9 16.5h6"/>',
  edit: '<path d="M4 20l1-4L16.5 4.5a2.1 2.1 0 013 3L8 19l-4 1z"/><path d="M14.5 6.5l3 3"/>',
  list: '<path d="M9 6h11M9 12h11M9 18h11"/><path d="M4 6h.01M4 12h.01M4 18h.01"/>',
  folder: '<path d="M3 6.5A1.5 1.5 0 014.5 5H9l2 2.5h8.5A1.5 1.5 0 0121 9v9.5a1.5 1.5 0 01-1.5 1.5h-15A1.5 1.5 0 013 18.5z"/>',
  star: '<path d="M12 3.5l2.7 5.5 6 .9-4.3 4.2 1 6-5.4-2.8-5.4 2.8 1-6L3.3 9.9l6-.9z"/>',
  'star-fill': '<path fill="{c}" stroke="none" d="M12 3.5l2.7 5.5 6 .9-4.3 4.2 1 6-5.4-2.8-5.4 2.8 1-6L3.3 9.9l6-.9z"/>',
  heart: '<path d="M12 20s-7.5-4.7-9-9c-1-3 1-6.5 4.5-6.5 2 0 3.5 1 4.5 2.6C13 5.5 14.5 4.5 16.5 4.5 20 4.5 22 8 21 11c-1.5 4.3-9 9-9 9z"/>',
  ticket: '<path d="M4 7.5h16v3a2 2 0 000 4v3H4v-3a2 2 0 000-4z"/><path d="M13.5 9v1.2M13.5 12v1.2M13.5 15v1"/>',
  gear: '<circle cx="12" cy="12" r="3"/><path d="M12 2.5v3M12 18.5v3M4.6 4.6l2.1 2.1M17.3 17.3l2.1 2.1M2.5 12h3M18.5 12h3M4.6 19.4l2.1-2.1M17.3 6.7l2.1-2.1"/>',
  headset: '<path d="M4 13a8 8 0 0116 0"/><rect x="3" y="13" width="4" height="6" rx="1.5"/><rect x="17" y="13" width="4" height="6" rx="1.5"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5"/><path d="M12 8h.01"/>',
  wallet: '<path d="M3.5 7A2.5 2.5 0 016 4.5h12A2.5 2.5 0 0120.5 7v10A2.5 2.5 0 0118 19.5H6A2.5 2.5 0 013.5 17z"/><path d="M15 11.5h5.5v3H15a1.5 1.5 0 010-3z"/>',
  chart: '<path d="M5 20v-7M10 20V6M15 20v-10M20 20v-4"/>',
  trend: '<path d="M3 17l5-5 4 3 8-8"/><path d="M15 7h5v5"/>',
  check: '<path d="M4.5 12.5l5 5 10-11"/>',
  'check-circle': '<circle cx="12" cy="12" r="9"/><path d="M8 12.5l2.7 2.7L16.5 9"/>',
  close: '<path d="M6 6l12 12M18 6L6 18"/>',
  ban: '<circle cx="12" cy="12" r="9"/><path d="M5.7 5.7l12.6 12.6"/>',
  card: '<rect x="3" y="5.5" width="18" height="13" rx="2.5"/><path d="M3 10h18"/><path d="M7 15h4"/>',
  gift: '<rect x="4.5" y="9" width="15" height="11" rx="1.5"/><path d="M4.5 13h15"/><path d="M12 9v11"/><path d="M12 9c-1.5 0-4-.7-4-2.8C8 4.8 9 4 10 4c1.6 0 2 2.4 2 5zm0 0c1.5 0 4-.7 4-2.8C16 4.8 15 4 14 4c-1.6 0-2 2.4-2 5z"/>',
  horn: '<path d="M3 10v4h3l8 4V6l-8 4z"/><path d="M17.5 8.5a5 5 0 010 7"/>',
  chat: '<path d="M21 15a2 2 0 01-2 2H8l-4 3.5V6a2 2 0 012-2h13a2 2 0 012 2z"/>',
  crown: '<path d="M4 18h16"/><path d="M4 18L3 8l5 3 4-6 4 6 5-3-1 10z"/>',
  target: '<circle cx="12" cy="12" r="8.5"/><circle cx="12" cy="12" r="4.5"/><path d="M12 12h.01"/>',
  monitor: '<rect x="3" y="4.5" width="18" height="12.5" rx="2"/><path d="M12 17v3.5M8 20.5h8"/>',
  replay: '<path d="M4.5 12a7.5 7.5 0 107.5-7.5H8.5"/><path d="M11 1.8L8 4.5l3 2.7"/>',
  flask: '<path d="M9.5 3h5"/><path d="M10 3v5l-5.2 9a2 2 0 001.7 3h11a2 2 0 001.7-3L14 8V3"/><path d="M7.5 14.5h9"/>',
  atom: '<circle cx="12" cy="12" r="1.6"/><ellipse cx="12" cy="12" rx="9" ry="4"/><ellipse cx="12" cy="12" rx="9" ry="4" transform="rotate(60 12 12)"/><ellipse cx="12" cy="12" rx="9" ry="4" transform="rotate(120 12 12)"/>',
  font: '<path d="M6 19L12 5l6 14"/><path d="M8.2 14h7.6"/>',
  divide: '<path d="M5 12h14"/><circle fill="{c}" cx="12" cy="6.5" r="1.4"/><circle fill="{c}" cx="12" cy="17.5" r="1.4"/>',
  flame: '<path d="M12 3c.8 3.2-4.5 5.5-4.5 10a4.5 4.5 0 009 0C16.5 9 13 7 12 3z"/>',
  trophy: '<path d="M7 4h10v6a5 5 0 01-10 0z"/><path d="M7 5H4v2a3 3 0 003 3M17 5h3v2a3 3 0 01-3 3"/><path d="M12 15v3.5M8 20.5h8"/>',
  dots: '<circle fill="{c}" cx="5" cy="12" r="1.4"/><circle fill="{c}" cx="12" cy="12" r="1.4"/><circle fill="{c}" cx="19" cy="12" r="1.4"/>',
  cap: '<path d="M2.5 9L12 4.5 21.5 9 12 13.5z"/><path d="M6.5 11.5v4.5c0 1.5 2.5 3 5.5 3s5.5-1.5 5.5-3v-4.5"/><path d="M21.5 9v5"/>',
  coin: '<circle cx="12" cy="12" r="8.5"/><path d="M9 8.5l3 3.5 3-3.5M12 12v5M9.8 13.5h4.4"/>',
  blackboard: '<rect x="3" y="4" width="18" height="12" rx="1.5"/><path d="M12 16v4M8 20h8"/><path d="M7 8h6M7 11h4"/>',
  phone: '<path d="M5 4h4l1.5 4.5-2.5 1.5a12 12 0 006 6l1.5-2.5L20 15v4a1.5 1.5 0 01-1.7 1.5C10.5 19.6 4.4 13.5 3.5 5.7A1.5 1.5 0 015 4z"/>',
  shield: '<path d="M12 2.5l8 3v6.5c0 4.8-3.4 8.3-8 9.5-4.6-1.2-8-4.7-8-9.5V5.5z"/>',
  'shield-check': '<path d="M12 2.5l8 3v6.5c0 4.8-3.4 8.3-8 9.5-4.6-1.2-8-4.7-8-9.5V5.5z"/><path d="M8.5 11.8l2.4 2.4 4.6-5"/>',
  wechat: '<path d="M9.8 4C6 4 3 6.6 3 9.8c0 1.8 1 3.5 2.5 4.5l-.6 2.2 2.5-1.3c.6.2 1.3.3 2 .3h.4"/><path d="M21 14.2c0-2.8-2.5-5-5.6-5s-5.6 2.2-5.6 5 2.5 5 5.6 5c.7 0 1.3-.1 1.9-.3l2.1 1.1-.5-1.9A4.8 4.8 0 0021 14.2z"/>',
  swap: '<path d="M7 3.5L3.5 7 7 10.5"/><path d="M3.5 7H16a4 4 0 014 4v.5"/><path d="M17 20.5L20.5 17 17 13.5"/><path d="M20.5 17H8a4 4 0 01-4-4v-.5"/>',
  certificate: '<circle cx="12" cy="9" r="4.5"/><path d="M9.6 12.9L8 21l4-2.4L16 21l-1.6-8.1"/>',
  lock: '<rect x="5" y="10.5" width="14" height="9.5" rx="2"/><path d="M8 10.5V7.5a4 4 0 018 0v3"/><path d="M12 14.5v2"/>',
  'id-card': '<rect x="3" y="5" width="18" height="14" rx="2"/><circle cx="8.5" cy="11" r="2"/><path d="M5.5 16c.5-1.5 1.6-2.3 3-2.3s2.5.8 3 2.3"/><path d="M14.5 9.5H19M14.5 12.5H19M14.5 15.5H17"/>',
  child: '<circle cx="12" cy="7.5" r="3.5"/><path d="M5.5 20a6.5 6.5 0 0113 0"/><path d="M9.5 4.6C10 3.6 11 3 12 3s2 .6 2.5 1.6"/>',
  broom: '<path d="M13.5 3l-2 7"/><path d="M5.5 21c.5-4 2.5-6.5 6-7.5l3 .8c1 3.4.2 6-1.5 8.2z"/><path d="M11.5 10l4.5 1.2"/>',
  copy: '<rect x="8.5" y="8.5" width="12" height="12" rx="2"/><path d="M15.5 8.5v-3a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2h3"/>',
  upload: '<path d="M12 15V4.5"/><path d="M7.5 8.5L12 4l4.5 4.5"/><path d="M4 15v3.5A1.5 1.5 0 005.5 20h13a1.5 1.5 0 001.5-1.5V15"/>',
  eye: '<path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z"/><circle cx="12" cy="12" r="3"/>'
}

export default {
  name: 'tl-icon',
  props: {
    name: { type: String, default: '' },
    size: { type: [Number, String], default: 32 },
    color: { type: String, default: '#1F2A44' }
  },
  computed: {
    styleObj() {
      const body = (ICONS[this.name] || '').replace(/\{c\}/g, this.color)
      const svg =
        '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="' +
        this.color +
        '" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">' +
        body +
        '</svg>'
      return {
        width: this.size + 'rpx',
        height: this.size + 'rpx',
        backgroundImage: 'url("data:image/svg+xml,' + encodeURIComponent(svg) + '")',
        backgroundRepeat: 'no-repeat',
        backgroundSize: '100% 100%'
      }
    }
  }
}
</script>

<style scoped>
.tl-icon {
  display: inline-block;
  flex-shrink: 0;
}
</style>
