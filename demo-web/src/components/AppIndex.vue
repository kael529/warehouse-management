<template>
  <el-container class="layout-container-demo" style="height: 100vh">
    <AppAside ref="asideRef" :is-collapsed="isCollapsed"/>
    <el-container style="height: 100%">
      <el-header style="text-align: right; font-size: 12px">
        <AppHeader :is-collapsed="isCollapsed" @toggle-collapse="toggleAsideCollapse"></AppHeader>
      </el-header>

      <el-main style="height: 100%">
        <router-view/>
      </el-main>
    </el-container>
  </el-container>
</template>

<script lang="js" setup>
  import { ref } from 'vue'
  import AppAside from './AppAside.vue'
  import AppHeader from './AppHeader.vue'

  const isCollapsed = ref(false)
  const asideRef = ref()

  const toggleAsideCollapse = () => {
    isCollapsed.value = !isCollapsed.value
    if (asideRef.value) {
      asideRef.value.toggleCollapse()
    }
  }
</script>

<style scoped>
  .layout-container-demo {
    position: relative;
    background-color: var(--el-color-primary-light-7);
    color: var(--el-text-color-primary);
  }
  .layout-container-demo {
    color: var(--el-text-color-primary);
    background: var(--el-color-primary-light-8);
  }
  .layout-container-demo {
    border-right: none;
  }
  .layout-container-demo {
    padding: 0;
  }
</style>