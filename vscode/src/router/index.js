import { createRouter, createWebHashHistory } from "vue-router";
import login from "../views/homepage/login.vue";
import home from "../views/homepage/home.vue";
import test from "../components/test.vue";

import student_information from "../views/student/Student information.vue";
import student_paymentrecord from "../views/student/Student paymentrecord.vue";
import coach_information from "../views/coach/Coach information.vue";
import coach_studentinformation from "../views/coach/Coach student information.vue";
import coach_confirm from "../views/coach/Coach confirm.vue";
import vehicle_reservation from "../views/coach/Vehicle reservation.vue";
import course_list from "../views/course/Course lista.vue";
import course_reservation from "../views/course/Course reservation.vue";
import examination_appointment from "../views/examination/Examination appointment.vue";
import examination_results from "../views/examination/Examination results.vue";
import vehicle_information from "../views/vehicle/Vehicle information.vue";
import vehicle_userecord from "../views/vehicle/Vehicle use record.vue";
import vehicle_maintenance from "../views/vehicle/Vehicle maintenance.vue";
import payment_record from "../views/payment/Payment record.vue";
import payment_statistics from "../views/payment/Payment statistics.vue";
import user_management from "../views/systems/User management.vue";
import role_permissions from "../views/systems/Role permissions.vue";
import student_management from "../views/systems/Student management.vue";
import coach_management from "../views/systems/Coach management.vue";
import student_registration from "../views/student/student_registration.vue";
import Learning_Record from "../views/student/Learning_Record.vue";
import exam from "../views/exam/exam.vue";
import examdetail from "../views/exam/examdetail.vue";
import ExamResult from "../views/exam/ExamResult.vue";
import exam_record from "../views/exam/examRecord.vue";

const routes = [
  {
    path: "/",
    name: "home",
    component: home,
    meta: { requiresAuth: true },
    children: [
      {
        path: "student_information",
        name: "student_information",
        component: student_information,
      },
      {
        path: "student_paymentrecord",
        name: "student_paymentrecord",
        component: student_paymentrecord,
      },
      {
        path: "coach_information",
        name: "coach_information",
        component: coach_information,
      },
      {
        path: "coach_studentinformation",
        name: "coach_studentinformation",
        component: coach_studentinformation,
      },
      {
        path: "coach_confirm",
        name: "coach_confirm",
        component: coach_confirm,
      },
      {
        path: "vehicle_reservation",
        name: "vehicle_reservation",
        component: vehicle_reservation,
      },
      {
        path: "course_list",
        name: "course_list",
        component: course_list,
      },
      {
        path: "course_reservation",
        name: "course_reservation",
        component: course_reservation,
      },
      {
        path: "examination_appointment",
        name: "examination_appointment",
        component: examination_appointment,
      },
      {
        path: "examination_results",
        name: "examination_results",
        component: examination_results,
      },
      {
        path: "vehicle_information",
        name: "vehicle_information",
        component: vehicle_information,
      },
      {
        path: "vehicle_information",
        name: "vehicle_information",
        component: vehicle_information,
      },
      {
        path: "vehicle_userecord",
        name: "vehicle_userecord",
        component: vehicle_userecord,
      },
      {
        path: "vehicle_maintenance",
        name: "vehicle_maintenance",
        component: vehicle_maintenance,
      },
      {
        path: "payment_record",
        name: "payment_record",
        component: payment_record,
      },
      {
        path: "payment_statistics",
        name: "payment_statistics",
        component: payment_statistics,
      },
      {
        path: "user_management",
        name: "user_management",
        component: user_management,
      },
      {
        path: "role_permissions",
        name: "role_permissions",
        component: role_permissions,
      },
      {
        path: "student_management",
        name: "student_management",
        component: student_management,
      },
      {
        path: "coach_management",
        name: "coach_management",
        component: coach_management,
      },
      {
        path: "student_registration",
        name: "student_registration",
        component: student_registration,
      },
      {
        path: "Learning_Record",
        name: "Learning_Record",
        component: Learning_Record,
      },
      {
        path: "exam",
        name: "exam",
        component: exam,
      },
      {
        path: "examdetail",
        name: "examdetail",
        component: examdetail,
      },
      {
        path: "ExamResult",
        name: "ExamResult",
        component: ExamResult,
      },
      {
        path: "exam_record",
        name: "exam_record",
        component: exam_record,
      },
    ],
  },
  {
    path: "/login",
    name: "login",
    component: login,
  },
  {
    path: "/test",
    name: "test",
    component: test,
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const isLoggedIn = sessionStorage.getItem("userId");
  if (to.matched.some((record) => record.meta.requiresAuth)) {
    if (!isLoggedIn) {
      alert("请先登录"); // 弹出提示
      next("/login"); // 如果未登录，重定向到登录页面
    } else {
      next(); // 如果已登录，继续访问目标页面
    }
  } else {
    next(); // 不需要认证的页面直接访问
  }
});

export default router;
