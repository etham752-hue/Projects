<template>
  <div class="layout-wrapper">
    <!-- 左侧导航栏 -->
    <aside class="left-sidebar">
      <SideNav />
    </aside>

    <!-- 中间内容区 -->
    <main class="main-feed">
      <router-view />
    </main>

    <!-- 右侧卡片区 -->
    <aside class="right-sidebar">
      <RightSidebar />
    </aside>
  </div>
</template>

<script setup lang="ts">
import SideNav from './components/SideNav.vue'
import RightSidebar from '@/components/RightSidebar.vue'
</script>

<style scoped>
.layout-wrapper {
  display: flex;
  justify-content: center;
  min-height: 100vh;
  background-color: var(--bg-primary);
  max-width: 1280px;
  margin: 0 auto;
}

/* 左侧导航 */
.left-sidebar {
  width: 220px;
  flex-shrink: 0;
  position: sticky;
  top: 0;
  height: 100vh;
  border-right: 1px solid var(--border-color);
  background-color: var(--bg-primary);
  z-index: 100;
}

/* 中间信息流 */
.main-feed {
  flex: 1;
  max-width: 600px;
  min-width: 0;
  min-height: 100vh;
  border-right: 1px solid var(--border-color);
}

/* 右侧面板 */
.right-sidebar {
  width: 300px;
  flex-shrink: 0;
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 20px 24px;
  overflow-y: auto;
}
</style>
