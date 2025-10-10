<template>
  <div class="app-container">
    <header class="app-header">
      <div class="app-header-content">
        <h1>伴旅 AI</h1>
        <nav>
          <router-link to="/">主页</router-link>
          <router-link to="/travel">旅游规划助手</router-link>
          <router-link to="/manus">AI 超级智能体</router-link>
        </nav>
      </div>
    </header>
    <main class="app-main">
      <PageTransition />
    </main>
  </div>
</template>

<script setup lang="ts">
import PageTransition from './components/PageTransition.vue';
</script>

<style scoped>
/* 样式已移至全局CSS文件 */
</style>


