<template>
  <el-aside :width="isCollapse ? '64px' : '200px'">
    <el-scrollbar>
      <el-menu :default-openeds="['1', '3']"
               background-color="#545c64"
               text-color="#fff"
               active-text-color="#ffd04b"
               default-active="/Home"
               :collapse="isCollapse"
               :collapse-transition="false"
               style="height: 100vh"
               router
      >
        <el-menu-item index="/Home">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <el-menu-item :index="item.menuClick" v-for="item in menu" :key="item.menuClick">
          <el-icon>
            <component :is="getIcon(item.menuIcon)"/>
          </el-icon>
          <template #title>{{ item.menuName }}</template>
        </el-menu-item>
      </el-menu>
    </el-scrollbar>
  </el-aside>
</template>

<script setup>
import {computed, ref} from 'vue'
import { HomeFilled, User, CopyDocument, OfficeBuilding, Box, DataBoard, FolderChecked} from "@element-plus/icons-vue";
import { useStore } from 'vuex'
import router from "@/router";

  //动态计算图标
  const getIcon = (iconName) => {
    const iconMap = {
      'CopyDocument': CopyDocument,
      'User': User,
      'OfficeBuilding': OfficeBuilding,
      'Box': Box,
      'DataBoard': DataBoard,
      'FolderChecked': FolderChecked
    }
    return iconMap[iconName]
  }

  //调方法生成
  const store = useStore()
  const menu = computed(() => store.state.menu)

  //定义折叠状态
  const isCollapse = ref(false)
  //切换折叠方法
  const toggleCollapse = () => {
    isCollapse.value = !isCollapse.value
  }
  //把方法暴露给父组件
  defineExpose({
    toggleCollapse
  })
</script>

<style scoped>

</style>