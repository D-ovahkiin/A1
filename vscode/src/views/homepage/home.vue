<style scoped>
.header-btnbox {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-menu-vertical-demo {
  height: 100%;
  border-right: none;
}

.header-container {
  display: flex;
  flex-direction: column;
  justify-content: space-around;
  border-bottom: 1px solid #ccc;
  /* 设置边框颜色和粗细 */
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.aside-nav {
  height: 100%;
  background-color: #545c64;
}

.container {
  height: 100vh;
}

.el-menu-vertical-demo:not(.el-menu--collapse) {
  width: 200px;
  min-height: 400px;
}

.scrollbar-flex-content {
  display: flex;
}

.scrollbar-demo-item {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 35px;
  margin: 10px;
  text-align: center;
  border-radius: 4px;
  background: var(--el-color-danger-light-9);
  color: var(--el-color-danger);
}

.el-menu-title {
  height: 100px;
  line-height: 60px;
  display: flex;
  align-items: center;
}

.scrollbar-flex-content .el-tag {
  cursor: pointer;
  /* 默认情况下所有标签的光标都是指针 */
}

.scrollbar-flex-content .el-tag[closable="false"] {
  cursor: default;
  /* 不可关闭的标签光标为默认 */
}

.card {
  margin-bottom: 10px;
  max-width: 480px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 10px;
  font-size: 18px;
}
</style>

<template>
  <el-container class="container">
    <div class="aside-nav">
      <el-menu active-text-color="#ffd04b" background-color="#545c64" class="el-menu-vertical-demo" default-active="2"
        text-color="#fff" :collapse="isCollapse" collapse-transition title="驾校培训系统">
        <el-menu-item index="1">
          <template #title>
            <h1>驾校培训系统</h1>
          </template>
        </el-menu-item>
        <el-sub-menu index="2" v-if="v_student">
          <template #title>
            <el-icon>
              <UserFilled />
            </el-icon>
            <span>个人信息</span>
          </template>
          <el-menu-item-group>
            <el-menu-item index="2-1" @click="information">个人信息</el-menu-item>
            <el-menu-item index="2-2" @click="Student_registration">报名与缴费</el-menu-item>
            <el-menu-item index="2-3" @click="Learning_Record">学习记录</el-menu-item>
          </el-menu-item-group>
        </el-sub-menu>

        <el-sub-menu index="3" v-if="v_coach">
          <template #title>
            <el-icon>
              <UserFilled />
            </el-icon>
            <span>学员管理</span>
          </template>
          <el-menu-item index="3-1" @click="student_management">学员管理</el-menu-item>
          <el-menu-item index="3-2" @click="payment_record">支付记录</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="4" v-if="v_coach">
          <template #title>
            <el-icon>
              <UserFilled />
            </el-icon>
            <span>教练管理</span>
          </template>
          <el-menu-item index="4-1" @click="coach_management">教练管理</el-menu-item>
          <el-menu-item index="4-2" @click="coach_studentinformation">教练授课记录</el-menu-item>
          <el-menu-item index="4-3" @click="vehicle_reservation">车辆预约</el-menu-item>
          <el-menu-item index="4-4" @click="coach_confirm">学员预约确认</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="5" v-if="v_course">
          <template #title>
            <el-icon>
              <Notebook />
            </el-icon>
            <span>课程</span>
          </template>
          <el-menu-item index="5-1" @click="course_list">课程预约</el-menu-item>
          <el-menu-item index="5-2" @click="course_reservation">课程预约记录</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="6" v-if="v_vehicle">
          <template #title>
            <el-icon>
              <Tickets />
            </el-icon>
            <span>车辆</span>
          </template>
          <el-menu-item index="6-1" @click="vehicle_information">车辆管理</el-menu-item>
          <el-menu-item index="6-2" @click="vehicle_userecord">车辆调度记录</el-menu-item>
          <el-menu-item index="6-3" @click="vehicle_maintenance">车辆维护</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="7" v-if="v_payment">
          <template #title>
            <el-icon>
              <Coin />
            </el-icon>
            <span>考试模拟</span>
          </template>
          <el-menu-item index="7-1" @click="exam">考试</el-menu-item>
          <el-menu-item index="7-2" @click="exam_record">考试记录</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="8" v-if="v_management">
          <template #title>
            <el-icon>
              <Setting />
            </el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="8-1" @click="user_management">用户管理</el-menu-item>
          <el-menu-item index="8-2" @click="role_permissions">角色权限管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </div>
    <el-main>
      <el-container>
        <el-header class="header-container" style="height: 100px">
          <div class="header-btnbox">
            <div style="display: flex; align-items: center">
              <el-button @click="toggleCollapse" v-if="!isCollapse"><el-icon>
                  <Fold />
                </el-icon></el-button>
              <el-button @click="toggleCollapse" v-else><el-icon>
                  <Expand />
                </el-icon></el-button>
              <el-breadcrumb separator="/" style="margin-left: 20px">
                <el-breadcrumb-item v-for="(route, index) in breadcrumbStore" :key="index">
                  {{ route.label }}
                </el-breadcrumb-item>
              </el-breadcrumb>
            </div>
            <div style="padding: 20px">
              <el-badge :value="messageslength" class="item">
                <el-button @click="toggleDrawer">消息通知</el-button>
              </el-badge>
              <el-button @click="toggleout" style="margin-left: 20px">退出</el-button>
              <el-button v-if="nomessage" @click="changeMessagestatus">
                <el-icon>
                  <MuteNotification />
                </el-icon>
              </el-button>
              <el-button v-else @click="changeMessagestatus">
                <el-icon>
                  <Bell />
                </el-icon>
              </el-button>
            </div>
          </div>
          <div>
            <el-scrollbar>
              <div class="scrollbar-flex-content">
                <el-tag v-for="tag in tags" :key="tag.name" :closable="tag.label !== '首页'" :disable-transitions="false"
                  @click="navigateToTag(tag)" @close="handleClose(tag)" :type="tag.type" style="margin-right: 10px">
                  {{ tag.label }}
                </el-tag>
              </div>
            </el-scrollbar>
          </div>
        </el-header>
        <el-main>
          <router-view v-slot="{ Component }">
            <keep-alive :include="cachedview">
              <component :is="Component" />
            </keep-alive>
          </router-view>
        </el-main>
      </el-container>
    </el-main>
  </el-container>

  <el-drawer v-model="drawer" title="消息通知" style="font-size: 20px">
    <el-divider />
    <el-card v-for="(info, index) in messages" :key="index" class="card" @click="clickalert(info)">
      <template #header>
        <div class="card-header">
          <p>{{ info.overview }}</p>
          <span>{{ info.formattedDate }}</span>
        </div>
      </template>
      <p style="font-size: 14px">{{ info.detail }}</p>
    </el-card>
  </el-drawer>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ref, onMounted, computed } from "vue";
import useUserStore from "../../stores/counter";
import { ElNotification } from "element-plus";
import { service } from "../../network/Request.js";

//组件显示控制
const v_student = ref(false);
const v_coach = ref(false);
const v_course = ref(false);
const v_examination = ref(false);
const v_vehicle = ref(false);
const v_payment = ref(false);
const v_management = ref(false);

// 显示服务
const router = useRouter();
function ShowService() {
  const array = JSON.parse(sessionStorage.getItem("permissions")); //获取权限数组
  for (let i = 0; i < array.length; i++) {
    if (array[i] == "components:student") {
      v_student.value = true;
    }
    if (array[i] == "components:coach") {
      v_coach.value = true;
    }
    if (array[i] == "components:course") {
      v_course.value = true;
    }
    if (array[i] == "components:examination") {
      v_examination.value = true;
    }
    if (array[i] == "components:vehicle") {
      v_vehicle.value = true;
    }
    if (array[i] == "components:payment") {
      v_payment.value = true;
    }
    if (array[i] == "components:management") {
      v_management.value = true;
    }
  }
}


onMounted(() => {
  getMessage();
  ShowService();
});

// 通知状态管理
const nomessage = ref(false);
const changeMessagestatus = async () => {
  nomessage.value = !nomessage.value;
};

// 点击消息通知
const clickalert = async (info) => {
  const userid = sessionStorage.getItem("userId").trim();
  const rowid = info.rowid;
  await service.post("/alert/readMessage", {
    userid: userid,
    rowid: rowid,
  });
  getMessage();
  router.push(info.jumpaddress);
  drawer.value = !drawer.value;
};

//消息通知数量
const messageslength = ref(0);
const getMessage = async () => {
  const userid = sessionStorage.getItem("userId").trim();
  let res = await service.post("/alert/getMessagelength", userid);
  messageslength.value = res.data.result;
};

// 打开抽屉查看详情
const drawer = ref(false);
const messages = ref([]);
const toggleDrawer = async () => {
  drawer.value = !drawer.value;
  const userid = sessionStorage.getItem("userId").trim();
  let res = await service.post("/alert/getMessagedetail", userid);
  messages.value = res.data.result;
};

const cachedview = computed(() => {
  return useUserStore().cachedview;
});

// 侧边栏折叠
const isCollapse = ref(false);
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value;
};

