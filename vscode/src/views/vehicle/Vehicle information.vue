<style scoped>
/* 搜索栏美化 */
.search-bar {
  display: flex;
  gap: 15px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.search-item {
  display: flex;
  align-items: center;
  background: white;
  padding: 8px 15px;
  border-radius: 6px;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
}

.search-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-item :deep(.el-input__wrapper) {
  box-shadow: none;
}

.operation-buttons {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

/* 车辆状态标签 */
.status-tag {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-normal {
  background: #e8f4ff;
  color: #409eff;
}

.status-maintenance {
  background: #fff6ec;
  color: #e6a23c;
}

.status-disabled {
  background: #fef0f0;
  color: #f56c6c;
}

/* 图片预览优化 */
.vehicle-image {
  width: 120px;
  height: 80px;
  border-radius: 4px;
  object-fit: cover;
  transition: transform 0.3s;
}

.vehicle-image:hover {
  transform: scale(1.8);
  z-index: 10;
}

.avatar {
  width: 177px;
  height: 177px;
  display: block;
  border-radius: 6px;
  border: 1px dashed #8f8c8c;
  text-align: center;
  cursor: pointer;
  object-fit: cover;
}

.avatar-uploader {
  width: 178px;
  height: 178px;
  display: flex;
  justify-content: center;
  border-radius: 6px;
  border: 1px dashed #8f8c8c;
  text-align: center;

  cursor: pointer;
  object-fit: cover;
}

.avatar-uploader:hover {
  border-color: #212222;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>

<template>
  <el-container>
    <el-container>
      <el-header>
        <el-button size="large" plain @click="addVechile">
          添加车辆</el-button>
        <div></div>
      </el-header>
      <el-main>
        <el-table :data="tableData" style="width: 100%">
          <el-table-column prop="index" label="" width="70">
            <template #default="scope">
              {{ scope.$index + 1 }}
            </template>
          </el-table-column>
          <el-table-column label="车辆ID" width="220" prop="vehicle_id" align="center">
          </el-table-column>
          <el-table-column label="车牌号" width="200" prop="license_plate" align="center">
          </el-table-column>
          <el-table-column label="车型" width="220" prop="model" align="center">
          </el-table-column>
          <el-table-column label="使用时间" width="220" prop="year" align="center">
          </el-table-column>
          <el-table-column label="车辆状态" width="250" prop="status" align="center">
          </el-table-column>
          <el-table-column label="车辆图片" min-width="250" align="center">
            <template #default="scope">
              <div v-if="scope.row.image">
                <el-image v-if="scope.row.image" :src="scope.row.image" class="img-item" fit="cover" />
              </div>
              <div v-else>
                <div class="edit-img">
                  <el-image v-if="scope.row.image" :src="scope.row.image" style="width: 100px; height: 100px" />
                  暂无图片
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" min-width="120" align="center">
            <template #default="scope">
              <div class="btn-box">
                <el-button size="small" type="primary" @click="editRow(scope.$index, scope.row)">
                  编辑车辆
                </el-button>
                <el-button size="small" type="danger" @click="deleteRow(scope.$index, scope.row)">
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <el-dialog v-model="dialogFormVisible" width="600" @close="cleanform">
          <el-main>
            <el-text class="mx-1" size="large" v-if="dialogstatus === 'add'">
              添加车辆</el-text>
            <el-text class="mx-1" size="large" v-else> 编辑车辆</el-text>
            <el-divider></el-divider>
            <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
              <el-form-item label="车辆ID" prop="vehicle_id" v-if="dialogstatus === 'add'">
              </el-form-item>
              <el-form-item label="车辆ID" prop="vehicle_id" v-else>
                <el-input v-model="form.vehicle_id" disabled></el-input>
              </el-form-item>
              <el-form-item label="车牌号" prop="license_plate">
                <el-input v-model="form.license_plate"></el-input>
              </el-form-item>
              <el-form-item label="车型" prop="model" v-if="dialogstatus === 'add'">
                <el-input v-model="form.model"></el-input>
              </el-form-item>
              <el-form-item label="使用时间" prop="year" v-else>
                <el-input v-model="form.year"></el-input>
              </el-form-item>
              <el-form-item label="车辆状态" prop="status">
                <el-select v-model="form.status" placeholder="请选择车辆状态">
                  <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
              <el-form-item label="车辆图片" prop="image">
                <el-upload action="http://localhost:8080/commodity/addImage" class="avatar-uploader"
                  :show-file-list="false" :before-upload="beforeAvatarUpload" :on-success="handleAvatarSuccess"
                  :data="getExtraData">
                  <img v-if="imageUrl" :src="imageUrl" class="avatar" />
                  <el-icon v-else class="avatar-uploader-icon">
                    <Plus />
                  </el-icon>
                </el-upload>
              </el-form-item>
            </el-form>
          </el-main>
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="dialogFormVisible = false">取消</el-button>
              <el-button type="primary" @click="addData" v-if="dialogstatus === 'add'">
                确认添加
              </el-button>
              <el-button type="primary" @click="confirm" v-else>
                确认编辑
              </el-button>
            </div>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { service } from "../../network/Request.js";

// 数据状态
const tableData = ref([])
const currentVehicle = ref({})
const dialogFormVisible = ref(false)
const dialogstatus = ref('add') // 弹窗状态，默认为添加

// 初始化加载
onMounted(async () => {
  await fetchVehicles()
})

// 获取车辆列表
const fetchVehicles = async () => {
  let res = await service.post('/vehicle/list', sessionStorage.getItem('userId'))
  tableData.value = res.data.result
}
const vehicle_id = ref('')
const license_plate = ref('')
const model = ref('')
const year = ref('')
const status = ref('')

const form = reactive({
  license_plate: '',
  model: '',
  year: '',
  status: '',
  image: '',
  vehicle_id: ''
})

const rules = {
  license_plate: [
    { required: true, message: '请输入车牌号', trigger: 'blur' },
    { min: 6, max: 20, message: '车牌号长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  model: [
    { required: true, message: '请输入车型', trigger: 'blur' },
    { min: 2, max: 20, message: '车型长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择车辆状态', trigger: 'blur' }
  ],
  year: [
    { required: true, message: '请输入使用时间', trigger: 'blur' },
    { type: 'number', message: '请输入正确的使用时间', trigger: 'blur' }
  ]
}

// 车辆状态选项
const statusOptions = [
  { value: '正常', label: '正常' },
]

// 添加车辆
const addVechile = () => {
  dialogstatus.value = 'add' // 设置弹窗状态为添加
  dialogFormVisible.value = true // 打开弹窗
}

// 清理表单
const cleanform = () => {
  form.license_plate = ''
  form.model = ''
  form.year = ''
  form.status = ''
  form.image = ''
  form.vehicle_id = ''
}

// 编辑车辆
const editRow = (index, row) => {
  dialogstatus.value = 'edit' // 设置弹窗状态为编辑
  currentVehicle.value = row
  form.license_plate = row.license_plate
  form.model = row.model
  form.year = row.year
  form.status = row.status
  form.image = row.image
  form.vehicle_id = row.vehicle_id
  dialogFormVisible.value = true // 打开弹窗
}

// 添加数据
const addData = async () => {
  let res = await service.post('/vehicle/add', {
    userid: sessionStorage.getItem('userId'),
    license_plate: form.license_plate,
    model: form.model,
    year: form.year,
    status: form.status,
    image: form.image


  })
  if (res.data.code === 200) {
    ElMessage.success('添加成功')
    await fetchVehicles()
    cleanform()
    dialogFormVisible.value = false // 关闭弹窗
  } else {
    ElMessage.error('添加失败')
  }
}

// 确认编辑
const confirm = async () => {
  let res = await service.post('/vehicle/edit', {
    userid: sessionStorage.getItem('userId'),
    vehicle_id: form.vehicle_id,
    license_plate: form.license_plate,
    model: form.model,
    year: form.year,
    status: form.status,
    image: form.image
  })
  if (res.data.code === 200) {
    ElMessage.success('编辑成功')
    await fetchVehicles()
    cleanform()
    dialogFormVisible.value = false // 关闭弹窗
  } else {
    ElMessage.error('编辑失败')
  }
}

// 删除车辆
const deleteRow = async (index, row) => {
  try {
    await ElMessageBox.confirm('确定要删除该车辆吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await service.post('/vehicle/delete', {
      userid: sessionStorage.getItem('userId'),
      codeinfo: row.license_plate
    })
    ElMessage.success('删除成功')
    await fetchVehicles()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const imageUrl = ref("")
const url = ref("")

// 上传车辆图片
const beforeAvatarUpload = (rawFile) => {
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error("上传图片大小不能超过2MB");
    return false;
  } else {
    return true;
  }
};
// 获得图片地址
const handleAvatarSuccess = (res, file) => {
  imageUrl.value = URL.createObjectURL(file.raw);
  url.value = res;
  console.log(imageUrl.value);
};
const getExtraData = () => {
  return sessionStorage.getItem("userlnfo");
};
</script>