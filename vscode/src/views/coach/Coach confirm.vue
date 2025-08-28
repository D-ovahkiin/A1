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
      <!-- 搜索条件部分保持不变 -->
    </el-header>
    <el-divider></el-divider>
    <el-main>
      <el-text size="large">学员预约确认</el-text>
      <el-table :data="confirmData" style="width: 100%; height: 550px">
        <!-- 预约ID -->
        <el-table-column label="预约ID" prop="appointment_id" width="280"></el-table-column>

        <!-- 预约日期 -->
        <el-table-column label="预约日期" width="250">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <el-icon>
                <timer />
              </el-icon>
              <span style="margin-left: 10px">{{ formatDate(scope.row.date) }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 学员ID -->
        <el-table-column label="学员ID" prop="student_name" width="220"></el-table-column>

        <!-- 时间段 -->
        <el-table-column label="时间段" width="280">
          <template #default="scope">
            {{ parseTimeSlot(scope.row.timeSlot) }}
          </template>
        </el-table-column>

        <!-- 课程ID -->
        <el-table-column label="课程ID" prop="course_name" width="320"></el-table-column>

        <!-- 状态 -->
        <el-table-column label="状态" width="220">
          <template #default="scope">
            <el-tag type="warning">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>

        <!-- 项目 -->
        <el-table-column label="项目" prop="course_name" width="220">
          <template #default="scope">
            {{ scope.row.item || '无' }}
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column label="操作" align="right" fixed="right" width="320">
          <template #default="scope">
            <el-button size="small" type="success" @click="confirm(scope.row)" :disabled="scope.row.status !== '待确认'">
              通过预约
            </el-button>

            <el-button size="small" type="danger" @click="refuse(scope.row)" :disabled="scope.row.status !== '待确认'">
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { service } from "../../network/Request.js";
import dayjs from "dayjs";
import { ElNotification } from "element-plus";

// 添加日期格式化方法
const formatDate = (dateStr) => {
  return dayjs(dateStr).format("YYYY-MM-DD");
};

// 添加时间段解析方法
const parseTimeSlot = (slot) => {
  const timeMap = {
    morning: "08:00 - 12:00",
    afternoon: "13:00 - 17:00",
    night: "18:00 - 21:00"
  };
  return timeMap[slot] || slot;
};

// 获取预约数据
const confirmData = ref([]);
const getConfirmList = async () => {
  try {
    const coachId = sessionStorage.getItem("userId");
    const res = await service.post("/coach/confirmlist", sessionStorage.getItem("userId"));

    confirmData.value = res.data.result
      .filter(item => item.status === "待确认")
  } catch (error) {
    ElNotification.error("获取预约列表失败");
  }
};


// 通过预约
const confirm = async (row) => {
  try {
    const res = await service.post("/coach/confirm", {
      codeinfo: row.appointment_id,
      userid: sessionStorage.getItem("userId")
    });

    if (res.data.code === 200) {
      ElNotification.success("预约已确认,请尽快安排上课");
      // 刷新列表
      await getConfirmList();
    }
  } catch (error) {
    ElNotification.error("操作失败");
  }
};

// 拒绝预约
const refuse = async (row) => {
  try {
    const res = await service.post("/coach/refuse", {
      codeinfo: row.appointment_id,
      userid: sessionStorage.getItem("userId")
    });

    if (res.data.code === 200) {
      ElNotification.success("预约已拒绝");
      await getConfirmList();
    }
  } catch (error) {
    ElNotification.error("操作失败");
  }
};

onMounted(() => {
  getConfirmList();
});
</script>