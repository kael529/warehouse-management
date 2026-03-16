<template>
  <el-scrollbar>
    <div style="margin-bottom: 5px">
      <el-input  v-model="name" placeholder="请输入名字"  suffix-icon="Search" style="width: 200px" @keyup.enter="loadPost"></el-input>
      <el-select v-model="sex" placeholder="请选择性别" style="width: 240px; margin-left: 5px">
        <el-option
            v-for="item in sexs"
            :key="item.value"
            :label="item.label"
            :value="item.value"
        />
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadPost">查询</el-button>
      <el-button type="success" @click="resetParam">重置</el-button>
      <el-button type="danger" style="margin-left: 10px" @click="add">新增</el-button>
    </div>
    <div>
      <el-table
          :data="tableData"
          :header-cell-style="{background:'#0fd0ef', color:'#555555'}"
          border
      >
        <el-table-column prop="id" label="ID" width="100"/>
        <el-table-column prop="no" label="账号" width="270"/>
        <el-table-column prop="name" label="姓名" width="270"/>
        <el-table-column prop="age" label="年龄" width="100"/>
        <el-table-column prop="sex" label="性别" width="100">
          <template #default="scope">
            <el-tag
                :type="scope.row.sex === 1 ? 'primary' : 'success'"
                disable-transitions
            >{{ scope.row.sex === 1 ? '男' : '女' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="roleId" label="角色" width="150">
          <template #default="scope">
            <el-tag
                :type="scope.row.roleId === 0 ? 'danger' : (scope.row.roleId === 1 ? 'primary' : 'success')"
                disable-transitions
            >{{ scope.row.roleId === 0 ? '超级管理员' : (scope.row.roleId === 1 ? '管理员' : '用户') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="270"/>
        <el-table-column prop="operate" label="操作区">
          <template #default="scope">
            <el-button size="small" type="success" @click="mod(scope.row)">编辑</el-button>
            <el-popconfirm
                title="确定要删除这条记录吗?"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="del(scope.row.id)"
            >
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[1, 5, 10, 15]"
          :size="size"
          :disabled="disabled"
          :background="background"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      ></el-pagination>
    </div>
  </el-scrollbar>
  <el-dialog v-model="centerDialogVisible" title="提示" width="500" center>
    <el-form ref="formRef" :rules="rules" :model="form" label-width="auto" style="max-width: 600px">
      <el-form-item label="账号" prop="no">
        <el-input v-model="form.no" :disabled="isDisabled"/>
      </el-form-item>
      <el-form-item label="名字" prop="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" />
      </el-form-item>
      <el-form-item label="年龄" prop="age">
        <el-input v-model="form.age" />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="form.sex">
          <el-radio value="1">男</el-radio>
          <el-radio value="0">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="电话" prop="phone">
        <el-input v-model="form.phone" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
  import {onMounted, ref, nextTick} from "vue";
  import axios from "axios";
  import { ElMessage } from 'element-plus'


  const item = {

  }
  const tableData = ref()
  const total = ref(0)
  const name = ref()
  const sex = ref()
  const sexs = ref([
    {value: "1", label: "男"},
    {value: "0", label: "女"},
  ])
  const pageNum = ref(1)
  const pageSize = ref(10)
  const size = ref('default')
  const background = ref(false)
  const disabled = ref(false)
  const centerDialogVisible = ref(false)
  const form = ref({
      id: "",
      no: "",
      name: "",
      password: "",
      age: "",
      sex: "0",
      phone: "",
      roleId: "2"
    })
  const formRef = ref() //表单实例用于校验重置
  //控制账号输入框是否被禁用
  const isDisabled = ref(false)

  //判断年龄
  let checkAge = (rule, value, callbck) => {
    if (value > 150){
      callbck(new Error("年龄输入过大"));
    }else if (value < 0) {
      callbck(new Error("年龄不能为负"));
    }else {
      callbck();
    }
  }

  //检验账号唯一性
  let checkDuplicate = (rule, value, callback) => {
    //处于编辑状态直接通过
    if(form.value.id && form.value.no === value) {
      return callback();
    }
    //发送到后端检验
    axios.get("http://localhost:8081/user/findByNo?no=" + value).then(res => res.data).then(res => {
      if (res.code == 200) {
        callback();
      }else {
        callback(new Error('账号已存在!'));
      }
    })
  }

  const rules = ref({
    no: [
      { required: true, message: '请输入账号', trigger: 'blur' },
      { min: 3, max: 5, message: '长度请在 3 到 5 之间', trigger: 'blur' },
      { validator: checkDuplicate, trigger: 'blur' }
    ],
    name: [
      { required: true, message: '请输入名字', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 3, max: 20, message: '长度请在 3 到 20 之间', trigger: 'blur' },
    ],
    age: [
      { required: true, message: '请输入年龄', trigger: 'blur' },
      { min: 1, max: 3, message: '长度请在 1 到 3 之间', trigger: 'blur' },
      { pattern: /^([1-9][0-9]*){1,3}$/, message: "年龄必须为正整数", trigger: "blur" },
      { validator: checkAge, trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '手机号不能为空', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: "blur" }
    ]
  })


  //清空表单
  const restForm = () => {
    if (formRef.value) {
      formRef.value.resetFields()
    }
  }

  const loadGet = () => {
    axios.get('http://localhost:8081/user/list').then(res => res.data).then(res =>{
      console.log(res)
    })
  }

  const loadPost = () => {
    axios.post('http://localhost:8081/user/listPage', {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      param:{
        name: name.value,
        sex: sex.value
      }
    }).then(res => res.data).then(res =>{
      console.log(res)
      if (res.code==200){
        tableData.value = res.data
        total.value = res.total
      }else {
        alert('获取数据失败!')
      }
    })
  }

  //重置内容
  const resetParam = () => {
    name.value = "",
    sex.value = "",
    loadPost()
  }

  //修改接口的方法
  const doMod = () => {
    axios.post('http://localhost:8081/user/update', form.value).then(res => res.data).then(res =>{
      console.log(res)
      if (res.code==200){
        ElMessage({
          message: '提交成功!',
          type: 'success',
        })
        //关闭弹窗
        centerDialogVisible.value = false
        //刷新表格
        loadPost()
      }else {
        ElMessage({
          message: '提交失败!',
          type: 'error',
        })
      }
    })
  }

  //新增接口的方法
  const doSave = () => {
    axios.post('http://localhost:8081/user/save', form.value).then(res => res.data).then(res =>{
      console.log(res)
      if (res.code==200){
        ElMessage({
          message: '提交成功!',
          type: 'success',
        })
        //关闭弹窗
        centerDialogVisible.value = false
        //刷新表格
        loadPost()
      }else {
        ElMessage({
          message: '提交失败!',
          type: 'error',
        })
      }
    })
  }

  //提交表单数据到后台
  const save = () => {
    //检查表单实例是否存在
    if (!formRef.value) return
    //触发表单校验
    formRef.value.validate((valid, fileds) => {
      //如果通过校验
      if (valid){
        if (form.value.id) {
          //调用修改接口,查到id就修改
          doMod()
        } else {
          //调用新增接口
          doSave()
        }
      }else {
        console.log('表单校验失败', fileds)
      }
    })
  }

  //编辑按钮
  const mod = (row) => {
    console.log(row)
    //账号被禁改
    isDisabled.value = true
    //打开弹窗
    centerDialogVisible.value = true
    nextTick(() =>{
      //把row的数据赋值给form
      form.value = {
        id: row.id,
        no: row.no,
        name: row.name,
        password: '',
        age: row.age + '',
        sex: row.sex + '',
        phone: row.phone,
        roleId: row.roleId
      }
    })
  }

  //删除按钮
  const del = (id) => {
    console.log(id)
    axios.get('http://localhost:8081/user/del?id=' + id).then(res => res.data).then(res =>{
      console.log(res)
      if (res.code==200){
        ElMessage({
          message: '提交成功!',
          type: 'success',
        })
        //关闭弹窗
        centerDialogVisible.value = false
        //刷新表格
        loadPost()
      }else {
        ElMessage({
          message: '提交失败!',
          type: 'error',
        })
      }
    })
  }

  //新增方法
  const add = () => {
    isDisabled.value = false
    centerDialogVisible.value = true
    nextTick(() =>{
      restForm()
    })
  }

  const handleSizeChange = (val) => {
    pageSize.value = val
    loadPost()
  }
  const handleCurrentChange = (val) => {
    pageNum.value = val
    loadPost()
  }

  onMounted(() => {
    loadPost()
  })
</script>

<style scoped>

</style>