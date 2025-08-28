<style scoped>
.el-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-aside {
  height: 600px;
  padding: 10px;
}

.el-aside-container {
  padding: 10px;
  border: 1px solid rgb(204, 204, 204);
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}

.el-main {
  height: 600px;
  padding: 10px;
}

.UserInfo {
  display: flex;
  flex-direction: column;
  padding: 10px;
  margin-left: 20px;
}

.resetPassword {
  display: flex;
  flex-direction: column;
  margin-left: 20px;
}

.el-form-item {
  display: flex;
  flex-direction: row;
  justify-content: flex-start;
  margin-top: 20px;
}

.el-form-button {
  display: flex;
  flex-direction: row;
  justify-content: center;
  margin-top: 20px;
}
</style>

<template>
  <div>
    <el-container>
      <el-aside width="30%">
        <div class="el-aside-container">
          <div style="margin-left: 20px">
            <p>个人信息</p>
          </div>
          <el-divider></el-divider>
          <div style="display: flex; justify-content: center; margin-top: 20px">
            <el-avatar :size="100" :src="circleUrl" />
          </div>
          <div>
            <el-divider></el-divider>
            <p>用户名：{{ name }}</p>
            <el-divider></el-divider>
            <p>联系电话：{{ phone }}</p>
            <el-divider></el-divider>
            <p>报考项目：{{ license_type }}</p>
            <el-divider></el-divider>
            <p>身份证：{{ id_number }}</p>
          </div>
        </div>
      </el-aside>
      <el-main>
        <div class="el-aside-container">
          <div style="margin-left: 20px">
            <p>基本信息</p>
          </div>
          <el-divider></el-divider>
          <el-tabs v-model="activeName" class="demo-tabs">
            <el-tab-pane label="基本信息" name="first">
              <div class="UserInfo">
                <span style="margin-bottom: 10px">账号：{{ count }}</span>
                <span style="margin-bottom: 10px">姓名：{{ name }}</span>
                <span style="margin-bottom: 10px">学员编号:{{ student_id }}</span>
                <span style="margin-bottom: 10px">联系电话：{{ phone }}</span>
                <span style="margin-bottom: 10px">身份证：{{ id_number }}</span>
                <span style="margin-bottom: 10px">紧急联系人:{{ emergency_contact }}</span>
                <span style="margin-bottom: 10px">报考项目：{{ license_type }}</span> <span
                  style="margin-bottom: 10px">学习进度：{{ progress }}</span>
              </div>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="second">
              <el-form :model="regform" :rules="regrules" ref="formRef" class="resetPassword" label-width="120px">
                <div class="el-form-item">
                  <el-form-item prop="oldPassword" label="旧密码：">
                    <el-input v-model="form.oldPassword" placeholder="请输入旧密码" show-password
                      style="width: 400px"></el-input>
                  </el-form-item>
                </div>

                <el-form-item prop="newPassword" class="el-form-item" label="新密码：">
                  <el-input v-model="form.newPassword" placeholder="请输入新密码" show-password
                    style="width: 400px"></el-input>
                </el-form-item>

                <el-form-item prop="confirmNewPassword" class="el-form-item" label="确认新密码：">
                  <el-input v-model="form.confirmNewPassword" placeholder="请确认新密码" show-password
                    style="width: 400px"></el-input>
                </el-form-item>

                <div class="el-form-button">
                  <el-button type="primary" @click="resetPassword">确认修改</el-button>
                  <el-button @click="cancelResetPassword">取消</el-button>
                </div>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-main>
    </el-container>
  </div>
</template>
<script setup>
import { ElNotification } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import { service } from "../../network/Request.js";

const activeName = ref("first");
// 基本信息
const count = ref("");
const name = ref("");
const student_id = ref("");
const phone = ref("");
const id_number = ref("");
const license_type = ref("");
const circleUrl = ref("");
const emergency_contact = ref("");
const progress = ref("");
// 修改密码
const form = reactive({
  oldPassword: "",
  newPassword: "",
  confirmNewPassword: "",
});
const regform = ref(form);

// 验证规则
let checkPwd = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("密码不能为空!"));
  } else {
    if (value !== form.newPassword) {
      callback(new Error("两次密码输入不一致!"));
    } else {
      callback();
    }
  }
};

const regrules = reactive({
  oldPassword: [{ required: true, message: "请输入旧密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, max: 14, message: "密码长度是6-14位！", trigger: "blur" },
  ],
  confirmNewPassword: [{ validator: checkPwd, trigger: "blur" }],
});

onMounted(() => {
  finduserInformation();
});

// 获取用户信息
const finduserInformation = async () => {
  const userid = sessionStorage.getItem("userId");
  let res = await service.post("/student/Information", userid);
  count.value = res.data.result.count;
  name.value = sessionStorage.getItem("username");
  student_id.value = res.data.result.student_id;
  phone.value = res.data.result.phone;
  id_number.value = res.data.result.id_number;
  license_type.value = res.data.result.license_type;
  circleUrl.value = res.data.result.circleUrl;
  emergency_contact.value = res.data.result.emergency_contact;
  progress.value = res.data.result.progress;
};
// 修改密码
const resetPassword = async () => {
  if (form.newPassword !== form.confirmNewPassword) {
    alert("两次密码输入不一致!");
    return;
  } else if (form.oldPassword === "" && form.newPassword === "") {
    alert("密码不能为空!");
    return;
  }
  const name = sessionStorage.getItem("username");
  const oldpassword = form.oldPassword;
  const newpassword = form.newPassword;
  let res = await service.post("/system/resetPassword", {
    userid: sessionStorage.getItem("userId"),
    oldpassword,
    newpassword,
  });
  if (res.data.result.code === 200) {
    ElNotification({
      type: "success",
      message: res.data.result.msg,
    });
    activeName.value = "first";
  } else {
    ElNotification({
      type: "error",
      message: res.data.result.msg,
    });
  }
};
const cancelResetPassword = () => {
  activeName.value = "first";
};
</script>