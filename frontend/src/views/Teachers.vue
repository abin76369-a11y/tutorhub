<template>
  <div>
    <el-card class="nm-fade-up toolbar">
      <div class="toolbar-inner">
        <span class="page-tip">👩‍🏫 老师档案与分成设置</span>
        <div class="spacer"></div>
        <el-button type="primary" class="nm-btn-grad" @click="openDialog()">＋ 添加老师</el-button>
      </div>
    </el-card>

    <div class="grid">
      <el-card v-for="(t, i) in teachers" :key="t.id" class="t-card nm-lift nm-fade-up" :style="{ animationDelay: `${i * 0.04}s` }">
        <div class="t-head">
          <img v-if="t.photoUrl" :src="t.photoUrl" class="avatar avatar-img" alt="" />
          <span v-else class="avatar">{{ t.name.slice(0, 1) }}</span>
          <div class="t-title">
            <div class="name">
              {{ t.name }}
              <span v-if="t.teachYears" class="years-badge">教龄 {{ t.teachYears }} 年</span>
              <el-tag v-if="t.showPublic === 1" size="small" type="success" effect="plain" round>已对外展示</el-tag>
            </div>
            <div class="meta">{{ t.phone || '电话未填' }}</div>
          </div>
          <el-tag :type="t.status === 1 ? 'success' : 'info'" round>{{ t.status === 1 ? '在职' : '离职' }}</el-tag>
        </div>
        <div class="t-body">
          <div class="row"><span class="k">科目</span>
            <span>
              <el-tag v-for="sub in splitSubjects(t.subjects)" :key="sub" size="small" effect="plain" class="sub-tag">{{ sub }}</el-tag>
            </span>
          </div>
          <div class="row"><span class="k">时薪</span><span class="v money">¥{{ t.hourlyRate }}/小时</span></div>
          <div class="row"><span class="k">抽成</span><span class="v">{{ t.commissionRate }}%</span></div>
          <div class="row" v-if="t.bio"><span class="k">简历</span><span class="v bio-text">{{ t.bio }}</span></div>
          <div class="row" v-if="t.notes"><span class="k">备注</span><span class="v">{{ t.notes }}</span></div>
        </div>
        <div class="t-foot">
          <el-button size="small" type="primary" plain @click="openDialog(t)">编辑</el-button>
          <el-button size="small" type="danger" plain @click="remove(t)">删除</el-button>
        </div>
      </el-card>
    </div>
    <el-empty v-if="teachers.length === 0" description="还没有老师，点击右上角「添加老师」开始" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑老师' : '添加老师'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" placeholder="仅内部可见，家长端不展示" /></el-form-item>
        <el-form-item label="科目">
          <el-select v-model="subjectList" multiple filterable allow-create default-first-option placeholder="选择或输入科目" style="width: 100%">
            <el-option v-for="s in SUBJECTS" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="课时费">
          <el-input-number v-model="form.hourlyRate" :min="0" :max="1000" style="width: 160px" />
          <span class="unit">元/小时（仅内部可见）</span>
        </el-form-item>
        <el-form-item label="抽成比例">
          <el-input-number v-model="form.commissionRate" :min="0" :max="100" style="width: 160px" />
          <span class="unit">%</span>
        </el-form-item>

        <el-divider content-position="left">📣 家长端展示信息</el-divider>

        <el-form-item label="对外展示">
          <el-switch v-model="form.showPublic" :active-value="1" :inactive-value="0" active-text="展示给家长" inactive-text="不展示" />
        </el-form-item>
        <el-form-item label="照片">
          <div class="photo-upload">
            <el-upload :show-file-list="false" accept="image/*" :http-request="uploadPhoto">
              <div class="photo-box" :class="{ uploading: photoUploading }">
                <img v-if="form.photoUrl" :src="form.photoUrl" class="photo-img" alt="" />
                <span v-else class="photo-plus">＋</span>
              </div>
            </el-upload>
            <el-button v-if="form.photoUrl" link type="danger" size="small" @click="form.photoUrl = ''">移除照片</el-button>
          </div>
        </el-form-item>
        <el-form-item label="教龄">
          <el-input-number v-model="form.teachYears" :min="0" :max="60" style="width: 160px" />
          <span class="unit">年</span>
        </el-form-item>
        <el-form-item label="简历介绍">
          <el-input
            v-model="form.bio"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            placeholder="专业背景、教学经验、擅长方向、提分案例等，家长会看到这段"
          />
        </el-form-item>

        <el-divider />

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">在职</el-radio>
            <el-radio :value="0">离职</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.notes" type="textarea" :rows="2" placeholder="仅内部可见" /></el-form-item>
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
import { teacherApi, settingApi } from '../api'

