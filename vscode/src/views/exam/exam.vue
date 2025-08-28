<template>
  <el-container>
    <el-header>
      <h2>选择考试科目</h2>
    </el-header>
    <el-main>
      <el-card class="subject-card">
        <el-radio-group v-model="selectedSubject">
          <el-radio :value="1">科目一</el-radio>
          <el-radio :value="2">科目四</el-radio>
        </el-radio-group>
      </el-card>
      <div style="margin-top: 20px; text-align: center">
        <el-button type="primary" @click="startExam">开始考试</el-button>
      </div>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import service from '@/network/Request';

const selectedSubject = ref(null); // 修改为数值类型
const router = useRouter();

const startExam = async() => {
  if (!selectedSubject.value) {
    ElMessage.error('请选择考试科目');
    return;
  }
  const userid = sessionStorage.getItem('userId');
  let res = await service.post('/exam/create', { subjectid: selectedSubject.value, userid: userid });
  sessionStorage.setItem('examid', res.data.result);
  // 存入sessionStorage时转换为数值
  sessionStorage.setItem('subjectid', selectedSubject.value.toString());
  router.push("/examdetail");
};
</script>

<style scoped>

.subject-card {
  max-width: 500px;
  margin: 0 auto;
  padding: 20px;
}
</style>