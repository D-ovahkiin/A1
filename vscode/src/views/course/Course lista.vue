<template>
  <el-container>
    <el-header>
      <div>
        <el-button type="primary" @click="handleAdd">
          <el-icon style="margin-right: 10px">
            <Plus />
          </el-icon>
          新增课程
        </el-button>
      </div>
    </el-header>
    <el-divider></el-divider>
    <el-main>
      <el-table :data="tableData" style="width: 100%">
        <el-table-column label="课程种类" width="280">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <span style="margin-left: 10px">{{ scope.row.course_name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="课程描述" width="300">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <span style="margin-left: 10px">{{ scope.row.description }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="课程时长" width="280" prop="duration">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <span style="margin-left: 10px">{{ scope.row.duration }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="课程难度" width="280">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <el-rate v-model="scope.row.price" :max="5" :allow-half="true" disabled show-score
                style="margin-left: 10px" />
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作类型" fixed="right" min-width="320">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.$index, scope.row)" v-if="v_editcourse">
              编辑
            </el-button>
            <el-button size="small" type="primary" @click="handleReserve(scope.$index, scope.row)">
              预约
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.$index, scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>

  <el-dialog v-model="dialogVisible" width="550px" @close="cleanform">
    <span style="font-size: 16px">{{ dialogtitle }}</span>
    <el-divider></el-divider>
    <el-container>
      <el-main style="display: flex; justify-content: center; align-items: center">
        <el-form ref="form" label-width="100px">
          <el-form-item label="课程名称" prop="course_name">
            <el-input v-model="course_name" style="width: 340px"></el-input>
          </el-form-item>
          <el-form-item label="课程描述" prop="description">
            <el-input v-model="description" style="width: 340px"></el-input>
          </el-form-item>
          <el-form-item label="课程时长" prop="duration">
            <el-input v-model="duration" style="width: 340px"></el-input>
          </el-form-item>
          <el-form-item label="课程难度" prop="price">
            <el-rate v-model="price" :max="5" :allow-half="true" show-score style="width: 340px" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="remark" style="width: 340px" :rows="4" type="textarea"></el-input>
          </el-form-item>
        </el-form>
      </el-main>
      <el-footer style="display: flex; justify-content: flex-end">
        <div>
          <el-button type="primary" @click="handleSubmit" v-if="submitstatus">提交</el-button>
          <el-button type="primary" @click="handledit" v-else>确定编辑</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </el-footer>
    </el-container>
  </el-dialog>

  <el-dialog v-model="reserveDialogVisible" width="550px" @close="cleanReserveForm">
    <span style="font-size: 16px">课程预约</span>
    <el-divider></el-divider>
    <el-container>
      <span style="font-size: 24px; display: flex; justify-content: center; align-items: center;">预约科目：{{ appointcourse
        }}</span>
      <el-main style="display: flex; justify-content: center; align-items: center">
        <el-form ref="reserveForm" label-width="100px">
          <el-form-item label="预约日期" prop="reserveDate">
            <el-date-picker v-model="reserveDate" type="date" placeholder="选择日期" style="width: 340px"
              value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="时间段" prop="timeSlot">
            <el-select v-model="timeSlot" placeholder="请选择时间段" style="width: 340px">
              <el-option v-for="item in timeSlots" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="选择教练" prop="coach">
            <el-select v-model="selectedCoach" placeholder="请选择教练" style="width: 340px">
              <el-option v-for="coach in coaches" :key="coach.id" :label="coach.name" :value="coach.id" />
            </el-select>
          </el-form-item>
        </el-form>
      </el-main>
      <el-footer style="display: flex; justify-content: flex-end">
        <div>
          <el-button type="primary" @click="submitReservation">提交预约</el-button>
          <el-button @click="cancelReservation">取消</el-button>
        </div>
      </el-footer>
    </el-container>
  </el-dialog>
</template>

<script setup>
import { ref, watch, reactive, onMounted, toRefs, computed } from "vue";
import { service } from "../../network/Request.js";
import { debounce } from "lodash-es";
import { ElNotification, ElMessage } from "element-plus";

onMounted(() => {
  getTableData();
  ShowService();
});

const dialogtitle = ref("新增课程");
const appointcourse = ref("");
const submitstatus = ref(false);
const dialogVisible = ref(false);
const handleAdd = async () => {
  submitstatus.value = true;
  dialogtitle.value = "新增课程";
  cleanform();
  dialogVisible.value = true;
};

const cleanform = () => {
  course_name.value = "";
  description.value = "";
  duration.value = "";
  price.value = 0;
  remark.value = "";
};

const course_name = ref("");
const description = ref("");
const duration = ref("");
const price = ref(0);
const remark = ref("");

const handleEdit = (index, row) => {
  submitstatus.value = false;
  dialogtitle.value = "编辑课程";
  dialogVisible.value = true;
  course_name.value = row.course_name;
  description.value = row.description;
  duration.value = row.duration;
  price.value = row.price;
  remark.value = row.remark;
};

const tableData = ref([]);
const getTableData = async () => {
  const session = sessionStorage.getItem("userId");
  let res = await service.post("/courses/list", session);
  tableData.value = res.data.result;
};

const userid = ref(sessionStorage.getItem("userId"));
const handleSubmit = async () => {
  let res = await service.post("/courses/add", {
    userid: userid.value,
    course_name: course_name.value,
    description: description.value,
    duration: duration.value,
    price: parseFloat(price.value.toFixed(1)),
    remark: remark.value,
  });
  if (res.data.code === 200) {
    ElNotification({
      message: "操作成功",
      type: "success",
      duration: 2000,
    });
    dialogVisible.value = false;
    getTableData();
  }
};

const cancel = () => {
  dialogVisible.value = false;
  cleanform();
};

const handleDelete = async (index, row) => {
  const name = row.course_name;
  let res = await service.post("/courses/delete", {
    userid: userid.value,
    codeinfo: name,
  });
  if (res.data.code === 200) {
    ElMessage({
      message: "操作成功",
      type: "success",
      duration: 2000,
    });
    getTableData();
  } else {
    ElMessage({
      message: res.data.msg,
      type: "error",
      duration: 2000,
    });
  }
};

const handledit = async () => {
  let res = await service.post("/courses/edit", {
    userid: userid.value,
    course_name: course_name.value,

    description: description.value,
    duration: duration.value,
    price: parseFloat(price.value.toFixed(1)),
    remark: remark.value,
  });
  if (res.data.code === 200) {
    ElNotification({
      message: "操作成功",
      type: "success",
      duration: 2000,
    });
    dialogVisible.value = false;
    getTableData();
  }
};

const reserveDialogVisible = ref(false);
const reserveDate = ref("");
const timeSlot = ref("");
const selectedCoach = ref("");
const currentCourse = ref(null);
const coaches = ref([]);
const timeSlots = ref([
  { value: "morning", label: "上午（8:00-12:00）" },
  { value: "afternoon", label: "下午（13:00-17:00）" },
  { value: "night", label: "晚上（18:00-21:00）" }
]);

const handleReserve = async (index, row) => {
  currentCourse.value = row;
  appointcourse.value = row.course_name;
  try {
    let res = await service.post("/coach/getlist", userid.value);
    coaches.value = res.data.result.map(c => ({
      id: c.instructor_id,
      name: c.full_name
    }));
    reserveDialogVisible.value = true;
  } catch (error) {
    ElMessage.error("获取教练列表失败");
  }
};

const cleanReserveForm = () => {
  reserveDate.value = "";
  timeSlot.value = "";
  selectedCoach.value = "";
};

const submitReservation = async () => {
  if (!reserveDate.value || !timeSlot.value || !selectedCoach.value) {
    ElMessage.warning("请填写完整的预约信息");
    return;
  }
  try {
    const res = await service.post("/reservation/create", {
      item: appointcourse.value,
      courseId: currentCourse.value.id,
      userid: userid.value,
      coachId: selectedCoach.value,
      date: reserveDate.value,
      timeSlot: timeSlot.value
    });
    if (res.data.result.code === 200) {
      ElNotification.success("预约成功");
      reserveDialogVisible.value = false;
    } else {
      ElNotification.error(res.data.result.msg);
    }
  } catch (error) {
    ElNotification.error("预约失败");
  }
};

const cancelReservation = () => {
  reserveDialogVisible.value = false;
  cleanReserveForm();
};

const v_editcourse = ref(false);
const ShowService = () => {
  const array = JSON.parse(sessionStorage.getItem("permissions"));
  for (let i = 0; i < array.length; i++) {
    if (array[i] === "edit:course") {
      v_editcourse.value = true;
    }
  }
};
</script>

<style scoped>
.el-header {
  display: flex;
  align-items: center;
}
</style>