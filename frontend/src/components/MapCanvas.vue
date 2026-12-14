<template>
  <div class="map">
    <svg viewBox="0 0 900 680" preserveAspectRatio="xMidYMid slice" class="canvas">
      <defs>
        <linearGradient id="blockGrad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="#e7edf6" />
          <stop offset="1" stop-color="#dfe7f2" />
        </linearGradient>
        <linearGradient id="routeGrad" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#2e6bf6" />
          <stop offset="1" stop-color="#6d9bff" />
        </linearGradient>
        <filter id="shadow" x="-30%" y="-30%" width="160%" height="160%">
          <feDropShadow dx="0" dy="4" stdDeviation="6" flood-color="#1b2a45" flood-opacity=".14" />
        </filter>
      </defs>

      <!-- 底图 -->
      <rect width="900" height="680" fill="#eef2f8" />

      <!-- 城市街区 -->
      <g fill="url(#blockGrad)">
        <rect x="60" y="70" width="150" height="105" rx="10" />
        <rect x="240" y="70" width="190" height="105" rx="10" />
        <rect x="460" y="70" width="130" height="105" rx="10" />
        <rect x="620" y="70" width="210" height="105" rx="10" />
        <rect x="60" y="205" width="150" height="130" rx="10" />
        <rect x="240" y="205" width="100" height="130" rx="10" />
        <rect x="370" y="205" width="170" height="130" rx="10" />
        <rect x="570" y="205" width="120" height="130" rx="10" />
        <rect x="720" y="205" width="110" height="130" rx="10" />
        <rect x="60" y="365" width="200" height="120" rx="10" />
        <rect x="290" y="365" width="120" height="120" rx="10" />
        <rect x="440" y="365" width="160" height="120" rx="10" />
        <rect x="630" y="365" width="200" height="120" rx="10" />
        <rect x="60" y="515" width="170" height="120" rx="10" />
        <rect x="260" y="515" width="150" height="120" rx="10" />
        <rect x="440" y="515" width="180" height="120" rx="10" />
        <rect x="650" y="515" width="180" height="120" rx="10" />
      </g>

      <!-- 公园绿地 -->
      <g fill="#dcecdd">
        <rect x="240" y="365" width="30" height="120" rx="6" opacity=".85" />
        <circle cx="700" cy="430" r="46" opacity=".9" />
        <rect x="470" y="205" width="70" height="60" rx="8" opacity=".8" />
      </g>

      <!-- 河流 -->
      <path d="M-20 610 C 150 560 240 470 400 440 S 720 360 920 250" stroke="#cfe2f8" stroke-width="46"
            fill="none" stroke-linecap="round" />
      <path d="M-20 610 C 150 560 240 470 400 440 S 720 360 920 250" stroke="#e3f0ff" stroke-width="18"
            fill="none" stroke-linecap="round" />

      <!-- 道路 -->
      <g stroke="#ffffff" stroke-linecap="round">
        <line x1="0" y1="190" x2="900" y2="190" stroke-width="14" />
        <line x1="0" y1="350" x2="900" y2="350" stroke-width="16" />
        <line x1="0" y1="500" x2="900" y2="500" stroke-width="12" />
        <line x1="225" y1="0" x2="225" y2="680" stroke-width="14" />
        <line x1="425" y1="0" x2="425" y2="680" stroke-width="18" />
        <line x1="615" y1="0" x2="615" y2="680" stroke-width="13" />
      </g>
      <g stroke="#f7fafd" stroke-width="5">
        <line x1="0" y1="260" x2="900" y2="260" />
        <line x1="0" y1="430" x2="900" y2="430" />
        <line x1="140" y1="0" x2="140" y2="680" />
        <line x1="540" y1="0" x2="540" y2="680" />
        <line x1="760" y1="0" x2="760" y2="680" />
      </g>

      <!-- 路线 -->
      <path
        d="M250 470 C 320 470 350 400 425 400 S 520 330 570 300"
        stroke="#ffffff"
        stroke-width="13"
        fill="none"
        stroke-linecap="round"
      />
      <path
        d="M250 470 C 320 470 350 400 425 400 S 520 330 570 300"
        stroke="url(#routeGrad)"
        stroke-width="7"
        fill="none"
        stroke-linecap="round"
        stroke-dasharray="16 12"
        class="route-line"
      />

      <!-- 起点 -->
      <g>
        <circle cx="250" cy="470" r="17" fill="#12b76a" opacity=".16" />
        <circle cx="250" cy="470" r="9" fill="#12b76a" stroke="#fff" stroke-width="3.5" />
        <g filter="url(#shadow)">
          <rect x="150" y="492" width="196" height="40" rx="10" fill="#fff" />
          <circle cx="170" cy="512" r="5" fill="#12b76a" />
          <text x="184" y="517" font-size="13" fill="#25314a">{{ startLabel }}</text>
        </g>
      </g>

      <!-- 终点 -->
      <g>
        <circle cx="570" cy="300" r="20" fill="#ff8a3d" opacity=".16" />
        <path d="M570 268 c -13 0 -23 10 -23 22 0 16 20 30 22 32 1 1 2 1 3 0 2 -2 22 -16 22 -32 0 -12 -10 -22 -23 -22 z"
              fill="#ff8a3d" stroke="#fff" stroke-width="3" />
        <circle cx="570" cy="290" r="6.5" fill="#fff" />
        <g filter="url(#shadow)">
          <rect x="470" y="326" width="196" height="40" rx="10" fill="#fff" />
          <circle cx="490" cy="346" r="5" fill="#ff8a3d" />
          <text x="504" y="351" font-size="13" fill="#25314a">{{ endLabel }}</text>
        </g>
      </g>

      <!-- 附近车辆 -->
      <g fill="#2e6bf6" opacity=".55">
        <circle cx="360" cy="270" r="6" />
        <circle cx="640" cy="450" r="6" />
        <circle cx="180" cy="330" r="6" />
        <circle cx="700" cy="150" r="6" />
      </g>
    </svg>

    <!-- 地图控件 -->
    <div class="ctl">
      <div class="ctl-btn"><el-icon><Plus /></el-icon></div>
      <div class="ctl-btn"><el-icon><Minus /></el-icon></div>
    </div>
    <div class="locate">
      <el-icon><Aim /></el-icon>
    </div>
    <div class="scale">500 m</div>

    <div class="map-tip">
      <el-icon><Position /></el-icon>
      <span>{{ distance ? `全程约 ${distance} 公里` : '选择起终点查看路线' }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  startLabel: { type: String, default: '广州白云学院正门' },
  endLabel: { type: String, default: '珠江新城花城汇' },
  distance: { type: [String, Number], default: '' }
})
</script>

