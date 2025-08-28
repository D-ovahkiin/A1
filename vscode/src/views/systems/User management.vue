<style scoped>
.el-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  margin-right: 20px;
  margin-top: 20px;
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

.avatar-uploader {
  width: 178px;
  height: 178px;
  display: flex;
  justify-content: center;
  border-radius: 6px;
  border: 1px dashed #8f8c8c;
  text-align: center;

  cursor: pointer;
  object-fit: cover;
}

.avatar-uploader:hover {
  border-color: #212222;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.edit-main {
  display: flex;
  flex-direction: row;
  margin-bottom: 20px;
  align-items: center;
  flex-wrap: wrap;
  justify-content: space-between;
}

.edit-remark {
  width: 80%;
  display: flex;
  flex-direction: row;
  margin-top: 40px;
}

.edit-item {
  margin-top: 20px;
}
</style>

<template>
  <el-header><span>用户管理</span></el-header>
  <el-main>
    <div>
      <el-button type="primary" @click="adduser">新增用户</el-button>
    </div>
    <el-table :data="tableData" style="width: 100%">
      <el-table-column prop="userid" label="用户编号" width="250">
        <template #default="scope">
          <el-tooltip :content="scope.row.userid" placement="top">
            <span>{{
              scope.row.userid && scope.row.userid.length > 10
                ? scope.row.userid.substring(0, 20) + "..."
                : scope.row.userid
            }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="count" label="账号" width="200" />
      <el-table-column prop="username" label="用户名" width="200" />
      <el-table-column prop="role" label="角色" width="200" />
      <el-table-column prop="id_number" label="身份证" width="300" />
      <el-table-column prop="phone" label="联系电话" width="250" />
      <el-table-column prop="emergency_contact" label="紧急联系人" width="250" />
      <el-table-column prop="remark" label="备注" width="250" />
      <el-table-column fixed="right" label="操作" min-width="200">
        <template #default="scope">
          <el-button v-if="editpower" link type="primary" size="small" @click="toEdit(scope.row)">
            修改
          </el-button>
          <el-button v-if="deletepower" link type="primary" size="small" @click="deleteClick(scope.row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="changeuser" width="650" title="修改用户信息" class="changeuser">
      <el-main class="edit-main">
        <div class="edit-item">
          <span>姓名</span>
          <el-input v-model="editusername" style="width: 200px; margin-left: 5px"></el-input>
        </div>
        <div class="edit-item">
          <span>账户</span>
          <el-input disabled v-model="editcount" style="width: 200px; margin-left: 5px"></el-input>
        </div>
        <div class="edit-item">
          <span>电话</span>
          <el-input v-model="phonenumber" placeholder="请输入联系电话" style="width: 200px; margin-left: 5px"></el-input>
        </div>

        <div class="edit-item">
          <span>身份证</span>
          <el-input v-model="editID_number" style="width: 200px; margin-left: 5px" placeholder="请输入身份证号码"></el-input>
        </div>

        <div class="edit-item">
          <span>角色</span>
          <el-select v-model="editrole" style="width: 200px; margin-left: 5px">
            <el-option v-for="item in roles" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </div>

        <div class="edit-item">
          <span>紧急联系人电话</span>
          <el-input v-model="edit_emergency_contact" style="width: 200px; margin-left: 5px"></el-input>
        </div>

        <div class="edit-remark">
          <span style="width: 35px">备注</span>
          <el-input v-model="textarea" style="width: 100%" :autosize="{ minRows: 2, maxRows: 4 }" type="textarea"
            placeholder="Please input" />
        </div>
      </el-main>
      <el-footer style="text-align: right">
        <el-button @click="changeuser = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit">提交</el-button>
      </el-footer>
    </el-dialog>

    <el-dialog v-model="Edit" width="1000">
      <el-descriptions title="新增用户" direction="vertical" border style="margin-top: 20px">
        <el-descriptions-item :rowspan="2" :width="140" label="Photo" align="center">
          <el-upload action="http://localhost:8080/commodity/addImage" class="avatar-uploader"
            :show-file-list="false" :before-upload="beforeAvatarUpload" :on-success="handleAvatarSuccess"
            :data="getExtraData">
            <img v-if="imageUrl" :src="imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
        </el-descriptions-item>

        <el-descriptions-item label="姓名" :width="140">
          <el-input v-model="addusername" style="width: 200px"></el-input>
        </el-descriptions-item>

        <el-descriptions-item label="账号">
          <el-input v-model="addcount" style="width: 200px"></el-input>
        </el-descriptions-item>

        <el-descriptions-item label="联系电话">
          <el-input v-model="phonenumber" placeholder="请输入联系电话" style="width: 200px; margin-left: 5px"></el-input>
        </el-descriptions-item>

        <el-descriptions-item label="角色">
          <el-select v-model="selectedRole" style="width: 200px; margin-left: 5px">
            <el-option v-for="item in roles" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-descriptions-item>

        <el-descriptions-item label="密码">
          <el-input v-model="userpassword" type="password" show-password></el-input>
        </el-descriptions-item>

        <el-descriptions-item label="身份证">
          <el-input v-model="ID_number" style="width: 400px; margin-left: 5px"></el-input>
        </el-descriptions-item>


        <el-descriptions-item label="紧急联系人电话">
          <el-input v-model="Emergencynumber"  ></el-input>
        </el-descriptions-item>

      </el-descriptions>


      <div class="dialog-footer">
        <el-button type="primary" @click="confirmAdd">提交</el-button>
      </div>
    </el-dialog>
  </el-main>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElNotification, ElMessageBox } from "element-plus";
