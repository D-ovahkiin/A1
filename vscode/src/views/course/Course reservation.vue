<style scoped>
/* 保持原有样式不变 */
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
    <el-main>
      <el-table :data="tableData" style="width: 100%">
        <!-- 序号列 -->
        <el-table-column prop="index" label="" width="70">
          <template #default="scope">
            {{ scope.$index + 1 }}
          </template>
        </el-table-column>

        <!-- 预约ID -->
        <el-table-column label="预约ID" width="280" prop="appointment_id" align="center">
        </el-table-column>

        <!-- 课程名称（需要后端关联查询） -->
        <el-table-column label="课程名称" width="300" prop="course_name" align="center">
        </el-table-column>

        <!-- 预约日期 -->
        <el-table-column label="预约日期" width="250" prop="date" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.date) }}
          </template>
        </el-table-column>

        <!-- 时间段 -->
        <el-table-column label="时间段" width="280" prop="timeSlot" align="center">
          <template #default="scope">
            {{ parseTimeSlot(scope.row.timeSlot) }}
          </template>
        </el-table-column>

        <!-- 预约状态 -->
        <el-table-column label="状态" width="220" prop="status" align="center">
          <template #default="scope">
            <el-tag :type="statusStyle(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 预约教练（需要后端关联查询） -->
        <el-table-column label="预约教练" width="250" prop="instructor_name" align="center">
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column fixed="right" label="操作" min-width="120" align="center">
          <template #default="scope">
            <div class="btn-box" style="display: flex; justify-content: center;">
              <el-button size="small" type="warning" @click="handleCancel(scope.row)"
                :disabled="scope.row.status !== '待确认'" v-if="v_cancel">
                取消预约
              </el-button>
              <el-button size="small" type="primary" @click="handlefinish(scope.row)"
                :disabled="scope.row.status !== '已确认'" v-if="v_cancel">
                结束上课
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage, ElNotification } from "element-plus";
import service from "@/network/Request";
import dayjs from "dayjs";

// 预约列表数据
const tableData = ref([]);

// 权限控制
const v_cancel = ref(false);

onMounted(() => {
  fetchAppointments();
  checkPermissions();
});

// 获取预约列表
const fetchAppointments = async (row) => {
  try {
    const res = await service.post("/appointments/list",
      sessionStorage.getItem("userId")
    );
    tableData.value = res.data.result;
  } catch (error) {
    ElMessage.error("获取预约列表失败");
  }
};

// 日期格式化
const formatDate = (dateStr) => {
  return dayjs(dateStr).format("YYYY-MM-DD");
};

// 时间段解析
const parseTimeSlot = (slot) => {
  const map = {
    morning: "08:00 - 12:00",
    afternoon: "13:00 - 17:00",
    night: "18:00 - 21:00"
  };
  return map[slot] || slot;
};

// 状态样式
const statusStyle = (status) => {
  const styleMap = {
    "待确认": "warning",
    "已确认": "success",
    "已驳回": "danger",
    "已完成": ""
  };
  return styleMap[status] || "";
};

// 取消预约
const handleCancel = async (row) => {
  try {
    const res = await service.post("/appointments/cancel", {
      userid: sessionStorage.getItem("userId"),
      codeinfo: row.appointment_id
    });

    if (res.data.code === 200) {
      ElNotification.success("预约已取消");
      // 刷新列表
      await fetchAppointments();
    }
  } catch (error) {
    ElNotification.error("取消失败");
  }
};

// 结束上课
const handlefinish = async (row) => {
  try {
    const res = await service.post("/appointments/finish", {
      userid: sessionStorage.getItem("userId"),
      codeinfo: row.appointment_id
    });

    if (res.data.code === 200) {
      ElNotification.success("上课已结束,期待下次的预约");
      // 刷新列表
      await fetchAppointments();
    }
  } catch (error) {
    ElNotification.error("操作失败");
  }
};

// 权限检查
const checkPermissions = () => {
  const permissions = JSON.parse(sessionStorage.getItem("permissions"));
  v_cancel.value = permissions.includes("appointment:cancel");
};
</script>