<style scoped>
.map {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
  background: #eef2f8;
}

.canvas {
  width: 100%;
  height: 100%;
  display: block;
}

.route-line {
  animation: dash 26s linear infinite;
}

@keyframes dash {
  to {
    stroke-dashoffset: -560;
  }
}

.ctl {
  position: absolute;
  right: 16px;
  top: 16px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 6px 18px rgba(18, 26, 38, 0.12);
  overflow: hidden;
}

.ctl-btn {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  color: #4c5a72;
  cursor: pointer;
  font-size: 14px;
}

.ctl-btn + .ctl-btn {
  border-top: 1px solid var(--line);
}

.locate {
  position: absolute;
  left: 16px;
  bottom: 16px;
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: #fff;
  display: grid;
  place-items: center;
  color: var(--primary);
  box-shadow: 0 6px 18px rgba(18, 26, 38, 0.12);
  cursor: pointer;
}

.scale {
  position: absolute;
  right: 18px;
  bottom: 16px;
  font-size: 11px;
  color: #7b8798;
  background: rgba(255, 255, 255, 0.85);
  padding: 2px 8px;
  border-radius: 6px;
}

.map-tip {
  position: absolute;
  left: 50%;
  top: 16px;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 7px;
  background: rgba(18, 26, 38, 0.82);
  color: #fff;
  font-size: 12.5px;
  padding: 7px 14px;
  border-radius: 20px;
  backdrop-filter: blur(6px);
}
</style>
