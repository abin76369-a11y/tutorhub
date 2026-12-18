<template>
  <div class="auth-bg">
    <!-- 背景图片：最优先，object-fit cover 自动适配手机/电脑屏幕 -->
    <img
      v-if="!imgFailed"
      class="bg-img"
      :src="imgSrc"
      alt=""
      @error="imgFailed = true"
    />
    <!-- 背景视频：图片不存在时使用，加载失败再切动态渐变兜底 -->
    <video
      v-show="imgFailed && !videoFailed"
      class="bg-video"
      :src="src"
      autoplay
      muted
      loop
      playsinline
      @error="videoFailed = true"
    />
    <div v-if="imgFailed && videoFailed" class="bg-fallback">
      <span class="blob b1"></span>
      <span class="blob b2"></span>
      <span class="blob b3"></span>
      <span class="leaf l1">📚</span>
      <span class="leaf l2">✏️</span>
      <span class="leaf l3">🎓</span>
      <span class="leaf l4">📖</span>
    </div>
    <div class="overlay"></div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineProps({
  imgSrc: { type: String, default: '/media/login-bg.jpg' },
  src: { type: String, default: '/media/login-bg.mp4' }
})

const imgFailed = ref(false)
const videoFailed = ref(false)
</script>

<style scoped>
.auth-bg {
  position: fixed;
  inset: 0;
  overflow: hidden;
  z-index: 0;
}
.bg-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
}
.bg-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(160deg, rgba(6, 46, 24, 0.55) 0%, rgba(10, 60, 35, 0.35) 50%, rgba(6, 46, 24, 0.6) 100%);
  pointer-events: none;
}

/* ---- 视频缺失时的动态渐变兜底 ---- */
.bg-fallback {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #052e16 0%, #14532d 45%, #166534 100%);
}
.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.55;
  animation: drift 16s ease-in-out infinite alternate;
}
.b1 {
  width: 55vmax;
  height: 55vmax;
  left: -12vmax;
  top: -14vmax;
  background: radial-gradient(circle, #34d399 0%, transparent 70%);
}
.b2 {
  width: 46vmax;
  height: 46vmax;
  right: -10vmax;
  bottom: -12vmax;
  background: radial-gradient(circle, #4ade80 0%, transparent 70%);
  animation-delay: -5s;
  animation-duration: 20s;
}
.b3 {
  width: 34vmax;
  height: 34vmax;
  left: 42%;
  top: 30%;
  background: radial-gradient(circle, #a7f3d0 0%, transparent 70%);
  opacity: 0.28;
  animation-delay: -9s;
  animation-duration: 24s;
}
@keyframes drift {
  from { transform: translate(0, 0) scale(1); }
  to { transform: translate(5vmax, -4vmax) scale(1.15); }
}

/* 漂浮的食物 emoji 装饰 */
.leaf {
  position: absolute;
  font-size: 42px;
  opacity: 0.16;
  animation: floaty 12s ease-in-out infinite alternate;
  user-select: none;
}
.l1 { left: 8%; top: 18%; animation-delay: -2s; }
.l2 { right: 12%; top: 24%; font-size: 56px; animation-delay: -6s; }
.l3 { left: 16%; bottom: 14%; font-size: 34px; animation-delay: -4s; }
.l4 { right: 8%; bottom: 18%; font-size: 64px; animation-delay: -8s; }
@keyframes floaty {
  from { transform: translateY(0) rotate(-6deg); }
  to { transform: translateY(-36px) rotate(8deg); }
}
</style>
