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
        <el-header><span>学员管理</span></el-header>
        <el-main>
                <div>
                        <el-button type="primary" @click="adduser">新增学员</el-button>
                </div>
                <el-table :data="tableData" style="width: 100%">
                        <el-table-column prop="student_id" label="学员ID" width="300" />
                        <el-table-column prop="user_id" label="用户编号" width="300" />
                        <el-table-column prop="full_name" label="学员姓名" width="300" />
                        <el-table-column prop="license_type" label="驾照类型" width="300" />
                        <el-table-column prop="status" label="学员状态" width="250" />
                        <el-table-column prop="progress" label="学习进度" width="250" />
                        <el-table-column fixed="right" label="操作" min-width="200">
                                <template #default="scope">
                                        <el-button link type="primary" size="small" @click="toEdit(scope.row)">
                                                修改
                                        </el-button>
                                        <el-button link type="primary" size="small" @click="deleteClick(scope.row)">
                                                删除
                                        </el-button>
                                </template>
                        </el-table-column>
                </el-table>

                <el-dialog v-model="changeuser" width="650" title="修改学员信息" class="changeuser">
                        <el-main class="edit-main">
                                <div class="edit-item">
                                        <span>编号</span>
                                        <el-input v-model="student_id" disabled
                                                style="width: 200px; margin-left: 5px"></el-input>
                                </div>
                                <div class="edit-item">
                                        <span>用户编号</span>
                                        <el-input disabled v-model="user_id"
                                                style="width: 200px; margin-left: 5px"></el-input>
                                </div>
                                <div class="edit-item">
                                        <span>姓名</span>
                                        <el-input v-model="full_name" placeholder="请输入姓名"
                                                style="width: 200px; margin-left: 5px"></el-input>
                                </div>

                                <div class="edit-item">
                                        <span>驾照类型</span>
                                        <el-select v-model="license_type" style="width: 200px; margin-left: 5px">
                                                <el-option v-for="item in types" :key="item.value" :label="item.label"
                                                        :value="item.value" />
                                        </el-select>
                                </div>

                                <div class="edit-item">
                                        <span>状态</span>
                                        <el-input v-model="status" placeholder="请描述状态"
                                                style="width: 200px; margin-left: 5px"></el-input>
                                </div>

                                <div class="edit-item">
                                        <span>学习进度</span>
                                        <el-select v-model="progress" style="width: 200px; margin-left: 5px">
                                                <el-option v-for="item in progresstype" :key="item.value"
                                                        :label="item.label" :value="item.value" />
                                        </el-select>
                                </div>

                        </el-main>
                        <el-footer style="text-align: right">
                                <el-button @click="changeuser = false">取消</el-button>
                                <el-button type="primary" @click="confirmEdit">提交</el-button>
                        </el-footer>
                </el-dialog>

                <el-dialog v-model="Edit" width="1000">
                        <el-descriptions title="新增学员" direction="vertical" border style="margin-top: 20px">

                                <el-descriptions-item label="学员编号" :width="140">
                                        <el-input disabled v-model="student_id" style="width: 200px"></el-input>
                                </el-descriptions-item>

                                <el-descriptions-item label="用户编号">
                                        <el-input v-model="user_id" style="width: 200px"
                                                placeholder="请输入用户编号绑定用户"></el-input>
                                        <el-button @click="searchUser" type="primary"
                                                style="margin-left: 10px">搜索</el-button>
                                </el-descriptions-item>

                                <el-descriptions-item label="学员姓名">
                                        <el-input v-model="full_name" placeholder="请输入学员姓名"
                                                style="width: 200px; margin-left: 5px"></el-input>
                                </el-descriptions-item>

                                <el-descriptions-item label="驾照类型">
                                        <el-select v-model="license_type" style="width: 200px; margin-left: 5px">
                                                <el-option v-for="item in types" :key="item.value" :label="item.label"
                                                        :value="item.value" />
                                        </el-select>
                                </el-descriptions-item>

                                <el-descriptions-item label="学员状态">
                                        <el-input v-model="status"></el-input>
                                </el-descriptions-item>

                                <el-descriptions-item label="学习进度">
                                        <el-select v-model="progress" style="width: 200px; margin-left: 5px">
                                                <el-option v-for="item in progresstype" :key="item.value"
                                                        :label="item.label" :value="item.value" />
                                        </el-select>
                                </el-descriptions-item>
                        </el-descriptions>
                        <div class="dialog-footer">
                                <el-button type="primary" @click="confirmAdd">提交</el-button>
                        </div>
                </el-dialog>
        </el-main>

        <el-dialog v-model="userinfo" title="选择用户信息" width="600">
                <el-table ref="singleTableRef" :data="userlisttableData" highlight-current-row
                        @current-change="handleCurrentChange" style="width: 100%">
                        <el-table-column prop="userid" label="用户编号" width="400" />
                        <el-table-column prop="username" label="用户名" width="150" />
                </el-table>
                <div style="margin-top: 20px">
                        <el-button @click="confirmSelection">确认</el-button>
                </div>
        </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElNotification, ElMessageBox } from "element-plus";