import { service } from "../../network/Request.js";
const roles = ref([]);
const tableData = ref([]);
const Edit = ref(false);
const textarea = ref("");
const imageUrl = ref("");
const url = ref("");
const status = ref(false);
const editpower = ref(false);
const deletepower = ref(false);
const changeuser = ref(false);
const userpassword = ref("");
const addusername = ref("");
const addcount = ref("");
const ID_number = ref("");
const Emergencynumber = ref("");
const id_number = ref("");

// 编辑变量
const editusername = ref("");
const phonenumber = ref("");
const editcount = ref("");
const editpassword = ref("");
const editrole = ref("");
const rowuserid = ref("");
const editID_number = ref("");
const edit_emergency_contact = ref("");



const form = reactive({
  affiliatedUnit: "",
});

// 获取角色列表用于选择
const selectedRole = ref("");
const getRoles = async () => {
  try {
    let res = await service.post("/getroles");
    if (res.data.code === 200) {
      // 将返回的数组转换为对象数组
      roles.value = res.data.result.result.map((role) => ({
        value: role,
        label: role
      }));
    } else {
      ElNotification({
        type: "error",
        message: "角色列表请求失败",
      });
    }
  } catch (error) {
    ElNotification({
      type: "error",
      message: "请求角色列表时发生错误",
    });
  }
};

onMounted(async () => {
  await findUser();
  await ShowService();
  await getRoles();
});

function ShowService() {
  const array = JSON.parse(sessionStorage.getItem("permissions")); //获取权限数组
  for (let i = 0; i < array.length; i++) {
    if (array[i] == "add:adduser") {
      status.value = true;
    }
    if (array[i] == "edit:userinfo") {
      editpower.value = true;
    }
    if (array[i] == "delete:role") {
      deletepower.value = true;
    }
  }
}

// 上传头像
const beforeAvatarUpload = (rawFile) => {
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error("上传图片大小不能超过2MB");
    return false;
  } else {
    return true;
  }
};
// 获得图片地址
const handleAvatarSuccess = (res, file) => {
  imageUrl.value = URL.createObjectURL(file.raw);
  url.value = res;
  console.log(imageUrl.value);
};
const getExtraData = () => {
  return sessionStorage.getItem("userlnfo");
};

//编辑

//查询
const findUser = async () => {
  try {
    const session = sessionStorage.getItem("userId");
    let res = await service.post("/getusers", session);
    if (res.data.code === 101) {
      ElNotification({
        type: "error",
        message: res.data.msg,
      });
    } else if (res.data.code === 200) {
      tableData.value = res.data.result.result;
    }
  } catch (error) {
    ElNotification({
      type: "error",
      message: "请求失败",
    });
  }
};