//pinia状态管理
const { addTag, addBreadcrumb, removeBreadcrumb, removeTag } = useUserStore();
const store = useUserStore();
const tags = computed(() => store.tags);
const breadcrumbStore = computed(() => store.breadcrumbs);

const navigateToTag = (tag) => {
  if (tag.name === "首页") {
    router.push("/");
    removeBreadcrumb();
    return;
  }
  router.push(tag.path);
  removeBreadcrumb();
  addBreadcrumb({ path: tag.path, label: tag.label });
};

const handleClose = (tag) => {
  const breadcrumbsinfo = store.breadcrumbs;
  for (let i = breadcrumbsinfo.length - 1; i >= 0; i--) {
    if (breadcrumbsinfo[i].label === tag.label) {
      removeTag(tag);
      removeBreadcrumb();
      const lastTag_path = store.tags[store.tags.length - 1].path;
      const lastTag_name = store.tags[store.tags.length - 1].label;
      router.push(lastTag_path);
      if (lastTag_name === "首页") return;
      addBreadcrumb({ path: lastTag_path, label: lastTag_name });
      return;
    } else {
      removeTag(tag);
    }
  }
};

const toggleout = () => {
  sessionStorage.clear();
  router.push("/login");
};
const information = async () => {
  let res = await service.post("/getUserInfo", sessionStorage.getItem("userId"));
  if (res.data.result == 1) {
    router.push("/student_information");
    addTag({
      name: "student_information",
      path: "/student_information",
      label: "学员信息",
    });
  } else {
    router.push("/coach_information");
    addTag({
      name: "coach_information",
      path: "/coach_information",
      label: "教练信息",
    });
  }

  removeBreadcrumb();
  addBreadcrumb({ path: "/student_information", label: "个人信息" });
};
const student_paymentrecord = () => {
  router.push("/student_paymentrecord");
  addTag({
    name: "student_paymentrecord",
    path: "/student_paymentrecord",
    label: "学员支付记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/student_paymentrecord", label: "学员报名" });
};
const coach_information = () => {

  addTag({
    name: "coach_information",
    path: "/coach_information",
    label: "教练信息",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/coach_information", label: "教练信息" });
};
const coach_studentinformation = () => {
  router.push("/coach_studentinformation");
  addTag({
    name: "coach_studentinformation",
    path: "/coach_studentinformation",
    label: "教练授课记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/coach_studentinformation", label: "教练授课记录" });
};
const vehicle_reservation = () => {
  router.push("/vehicle_reservation");
  addTag({
    name: "vehicle_reservation",
    path: "/vehicle_reservation",
    label: "车辆预约",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/vehicle_reservation", label: "车辆预约" });
};
const course_list = () => {
  router.push("/course_list");
  addTag({ name: "course_list", path: "/course_list", label: "课程列表" });
  removeBreadcrumb();
  addBreadcrumb({ path: "/course_list", label: "课程列表" });
};
const course_reservation = () => {
  router.push("/course_reservation");
  addTag({
    name: "course_reservation",
    path: "/course_reservation",
    label: "课程预约记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/course_reservation", label: "课程预约记录" });
};
const examination_appointment = () => {
  router.push("/examination_appointment");
  addTag({
    name: "examination_appointment",
    path: "/examination_appointment",
    label: "考试预约",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/examination_appointment", label: "考试预约" });
};
const examination_results = () => {
  router.push("/examination_results");
  addTag({
    name: "examination_results",
    path: "/examination_results",
    label: "考试结果",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/examination_results", label: "考试结果" });
};
const vehicle_userecord = () => {
  router.push("/vehicle_userecord");
  addTag({
    name: "vehicle_userecord",
    path: "/vehicle_userecord",
    label: "车辆使用记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/vehicle_userecord", label: "车辆使用记录" });
};
const vehicle_maintenance = () => {
  router.push("/vehicle_maintenance");
  addTag({
    name: "vehicle_maintenance",
    path: "/vehicle_maintenance",
    label: "车辆维护记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/vehicle_maintenance", label: "车辆维护记录" });
};
const payment_record = () => {
  router.push("/payment_record");
  addTag({
    name: "payment_record",
    path: "/payment_record",
    label: "支付记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/payment_record", label: "支付记录" });
};

const coach_confirm = () => {
  router.push("/coach_confirm");
  addTag({
    name: "coach_confirm",
    path: "/coach_confirm",
    label: "学员预约确认",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/coach_confirm", label: "学员预约确认" });
};
const payment_statistics = () => {
  router.push("/payment_statistics");
  addTag({
    name: "payment_statistics",
    path: "/payment_statistics",
    label: "支付订单",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/payment_statistics", label: "支付订单" });
};
const user_management = () => {
  router.push("/user_management");
  addTag({
    name: "user_management",
    path: "/user_management",
    label: "用户管理",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/user_management", label: "用户管理" });
};
const role_permissions = () => {
  router.push("/role_permissions");
  addTag({
    name: "role_permissions",
    path: "/role_permissions",
    label: "角色权限管理",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/role_permissions", label: "角色权限管理" });
};
const vehicle_information = () => {
  router.push("/vehicle_information");
  addTag({
    name: "vehicle_information",
    path: "/vehicle_information",
    label: "车辆信息",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/vehicle_information", label: "车辆信息" });
};
const student_management = () => {
  router.push("/student_management");
  addTag({
    name: "student_management",
    path: "/student_management",
    label: "学员管理",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/student_management", label: "学员管理" });
};

const coach_management = () => {
  router.push("/coach_management");
  addTag({
    name: "coach_management",
    path: "/coach_management",
    label: "教练管理",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/coach_management", label: "教练管理" });
};
const Student_registration = () => {
  router.push("/student_registration");
  addTag({
    name: "student_registration",
    path: "/student_registration",
    label: "报名与缴费",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/student_registration", label: "报名与缴费" });
};
const Learning_Record = () => {
  router.push("/Learning_Record");
  addTag({
    name: "Learning_Record",
    path: "/Learning_Record",
    label: "学习记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/Learning_Record", label: "学习记录" });
};
const exam = () => {

  router.push("/exam");
  addTag({
    name: "exam",
    path: "/exam",
    label: "考试",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/exam", label: "考试" });
}

const exam_record = () => {
  router.push("/exam_record");
  addTag({
    name: "exam_record",
    path: "/exam_record",
    label: "考试记录",
  });
  removeBreadcrumb();
  addBreadcrumb({ path: "/exam_record", label: "考试记录" });
};

</script>