<style scoped>
.el-main-history-header {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
}

.el-main-history-header-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}

.el-table .danger-row {
  --el-table-tr-bg-color: var(--el-color-danger-light-1);
}
</style>

<template>
  <el-container>
    <el-header class="el-main-history-header">
      <div class="el-main-history-header-item">
        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">关键词搜索:</el-text>
          <el-input v-model="searchRange" placeholder="请输入教练名称或车牌号查询对应记录" style="width: 200px"></el-input>
        </div>

        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">日期:</el-text>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
            end-placeholder="结束日期" />
        </div>
      </div>
      <div>
        <el-button style="margin-left: 20px; width: 70px" type="primary" @click="searchHistory">搜索</el-button>
        <el-button style="margin-left: 20px; width: 90px" @click="clearSearch">清除搜索条件</el-button>
      </div>
    </el-header>
    <el-divider></el-divider>
    <el-main>
      <el-table :data="tableData" style="width: 100%" :row-class-name="tableRowClassName">
        <el-table-column prop="usage_id" label="使用记录ID" width="200" align="center" />
        <el-table-column prop="vehicle_id" label="车牌号" width="200" align="center" />
        <el-table-column prop="user_id" label="使用用户" width="200" align="center" />
        <el-table-column prop="start_time" label="开始时间" width="200" align="center" />
        <el-table-column prop="end_time" label="结束时间" width="200" align="center" />
      </el-table>
    </el-main>
  </el-container>
</template>

<script setup>
import { onMounted, ref, watch } from "vue";
import { service } from "../../network/Request.js";

onMounted(() => {
  getHistory();
});

// 获取车辆使用记录数据
const tableData = ref([]);
const getHistory = async () => {
  let res = await service.post("/vehicle/getHistory",sessionStorage.getItem("userId"));
  tableData.value = res.data.result.map((item) => {
    return {
      ...item,
      start_time: item.start_time.replace("T", " "),
      end_time: item.end_time.replace("T", " "),
    };
  });
};

// 设置 table 行样式
const tableRowClassName = ({ row, rowIndex }) => {
  // 根据需要设置行样式
  return "";
};

// 设置日期范围
const dateRange = ref([]);
const startDate = ref("");
const endDate = ref("");

watch(dateRange, (newVal) => {
  if (newVal?.length == 2) {
    const [start, end] = newVal;
    startDate.value = start.toISOString().split("T")[0]; // 'YYYY-MM-DD'
    endDate.value = end.toISOString().split("T")[0]; // 'YYYY-MM-DD'
  } else {
    startDate.value = "";
    endDate.value = "";
  }
});

// 搜索车辆使用记录
const searchRange = ref("");
const searchHistory = async () => {
  if (searchRange.value === "" && dateRange.value === "") {
    getHistory();
    return;
  }
  if (dateRange.value === "") {
    dateRange.value = [{ start: "", end: "" }];
  }
  let res = await service.post("/inventory/searchHistory", {
    searchRange: searchRange.value,
    startDate: startDate.value,
    endDate: endDate.value,
  });
  tableData.value = res.data.result.map((item) => {
    return {
      ...item,
      start_time: item.start_time.replace("T", " "),
      end_time: item.end_time.replace("T", " "),
    };
  });
};

// 清除搜索条件
const clearSearch = () => {
  searchRange.value = "";
  dateRange.value = [];
};
</script>