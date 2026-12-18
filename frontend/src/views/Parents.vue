<template>
  <div>
    <!-- ============ 工具栏 ============ -->
    <el-card class="nm-fade-up toolbar">
      <div class="toolbar-inner">
        <el-input
          v-model="keyword"
          placeholder="🔍 搜手机号 / 昵称"
          clearable
          style="width: 260px"
          @keyup.enter="load"
          @clear="load"
        />
        <el-button type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
        <span class="total-tip">已注册家长：<b>{{ total }}</b> 位</span>
      </div>
    </el-card>

    <!-- ============ 列表 ============ -->
    <el-card class="nm-fade-up" style="animation-delay: 0.06s">
      <el-table :data="parents" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="手机号" width="150" />
        <el-table-column prop="nickname" label="昵称" min-width="150" />
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="最近登录" width="170">
          <template #default="{ row }">
            <span v-if="row.lastLoginAt" class="last-login">{{ fmtTime(row.lastLoginAt) }}</span>
            <span v-else class="never">从未登录</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="parents.length === 0" description="暂无家长注册" />
      <div class="pager" v-if="total > 0">
        <el-pagination
          layout="total, prev, pager, next"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="(p) => { page = p; load() }"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { parentApi } from '../api'

const parents = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')

function fmtTime(t) {
  if (!t) return '—'
  return String(t).replace('T', ' ').slice(0, 19)
}

async function load() {
  const data = await parentApi.page({ page: page.value, size, keyword: keyword.value })
  parents.value = data.list || []
  total.value = data.total || 0
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除家长「${row.nickname || row.username}」吗？该账号将无法再登录。`, '删除确认', {
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
  } catch {
    return
  }
  await parentApi.remove(row.id)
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
.total-tip {
  font-size: 14px;
  color: var(--nm-text-sub);
}
.total-tip b {
  color: var(--nm-primary-dark);
  font-size: 18px;
}
.last-login {
  color: var(--nm-text-sub);
}
.never {
  color: var(--nm-text-mute);
  font-size: 12px;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
