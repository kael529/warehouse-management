<template>
  <el-main>
    <div style="height: 700px; background-color: #cbd9ec; padding-top: 30px">
      <h1 style="text-align: center; font-size: 50px; padding-bottom: 20px">欢迎你！{{ user.name }}</h1>
      <div style="width: 80%; margin: 0 auto;">
        <el-card style="height: 500px">  <!-- 这里直接控制高度 -->
          <template #header>
            <span style="font-size: 25px; font-weight: bold; padding-left: 15px; font-family: '楷体'">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;个人中心</span>
            <span style="font-size: 23px; color: #333; padding-left: 410px; font-family: '楷体'">当前时间为:&nbsp;{{ currentTime }}</span>
          </template>

          <!-- 信息列表 -->
          <div style="display: flex; flex-direction: column; gap: 20px; padding: 20px; margin: 40px">
            <!-- 账号 -->
            <div style="display: flex; align-items: center; border-bottom: 1px solid #eee; padding-bottom: 10px;">
              <el-icon size="30" color="#409EFF" style="padding-left: 330px;margin-right: 10px">
                <User />
              </el-icon>
              <span style="font-size: 20px; color: black;">账号&nbsp;:</span>
              <div style="font-size: 20px; padding-left: 30px">{{ user.no }}</div>
            </div>

            <!-- 电话 -->
            <div style="display: flex; align-items: center; border-bottom: 1px solid #eee; padding-bottom: 10px;">
              <el-icon size="30" color="#67C23A" style="padding-left: 330px; margin-right: 10px">
                <Iphone />
              </el-icon>
              <span style="font-size: 20px; color: black;">电话&nbsp;:</span>
              <div style="font-size: 20px; padding-left: 30px">{{ user.phone }}</div>
            </div>

            <!-- 性别 -->
            <div style="display: flex; align-items: center; border-bottom: 1px solid #eee; padding-bottom: 10px;">
              <el-icon size="30" color="#E6A23C" style="padding-left: 330px; margin-right: 10px">
                <Location />
              </el-icon>
              <span style="font-size: 20px; color: black;">性别&nbsp;:</span>
              <div style="font-size: 20px; padding-left: 30px">{{ user.sex === 1 ? '男' : '女' }}</div>
            </div>

            <!-- 角色 -->
            <div style="display: flex; align-items: center; border-bottom: 1px solid #eee; padding-bottom: 10px;">
              <el-icon size="30" color="#F56C6C" style="padding-left: 330px; margin-right: 10px">
                <Coin />
              </el-icon>
              <span style="font-size: 20px; color: black;">角色&nbsp;:</span>
              <div style="font-size: 20px; padding-left: 30px">{{ user.roleId === 0 ? '超级管理员' : (user.roleId === 1 ? '管理员' : '用户')}} </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </el-main>
</template>

<script setup>
  import { User, Iphone, Location, Coin } from '@element-plus/icons-vue'
  import { ref, onMounted, onUnmounted } from "vue";

  const user = ref(JSON.parse(sessionStorage.getItem("CurUser")))

  // 当前时间（实时更新）
  const currentTime = ref('')

  let timer = null

  // 更新时间函数
  const updateTime = () => {
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
    const weekday = weekdays[now.getDay()]
    const hours = String(now.getHours()).padStart(2, '0')
    const minutes = String(now.getMinutes()).padStart(2, '0')
    const seconds = String(now.getSeconds()).padStart(2, '0')

    currentTime.value = `${year}年${month}月${day}日 ${weekday} ${hours}:${minutes}:${seconds}`
  }

  onMounted(() => {
    updateTime()
    timer = setInterval(updateTime, 1000) // 每秒更新
  })

  onUnmounted(() => {
    if (timer) clearInterval(timer) // 组件销毁时清除定时器
  })
</script>

<style scoped>

</style>