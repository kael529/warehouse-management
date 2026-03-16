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
      <el-button type="danger" style="margin-left: 10px" @click="add" v-if="user.roleId!=2">新增</el-button>
      <el-button type="warning" style="margin-left: 10px" @click="put" v-if="user.roleId!=2">入库</el-button>
      <el-button type="warning" style="margin-left: 10px" @click="out" v-if="user.roleId!=2">出库</el-button>
    </div>
    <div>
      <el-table
          :data="tableData"
          :header-cell-style="{background:'#0fd0ef', color:'#555555'}"
          border
          highlight-current-row
          @current-change="selectCurrentChange"
      >
        <el-table-column prop="id" label="ID" width="100"/>
        <el-table-column prop="name" label="物品名" width="200"/>
        <el-table-column prop="storage" label="仓库" width="200" :formatter="formatStorage"/>
        <el-table-column prop="goodsType" label="分类" width="200" :formatter="formatGoodstype"/>
        <el-table-column prop="count" label="数量" width="200"/>
        <el-table-column prop="remark" label="备注"/>
        <el-table-column prop="operate" label="操作区" v-if="user.roleId!=2">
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
      <el-form-item label="物品名" prop="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="仓库" prop="storage">
        <el-select v-model="form.storage" placeholder="请选择仓库" style="max-width: 600px; margin-left: 5px">
          <el-option
              v-for="item in StorageData"
              :key="item.id"
              :label="item.name"
              :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="分类" prop="goodsType">
        <el-select v-model="form.goodsType" placeholder="请选择物品类型" style="max-width: 600px; margin-left: 5px">
          <el-option
              v-for="item in goodstypeData"
              :key="item.id"
              :label="item.name"
              :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="数量" prop="count">
        <el-input v-model="form.count" />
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
  <el-dialog v-model="inDialogVisible" title="出入库" width="500" center>
    <el-form ref="formRef1" :rules="rules1" :model="form1" label-width="auto" style="max-width: 600px">
      <el-form-item label="物品名">
        <el-input v-model="form1.goodsname" readonly/>
      </el-form-item>
      <el-form-item label="申请人">
        <el-input v-model="form1.username" readonly @click="doUser"/>
      </el-form-item>
      <el-form-item label="数量" prop="count">
        <el-input v-model="form1.count" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form1.remark" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="inDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doPut">确定</el-button>
      </div>
    </template>
    <!-- 内层对话框：选择申请人 -->
    <el-dialog v-model="innerVisible" title="选择申请人" width="75%" append-to-body>
      <SelectUser @doSelectUser="doSelectUser"></SelectUser>
      <template #footer>
        <el-button @click="innerVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUser">确定</el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup>
import {onMounted, ref, nextTick} from "vue";
import axios from "axios";
import { ElMessage } from 'element-plus'
import SelectUser from "@/components/user/SelectUser";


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
const inDialogVisible = ref(false)
const innerVisible = ref(false)
const form = ref({
  id: "",
  name: "",
  storage: "",
  goodsType: "",
  count: "",
  remark: ""
})
const form1 = ref({
  goods: "",
  goodsname: "",
  count: "",
  username: "",
  userId: "",
  adminId: "",
  action: "1",
  remark: ""
})
const formRef = ref() //表单实例用于校验重置
const formRef1 = ref()
//控制账号输入框是否被禁用
const isDisabled = ref(false)
const currentRow = ref({})
const user = ref(JSON.parse(sessionStorage.getItem("CurUser")))
const tempUser = ref()

//检查数量
const checkCount = (rule, value, callback) => {
  if (value>9999) {
    callback(new Error('数量输入过大!'));
  }else {
    callback();
  }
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

const rules = ref({
  name: [
    { required: true, message: '请输入物品名', trigger: 'blur' }
  ],
  storage: [
    { required: true, message: '请选择仓库', trigger: 'blur' }
  ],
  goodsType: [
    { required: true, message: '请选择物品类型', trigger: 'blur' }
  ],
  count: [
    {required: true, message: '请输入数量', trigger: 'blur'},
    {pattern: /^(['1-9][0-9]*){1,4}$/, message: '数量必须为正整数字', trigger: 'blur'},
    {validator: checkCount, trigger: 'blur'}
  ]
})

const rules1 = ref({

})

//点击确定申请人
const doSelectUser = (val) => {
  console.log(val)
  tempUser.value = val
}

//清空表单
const restForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

//清空入库表单
const restInForm = () => {
  if (formRef1.value) {
    formRef1.value.resetFields()
  }
}

const loadPost = () => {
  axios.post('http://localhost:8081/goods/listPage', {
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    param:{
      name: name.value || '',
      storage: storage.value ? storage.value + '' : null,
      goodstype: goodstype.value ? goodstype.value + '' : null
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

//重置内容
const resetParam = () => {
  name.value = "",
  storage.value = "",
  goodstype.value = ""
  loadPost()
}

//修改接口的方法
const doMod = () => {
  axios.post('http://localhost:8081/goods/update', form.value).then(res => res.data).then(res =>{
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
  axios.post('http://localhost:8081/goods/save', form.value).then(res => res.data).then(res =>{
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
      restForm()
    }else {
      ElMessage({
        message: '提交失败!',
        type: 'error',
      })
    }
  })
}

//将入库数据交给数据库
const doPut = () => {
  axios.post('http://localhost:8081/record/save', form1.value).then(res => res.data).then(res =>{
    console.log(res)
    if (res.code==200){
      ElMessage({
        message: '提交成功!',
        type: 'success',
      })
      //关闭弹窗
      inDialogVisible.value = false
      //刷新表格
      loadPost()
      restInForm()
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
      storage: row.storage,
      goodsType: row.goodsType,
      count: row.count,
      remark: row.remark
    }
  })
}

//删除按钮
const del = (id) => {
  console.log(id)
  axios.get('http://localhost:8081/goods/del?id=' + id).then(res => res.data).then(res =>{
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

//入库方法
const put = () => {
  if (!currentRow.value.id) {
    alert("请选择记录!");
    return;
  }
  isDisabled.value = false
  inDialogVisible.value = true
  nextTick(() =>{
    restInForm()
  })
  form1.value.goodsname = currentRow.value.name
  form1.value.goods = currentRow.value.id
  form1.value.adminId = user.value.id
  form1.value.action = "1"
}

//出库方法
const out = () => {
  if (!currentRow.value.id) {
    alert("请选择记录!");
    return;
  }
  isDisabled.value = false
  inDialogVisible.value = true
  nextTick(() =>{
    restInForm()
  })
  form1.value.goodsname = currentRow.value.name
  form1.value.goods = currentRow.value.id
  form1.value.adminId = user.value.id
  form1.value.action = "2"
}

//选择申请人
const doUser = () => {
  innerVisible.value = true;
}

//确定申请人
const confirmUser = () => {
  form1.value.username = tempUser.value.name
  form1.value.userId = tempUser.value.id
  innerVisible.value = false
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadPost()
}
const handleCurrentChange = (val) => {
  pageNum.value = val
  loadPost()
}

const selectCurrentChange = (val) => {
  currentRow.value = val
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