import { service } from "../../network/Request.js";
const tableData = ref([]);
const Edit = ref(false);
const textarea = ref("");
const changeuser = ref(false);

// 编辑变量
const student_id = ref("");
const user_id = ref("");
const full_name = ref("");
const license_type = ref("");
const status = ref("");
const progress = ref("");

const types = reactive([
        { value: "A1", label: "A1驾驶证" },
        { value: "A2", label: "A2驾驶证" },
        { value: "A3", label: "A3驾驶证" },
        { value: "B1", label: "B1驾驶证" },
        { value: "B2", label: "B2驾驶证" },
        { value: "C1", label: "C1驾驶证" },
        { value: "C2", label: "C2驾驶证" },
        { value: "C3", label: "C3驾驶证" },
        { value: "C4", label: "C4驾驶证" },
        { value: "C5", label: "C5驾驶证" },
        { value: "C6", label: "C6驾驶证" },
        { value: "D", label: "D驾驶证" },
        { value: "E", label: "E驾驶证" },
        { value: "F", label: "F驾驶证" },
        { value: "M", label: "M驾驶证" },
        { value: "N", label: "N驾驶证" },
        { value: "P", label: "P驾驶证" }
]);

const progresstype = reactive([
        {
                value: "已报名",
                label: "已报名"
        },
        {
                value: "理论学习中",
                label: "理论学习中"
        },
        {
                value: "科目二练习中",
                label: "科目二练习中"
        },
        {
                value: "科目三练习中",
                label: "科目三练习中"
        },
        {
                value: "科目四练习中",
                label: "科目四练习中"
        },
        {
                value: "考试通过",
                label: "考试通过"
        }
]);







onMounted(async () => {
        await findStudent();

});




//编辑

//查询学员列表
const findStudent = async () => {
        try {
                const session = sessionStorage.getItem("userId");
                let res = await service.post("/student/getstudentlist", session);
                if (res.data.code === 101) {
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



// 打开修改用户框
const toEdit = async (row) => {
        //清理残留数据
        student_id.value = "";
        user_id.value = "";
        full_name.value = "";
        license_type.value = "";
        status.value = "";
        progress.value = "";

        changeuser.value = true;

        // 添加用户信息便于修改
        student_id.value = row.student_id;
        user_id.value = row.user_id;
        full_name.value = row.full_name;
        license_type.value = row.license_type;
        status.value = row.status;
        progress.value = row.progress;

};

// 提交修改
const confirmEdit = async () => {
        let res = await service.post("/student/editinfo", {
                userid: sessionStorage.getItem("userId"),
                student_id: student_id.value,
                user_id: user_id.value,
                full_name: full_name.value,
                license_type: license_type.value,
                status: status.value,
                progress: progress.value,

        });
        if (res.data.code === 200) {
                ElNotification({
                        type: "success",
                        message: "修改成功",
                });
        }
        changeuser.value = false;
        student_id.value = "";
        user_id.value = "";
        full_name.value = "";
        license_type.value = "";
        status.value = "";
        progress.value = "";
        findStudent();
};

// 搜索用户信息
const searchUser = async () => {
        userinfo.value = true;
        let res = await service.post("/student/searchuser", user_id.value);
        if (res.data.code === 200) {
                userlisttableData.value = res.data.result;
        }

}

// 打开添加学员框
const adduser = async (row) => {
        Edit.value = true;
};
const userinfo = ref(false)
const userlisttableData = ref([]);
const currentRow = ref(null);
const handleCurrentChange = (row) => {
        currentRow.value = row;
};

const confirmSelection = async () => {
        userinfo.value = false;
        user_id.value = currentRow.value.userid;
        full_name.value = currentRow.value.username;
}






const confirmAdd = async () => {
        try {
                if (user_id.value === "")
                        ElNotification({
                                type: "error",
                                message: "用户编号不能为空",
                        });
                else if (full_name.value === "")
                        ElNotification({
                                type: "error",
                                message: "学员姓名不能为空",
                        });
                else if (license_type.value === "")
                        ElNotification({
                                type: "error",
                                message: "请选择驾照类型",
                        });
                else if (progress.value === "")
                        ElNotification({
                                type: "error",
                                message: "请选择学习进度",
                        });


                const session = sessionStorage.getItem("userId");
                let res = await service.post("/student/add", {
                        userid: session,
                        student_id: student_id.value,
                        user_id: user_id.value,
                        full_name: full_name.value,
                        license_type: license_type.value,
                        status: status.value,
                        progress: progress.value,

                });
                if (res.data.code === 200) {
                        ElNotification({
                                type: "success",
                                message: "提交成功",
                        });
                        findStudent();
                        Edit.value = false;
                        student_id.value = "";
                        user_id.value = "";
                        full_name.value = "";
                        license_type.value = "";
                        status.value = "";
                        progress.value = "";

                } else {
                        ElNotification({
                                type: "error",
                                message: "提交失败，用户已绑定",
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
        let res = await service.post("/student/delete", {
                userid: session,
                codeinfo: row.student_id
        });
        if (res.data.code === 200) {
                ElNotification({
                        type: "success",
                        message: "删除成功",
                });
                findStudent();
        }
};
</script>