// 打开修改用户框
const toEdit = async (row) => {
  //清理残留数据
  editusername.value = "";
  editcount.value = "";
  phonenumber.value = "";
  editID_number.value = "";
  editrole.value = "";
  edit_emergency_contact.value = "";
  textarea.value = "";
  changeuser.value = true;
  rowuserid.value = "";
  // 添加用户信息便于修改
  edit_emergency_contact.value = row.emergency_contact;
  editcount.value = row.count;
  editID_number.value = row.id_number;
  editpassword.value = row.password;
  editrole.value = row.role;
  editusername.value = row.username;
  phonenumber.value = row.phone;
  textarea.value = row.remark;
  rowuserid.value = row.userid
};

// 提交修改
const confirmEdit = async () => {
  let res = await service.post("/edituserinfo", {
    userid: sessionStorage.getItem("userId"),
    edituserid: rowuserid.value,
    editusername: editusername.value,
    editcount: editcount.value,
    editrole: editrole.value,
    editID_number: editID_number.value,
    editphonenumber: phonenumber.value,
    edit_emergency_contact: edit_emergency_contact.value,
    textarea: textarea.value,
  });
  if (res.data.code === 200) {
    ElNotification({
      type: "success",
      message: "修改成功",
    });
  }
  changeuser.value = false;
  editusername.value = "";
  editcount.value = "";
  phonenumber.value = "";
  editID_number.value = "";
  editrole.value = "";
  edit_emergency_contact.value = "";
  textarea.value = "";
  findUser();
};

// 提交新用户

// 打开添加用户框
const adduser = async (row) => {
  // 打开对话框
  Edit.value = true;

  // 清空所有输入框和选择框的内容
  addusername.value = ""; 
  addcount.value = ""; 
  phonenumber.value = ""; 
  userpassword.value = ""; 
  ID_number.value = ""; 
  Emergencynumber.value = ""; 66
  selectedRole.value = ""; 
  imageUrl.value = ""; 
  url.value = ""; 
};

const confirmAdd = async () => {
  try {
    if (addusername.value === "")
      ElNotification({
        type: "error",
        message: "姓名不能为空",
      });
    else if (addcount.value === "")
      ElNotification({
        type: "error",
        message: "账号不能为空",
      });
    else if (ID_number === "")
      ElNotification({
        type: "error",
        message: "身份证不能为空",
      });
    else if (selectedRole === "")
      ElNotification({
        type: "error",
        message: "请选择用户角色",
      });
    else if (url.value === "")
      ElNotification({
        type: "error",
        message: "请上传头像",
      });
    else if (phonenumber.value === "")
      ElNotification({
        type: "error",
        message: "联系电话不能为空",
      });
    else if (userpassword.value === "")
      ElNotification({
        type: "error",
        message: "密码不能为空",
      });

    const session = sessionStorage.getItem("userId");
    let res = await service.post("/adduser", {
      userid: session,
      addusername: addusername.value,
      addcount: addcount.value,
      phonenumber: phonenumber.value,
      role: selectedRole.value,
      userpassword: userpassword.value,
      image: url.value,
      id_number: ID_number.value,
      emergencynumber: Emergencynumber.value,
    });
    if (res.data.code === 200) {
      ElNotification({
        type: "success",
        message: "提交成功",
      });
      findUser();
      Edit.value = false;
    } else {
      ElNotification({
        type: "error",
        message: "提交失败",
      });
    }
  } catch (error) {
    ElNotification({
      type: "error",
      message: "请求失败",
    });
    console.error("There was an error!", error);
  }
};



//删除

const deleteClick = async (row) => {
  const session = sessionStorage.getItem("userId");
  let res = await service.post("/deleteuser", {
    userid: session,
    codeinfo: row.userid
  });
  if (res.data.code === 200) {
    ElNotification({
      type: "success",
      message: "删除成功",
    });
    findUser();
  }
};


</script>