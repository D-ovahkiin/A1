<style scoped>
.el-main-header {
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}

.el-main-header-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}

.dialog-header {
  display: flex;
  justify-content: end;
  align-items: center;
  margin-top: 10px;
}
</style>

<template>
  <el-container>
    <el-header class="el-main-header">
      <div class="el-main-header-item">
        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">关键词搜索:</el-text>
          <el-input v-model="searchRange" placeholder="输入维护ID" style="width: 200px"></el-input>
        </div>

        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">维护日期:</el-text>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
            end-placeholder="结束日期" />
        </div>

        <el-button style="margin-left: 20px; width: 70px" type="primary" @click="searchInbound">搜索</el-button>
        <el-button style="margin-left: 20px; width: 90px" @click="clearSearch">清除搜索条件</el-button>
      </div>
    </el-header>
    <el-divider></el-divider>
    <el-main>
      <el-text size="large">车辆维护</el-text>
      <el-table :data="maintenanceData" style="width: 100%; height: 550px" v-loading="searchLoading">
        <el-table-column label="维护日期" prop="maintenance_date">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <el-icon>
                <timer />
              </el-icon>
              <span style="margin-left: 10px">{{ scope.row.maintenance_date }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="维护ID" prop="maintenance_id"></el-table-column>

        <el-table-column label="车辆ID" prop="vehicle_id"></el-table-column>

        <el-table-column label="维护描述" prop="description"></el-table-column>

        <el-table-column label="维护状态" prop="status">
          <template v-slot="scope">
            <el-tag type="info" v-if="scope.row.status === '维修中'" style="margin-right: 10px">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" min-width="120" align="center">
          <template #default="scope">
            <div class="btn-box">
              <el-button size="small" type="success" @click="completeMaintenance(scope.$index, scope.row)">
                完成维修
              </el-button>
              <el-button size="small" type="danger" @click="scrapVehicle(scope.$index, scope.row)">
                报废
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>

</template>

<script setup>
import { onMounted, ref, watch } from "vue";
import { service } from "../../network/Request.js";
import { debounce } from "lodash-es";
import { ElNotification, ElMessage } from "element-plus";

onMounted(() => {
  getData();
});
const maintenanceData = ref([]);
const searchLoading = ref(false);
const searchRange = ref("");
const dateRange = ref([]);

const getData = async () => {
  let res = await service.post("/vehicle/maintenance/list", sessionStorage.getItem("userId"));
  maintenanceData.value = res.data.result;
  if (res.data.result.length === 0) {
    ElNotification({
      title: "提示",
      message: "暂无数据",
      type: "warning",
      duration: 0
    });
  }
}

const completeMaintenance = async (index, row) => {
  let res = await service.post("/vehicle/maintenance/complete", {
    codeinfo: row.maintenance_id,
    userid: sessionStorage.getItem("userId")
  }
  );
  getData();
  if (res.data.code === 200) {
    ElNotification({
      title: "提示",
      message: "维修完成",
      type: "success",
      duration: 0
    });
    
  } else {
    ElNotification({
      title: "提示",
      message: "维修失败",
      type: "error",
      duration: 0
    });
  }
}

const scrapVehicle = async (index, row) => {
  let res = await service.post("/vehicle/maintenance/scrap", {
    codeinfo: row.maintenance_id,
    userid: sessionStorage.getItem("userId")
  }
  );
  getData();
  if (res.data.code === 200) {
    ElNotification({
      title: "提示",
      message: "报废成功",
      type: "success",
      duration: 0
    });
  
  } else {
    ElNotification({
      title: "提示",
      message: "报废失败",
      type: "error",
      duration: 0
    });
  }
}


</script>