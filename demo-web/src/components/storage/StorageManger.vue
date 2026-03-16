<template>
  <el-scrollbar>
    <div style="margin-bottom: 5px">
      <el-input  v-model="name" placeholder="请输入仓库名"  suffix-icon="Search" style="width: 200px" @keyup.enter="loadPost"></el-input>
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
        <el-table-column prop="name" label="仓库名" width="270"/>
        <el-table-column prop="remark" label="备注"/>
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
      <el-form-item label="仓库名" prop="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" />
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
const tableData = ref([])
const total = ref(0)
const name = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const size = ref('default')
const background = ref(false)
const disabled = ref(false)
const centerDialogVisible = ref(false)
const form = ref({
  id: "",
  name: "",
  remark: ""
})
const formRef = ref() //表单实例用于校验重置
//控制账号输入框是否被禁用
const isDisabled = ref(false)

const rules = ref({
  name: [
    { required: true, message: '请输入仓库名', trigger: 'blur' }
  ]
})

//清空表单
const restForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const loadPost = () => {
  axios.post('http://localhost:8081/storage/listPage', {
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    param:{
      name: name.value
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
  loadPost()
}

//修改接口的方法
const doMod = () => {
  axios.post('http://localhost:8081/storage/update', form.value).then(res => res.data).then(res =>{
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
  axios.post('http://localhost:8081/storage/save', form.value).then(res => res.data).then(res =>{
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
  //仓库名被禁改
  isDisabled.value = true
  //打开弹窗
  centerDialogVisible.value = true
  nextTick(() =>{
    //把row的数据赋值给form
    form.value = {
      id: row.id,
      name: row.name,
      remark: row.remark
    }
  })
}

//删除按钮
const del = (id) => {
  console.log(id)
  axios.get('http://localhost:8081/storage/del?id=' + id).then(res => res.data).then(res =>{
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
  //loadGet()
  loadPost()
})
</script>

<style scoped>

</style>