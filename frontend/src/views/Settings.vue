<template>
  <div>
    <el-card class="nm-fade-up">
      <template #header>
        <div class="card-head">
          <span>📣 宣传设置</span>
          <span class="head-sub">这里的内容会展示在家长端页面（/p）</span>
        </div>
      </template>

      <el-form :model="form" label-width="110px" style="max-width: 620px">
        <el-form-item label="品牌名称">
          <el-input v-model="form.brandName" placeholder="如：小明家教" maxlength="30" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="form.intro"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="向家长介绍你的家教服务：师资来源、教学特色、服务承诺等"
          />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="家长端可一键拨打" maxlength="20" />
        </el-form-item>
        <el-form-item label="微信号">
          <el-input v-model="form.wechat" placeholder="家长端可一键复制" maxlength="40" />
        </el-form-item>
        <el-form-item label="微信二维码">
          <div class="qr-upload">
            <el-upload
              :show-file-list="false"
              accept="image/*"
              :http-request="uploadQr"
            >
              <div class="qr-box" :class="{ uploading }">
                <img v-if="form.qrCodeUrl" :src="form.qrCodeUrl" class="qr-img" alt="二维码" />
                <div v-else class="qr-placeholder">＋<br />点击上传</div>
              </div>
            </el-upload>
            <div class="qr-actions">
              <span class="qr-tip">建议上传正方形微信二维码图片（jpg/png，5MB 内）</span>
              <el-button v-if="form.qrCodeUrl" link type="danger" size="small" @click="form.qrCodeUrl = ''">
                移除
              </el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="nm-btn-grad" :loading="saving" @click="save">💾 保存设置</el-button>
          <el-button @click="preview">👀 预览家长端</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="nm-fade-up" style="margin-top: 16px; animation-delay: 0.08s">
      <template #header><span>💡 家长端使用小贴士</span></template>
      <ul class="tips">
        <li>家长端就是网站<b>首页</b>（http://你的域名或IP/），无需登录，发到家长微信群即可；管理后台在 <b>/login</b> 登录</li>
        <li>老师的<b>简历、照片、是否对外展示</b>在「老师管理」里编辑，只有打开"对外展示"的老师才会出现在家长端</li>
        <li>课表只展示老师的<b>空闲/占用</b>时段，不会泄露学生姓名等信息</li>
        <li>排课有变动时家长端课表<b>自动同步</b>，不用重复维护</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { settingApi } from '../api'

const form = reactive({
  brandName: '',
  intro: '',
  phone: '',
  wechat: '',
  qrCodeUrl: ''
})
const saving = ref(false)
const uploading = ref(false)

async function load() {
  const data = await settingApi.get()
  Object.assign(form, {
    brandName: data.brandName || '',
    intro: data.intro || '',
    phone: data.phone || '',
    wechat: data.wechat || '',
    qrCodeUrl: data.qrCodeUrl || ''
  })
}

async function uploadQr({ file }) {
  uploading.value = true
  try {
    const url = await settingApi.upload(file)
    form.qrCodeUrl = url
    ElMessage.success('二维码已上传，记得点「保存设置」')
  } finally {
    uploading.value = false
  }
}

async function save() {
  saving.value = true
  try {
    await settingApi.update({ ...form })
    ElMessage.success('宣传设置已保存，家长端立即可见')
  } finally {
    saving.value = false
  }
}

function preview() {
  window.open('/', '_blank')
}

onMounted(load)
</script>

<style scoped>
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
.qr-upload {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}
.qr-box {
  width: 120px;
  height: 120px;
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
.qr-box:hover {
  border-color: var(--nm-primary);
}
.qr-box.uploading {
  opacity: 0.6;
  pointer-events: none;
}
.qr-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
.qr-placeholder {
  color: var(--nm-text-mute);
  font-size: 13px;
  text-align: center;
  line-height: 1.8;
}
.qr-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 4px;
}
.qr-tip {
  font-size: 12px;
  color: var(--nm-text-mute);
  max-width: 260px;
  line-height: 1.6;
}
.tips {
  margin: 0;
  padding-left: 20px;
  color: var(--nm-text-sub);
  font-size: 13.5px;
  line-height: 2;
}
.tips b {
  color: var(--nm-primary-deep);
}
</style>
