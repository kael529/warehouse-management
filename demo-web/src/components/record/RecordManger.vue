<template>
  <el-scrollbar>
    <div style="margin-bottom: 5px">
      <el-input  v-model="name" placeholder="请输入物品名"  suffix-icon="Search" style="width: 200px" @keyup.enter="loadPost"></el-input>
      <el-select v-model="storage" placeholder="请选择仓库" style="width: 240px; margin-left: 5px">
        <el-option
            v-for="item in StorageData"
            :key="item.id"
            :label="item.name"
            :value="item.id"
        />
      </el-select>
      <el-select v-model="goodstype" placeholder="请选择物品类型" style="width: 240px; margin-left: 5px">
        <el-option
            v-for="item in goodstypeData"
            :key="item.id"
            :label="item.name"
            :value="item.id"
        />
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadPost">查询</el-button>
      <el-button type="success" @click="resetParam">重置</el-button>
    </div>
    <div>
      <el-table
          :data="tableData"
          :header-cell-style="{background:'#0fd0ef', color:'#555555'}"
          border
      >
        <el-table-column prop="id" label="ID" width="100"/>
        <el-table-column prop="goodsname" label="物品名" width="200"/>
        <el-table-column prop="storagename" label="仓库" width="200"/>
        <el-table-column prop="goodstypename" label="分类" width="200"/>
        <el-table-column prop="adminname" label="操作人" width="200"/>
        <el-table-column prop="username" label="申请人" width="200"/>
        <el-table-column prop="count" label="数量" width="200"/>
        <el-table-column prop="createtime" label="操作时间" width="200"/>
        <el-table-column prop="remark" label="备注"/>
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
</template>

<script setup>
import {onMounted, ref} from "vue";
import axios from "axios";

const item = {

}
const tableData = ref()
const StorageData = ref()
const goodstypeData = ref()
const storage = ref()
const goodstype = ref()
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
  storage: "",
  goodsType: "",
  count: "",
  remark: ""
})
const formRef = ref() //表单实例用于校验重置
//控制账号输入框是否被禁用
const isDisabled = ref(false)
const user = ref(JSON.parse(sessionStorage.getItem("CurUser")))

//拿仓库数据
const loadStorage = () => {
  axios.get('http://localhost:8081/storage/list').then(res => res.data).then(res =>{
    console.log(res)
    if (res.code==200){
      StorageData.value = res.data
    }else {
      alert('获取数据失败!')
    }
  })
}

//拿物品类型数据
const loadGoodsType = () => {
  axios.get('http://localhost:8081/goodstype/list').then(res => res.data).then(res =>{
    console.log(res)
    if (res.code==200){
      goodstypeData.value = res.data
    }else {
      alert('获取数据失败!')
    }
  })
}

//返回仓库
function formatStorage(row){
  let temp = StorageData.value.find(item=>{
    return item.id == row.storage
  })
  return temp && temp.name
}

//返回物品类型
function formatGoodstype(row){
  let temp = goodstypeData.value.find(item=>{
    return item.id == row.goodsType
  })
  return temp && temp.name
}

//清空表单
const restForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const loadPost = () => {
  axios.post('http://localhost:8081/record/listPage', {
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    param:{
      name: name.value || '',
      storage: storage.value ? storage.value + '' : null,
      goodstype: goodstype.value ? goodstype.value + '' : null,
      roleId: user.value.roleId ? user.value.roleId + '' : null,
      userId: user.value.id ? user.value.id + '' : null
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
      storage.value = "",
      goodstype.value = ""
  loadPost()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadPost()
}
const handleCurrentChange = (val) => {
  pageNum.value = val
  loadPost()
}

onMounted(async () => {
  // 先加载仓库和类型数据
  await loadStorage()
  await loadGoodsType()
  // 数据都准备好了，再加载表格
  loadPost()
})
</script>

<style scoped>

</style>