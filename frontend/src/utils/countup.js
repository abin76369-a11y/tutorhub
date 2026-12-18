import { ref, watch, onUnmounted } from 'vue'

/**
 * 数字滚动动画 composable
 * @param {import('vue').Ref<number>|import('vue').ComputedRef<number>} source 目标值（响应式）
 * @param {{duration?: number, decimals?: number}} options
 * @returns {import('vue').Ref<number>} 用于渲染的动画值
 */
export function useCountUp(source, { duration = 700 } = {}) {
  const display = ref(0)
  let raf = 0

  watch(
    source,
    (to) => {
      const target = Number(to) || 0
      const from = Number(display.value) || 0
      cancelAnimationFrame(raf)
      if (target === from) {
        display.value = target
        return
      }
      const start = performance.now()
      const tick = (now) => {
        const p = Math.min(1, (now - start) / duration)
        const eased = 1 - Math.pow(1 - p, 3) // easeOutCubic
        display.value = from + (target - from) * eased
        if (p < 1) raf = requestAnimationFrame(tick)
        else display.value = target
      }
      raf = requestAnimationFrame(tick)
    },
    { immediate: true }
  )

  onUnmounted(() => cancelAnimationFrame(raf))
  return display
}
