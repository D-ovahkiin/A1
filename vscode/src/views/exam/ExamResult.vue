<template>
  <el-container>
    <el-header>
      <h2>考试结果</h2>
    </el-header>
    <el-main>
      <el-card>
        <div class="result-summary">
          <div class="score">
            <h3>考试成绩: {{ score }} 分</h3>
          </div>
          <div class="time-spent">
            <p>开始时间: {{ startTime }}</p>
            <p>结束时间: {{ endTime }}</p>
            <p>考试用时: {{ timeSpent }}</p>
          </div>
        </div>
        <div class="question-review">
          <h3>题目回顾（共 {{ totalQuestions }} 题）</h3>
          <div v-for="(item, index) in answerDetails" :key="index" class="review-item">
            <div class="question">
              <p>{{ index + 1 }}. {{ item.question_content }}</p>
            </div>
            <div class="answer">
              <p>正确答案: {{ getOptionLabel(item.correct_index) }}</p>
              <p>您的答案: {{ getOptionLabel(item.selected_index) }}</p>
              <p :style="{ color: item.is_correct ? '#67c23a' : '#f56c6c' }">
                {{ item.is_correct ? '正确' : '错误' }}
              </p>
            </div>
          </div>
        </div>
        <div style="margin-top: 20px; text-align: center">
          <el-button type="primary" @click="retryExam">重新考试</el-button>
        </div>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import service from '@/network/Request';

const router = useRouter();

const score = ref(0);
const totalQuestions = ref(0);
const startTime = ref('');
const endTime = ref('');
const timeSpent = ref('00:00:00');
const answerDetails = ref([]);

// 时间格式化方法
const formatTime = (timeStr) => {
  const date = new Date(timeStr);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  }).replace(/\//g, '-');
};

// 计算时间差
const calculateDuration = (start, end) => {
  const startDate = new Date(start);
  const endDate = new Date(end);
  const duration = endDate - startDate;
  
  const hours = Math.floor(duration / 3600000).toString().padStart(2, '0');
  const minutes = Math.floor((duration % 3600000) / 60000).toString().padStart(2, '0');
  const seconds = Math.floor((duration % 60000) / 1000).toString().padStart(2, '0');
  
  return `${hours}:${minutes}:${seconds}`;
};

const getExamResult = async () => {
  try {
    const examRecordId = sessionStorage.getItem('examid');
    if (!examRecordId) {
      ElMessage.error('未找到考试记录');
      return;
    }

    // 获取考试基本信息
    const res = await service.post('/exam/Result', examRecordId);
    const examData = res.data.result;
    
    // 获取详细答题记录
    const answerRes = await service.post('/exam/getAnswers', examRecordId);
    
    // 更新数据
    score.value = examData.score;
    startTime.value = formatTime(examData.start_time);
    endTime.value = formatTime(examData.end_time);
    timeSpent.value = calculateDuration(examData.start_time, examData.end_time);
    totalQuestions.value = answerRes.data.result.length;
    answerDetails.value = answerRes.data.result;
    
  } catch (error) {
    console.error('获取考试结果失败', error);
    ElMessage.error('获取考试结果失败');
  }
};

const getOptionLabel = (index) => {
  return index !== null && index !== undefined 
    ? String.fromCharCode(65 + index) 
    : '未作答';
};

const retryExam = () => {
  sessionStorage.removeItem('examid');
  router.push('/exam');
};

onMounted(() => {
  getExamResult();
});
</script>

<style scoped>
/* 保持原有样式不变 */
.result-summary {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
}

.score {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.time-spent {
  font-size: 16px;
  color: #606266;
  margin-top: 10px;
}

.question-review {
  margin-top: 20px;
}

.review-item {
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
}

.question {
  font-weight: bold;
  margin-bottom: 10px;
}

.answer {
  display: flex;
  flex-direction: column;
  gap: 5px;
}
</style>