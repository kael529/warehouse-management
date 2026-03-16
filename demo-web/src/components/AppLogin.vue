<template>
  <div class="loginBody">
    <div class="loginDiv">
      <div class="login-content">
        <h1 class="login-title">用户登录</h1>
        <el-form
            :model="loginForm"
            :rules="rules"
            ref="formRef"
            label-width="100px"
        >
          <el-form-item label="账号" prop="no">
            <el-input
                style="width: 200px"
                type="text"
                v-model="loginForm.no"
                autocomplete="off"
                size="small"
                @keyup.enter="confirm"
            ></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
                style="width: 200px"
                type="password"
                v-model="loginForm.password"
                show-password
                autocomplete="off"
                size="small"
                @keyup.enter="confirm"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="confirm" :disabled="confirmDisabled">确定</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue"
import axios from "axios"
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useStore } from 'vuex'

const router = useRouter()
const confirmDisabled = ref(false)
const formRef = ref()
const store = useStore()

const loginForm = ref({
  no: '',
  password: ''
})

const rules = ref({
  no: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

const confirm = () => {
  confirmDisabled.value = true

  formRef.value.validate((valid) => {
    if (valid) {
      // 去后台验证密码
      axios.post("http://localhost:8081/user/login", loginForm.value)
          .then(res => res.data).then(res => {
            if (res.code === 200) {
              // 存储用户信息
              sessionStorage.setItem("CurUser", JSON.stringify(res.data.user))
              console.log(res.data.menu)
              store.commit("SET_MENU",res.data.menu)
              ElMessage.success('登录成功')
              // 跳转到主页
              router.push('/Home')
            } else {
              confirmDisabled.value = false
              ElMessage.error('用户名或密码错误')
            }
          })
          .catch(() => {
            confirmDisabled.value = false
            ElMessage.error('登录失败，请重试')
          })
    } else {
      confirmDisabled.value = false
      ElMessage.warning('请填写完整信息')
    }
  })
}

</script>

<style scoped>
.loginBody {
  position: absolute;
  width: 100%;
  height: 100%;
  background-color: #B3C0D1;
}
.loginDiv {
  position: absolute;
  top: 50%;
  left: 50%;
  margin-top: -200px;
  margin-left: -250px;
  width: 450px;
  height: 330px;
  background: #fff;
  border-radius: 5%;
  padding: 20px;
}
.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}
.login-content {
  margin-top: 30px;
}
</style>