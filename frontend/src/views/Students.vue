<template>
  <div>
    <!-- ============ 工具栏 ============ -->
    <el-card class="nm-fade-up toolbar">
      <div class="toolbar-inner">
        <el-input
          v-model="keyword"
          placeholder="🔍 搜学生 / 家长姓名 / 电话"
          clearable
          style="width: 260px"
          @keyup.enter="load"
          @clear="load"
        />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 130px" @change="load">
          <el-option label="在读" value="ACTIVE" />
          <el-option label="停课" value="PAUSED" />
          <el-option label="结课" value="FINISHED" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
        <el-button type="primary" class="nm-btn-grad" @click="openDialog()">＋ 添加学生</el-button>
      </div>
    </el-card>

    <!-- ============ 学生卡片 ============ -->
    <div class="grid">
      <el-card
        v-for="(s, i) in students"
        :key="s.id"
        class="stu-card nm-lift nm-fade-up"
        :style="{ animationDelay: `${i * 0.04}s` }"
      >
        <div class="stu-head">
          <span class="avatar">{{ s.name.slice(0, 1) }}</span>
          <div class="stu-title">
            <div class="name">
              {{ s.name }}
              <el-tag size="small" :type="BILLING_TAG[s.billingType]" round class="bill-tag">
                {{ BILLING_NAME[s.billingType] }}
              </el-tag>
            </div>
            <div class="meta">{{ s.grade }} · {{ s.school || '学校未填' }}</div>
          </div>
          <el-tag size="small" :type="STATUS_TAG[s.status]" round>{{ STATUS_NAME[s.status] }}</el-tag>
        </div>
        <div class="stu-body">
          <div class="row"><span class="k">科目</span>
            <span>
              <el-tag v-for="sub in splitSubjects(s.subjects)" :key="sub" size="small" effect="plain" class="sub-tag">{{ sub }}</el-tag>
            </span>
          </div>
          <div class="row"><span class="k">地址</span><span class="v">📍 {{ s.address || '未填' }}</span></div>
          <div class="row"><span class="k">家长</span><span class="v">{{ s.parentName || '未填' }} {{ s.parentPhone ? '· ' + s.parentPhone : '' }}</span></div>
          <div class="row" v-if="s.billingType === 'PLATFORM'"><span class="k">学费</span><span class="v money">¥{{ s.feePerHour }}/小时</span></div>
        </div>
        <div class="stu-foot">
          <el-button size="small" type="primary" plain @click="openDialog(s)">编辑</el-button>
          <el-button size="small" type="danger" plain @click="remove(s)">删除</el-button>
        </div>
      </el-card>
    </div>
    <el-empty v-if="students.length === 0" description="还没有学生，点击右上角「添加学生」开始" />

    <!-- ============ 分页 ============ -->
    <div class="pager" v-if="total > 0">
      <el-pagination
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="(p) => { page = p; load() }"
      />
    </div>

    <!-- ============ 编辑弹窗 ============ -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '添加学生'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="姓名" required><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="年级"><el-input v-model="form.grade" placeholder="如：初二" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学校"><el-input v-model="form.school" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="科目">
            <el-select v-model="subjectList" multiple filterable allow-create default-first-option placeholder="选择或输入科目" style="width: 100%">
              <el-option v-for="s in SUBJECTS" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="上门地址"><el-input v-model="form.address" placeholder="📍 上门家教需要填写" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="家长姓名"><el-input v-model="form.parentName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="家长电话"><el-input v-model="form.parentPhone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="收费模式">
            <el-select v-model="form.billingType" style="width: 100%">
              <el-option label="学费经手（抽成后给老师结算）" value="PLATFORM" />
              <el-option label="家长直付老师（只收介绍费）" value="DIRECT" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学费标准">
            <el-input-number v-model="form.feePerHour" :min="0" :max="1000" style="width: 100%" />
            <span class="unit">元/小时</span>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-select v-model="form.status" style="width: 100%">
              <el-option label="在读" value="ACTIVE" />
              <el-option label="停课" value="PAUSED" />
              <el-option label="结课" value="FINISHED" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.notes" type="textarea" :rows="2" /></el-form-item></el-col>
        </el-row>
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
import { studentApi } from '../api'

