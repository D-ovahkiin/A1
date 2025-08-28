<style scoped>
/* 新增左侧标题容器样式 */
.title-container {
  position: absolute;
  left: 10%;
  top: 50%;
  transform: translateY(-50%);
  width: 35%;
  text-align: center;
}

/* 主标题样式 */
.main-title {
  font-size: 3.5rem;
  color: #2c3e50;
  font-weight: bold;
  margin-bottom: 1rem;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.sub-title {
  font-size: 1.2rem;
  color: #7f8c8d;
  letter-spacing: 2px;
}

/* 修改原有登录容器定位 */
.login {
  position: absolute;
  right: 15%;
  /* 移除原来的 left:15% */
}

.el-header {
  min-height: 100px;
  background-color: #caccce;
}

.el-main {
  min-height: 700px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.login {
  height: 450px;
  width: 450px;
  margin: 0 auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background-color: white;
  position: relative;
  left: 15%;
}

.Sidentifybox {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}

.btnbox {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}

.loginform {
  animation: loginform 1s 1;
}

@keyframes loginform {
  0% {
    opacity: 0;
    transform: translate(200px, 0);
  }

  30% {
    opacity: 0;
  }

  100% {
    opacity: 1;
    transform: translate(0, 0);
  }
}

.signupform {
  animation: signform 1s 1;
}

@keyframes signupform {
  0% {
    opacity: 0;
    transform: translate(200px, 0);
  }

  30% {
    opacity: 0;
  }

  100% {
    opacity: 1;
    transform: translate(0, 0);
  }
}
</style>

<template>
  <el-header> </el-header>
  <el-main style="background-color: #f0f2f5; position: relative;"> <!-- 添加相对定位 -->
    <!-- 新增左侧标题 -->
    <div class="title-container">
      <h1 class="main-title">XX驾校管理系统</h1>
      <p class="sub-title">DRIVING SCHOOL MANAGEMENT SYSTEM</p>
    </div>

    <div class="login">
      <el-form class="loginform" :style="{ display: loginupDisplay }" :model="state" :rules="rules" ref="ruleFormRef">
        <div class="form_input">
          <h1>登录</h1>
          <el-form-item prop="logininputuser">
            <el-input v-model="state.logininputuser" style="width: 240px" placeholder="请输入用户名" clearable>
              <template #prefix>
                <el-icon>
                  <user />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="logininputpassword">
            <el-input v-model="state.logininputpassword" style="width: 240px" type="password" placeholder="请输入密码"
              show-password>
              <template #prefix>
                <el-icon>
                  <Lock />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <div class="btnbox">
            <el-button @click="switchlogin()">去注册</el-button>
            <el-button @click="login()">登录</el-button>
          </div>
        </div>
      </el-form>

      <div class="sign">
        <el-form class="signupform" :style="{ display: signupDisplay }" :model="state" :rules="rules" ref="ruleFormRef">
          <div class="form_input">
            <h1>注册</h1>
            <el-form-item prop="signupinputuser">
              <el-input v-model="state.signupinputuser" style="width: 240px" placeholder="请输入用户名" clearable>
                <template #prefix>
                  <el-icon>
                    <user />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="signupinputpassword">
              <el-input v-model="state.signupinputpassword" style="width: 240px" type="password" placeholder="请输入密码"
                show-password>
                <template #prefix>
                  <el-icon>
                    <Lock />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="rePassword">
              <el-input v-model="state.rePassword" style="width: 240px" type="password" placeholder="请确认密码"
                show-password>
                <template #prefix>
                  <el-icon>
                    <Lock />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="inputphone">
              <el-input v-model="state.inputphone" style="width: 240px" type="email" placeholder="请输入电话号码">
                <template #prefix>
                  <el-icon>
                    <Message />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>

            <div class="btnbox">
              <el-button class="btn" @click="switchsignup()">去登录</el-button>
              <el-button class="btn" @click="signup()">注册</el-button>
            </div>
          </div>
        </el-form>
      </div>
    </div>
  </el-main>
</template>

<script setup>
import { ref, reactive, getCurrentInstance } from "vue";
import { service } from "../../network/Request.js";
import { ElNotification } from "element-plus";
import router from "@/router";
import { ElMessageBox } from "element-plus";
const { proxy } = getCurrentInstance();
const state = reactive({
  logininputuser: "",
  logininputpassword: "",
  signupinputuser: "",
  signupinputpassword: "",
  inputphone: "",
  signupcheck: "",
  rePassword: "",
});


// 验证密码是否一致
const validatePass = (rule, value, callback) => {
  if (value !== state.signupinputpassword) {
    callback(new Error('两次输入的密码不一致'));
  } else {
    callback();
  }
};

// 定义验证规则
const rules = reactive({
  logininputuser: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在 3 到 20 个字符之间', trigger: 'blur' },
  ],
  logininputpassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在 6 到 20 个字符之间', trigger: 'blur' },
  ],
  signupinputuser: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在 3 到 20 个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9]+$/, message: '用户名只能包含英文和数字', trigger: 'blur' }
  ],
  signupinputpassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在 6 到 20 个字符之间', trigger: 'blur' },
  ],
  rePassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validatePass, trigger: 'blur' }
  ],
  inputphone: [
    { required: true, message: '请输入电话号码', trigger: 'blur' },
    { pattern: /^[0-9]+$/, message: '请输入正确的电话号码', trigger: 'blur' }
  ],
});

var socket;
//切换动画
const loginupDisplay = ref("block");
const signupDisplay = ref("none");
const logintitleDisplay = ref("block");
const signtitleDisplay = ref("none");
function switchlogin() {
  if (loginupDisplay.value === "block") {
    loginupDisplay.value = "none";
    logintitleDisplay.value = "none";
    signupDisplay.value = "block";
    signtitleDisplay.value = "block";
  }
}
function switchsignup() {
  if (signupDisplay.value === "block") {
    signupDisplay.value = "none";
    signtitleDisplay.value = "none";
    loginupDisplay.value = "block";
    logintitleDisplay.value = "block";
  }
}

//登录
const login = async () => {
  let res = await service.post("/login", {
    count: state.logininputuser,
    password: state.logininputpassword,
  });
  if (res.data.code != 200) {
    ElNotification({
      type: "error",
      message: res.data.msg,
    });
    return;
  }
  const result = res.data.result;
  sessionStorage.setItem("userId", result.userId);
  sessionStorage.setItem("username", result.name);
  sessionStorage.setItem("permissions", JSON.stringify(result.permissions));
  sessionStorage.setItem("roles", JSON.stringify(result.roles));
  sessionStorage.setItem("token", result.userId);
  window.location.href = "/";
  console.log(sessionStorage);
};
//注册
function signup() {
  proxy.$refs["ruleFormRef"].validate((valid) => {
    if (valid) {
      tosignup();
    } else {
      ElNotification({
        type: "error",
        message: "请检查输入项",
      });
    }
  });
}
const tosignup = async () => {
  let res = await service.post("/signup", {
    count: state.signupinputuser,
    password: state.signupinputpassword,
    phone: state.inputphone,
  });

  if (res.data.result.code != 200) {
    ElNotification({
      type: "error",
      message: res.data.result.msg,
    });
    return;

  } else if (res.data.result.code = 200) {
    ElNotification({
      type: "success",
      message: res.data.result.msg,
    });
    setTimeout(() => {
      router.push("/login");
      location.reload();
      signupDisplay.value = "none";
    }, 1000);
    return;
  }

};
</script>
