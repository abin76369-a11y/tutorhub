<template>
  <div>
    <!-- ============ 月度汇总 ============ -->
    <div class="month-strip nm-fade-up">
      <div class="ms-item">
        <div class="ms-label">📅 统计月份</div>
        <div class="ms-value month">{{ month }}</div>
      </div>
      <div class="ms-item">
        <div class="ms-label">💰 本月收入</div>
        <div class="ms-value in">{{ money(monthIncome) }} 元</div>
      </div>
      <div class="ms-item">
        <div class="ms-label">💸 本月应结老师</div>
        <div class="ms-value out">{{ money(monthOutcome) }} 元</div>
      </div>
      <div class="ms-item">
        <div class="ms-label">📈 本月利润</div>
        <div class="ms-value profit">{{ money(monthProfit) }} 元</div>
      </div>
    </div>

    <!-- ============ 收入流水 ============ -->
    <el-card class="nm-fade-up" style="animation-delay: 0.06s">
      <template #header>
        <div class="card-head">
          <span>💵 收入流水</span>
          <div>
            <el-date-picker v-model="month" type="month" value-format="YYYY-MM" :clearable="false" style="width: 130px; margin-right: 8px" @change="load" />
            <el-button type="primary" class="nm-btn-grad" @click="openFeeDialog()">＋ 记一笔收入</el-button>
          </div>
        </div>
      </template>
      <el-table :data="fees" style="width: 100%">
        <el-table-column prop="paidDate" label="日期" width="115" />
        <el-table-column prop="studentName" label="学生" width="120" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag :type="row.type === 'TUITION' ? 'warning' : 'info'" round>
              {{ row.type === 'TUITION' ? '学费' : '介绍费' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="110">
          <template #default="{ row }"><b class="fee-in">+{{ money(row.amount) }}</b></template>
        </el-table-column>
        <el-table-column prop="periodDesc" label="周期" width="130" />
        <el-table-column prop="notes" label="备注" min-width="110" show-overflow-tooltip />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="removeFee(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="fees.length === 0" description="本月暂无收入记录" />
    </el-card>

    <!-- ============ 老师结算 ============ -->
    <el-card class="nm-fade-up" style="animation-delay: 0.1s; margin-top: 16px">
      <template #header>
        <div class="card-head">
          <span>🧾 老师结算单</span>
          <div>
            <el-select v-model="settleTeacherId" placeholder="选择老师" filterable style="width: 140px; margin-right: 8px">
              <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
            </el-select>
            <el-button type="primary" class="nm-btn-grad" :disabled="!settleTeacherId" :loading="generating" @click="generateSettlement">
              ⚙️ 生成/刷新当月结算单
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="settlements" style="width: 100%">
        <el-table-column prop="month" label="月份" width="100" />
        <el-table-column prop="teacherName" label="老师" width="120" />
        <el-table-column label="总课时" width="100">
          <template #default="{ row }">{{ row.totalHours }}h</template>
        </el-table-column>
        <el-table-column label="应付金额" width="120">
          <template #default="{ row }"><b class="fee-out">{{ money(row.amount) }} 元</b></template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SETTLED' ? 'success' : 'warning'" round>
              {{ row.status === 'SETTLED' ? '已结清' : '未结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="结清日期" width="120">
          <template #default="{ row }">{{ row.settledDate || '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" link type="success" size="small" @click="settle(row)">✓ 标记已结</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="settlements.length === 0" description="选择老师后点「生成当月结算单」" />
    </el-card>

    <!-- ============ 收入弹窗 ============ -->
    <el-dialog v-model="feeDialogVisible" title="记一笔收入" width="440px">
      <el-form :model="feeForm" label-width="80px">
        <el-form-item label="学生" required>
          <el-select v-model="feeForm.studentId" filterable placeholder="选择学生" style="width: 100%">
            <el-option v-for="s in students" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="feeForm.type">
            <el-radio-button value="TUITION">学费</el-radio-button>
            <el-radio-button value="COMMISSION">介绍费</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额" required>
          <el-input-number v-model="feeForm.amount" :min="1" :max="100000" style="width: 200px" />
          <span class="unit">元</span>
        </el-form-item>
        <el-form-item label="收款日期">
          <el-date-picker v-model="feeForm.paidDate" type="date" value-format="YYYY-MM-DD" style="width: 200px" />
        </el-form-item>
        <el-form-item label="周期说明">
          <el-input v-model="feeForm.periodDesc" placeholder="如：11月学费" />
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="feeForm.notes" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feeDialogVisible = false">取消</el-button>
        <el-button type="primary" class="nm-btn-grad" :loading="saving" @click="saveFee">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { feeApi, settlementApi, studentApi, teacherApi } from '../api'

function thisMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

const month = ref(thisMonth())
const fees = ref([])
const settlements = ref([])
const students = ref([])
const teachers = ref([])
const settleTeacherId = ref(null)
const generating = ref(false)
const feeDialogVisible = ref(false)
const saving = ref(false)
const feeForm = reactive({ studentId: null, type: 'TUITION', amount: 100, paidDate: todayStr(), periodDesc: '', notes: '' })

function todayStr() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
function money(v) {
  const n = Number(v) || 0
  return Number.isInteger(n) ? n : n.toFixed(1)
}

const monthIncome = computed(() => fees.value.reduce((s, f) => s + (Number(f.amount) || 0), 0))
const monthOutcome = computed(() => settlements.value.reduce((s, x) => s + (Number(x.amount) || 0), 0))
const monthProfit = computed(() => monthIncome.value - monthOutcome.value)

async function load() {
  ;[fees.value, settlements.value, students.value, teachers.value] = await Promise.all([
    feeApi.list({ month: month.value }),
    settlementApi.list({ month: month.value }),
    studentApi.all(),
    teacherApi.list()
  ])
}

function openFeeDialog() {
  Object.assign(feeForm, { studentId: null, type: 'TUITION', amount: 100, paidDate: todayStr(), periodDesc: '', notes: '' })
  feeDialogVisible.value = true
}

async function saveFee() {
  if (!feeForm.studentId) {
    ElMessage.warning('请选择学生')
    return
  }
  saving.value = true
  try {
    await feeApi.create({ ...feeForm })
    ElMessage.success('已入账')
    feeDialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function removeFee(row) {
  try {
    await ElMessageBox.confirm(`删除这笔 ${row.amount} 元的收入记录？`, '删除确认', {
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  await feeApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}

async function generateSettlement() {
  generating.value = true
  try {
    await settlementApi.generate({ teacherId: settleTeacherId.value, month: month.value })
    ElMessage.success('结算单已生成/刷新')
    await load()
  } finally {
    generating.value = false
  }
}

async function settle(row) {
  try {
    await ElMessageBox.confirm(`确认已向 ${row.teacherName} 结清 ${row.month} 的 ${money(row.amount)} 元？`, '结清确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  await settlementApi.settle(row.id)
  ElMessage.success('已标记结清')
  await load()
}

onMounted(load)
</script>

<style scoped>
.month-strip {
  display: flex;
  gap: 14px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.ms-item {
  flex: 1;
  min-width: 160px;
  background: var(--nm-grad);
  border-radius: 16px;
  padding: 16px 20px;
  color: #fff;
  box-shadow: 0 8px 24px rgba(22, 163, 74, 0.25);
}
.ms-label {
  font-size: 12.5px;
  opacity: 0.88;
}
.ms-value {
  font-size: 24px;
  font-weight: 800;
  margin-top: 4px;
  font-variant-numeric: tabular-nums;
}
.ms-value.month {
  font-size: 20px;
}
.ms-value.in {
  text-shadow: 0 0 24px rgba(255, 255, 255, 0.5);
}
.ms-value.out {
  color: #ffe4b3;
}
.ms-value.profit {
  color: #ecfdf5;
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
}
.fee-in {
  color: #16a34a;
}
.fee-out {
  color: #ef4444;
}
.unit {
  margin-left: 8px;
  color: var(--nm-text-mute);
  font-size: 12px;
}
</style>
