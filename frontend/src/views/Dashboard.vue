<template>
  <div class="dash-page">
    <!-- ============ 指标卡 ============ -->
    <div class="stat-grid">
      <StatCard class="nm-fade-up" icon="🧑‍🎓" label="在读学生" :value="stats.activeStudents || 0" unit="人" color="#22c55e" />
      <StatCard class="nm-fade-up" style="animation-delay: 0.04s" icon="👩‍🏫" label="在职老师" :value="stats.activeTeachers || 0" unit="人" color="#6366f1" />
      <StatCard class="nm-fade-up" style="animation-delay: 0.08s" icon="⏱️" label="本月课时" :value="stats.monthHours || 0" unit="小时" color="#0ea5e9" :decimals="1" />
      <StatCard class="nm-fade-up" style="animation-delay: 0.12s" icon="💰" label="本月收入" :value="stats.monthIncome || 0" unit="元" color="#f59e0b" />
      <StatCard class="nm-fade-up" style="animation-delay: 0.16s" icon="📈" label="本月利润" :value="stats.monthProfit || 0" unit="元" color="#16a34a" />
    </div>

    <!-- ============ 最近课时 ============ -->
    <el-card class="nm-fade-up" style="animation-delay: 0.2s">
      <template #header>
        <div class="card-head">
          <span>🕐 最近课时记录</span>
          <el-button size="small" type="primary" plain @click="$router.push('/admin/records')">去记课时 →</el-button>
        </div>
      </template>
      <el-table :data="stats.recentRecords || []" style="width: 100%">
        <el-table-column prop="lessonDate" label="日期" width="120" />
        <el-table-column prop="studentName" label="学生" width="120" />
        <el-table-column prop="teacherName" label="老师" width="120" />
        <el-table-column prop="subject" label="科目" width="100" />
        <el-table-column label="课时" width="90">
          <template #default="{ row }">{{ row.hours }} 小时</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="STATUS_TAG[row.status] || 'info'" round>{{ STATUS_NAME[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="应收/应付" min-width="140">
          <template #default="{ row }">
            <span v-if="Number(row.studentFee) > 0" class="fee-in">+{{ row.studentFee }}</span>
            <span v-if="Number(row.studentFee) > 0 && Number(row.teacherFee) > 0"> / </span>
            <span v-if="Number(row.teacherFee) > 0" class="fee-out">-{{ row.teacherFee }}</span>
            <span v-if="Number(row.studentFee) === 0 && Number(row.teacherFee) === 0" class="fee-none">直付模式</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!(stats.recentRecords || []).length" description="还没有课时记录，先去「课时记录」记一笔吧" />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { dashboardApi } from '../api'
import StatCard from '../components/StatCard.vue'

const STATUS_NAME = { DONE: '正常', LEAVE: '请假', MAKEUP: '补课' }
const STATUS_TAG = { DONE: 'success', LEAVE: 'info', MAKEUP: 'warning' }

const stats = ref({})

async function load() {
  stats.value = await dashboardApi.stats()
}

onMounted(load)
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
  margin-bottom: 16px;
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
  font-size: 12px;
}
@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
