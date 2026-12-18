<template>
  <div>
    <el-card class="nm-fade-up toolbar">
      <div class="toolbar-inner">
        <span class="page-tip">🗓️ 每周固定课表 · 点击格子添加排课，点击课程卡片可删除</span>
        <div class="spacer"></div>
        <el-button type="primary" class="nm-btn-grad" @click="openDialog()">＋ 添加排课</el-button>
      </div>
    </el-card>

    <el-card class="nm-fade-up">
      <div class="week-grid">
        <!-- 表头 -->
        <div class="grid-head time-col">时间</div>
        <div v-for="d in DAYS" :key="d.w" class="grid-head day-col" :class="{ today: d.w === todayWeekday }">
          {{ d.name }}
        </div>

        <!-- 时间列 -->
        <div class="time-col">
          <div v-for="h in HOURS" :key="h" class="hour-cell">{{ pad(h) }}:00</div>
        </div>

        <!-- 7 天列 -->
        <div v-for="d in DAYS" :key="d.w" class="day-col" :class="{ today: d.w === todayWeekday }" @click="openDialog({ weekday: d.w, startTime: null })">
          <div v-for="h in HOURS" :key="h" class="hour-cell"></div>
          <div
            v-for="s in slotsOf(d.w)"
            :key="s.id"
            class="slot-chip"
            :class="chipColor(s)"
            :style="chipStyle(s)"
            @click.stop="removeSlot(s)"
            :title="`${s.studentName} · ${s.subject} · ${s.teacherName}（点击删除）`"
          >
            <div class="sc-name">{{ s.studentName }}</div>
            <div class="sc-sub">{{ s.subject }} · {{ s.teacherName }}</div>
            <div class="sc-time">{{ fmtTime(s.startTime) }} · {{ s.durationMinutes }}分钟</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="添加排课" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学生" required>
          <el-select v-model="form.studentId" filterable placeholder="选择学生" style="width: 100%">
            <el-option v-for="s in students" :key="s.id" :label="`${s.name}（${s.grade || '年级未填'}）`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="老师" required>
          <el-select v-model="form.teacherId" filterable placeholder="选择老师" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="科目">
          <el-select v-model="form.subject" filterable allow-create default-first-option placeholder="选择或输入" style="width: 100%">
            <el-option v-for="s in SUBJECTS" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="星期">
          <el-select v-model="form.weekday" style="width: 100%">
            <el-option v-for="d in DAYS" :key="d.w" :label="d.name" :value="d.w" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-select v-model="form.startTime" start="08:00" step="00:30" end="21:00" style="width: 100%" placeholder="选择时间" />
        </el-form-item>
        <el-form-item label="时长">
          <el-input-number v-model="form.durationMinutes" :min="30" :max="480" :step="30" />
          <span class="unit">分钟</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="nm-btn-grad" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { slotApi, studentApi, teacherApi } from '../api'

const SUBJECTS = ['语文', '数学', '英语', '物理', '化学', '生物', '政治', '历史', '地理']
const DAYS = [
  { w: 1, name: '周一' }, { w: 2, name: '周二' }, { w: 3, name: '周三' }, { w: 4, name: '周四' },
  { w: 5, name: '周五' }, { w: 6, name: '周六' }, { w: 7, name: '周日' }
]
const HOURS = Array.from({ length: 13 }, (_, i) => i + 8) // 8:00 ~ 20:00
const ROW_H = 56 // 每小时行高 px

const slots = ref([])
const students = ref([])
const teachers = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive({ studentId: null, teacherId: null, subject: '', weekday: 1, startTime: '', durationMinutes: 120 })

const todayWeekday = new Date().getDay() === 0 ? 7 : new Date().getDay()

function pad(n) {
  return String(n).padStart(2, '0')
}
function fmtTime(t) {
  return t ? String(t).slice(0, 5) : '--:--'
}

function slotsOf(w) {
  return slots.value.filter((s) => s.weekday === w)
}

