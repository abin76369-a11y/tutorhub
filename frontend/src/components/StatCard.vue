<template>
  <div class="stat-card nm-lift" :style="{ '--accent': color }">
    <div class="icon">{{ icon }}</div>
    <div class="body">
      <div class="value">
        {{ shown }}<span v-if="unit" class="unit">{{ unit }}</span>
      </div>
      <div class="label">{{ label }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed, toRef } from 'vue'
import { useCountUp } from '../utils/countup'

const props = defineProps({
  icon: { type: String, default: '📊' },
  label: { type: String, default: '' },
  value: { type: [Number, String], default: 0 },
  unit: { type: String, default: '' },
  color: { type: String, default: '#22c55e' },
  decimals: { type: Number, default: 0 }
})

const animated = useCountUp(toRef(props, 'value'), { duration: 800 })
const shown = computed(() => {
  const n = Number(animated.value) || 0
  return props.decimals > 0 ? n.toFixed(props.decimals) : Math.round(n)
})
</script>

<style scoped>
.stat-card {
  --accent: #22c55e;
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  background: #fff;
  border-radius: var(--nm-card-radius, 16px);
  padding: 18px 20px;
  box-shadow: var(--nm-shadow, 0 4px 16px rgba(16, 64, 32, 0.06));
  overflow: hidden;
}
.stat-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: var(--accent);
}
.icon {
  flex: none;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  border-radius: 14px;
  background: color-mix(in srgb, var(--accent) 12%, #fff);
}
.body {
  min-width: 0;
}
.value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.15;
  color: var(--nm-text, #1f2937);
  font-variant-numeric: tabular-nums;
}
.unit {
  font-size: 13px;
  font-weight: 500;
  color: var(--nm-text-mute, #9ca3af);
  margin-left: 4px;
}
.label {
  margin-top: 3px;
  font-size: 13px;
  color: var(--nm-text-sub, #6b7280);
  white-space: nowrap;
}
</style>
