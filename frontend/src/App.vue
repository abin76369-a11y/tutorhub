<template>
  <router-view />
</template>

<script setup>
// 根组件：仅承载路由出口，全局样式见 styles/theme.css
</script>

<style>
html, body, #app {
  height: 100%;
  margin: 0;
}
body {
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  background: var(--nm-bg, #f4f9f5);
  color: var(--nm-text, #1f2937);
  -webkit-font-smoothing: antialiased;
}
</style>