const CHIP_COLORS = ['c0', 'c1', 'c2', 'c3', 'c4']
function chipColor(s) {
  return CHIP_COLORS[s.teacherId % CHIP_COLORS.length]
}

function chipStyle(s) {
  const t = s.startTime || '08:00'
  const [h, m] = t.split(':').map(Number)
  const top = (h + m / 60 - 8) * ROW_H
  const height = Math.max(34, ((s.durationMinutes || 120) / 60) * ROW_H - 4)
  return { top: `${top + 2}px`, height: `${height}px` }
}

async function load() {
  ;[slots.value, students.value, teachers.value] = await Promise.all([
    slotApi.list(),
    studentApi.all(),
    teacherApi.list()
  ])
}

function openDialog(prefill) {
  Object.assign(form, {
    studentId: null,
    teacherId: null,
    subject: '',
    weekday: prefill?.weekday ?? 1,
    startTime: prefill?.startTime || '',
    durationMinutes: 120
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.studentId || !form.teacherId) {
    ElMessage.warning('请选择学生和老师')
    return
  }
  if (!form.startTime) {
    ElMessage.warning('请选择开始时间')
    return
  }
  if (!form.subject) {
    ElMessage.warning('请填写科目')
    return
  }
  saving.value = true
  try {
    await slotApi.create({ ...form })
    ElMessage.success('排课已添加')
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function removeSlot(s) {
  try {
    await ElMessageBox.confirm(`删除排课：${s.studentName} ${DAYS[s.weekday - 1].name} ${fmtTime(s.startTime)} ${s.subject}？`, '删除确认', {
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  await slotApi.remove(s.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
.toolbar-inner {
  display: flex;
  align-items: center;
  gap: 10px;
}
.spacer {
  flex: 1;
}
.page-tip {
  font-size: 14px;
  color: var(--nm-text-sub);
  font-weight: 600;
}
.week-grid {
  display: grid;
  grid-template-columns: 64px repeat(7, 1fr);
  gap: 6px;
}
.grid-head {
  text-align: center;
  font-weight: 700;
  font-size: 14px;
  color: var(--nm-text-sub);
  padding: 8px 0;
}
.day-col {
  position: relative;
  display: flex;
  flex-direction: column;
}
.day-col.today .grid-head {
  color: var(--nm-primary-dark);
}
.day-col.today {
  background: #f6fcf8;
  border-radius: 10px;
}
.time-col .hour-cell {
  height: 56px;
  font-size: 11px;
  color: var(--nm-text-mute);
  text-align: right;
  padding-right: 6px;
  line-height: 56px;
}
.day-col .hour-cell {
  height: 56px;
  border-bottom: 1px dashed #eef4ef;
  cursor: cell;
  transition: background 0.15s ease;
}
.day-col .hour-cell:hover {
  background: #eefaf2;
}
.slot-chip {
  position: absolute;
  left: 4px;
  right: 4px;
  border-radius: 8px;
  padding: 5px 8px;
  color: #fff;
  cursor: pointer;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  transition: transform 0.15s ease, filter 0.15s ease;
  z-index: 2;
}
.slot-chip:hover {
  transform: scale(1.03);
  filter: brightness(1.08);
}
.slot-chip.c0 { background: linear-gradient(135deg, #34d399, #059669); }
.slot-chip.c1 { background: linear-gradient(135deg, #60a5fa, #3b82f6); }
.slot-chip.c2 { background: linear-gradient(135deg, #fbbf24, #f59e0b); }
.slot-chip.c3 { background: linear-gradient(135deg, #f472b6, #ec4899); }
.slot-chip.c4 { background: linear-gradient(135deg, #a78bfa, #8b5cf6); }
.sc-name {
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.sc-sub {
  font-size: 11px;
  opacity: 0.9;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.sc-time {
  font-size: 10.5px;
  opacity: 0.8;
}
.unit {
  margin-left: 8px;
  color: var(--nm-text-mute);
  font-size: 12px;
}
</style>
