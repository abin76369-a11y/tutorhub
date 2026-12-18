<template>
  <div>
    <!-- ============ 工具栏 ============ -->
    <el-card class="nm-fade-up toolbar">
      <div class="toolbar-inner">
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" :clearable="false" style="width: 130px" @change="load" />
        <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" :clearable="false" style="width: 150px" @change="load" />
        <el-button class="nm-btn-grad" type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
        <el-button type="success" plain :loading="importing" @click="importSlots">⚡ 一键带入当天排课</el-button>
        <el-button type="primary" class="nm-btn-grad" @click="openDialog()">＋ 手动记课时</el-button>
      </div>
    </el-card>

    <!-- ============ 列表 ============ -->
    <el-card class="nm-fade-up" style="animation-delay: 0.06s">
      <template #header>
        <div class="card-head">
          <span>📝 课时记录（{{ month }}）</span>
          <span class="head-sub">PLATFORM 学生自动算应收/应付，DIRECT 学生记 0（收入走介绍费）</span>
        </div>
      </template>
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="lessonDate" label="日期" width="115" />
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="teacherName" label="老师" width="110" />
        <el-table-column prop="subject" label="科目" width="90" />
        <el-table-column label="课时" width="80">
          <template #default="{ row }">{{ row.hours }}h</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="STATUS_TAG[row.status]" round>{{ STATUS_NAME[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="应收" width="95">
          <template #default="{ row }">
            <span v-if="Number(row.studentFee) > 0" class="fee-in">+{{ row.studentFee }}</span>
            <span v-else class="fee-none">—</span>
          </template>
        </el-table-column>
        <el-table-column label="应付老师" width="95">
          <template #default="{ row }">
            <span v-if="Number(row.teacherFee) > 0" class="fee-out">-{{ row.teacherFee }}</span>
            <span v-else class="fee-none">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" min-width="110" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="records.length === 0" description="本月暂无课时记录" />
    </el-card>

    <!-- ============ 编辑弹窗 ============ -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课时' : '手动记课时'" width="480px">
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
        <el-form-item label="日期">
          <el-date-picker v-model="form.lessonDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="课时">
          <el-input-number v-model="form.hours" :min="0.5" :max="12" :step="0.5" />
          <span class="unit">小时</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio-button value="DONE">正常</el-radio-button>
            <el-radio-button value="MAKEUP">补课</el-radio-button>
            <el-radio-button value="LEAVE">请假</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.notes" /></el-form-item>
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
import { recordApi, slotApi, studentApi, teacherApi } from '../api'

const SUBJECTS = ['语文', '数学', '英语', '物理', '化学', '生物', '政治', '历史', '地理']
const STATUS_NAME = { DONE: '正常', LEAVE: '请假', MAKEUP: '补课' }
const STATUS_TAG = { DONE: 'success', LEAVE: 'info', MAKEUP: 'warning' }

function today() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
function thisMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

const date = ref(today())
const month = ref(thisMonth())
const records = ref([])
const students = ref([])
const teachers = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const importing = ref(false)
const form = reactive({
  id: null, studentId: null, teacherId: null, subject: '',
  lessonDate: today(), hours: 2, status: 'DONE', notes: ''
})

async function load() {
  ;[records.value, students.value, teachers.value] = await Promise.all([
    recordApi.list({ month: month.value }),
    studentApi.all(),
    teacherApi.list()
  ])
}

/** 一键带入：当天有排课的自动生成课时记录（已存在的跳过） */
async function importSlots() {
  const slots = (await slotApi.list()).filter((s) => s.weekday === weekdayOf(date.value))
  if (!slots.length) {
    ElMessage.warning('所选日期没有排课')
    return
  }
  const existing = await recordApi.list({ date: date.value })
  const existedKey = new Set(existing.map((r) => `${r.studentId}-${r.teacherId}-${r.lessonDate}`))
  let created = 0
  let skipped = 0
  importing.value = true
  try {
    for (const s of slots) {
      const key = `${s.studentId}-${s.teacherId}-${date.value}`
      if (existedKey.has(key)) {
        skipped++
        continue
      }
      await recordApi.create({
        studentId: s.studentId,
        teacherId: s.teacherId,
        subject: s.subject,
        lessonDate: date.value,
        hours: (s.durationMinutes || 120) / 60,
        status: 'DONE'
      })
      created++
    }
    if (created) ElMessage.success(`已带入 ${created} 条课时${skipped ? `，跳过重复 ${skipped} 条` : ''}`)
    else ElMessage.info('当天课时都已记录，无需带入')
    await load()
  } finally {
    importing.value = false
  }
}

function weekdayOf(dateStr) {
  const d = new Date(dateStr + 'T00:00:00')
  const w = d.getDay()
  return w === 0 ? 7 : w
}

function openDialog(r) {
  Object.assign(form, {
    id: r?.id || null,
    studentId: r?.studentId || null,
    teacherId: r?.teacherId || null,
    subject: r?.subject || '',
    lessonDate: r?.lessonDate || date.value,
    hours: r?.hours ?? 2,
    status: r?.status || 'DONE',
    notes: r?.notes || ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.studentId || !form.teacherId) {
    ElMessage.warning('请选择学生和老师')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await recordApi.update(form.id, { ...form })
      ElMessage.success('已更新（金额已按最新标准重算）')
    } else {
      await recordApi.create({ ...form })
      ElMessage.success('已记录')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(r) {
  try {
    await ElMessageBox.confirm(`删除 ${r.lessonDate} ${r.studentName} ${r.subject} 的课时记录？`, '删除确认', {
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  await recordApi.remove(r.id)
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
  flex-wrap: wrap;
}
.spacer {
  flex: 1;
}
.card-head {
  display: flex;
  align-items: baseline;
  gap: 12px;
  flex-wrap: wrap;
}
.head-sub {
  font-size: 12px;
  font-weight: 400;
  color: var(--nm-text-mute);
}
.fee-in {
  color: #16a34a;
  font-weight: 700;
}
.fee-out {
  color: #ef4444;
  font-weight: 700;
}
.fee-none {
  color: var(--nm-text-mute);
}
.unit {
  margin-left: 8px;
  color: var(--nm-text-mute);
  font-size: 12px;
}
</style>
