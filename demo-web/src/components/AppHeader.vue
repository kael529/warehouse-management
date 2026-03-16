<template>
  <div class="toolbar" style="display: flex; align-items: center; justify-content: space-between;line-height: 80px">
    <!-- 左边：折叠图标 -->
    <el-icon style="font-size: 25px; cursor: pointer" @click="handleCollapse">
      <component :is="props.isCollapsed ? Expand : Fold"/>
    </el-icon>

    <!-- 中间：标题 -->
    <div style="flex: 1; text-align: center; font-size: 34px">
      <span>欢迎来到仓库管理系统</span>
    </div>

    <!-- 右边：用户信息 + 下拉菜单 -->
    <el-dropdown>
      <span style="display: flex; align-items: center;">
        {{ user.name }}
        <el-icon style="margin-left: 5px;">
          <ArrowDown />
        </el-icon>
      </span>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item @click="toUser">个人中心</el-dropdown-item>
          <el-dropdown-item @click="logOut">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</template>

<script setup>
  import { ArrowDown, Fold, Expand} from '@element-plus/icons-vue'
  import { ref } from "vue"
  import router from "@/router"
  import { ElMessage, ElMessageBox } from 'element-plus'

  const user = ref(JSON.parse(sessionStorage.getItem("CurUser")))

  const toUser = () => {
    console.log('跳转到个人中心')
    router.push("/Home")
  }

  const logOut = () => {
    console.log('用户退出登录')
    ElMessageBox.confirm('您确定要退出登录吗?', '提示', {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: 'warning',
      center: true
    })
      .then(() => {
        ElMessage({
          message: '退出登录成功!',
          type: 'success',
        })
        router.push("/")
        sessionStorage.clear()
      })
      .catch(() => {
        ElMessage({
          type: "info",
          message: '已取消退出登录'
        })
      })
  }

  const props = defineProps({
    isCollapsed: {
      type: Boolean,
      default: false
    }
  })

  const emit = defineEmits(['toggle-collapse'])

  const handleCollapse = () => emit('toggle-collapse')
</script>

<style scoped>

</style>