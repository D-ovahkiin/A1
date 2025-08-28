<style scoped>
.el-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  margin-top: 20px;
  margin-right: 50px;
  text-align: end;
}

.role {
  display: flex;
  padding: 10px;
  align-items: center;
}

.permission-name {
  display: flex;
  padding: 10px;
}

.permission-menu {
  display: flex;
  border: 1px solid #dadada;
  margin-left: 10px;
  width: 300px;
  border-radius: 5px;
}

.dialog-main {
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}
</style>

<template>
  <el-header><span>角色管理</span></el-header>
  <el-main>
    <div>
      <el-button type="primary" @click="addRole">添加角色</el-button>
    </div>
    <el-table :data="tableData" style="width: 100%" title="角色列表">
      <el-table-column prop="roleId" label="角色ID" width="250" />
      <el-table-column prop="roleName" label="角色名称" width="400" />
      <el-table-column prop="desc" label="描述" width="400" />
      <el-table-column prop="status" label="状态" width="300" />
      <el-table-column prop="permissionsname" label="权限" width="400">
        <template #default="scope">
          <el-tooltip :content="scope.row.permissionsname" placement="top">
            <span>{{
              scope.row.permissionsname && scope.row.permissionsname.length > 10
                ? scope.row.permissionsname.substring(0, 25) + "..."
                : scope.row.permissionsname || "没有权限"
            }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="300">
        <template #default="scope">
          <el-button link type="primary" size="small" @click="toEdit(scope.row)">
            修改
          </el-button>
          <el-button link type="primary" size="small" @click="deleterole(scope.row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="editVisible" title="角色管理" width="550" center @close="cleanEdit">
      <el-main class="dialog-main">
        <div class="role">
          <span>角色名称</span>
          <el-input style="width: 300px; height: 35px; margin-left: 10px" v-model="roleName" />
        </div>

        <div class="role" v-if="dialogstatus">
          <span>角色编号</span>
          <el-input style="width: 300px; height: 35px; margin-left: 10px" v-model="roleCode" disabled />
        </div>
        <div class="role">
          <span>角色状态</span>
          <el-switch v-model="RoleStatus" style="margin-left: 10px" />
        </div>
        <div class="role">
          <span>角色描述</span>
          <el-input style="width: 300px; margin-left: 10px" v-model="roleDesc" :rows="2" type="textarea" autosize
            placeholder="请输入角色描述" />
        </div>

        <div class="permission-name">
          <span>权限菜单</span>
          <div class="permission-menu">
            <el-tree style="max-width: 600px" :data="permissionmenu" show-checkbox node-key="permission_id"
              :default-checked-keys="selectedPermissions" :props="defaultProps" ref="tree" />
          </div>
        </div>
      </el-main>

      <el-footer class="dialog-footer">
        <el-button v-if="dialogstatus" type="primary" @click="editPower()">确认编辑</el-button>
        <el-button v-else type="primary" @click="addnewRole()">确认添加</el-button>
        <el-button @click="editVisible = false">取消</el-button>
      </el-footer>
    </el-dialog>

  </el-main>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { ElNotification } from "element-plus";
import { service } from "../../network/Request.js";

const roleName = ref("");
const roleCode = ref("");
const RoleStatus = ref(false);
const roleDesc = ref("");
const editVisible = ref(false);
const dialogstatus = ref(false);
const editroleId = ref("");
const permissionmenu = ref<any[]>([]);
const selectedPermissions = ref<string[]>([]);

const tableData = ref([]);
const status = ref(false);
const tree = ref(null);

// 获取角色列表

onMounted(async () => {
  await findRoles();
  ShowService();
});

// 新增角色
const addRole = async () => {
  editVisible.value = true;
  roleName.value = "";
  roleCode.value = "";
  RoleStatus.value = true;
  roleDesc.value = "";
  selectedPermissions.value = [];
  pidlist.value = [];
  dialogstatus.value = false;
  let res = await service.get("/role/getPermissions");

  const { result } = res.data;

  function makeTree(list, parentItem) {
    const children = list.filter((item: any) => item.pid === parentItem.permission_id);
    if (children.length > 0) {
      parentItem.children = children;
      children.forEach((child) => {
        makeTree(list, child);
      });
    }
  }
  // 构建顶级节点
  const top = result.filter((item: any) => item.pid === "");
  top.forEach((item) => {
    makeTree(result, item);
  });

  permissionmenu.value = top;

};
// 权限验证
function ShowService() {
  const array = JSON.parse(sessionStorage.getItem("permissions")); //获取权限数组
  for (let i = 0; i < array.length; i++) {
    if (array[i] === "role:editpermission") {
      status.value = true;
      break;
    }
  }
}



// 编辑权限
const pidlist = ref([]);
const toEdit = async (row: any) => {

  roleDesc.value = row.desc;
  dialogstatus.value = true;
  editVisible.value = true;
  roleName.value = row.roleName;
  roleCode.value = row.roleId;
  RoleStatus.value = row.status === "on";
  editroleId.value = row.roleId;
  RoleStatus.value = true;
  const roleId = row.roleId;


  // 获取所有权限数据
  let res = await service.get("/role/getPermissions");
  
  const { result, code, msg } = res.data;

  if (code !== 200) {
    ElNotification({
      type: "error",
      message: msg,
    });
    return;
  }

  // 递归构建树形结构
  function makeTree(list: any[], parentItem: any) {
    const children = list.filter((item: any) => item.pid === parentItem.permission_id);
    if (children.length > 0) {
      parentItem.children = children;
      children.forEach((child) => {
        makeTree(list, child);
      });
    }
  }

  // 构建顶级节点
  const top = result.filter((item: any) => item.pid === "");
  top.forEach((item) => {
    makeTree(result, item);
  });

  // 设置权限菜单数据
  permissionmenu.value = top;

  // 获取当前角色的权限
  let res2 = await service.post("/role/findPermission", roleId);
  selectedPermissions.value = res2.data.result.map((item: any) => item.permission_id);

  // 在对话框中添加角色数据
  roleName.value = row.roleName;
  roleCode.value = row.roleId;
  RoleStatus.value = row.status === "on";
  roleDesc.value = row.desc;
};

// 权限菜单配置
const defaultProps = {
  children: "children",
  label: "detail",
};

// 新增角色
const addnewRole = async () => {
  if (roleName.value === "" && roleCode.value === "") {
    ElNotification({
      type: "error",
      message: "请检查输入信息是否完整",
    });
  }
  const selectedKeys = tree.value.getCheckedKeys();
  let res = await service.post("/role/addRole", {
    userid:sessionStorage.getItem("userId"),
    roleName: roleName.value,
    roleCode: roleCode.value,
    roleStatus: Number(RoleStatus.value) === 1 ? "on" : "off",
    permissions: selectedKeys,
    desc: roleDesc.value,
  });
  if (res.data.code === 200) {
    ElNotification({
      type: "success",
      message: res.data.result.msg,
    });
    editVisible.value = false;
    findRoles();
  } else {
    ElNotification({
      type: "error",
      message: res.data.result.msg,
    });
  }
};

// 提交新权限
const editPower = async () => {
  if (roleName.value === "" && roleCode.value === "") {
    ElNotification({
      type: "error",
      message: "请检查输入信息是否完整",
    });
  } else {
    editVisible.value = false;
    const selectedKeys = tree.value.getCheckedKeys();
    let res = await service.post("/role/editPermissions", {
      userid:sessionStorage.getItem("userId"),
      roleName: roleName.value,
      roleCode: roleCode.value,
      roleStatus: Number(RoleStatus.value) === 1 ? "on" : "off",
      permissions: selectedKeys,
      desc: roleDesc.value,
    });
    findRoles();
  }
};

// 清空编辑框数据
const cleanEdit = () => {
  roleName.value = "";
  roleCode.value = "";
  roleDesc.value = "";
  RoleStatus.value = false;
  selectedPermissions.value = [];
};

// 删除角色
const session = sessionStorage.getItem("userId");
const deleterole = async (row) => {
  let res = await service.post("/role/deleteRole", {
    userid: session,
    codeinfo: row.roleId,
}
);
  if (res.data.result.code === 200) {
    ElNotification({
      type: "success",
      message: res.data.result.msg,
    });
  } else {
    ElNotification({
      type: "error",
      message: res.data.result.msg,
    });
  }
  findRoles();
};

//查询所有角色
const findRoles = async () => {
  try {
    let res = await service.get("/check/roles");
    if (res.data.code !== 200) {
      ElNotification({
        type: "error",
        message: res.data.msg,
      });
    } else if (res.data.code === 200) {
      tableData.value = res.data.result;
    }
  } catch (error) {
    ElNotification({
      type: "error",
      message: "请求失败",
    });
  }
};
</script>
