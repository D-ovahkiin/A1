<style scoped>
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

/* 弹窗样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>

<template>
  <el-container>
    <el-container>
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
          <el-table-column label="距离上一次返修时间为" width="220" prop="year" align="center">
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
                <el-button size="small" type="danger" @click="back(scope.$index, scope.row)"
                  v-if="scope.row.status === '使用中' && scope.row.status !== '报废'">
                  归还车辆
                </el-button>
                <el-button size="small" type="primary" @click="appoitment(scope.$index, scope.row)"
                  v-else-if="scope.row.status !== '维护中' && scope.row.status !== '报废' && scope.row.status !== '被其他人预约'">
                  预约车辆
                </el-button>
                <el-button size="small" type="warning" @click="Applymaintenance(scope.$index, scope.row)"
                  v-if="scope.row.status !== '维护中' && scope.row.status !== '报废'">
                  申请维护
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

      </el-main>
    </el-container>
  </el-container>

  <el-dialog v-model="maintenanceDialogVisible" width="700px" title="申请车辆维护">
    <el-form :model="maintenanceForm" :rules="maintenanceRules" ref="maintenanceFormRef" label-width="120px">
      <el-form-item label="车辆ID" prop="vehicle_id">
        <el-input v-model="maintenanceForm.vehicle_id" disabled></el-input>
      </el-form-item>
      <el-form-item label="车牌号" prop="license_plate">
        <el-input v-model="maintenanceForm.license_plate" disabled></el-input>
      </el-form-item>
      <el-form-item label="故障原因" prop="reason">
        <el-input v-model="maintenanceForm.reason" type="textarea" :rows="4"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="maintenanceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMaintenance">提交申请</el-button>
      </div>
    </template>
  </el-dialog>


  <el-dialog v-model="appoitmentDialogVisible" width="700px" title="申请车辆预约">
    <el-form :model="appoitmentForm" :rules="maintenanceRules" ref="maintenanceFormRef" label-width="120px">
      <el-form-item label="车辆ID" prop="vehicle_id">
        <el-input v-model="appoitmentForm.vehicle_id" disabled></el-input>
      </el-form-item>
      <el-form-item label="车牌号" prop="license_plate">
        <el-input v-model="appoitmentForm.license_plate" disabled></el-input>
      </el-form-item>
      <el-form-item label="预约时间" prop="appoitmentTime">
        <el-date-picker v-model="appoitmentForm.appoitmentTime" type="datetimerange" align="right" unlink-panels
          range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期">
        </el-date-picker>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="appoitmentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitappoitment">提交申请</el-button>
      </div>
    </template>
  </el-dialog>

</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { service } from "../../network/Request.js";

const maintenanceDialogVisible = ref(false)
const maintenanceForm = reactive({
  vehicle_id: '',
  license_plate: '',
  reason: '',
  maintenanceTime: ''
})
const maintenanceRules = {
  reason: [
    { required: true, message: '请输入故障原因', trigger: 'blur' },
    { min: 10, max: 500, message: '故障原因长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  maintenanceTime: [
    { required: true, message: '请选择维护时间', trigger: 'change' }
  ]
}

// 车辆状态配置
const statusOptions = [
  { value: 1, label: '正常' },
  { value: 2, label: '维护中' },
  { value: 3, label: '已停用' }
]

const statusMap = {
  1: { type: 'success', label: '正常' },
  2: { type: 'warning', label: '维护中' },
  3: { type: 'danger', label: '已停用' }
}

// 数据状态
const tableData = ref([])

// 权限控制


// 初始化加载
onMounted(async () => {
  await fetchVehicles()
})

// 获取车辆列表
const fetchVehicles = async () => {
  let res = await service.post('/vehicle/list',
    sessionStorage.getItem('userId'),
  )
  tableData.value = res.data.result
}

// 预约车辆
const appoitment = async (index, row) => {
  appoitmentDialogVisible.value = true
  appoitmentForm.vehicle_id = row.vehicle_id
  appoitmentForm.license_plate = row.license_plate
}

// 归还车辆
const back = async (index, row) => {
  let res = await service.post('/vehicle/back', {
    userid: sessionStorage.getItem('userId'),
    codeinfo: row.vehicle_id
  })
  if (res.data.code === 200) {
    ElMessage.success('归还成功')
    fetchVehicles()
  } else {
    ElMessage.error('归还失败')
  }
}

// 申请维护
const Applymaintenance = (index, row) => {
  maintenanceDialogVisible.value = true
  maintenanceForm.vehicle_id = row.vehicle_id
  maintenanceForm.license_plate = row.license_plate

}

// 提交故障申请
const submitMaintenance = async () => {
  maintenanceForm.reason = maintenanceForm.reason.trim()
  let res = await service.post('/vehicle/maintenance', {
    userid: sessionStorage.getItem('userId'),
    vehicle_id: maintenanceForm.vehicle_id,
    reason: maintenanceForm.reason,
  })
  if (res.data.code === 200) {
    ElMessage.success('申请成功')
    maintenanceDialogVisible.value = false
    fetchVehicles()
  } else {
    ElMessage.error('申请失败')
  }
}
const appoitmentDialogVisible = ref(false);
const appoitmentForm = reactive({
  vehicle_id: '',
  license_plate: '',
  appoitmentTime: ''
})
// 提交预约
const submitappoitment = async () => {
  // 拆分预约时间范围为开始时间和结束时间
  const [start, end] = appoitmentForm.appoitmentTime;

  let res = await service.post('/vehicle/appoitment', {
    userid: sessionStorage.getItem('userId'),
    vehicle_id: appoitmentForm.vehicle_id,
    appoitmentTimeStart: start, // 预约开始时间
    appoitmentTimeEnd: end     // 预约结束时间
  })
  if (res.data.code === 200) {
    ElMessage.success('申请成功')
    appoitmentDialogVisible.value = false
    fetchVehicles()
  } else {
    ElMessage.error('申请失败')
  }
}



</script>