const SUBJECTS = ['语文', '数学', '英语', '物理', '化学', '生物', '政治', '历史', '地理']

const teachers = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const photoUploading = ref(false)
const subjectList = ref([])
const form = reactive({
  id: null, name: '', phone: '', subjects: '', hourlyRate: 60, commissionRate: 20,
  bio: '', teachYears: null, photoUrl: '', showPublic: 0, status: 1, notes: ''
})

async function uploadPhoto({ file }) {
  photoUploading.value = true
  try {
    form.photoUrl = await settingApi.upload(file)
    ElMessage.success('照片已上传，保存后生效')
  } finally {
    photoUploading.value = false
  }
}

function splitSubjects(s) {
  return s ? s.split(/[,，]/).filter(Boolean) : []
}

async function load() {
  teachers.value = await teacherApi.list()
}

function openDialog(t) {
  Object.assign(form, {
    id: t?.id || null,
    name: t?.name || '',
    phone: t?.phone || '',
    subjects: t?.subjects || '',
    hourlyRate: t?.hourlyRate ?? 60,
    commissionRate: t?.commissionRate ?? 20,
    bio: t?.bio || '',
    teachYears: t?.teachYears ?? null,
    photoUrl: t?.photoUrl || '',
    showPublic: t?.showPublic ?? 0,
    status: t?.status ?? 1,
    notes: t?.notes || ''
  })
  subjectList.value = splitSubjects(form.subjects)
  dialogVisible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写老师姓名')
    return
  }
  const payload = { ...form, subjects: subjectList.value.join(',') }
  saving.value = true
  try {
    if (payload.id) {
      await teacherApi.update(payload.id, payload)
      ElMessage.success('已更新')
    } else {
      await teacherApi.create(payload)
      ElMessage.success('已添加')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(t) {
  try {
    await ElMessageBox.confirm(`确定删除老师「${t.name}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  await teacherApi.remove(t.id)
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
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 14px;
}
.t-card :deep(.el-card__body) {
  padding: 16px 18px;
}
.t-head {
  display: flex;
  align-items: center;
  gap: 12px;
}
.avatar {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, #818cf8, #6366f1);
  color: #fff;
  font-size: 19px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: none;
}
.avatar-img {
  object-fit: cover;
  background: none;
}
.years-badge {
  font-size: 11.5px;
  color: #15803d;
  background: #e8faf0;
  border: 1px solid #c9efd9;
  padding: 2px 8px;
  border-radius: 999px;
  font-weight: 600;
}
.bio-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.6;
}
.photo-upload {
  display: flex;
  align-items: flex-end;
  gap: 12px;
}
.photo-box {
  width: 72px;
  height: 72px;
  border-radius: 12px;
  border: 2px dashed #c9efd9;
  background: #f8fcf9;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s ease;
}
.photo-box:hover {
  border-color: var(--nm-primary);
}
.photo-box.uploading {
  opacity: 0.6;
  pointer-events: none;
}
.photo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.photo-plus {
  font-size: 22px;
  color: var(--nm-text-mute);
}
.t-title {
  flex: 1;
  min-width: 0;
}
.name {
  font-size: 16px;
  font-weight: 700;
  color: var(--nm-text);
}
.meta {
  font-size: 12.5px;
  color: var(--nm-text-mute);
  margin-top: 2px;
}
.t-body {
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
.t-foot {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  border-top: 1px dashed #eef4ef;
  padding-top: 12px;
}
.unit {
  margin-left: 8px;
  color: var(--nm-text-mute);
  font-size: 12px;
}
</style>