const SUBJECTS = ['语文', '数学', '英语', '物理', '化学', '生物', '政治', '历史', '地理']
const BILLING_NAME = { PLATFORM: '学费经手', DIRECT: '直付' }
const BILLING_TAG = { PLATFORM: 'warning', DIRECT: 'info' }
const STATUS_NAME = { ACTIVE: '在读', PAUSED: '停课', FINISHED: '结课' }
const STATUS_TAG = { ACTIVE: 'success', PAUSED: 'warning', FINISHED: 'info' }

const students = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const keyword = ref('')
const statusFilter = ref('')
const dialogVisible = ref(false)
const saving = ref(false)
const subjectList = ref([])
const form = reactive({
  id: null, name: '', grade: '', school: '', subjects: '', address: '',
  parentName: '', parentPhone: '', billingType: 'PLATFORM', feePerHour: 100, status: 'ACTIVE', notes: ''
})

function splitSubjects(s) {
  return s ? s.split(/[,，]/).filter(Boolean) : []
}

async function load() {
  const data = await studentApi.page({ page: page.value, size, keyword: keyword.value, status: statusFilter.value })
  students.value = data.list || []
  total.value = data.total || 0
}

function openDialog(s) {
  Object.assign(form, {
    id: s?.id || null,
    name: s?.name || '',
    grade: s?.grade || '',
    school: s?.school || '',
    subjects: s?.subjects || '',
    address: s?.address || '',
    parentName: s?.parentName || '',
    parentPhone: s?.parentPhone || '',
    billingType: s?.billingType || 'PLATFORM',
    feePerHour: s?.feePerHour ?? 100,
    status: s?.status || 'ACTIVE',
    notes: s?.notes || ''
  })
  subjectList.value = splitSubjects(form.subjects)
  dialogVisible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写学生姓名')
    return
  }
  const payload = { ...form, subjects: subjectList.value.join(',') }
  saving.value = true
  try {
    if (payload.id) {
      await studentApi.update(payload.id, payload)
      ElMessage.success('已更新')
    } else {
      await studentApi.create(payload)
      ElMessage.success('已添加')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(s) {
  try {
    await ElMessageBox.confirm(`确定删除学生「${s.name}」吗？相关排课和记录不会删除。`, '删除确认', {
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  await studentApi.remove(s.id)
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
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 14px;
}
.stu-card :deep(.el-card__body) {
  padding: 16px 18px;
}
.stu-head {
  display: flex;
  align-items: center;
  gap: 12px;
}
.avatar {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: var(--nm-grad);
  color: #fff;
  font-size: 19px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: none;
}
.stu-title {
  flex: 1;
  min-width: 0;
}
.name {
  font-size: 16px;
  font-weight: 700;
  color: var(--nm-text);
  display: flex;
  align-items: center;
  gap: 8px;
}
.bill-tag {
  margin-left: 2px;
}
.meta {
  font-size: 12.5px;
  color: var(--nm-text-mute);
  margin-top: 2px;
}
.stu-body {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  font-size: 13.5px;
}
.k {
  color: var(--nm-text-mute);
  width: 36px;
  flex: none;
}
.v {
  color: var(--nm-text-sub);
}
.money {
  color: var(--nm-kcal, #f59e0b);
  font-weight: 700;
}
.sub-tag {
  margin-right: 4px;
}
.stu-foot {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  border-top: 1px dashed #eef4ef;
  padding-top: 12px;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
.unit {
  margin-left: 8px;
  color: var(--nm-text-mute);
  font-size: 12px;
}
</style>
