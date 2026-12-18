<template>
  <div class="psite">
    <!-- ============ 顶部导航 ============ -->
    <header class="pnav">
      <div class="pnav-inner">
        <span class="pbrand">📚 {{ site.brandName || 'TutorHub 家教' }}</span>
        <nav class="plinks">
          <a href="#teachers">师资</a>
          <a href="#schedule">课表</a>
          <a href="#contact">联系</a>
        </nav>
        <div class="pauth">
          <template v-if="authStore.isLoggedIn">
            <span class="puser">🙂 {{ authStore.nickname || '家长' }}</span>
            <button class="plogout" @click="logout">退出</button>
          </template>
          <a v-else class="plogin" href="/login">登录 / 注册</a>
        </div>
      </div>
    </header>

    <!-- ============ 首屏 ============ -->
    <section class="hero">
      <h1>{{ site.brandName || 'TutorHub 家教' }}</h1>
      <p class="intro">{{ site.intro || '专注中小学一对一上门家教' }}</p>
      <div class="hero-badges">
        <span class="hbadge">✅ 严选师资</span>
        <span class="hbadge">🏠 上门授课</span>
        <span class="hbadge">📊 反馈及时</span>
      </div>
      <div class="hero-cta">
        <a v-if="site.phone" class="cta primary" :href="`tel:${site.phone}`">📞 电话咨询</a>
        <a class="cta ghost" href="#schedule">🗓️ 查看空闲时段</a>
      </div>
    </section>

    <!-- ============ 师资团队 ============ -->
    <section id="teachers" class="block">
      <h2 class="block-title">👩‍🏫 师资团队</h2>
      <div v-if="teachers.length" class="teacher-list">
        <div v-for="t in teachers" :key="t.id" class="tcard">
          <div class="tcard-head">
            <img v-if="t.photoUrl" :src="t.photoUrl" class="tphoto" alt="" />
            <span v-else class="tphoto tphoto-text">{{ t.name.slice(0, 1) }}</span>
            <div class="tinfo">
              <div class="tname">
                {{ t.name }}
                <span v-if="t.teachYears" class="tyears">教龄 {{ t.teachYears }} 年</span>
              </div>
              <div class="tsubs">
                <span v-for="s in splitSubjects(t.subjects)" :key="s" class="tsub">{{ s }}</span>
              </div>
            </div>
          </div>
          <p v-if="t.bio" class="tbio">{{ t.bio }}</p>
        </div>
      </div>
      <p v-else class="empty-tip">师资信息整理中，敬请期待…</p>
    </section>

    <!-- ============ 本周课表 ============ -->
    <section id="schedule" class="block">
      <h2 class="block-title">🗓️ 老师空闲时段</h2>
      <p class="block-sub">灰色为已排课时间，空白时段均可预约 · 点击下方切换老师</p>

      <div v-if="teachers.length" class="sch-teacher-tabs">
        <button
          v-for="t in teachers"
          :key="t.id"
          class="sch-tab"
          :class="{ active: currentTeacher === t.id }"
          @click="currentTeacher = t.id"
        >
          {{ t.name }}
        </button>
      </div>

      <!-- 当前老师：照片 + 简介 在上，课程表在下 -->
      <div v-if="currentTeacherObj" class="sch-teacher-card">
        <div class="stc-head">
          <img v-if="currentTeacherObj.photoUrl" :src="currentTeacherObj.photoUrl" class="stc-photo" alt="" />
          <span v-else class="stc-photo stc-photo-text">{{ currentTeacherObj.name.slice(0, 1) }}</span>
          <div class="stc-info">
            <div class="stc-name">
              {{ currentTeacherObj.name }}
              <span v-if="currentTeacherObj.teachYears" class="tyears">教龄 {{ currentTeacherObj.teachYears }} 年</span>
            </div>
            <div class="tsubs">
              <span v-for="s in splitSubjects(currentTeacherObj.subjects)" :key="s" class="tsub">{{ s }}</span>
            </div>
          </div>
        </div>
        <p v-if="currentTeacherObj.bio" class="stc-bio">{{ currentTeacherObj.bio }}</p>

        <div class="sch-wrap">
          <table class="sch-table">
            <thead>
              <tr>
                <th class="sch-time-col"></th>
                <th v-for="d in DAYS" :key="d.w" :class="{ today: d.w === todayWeekday }">{{ d.short }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="h in HOURS" :key="h">
                <td class="sch-time-col">{{ pad(h) }}:00</td>
                <td
                  v-for="d in DAYS"
                  :key="d.w"
                  class="sch-cell"
                  :class="{ busy: isBusy(currentTeacher, d.w, h), today: d.w === todayWeekday }"
                >
                  <span v-if="isBusy(currentTeacher, d.w, h)" class="busy-dot"></span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="sch-legend">
          <span><i class="lg busy"></i>已排课</span>
          <span><i class="lg free"></i>可预约</span>
        </div>
      </div>
      <p v-else class="empty-tip">暂无老师课表</p>
    </section>

    <!-- ============ 联系我们 ============ -->
    <section id="contact" class="block contact">
      <h2 class="block-title">📮 联系我们</h2>
      <div class="contact-card">
        <div v-if="site.phone" class="crow" @click="callPhone">
          <span class="cicon">📞</span>
          <div class="cbody">
            <div class="clabel">电话（点击拨打）</div>
            <div class="cvalue">{{ site.phone }}</div>
          </div>
        </div>
        <div v-if="site.wechat" class="crow" @click="copyWechat">
          <span class="cicon">💬</span>
          <div class="cbody">
            <div class="clabel">微信号（点击复制）</div>
            <div class="cvalue">{{ site.wechat }}</div>
          </div>
        </div>
        <div v-if="site.qrCodeUrl" class="qr-box">
          <img :src="site.qrCodeUrl" alt="微信二维码" class="qr-img" />
          <div class="qr-tip">微信扫一扫添加</div>
        </div>
        <p v-if="!site.phone && !site.wechat && !site.qrCodeUrl" class="empty-tip">联系方式整理中…</p>
      </div>
    </section>

    <footer class="pfooter">
      <div>{{ site.brandName || 'TutorHub 家教' }} · 用心做好每一节课</div>
      <a class="admin-link" href="/login">管理入口</a>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { publicApi } from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

function logout() {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

const DAYS = [
  { w: 1, short: '一' }, { w: 2, short: '二' }, { w: 3, short: '三' }, { w: 4, short: '四' },
  { w: 5, short: '五' }, { w: 6, short: '六' }, { w: 7, short: '日' }
]
const HOURS = Array.from({ length: 13 }, (_, i) => i + 8) // 8:00 ~ 20:00

const site = ref({})
const teachers = ref([])
const slots = ref([])
const currentTeacher = ref(null)

const todayWeekday = new Date().getDay() === 0 ? 7 : new Date().getDay()

function pad(n) {
  return String(n).padStart(2, '0')
}
function splitSubjects(s) {
  return s ? s.split(/[,，]/).filter(Boolean) : []
}

/** 该老师某天某小时是否已排课 */
const busySet = computed(() => {
  const set = new Set()
  for (const s of slots.value) {
    const t = String(s.startTime || '').slice(0, 5)
    const [h, m] = t.split(':').map(Number)
    const dur = s.durationMinutes || 120
    // 覆盖到的每个整点小时都标记为占用
    const endH = Math.ceil(h + m / 60 + dur / 60 - 0.001)
    for (let hh = h; hh < Math.max(endH, h + 1); hh++) {
      set.add(`${s.teacherId}-${s.weekday}-${hh}`)
    }
  }
  return set
})

function isBusy(teacherId, weekday, hour) {
  return busySet.value.has(`${teacherId}-${weekday}-${hour}`)
}

/** 当前选中的老师（照片+简介展示用） */
const currentTeacherObj = computed(() =>
  teachers.value.find((t) => t.id === currentTeacher.value) || null
)

function callPhone() {
  if (site.value.phone) window.location.href = `tel:${site.value.phone}`
}

async function copyWechat() {
  if (!site.value.wechat) return
  try {
    await navigator.clipboard.writeText(site.value.wechat)
    ElMessage.success('微信号已复制')
  } catch {
    ElMessage.info(`微信号：${site.value.wechat}`)
  }
}

onMounted(async () => {
  const [s, t, sch] = await Promise.all([publicApi.site(), publicApi.teachers(), publicApi.schedule()])
  site.value = s || {}
  teachers.value = t || []
  slots.value = sch || []
  if (teachers.value.length) currentTeacher.value = teachers.value[0].id
})
</script>

<style scoped>
.psite {
  min-height: 100%;
  background: #f6faf7;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  color: #1f2937;
}

/* ============ 导航 ============ */
.pnav {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid #e8f2eb;
}
.pnav-inner {
  max-width: 720px;
  margin: 0 auto;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
@media (max-width: 520px) {
  .plinks {
    display: none;
  }
  .puser {
    max-width: 70px;
  }
}
.pbrand {
  font-weight: 800;
  font-size: 16px;
  color: #15803d;
}
.plinks {
  display: flex;
  gap: 16px;
}
.plinks a {
  color: #4b5563;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
}
.plinks a:active {
  color: #16a34a;
}

/* ============ 导航右侧用户区 ============ */
.pauth {
  display: flex;
  align-items: center;
  gap: 8px;
}
.puser {
  font-size: 13px;
  color: #4b5563;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.plogout {
  padding: 5px 12px;
  border-radius: 999px;
  border: 1px solid #fecaca;
  background: #fff;
  color: #ef4444;
  font-size: 12.5px;
  cursor: pointer;
}
.plogout:active {
  background: #fef2f2;
}
.plogin {
  padding: 6px 16px;
  border-radius: 999px;
  background: linear-gradient(135deg, #34d399, #16a34a);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  text-decoration: none;
}

/* ============ 课表区：老师卡片 ============ */
.sch-teacher-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 2px 10px rgba(16, 64, 32, 0.06);
}
.stc-head {
  display: flex;
  gap: 12px;
  align-items: center;
}
.stc-photo {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  object-fit: cover;
  flex: none;
}
.stc-photo-text {
  background: linear-gradient(135deg, #34d399, #16a34a);
  color: #fff;
  font-size: 26px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stc-info {
  min-width: 0;
}
.stc-name {
  font-size: 18px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.stc-bio {
  margin: 12px 0;
  font-size: 13.5px;
  line-height: 1.75;
  color: #4b5563;
  border-top: 1px dashed #eef4ef;
  padding-top: 10px;
}
.sch-teacher-card .sch-wrap {
  box-shadow: none;
  border: 1px solid #eef4ef;
}

/* ============ 首屏 ============ */
.hero {
  background: linear-gradient(160deg, #14532d 0%, #16a34a 70%, #22c55e 100%);
  color: #fff;
  padding: 44px 20px 40px;
  text-align: center;
}
.hero h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: 1px;
}
.intro {
  margin: 14px auto 0;
  max-width: 520px;
  font-size: 14px;
  line-height: 1.8;
  opacity: 0.92;
}
.hero-badges {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 18px;
  flex-wrap: wrap;
}
.hbadge {
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.25);
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 13px;
}
.hero-cta {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}
.cta {
  padding: 12px 26px;
  border-radius: 999px;
  font-size: 15px;
  font-weight: 700;
  text-decoration: none;
  transition: transform 0.15s ease;
}
.cta:active {
  transform: scale(0.96);
}
.cta.primary {
  background: #fff;
  color: #15803d;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.18);
}
.cta.ghost {
  border: 1.5px solid rgba(255, 255, 255, 0.7);
  color: #fff;
}

/* ============ 区块 ============ */
.block {
  max-width: 720px;
  margin: 0 auto;
  padding: 28px 16px 8px;
}
.block-title {
  font-size: 20px;
  font-weight: 800;
  margin: 0 0 6px;
}
.block-sub {
  font-size: 12.5px;
  color: #9ca3af;
  margin: 0 0 14px;
}
.empty-tip {
  color: #9ca3af;
  font-size: 14px;
  text-align: center;
  padding: 20px 0;
}

/* ============ 老师卡片 ============ */
.teacher-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.tcard {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 2px 10px rgba(16, 64, 32, 0.06);
}
.tcard-head {
  display: flex;
  gap: 12px;
  align-items: center;
}
.tphoto {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  object-fit: cover;
  flex: none;
}
.tphoto-text {
  background: linear-gradient(135deg, #34d399, #16a34a);
  color: #fff;
  font-size: 24px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}
.tinfo {
  min-width: 0;
}
.tname {
  font-size: 17px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.tyears {
  font-size: 11.5px;
  color: #15803d;
  background: #e8faf0;
  border: 1px solid #c9efd9;
  padding: 2px 8px;
  border-radius: 999px;
  font-weight: 600;
}
.tsubs {
  margin-top: 6px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
.tsub {
  font-size: 12px;
  color: #4b5563;
  background: #f3f6f4;
  padding: 3px 10px;
  border-radius: 999px;
}
.tbio {
  margin: 12px 0 0;
  font-size: 13.5px;
  line-height: 1.75;
  color: #4b5563;
  border-top: 1px dashed #eef4ef;
  padding-top: 10px;
}

/* ============ 课表 ============ */
.sch-teacher-tabs {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 10px;
  margin-bottom: 4px;
}
.sch-tab {
  flex: none;
  padding: 8px 20px;
  border-radius: 999px;
  border: 1.5px solid #dcebe1;
  background: #fff;
  color: #4b5563;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.sch-tab.active {
  background: linear-gradient(135deg, #34d399, #16a34a);
  border-color: transparent;
  color: #fff;
  box-shadow: 0 4px 10px rgba(22, 163, 74, 0.3);
}
.sch-wrap {
  overflow-x: auto;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 10px rgba(16, 64, 32, 0.06);
}
.sch-table {
  border-collapse: collapse;
  width: 100%;
  min-width: 420px;
}
.sch-table th {
  font-size: 12.5px;
  color: #6b7280;
  font-weight: 600;
  padding: 10px 4px;
  border-bottom: 1px solid #eef4ef;
}
.sch-table th.today {
  color: #16a34a;
  font-weight: 800;
}
.sch-time-col {
  width: 52px;
  font-size: 11px;
  color: #9ca3af;
  text-align: center;
  padding: 6px 2px;
}
.sch-cell {
  height: 34px;
  border-bottom: 1px solid #f4f8f5;
  text-align: center;
  position: relative;
}
.sch-cell.today {
  background: #f6fcf8;
}
.sch-cell.busy {
  background: #e5e7eb;
}
.busy-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #9ca3af;
}
.sch-legend {
  display: flex;
  gap: 18px;
  justify-content: center;
  padding: 10px 0 4px;
  font-size: 12px;
  color: #6b7280;
}
.lg {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 3px;
  margin-right: 5px;
  vertical-align: -2px;
}
.lg.busy {
  background: #e5e7eb;
  border: 1px solid #d1d5db;
}
.lg.free {
  background: #fff;
  border: 1px solid #dcebe1;
}

/* ============ 联系方式 ============ */
.contact-card {
  background: #fff;
  border-radius: 16px;
  padding: 8px 16px;
  box-shadow: 0 2px 10px rgba(16, 64, 32, 0.06);
}
.crow {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px dashed #eef4ef;
  cursor: pointer;
}
.crow:active {
  background: #f6fcf8;
}
.cicon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: #e8faf0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex: none;
}
.clabel {
  font-size: 12px;
  color: #9ca3af;
}
.cvalue {
  font-size: 16px;
  font-weight: 700;
  color: #15803d;
  margin-top: 2px;
}
.qr-box {
  text-align: center;
  padding: 18px 0;
}
.qr-img {
  width: 160px;
  height: 160px;
  border-radius: 12px;
  border: 1px solid #eef4ef;
  object-fit: contain;
  background: #fff;
}
.qr-tip {
  font-size: 12.5px;
  color: #6b7280;
  margin-top: 8px;
}

/* ============ 页脚 ============ */
.pfooter {
  max-width: 720px;
  margin: 0 auto;
  padding: 26px 16px 34px;
  text-align: center;
  font-size: 12.5px;
  color: #9ca3af;
}
.admin-link {
  display: inline-block;
  margin-top: 8px;
  color: #c3cec6;
  text-decoration: none;
  font-size: 11.5px;
}
</style>
