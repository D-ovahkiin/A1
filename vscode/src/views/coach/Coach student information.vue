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

.el-container {
  padding: 20px;
  margin: 10px;
  position: relative;
  top: 30px;
  width: 100%;
  height: 80%;
  min-height: 550px;
}

.el-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-main {
  min-height: 600px;
}

.el-table-column {
  display: flex;
  justify-content: center;
  align-items: center;
}

.el-table .el-table__row {
  min-height: 150px;
}

.el-form-item {
  display: flex;
  justify-content: center;
  align-items: center;
}

.el-input {
  width: 400px;
}

.avatar-uploader {
  width: 178px;
  height: 178px;
  display: block;
  border-radius: 6px;
  border: 1px dashed #8f8c8c;
  text-align: center;
  cursor: pointer;
  object-fit: cover;
}

.btn-box {
  display: flex;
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

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.avatar-uploader:hover {
  border-color: #212222;
}

.edit-img {
  width: 100px;
  height: 100px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 6px;
  border: 1px dashed #8f8c8c;
  text-align: center;
  cursor: pointer;
  object-fit: cover;
}

.img-item {
  width: 100px;
  height: 100px;
}

.img-item:hover {
  width: 120px;
  height: 120px;
}
</style>

<template>
  <el-container>
    <el-header class="el-main-header">
      <div class="el-main-header-item">
        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">关键词搜索:</el-text>
          <el-input v-model="searchKeyword" placeholder="输入学员名称或课程名称" style="width: 200px"></el-input>
        </div>

        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">预约日期:</el-text>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
            end-placeholder="结束日期" value-format="YYYY-MM-DD" />
        </div>

        <el-button style="margin-left: 20px; width: 70px" type="primary" @click="searchAppointments">搜索</el-button>

        <el-button style="margin-left: 20px; width: 90px" @click="clearSearch">清除条件</el-button>
      </div>
    </el-header>

    <el-main>
      <el-table :data="filteredData" style="width: 100%">
        <!-- 序号列 -->
        <el-table-column label="#" width="70" align="center">
          <template #default="scope">
            {{ scope.$index + 1 }}
          </template>
        </el-table-column>

        <!-- 预约ID -->
        <el-table-column label="预约ID" prop="appointment_id" width="180" align="center"></el-table-column>

        <!-- 学员信息 -->
        <el-table-column label="学员姓名" prop="student_name" width="120" align="center"></el-table-column>

        <!-- 课程信息 -->
        <el-table-column label="课程名称" prop="item" width="200" align="center"></el-table-column>

        <!-- 预约日期 -->
        <el-table-column label="预约日期" width="150" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.date) }}
          </template>
        </el-table-column>

        <!-- 时间段 -->
        <el-table-column label="时间段" width="150" align="center">
          <template #default="scope">
            {{ parseTimeSlot(scope.row.timeSlot) }}
          </template>
        </el-table-column>

        <!-- 状态 -->
        <el-table-column label="状态" width="120" align="center">
          <template #default="scope">
            <el-tag type="success">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column fixed="right" label="操作" width="180" align="center">
          <template #default="scope">
            <el-button size="small" type="info" @click="viewDetails(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { ElMessage } from "element-plus";
import service from "@/network/Request";
import dayjs from "dayjs";

// 数据相关
const rawData = ref([]); // 原始数据
const searchKeyword = ref(""); // 搜索关键词
const dateRange = ref([]); // 日期范围

// 格式化日期
const formatDate = (dateStr) => {
  return dayjs(dateStr).format("YYYY-MM-DD");
};

// 解析时间段
const parseTimeSlot = (slot) => {
  const timeMap = {
    morning: "上午 (08:00-12:00)",
    afternoon: "下午 (13:00-17:00)",
    night: "晚上 (18:00-21:00)"
  };
  return timeMap[slot] || "未知时间段";
};

// 获取数据
const fetchData = async () => {
  try {
    const res = await service.post("/appointments/completed",
      sessionStorage.getItem("userId")
    );

    // 假设返回数据包含关联的学员姓名
    rawData.value = res.data.result
      .filter(item => item.status === "已完成")
      .map(item => ({
        ...item,
        student_name: item.student?.name || "未知学员"
      }));

  } catch (error) {
    ElMessage.error("获取数据失败");
  }
};

// 过滤后的数据
const filteredData = computed(() => {
  return rawData.value.filter(item => {
    // 关键词匹配
    const keywordMatch =
      item.student_name.includes(searchKeyword.value) ||
      item.item.includes(searchKeyword.value);

    // 日期范围匹配
    let dateMatch = true;
    if (dateRange.value?.length === 2) {
      const [start, end] = dateRange.value;
      const appointDate = dayjs(item.date);
      dateMatch = appointDate.isAfter(start) && appointDate.isBefore(end);
    }

    return keywordMatch && dateMatch;
  });
});

// 搜索处理
const searchAppointments = () => {
  // 计算属性自动更新，无需额外处理
};

// 清空搜索
const clearSearch = () => {
  searchKeyword.value = "";
  dateRange.value = [];
};

// 查看详情
const viewDetails = (row) => {
  console.log("查看详情:", row);
  // 这里可以添加查看详情的逻辑
};

onMounted(() => {
  fetchData();
});
</script>