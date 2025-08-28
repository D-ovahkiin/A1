<template>
  <el-container>
    <el-header>
      <div class="exam-header">
        <h2>{{ subjectName }}</h2>
        <div class="timer">
          剩余时间: <span>{{ timer }}</span>
        </div>
      </div>
    </el-header>
    <el-main>
      <el-card>
        <div class="question-container" v-if="questions.length > 0">
          <div class="question-header">
            <span>题目 {{ currentQuestion + 1 }} / {{ questions.length }}</span>
          </div>
          <div class="question-content">
            <p>{{ questions[currentQuestion].questions }}</p>
          </div>
          <div class="options">
            <el-button 
              v-for="(option, index) in questions[currentQuestion].options" 
              :key="index"
              :type="selectedOptions[currentQuestion] === index ? 'primary' : ''" 
              @click="selectOption(index)"
              style="margin: 5px 0; width: 100%"
            >
              {{ getOptionLabel(index) }}. {{ option }}
            </el-button>
          </div>
          <div class="navigation">
            <el-button @click="prevQuestion" :disabled="currentQuestion === 0">上一题</el-button>
            <el-button type="primary" @click="nextQuestion" :disabled="currentQuestion === questions.length - 1">下一题</el-button>
            <el-button type="success" @click="submitExam">结束考试</el-button>
          </div>
        </div>
        <div v-else>
          <el-empty description="题目加载中，请稍后..." />
        </div>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import service from '@/network/Request';

const route = useRoute();
const router = useRouter();

const subjectName = ref('');
const questions = ref([]);
const currentQuestion = ref(0);
const selectedOptions = ref([]);
const timer = ref('01:00:00');
const timerInterval = ref(null);

// 定义 getOptionLabel 方法
const getOptionLabel = (index) => {
  return String.fromCharCode(65 + index); // 将索引转换为字母（A、B、C、D等）
};

// 新增：从存储加载考试状态
const loadExamState = () => {
  const savedQuestions = sessionStorage.getItem('examQuestions');
  const savedCurrent = sessionStorage.getItem('currentQuestion');
  const savedAnswers = sessionStorage.getItem('selectedOptions');

  if (savedQuestions) {
    questions.value = JSON.parse(savedQuestions);
    currentQuestion.value = savedCurrent ? parseInt(savedCurrent) : 0;
    selectedOptions.value = savedAnswers ? JSON.parse(savedAnswers) : [];
  }
};

const getQuestions = async () => {
  try {
    // 如果已有缓存题目则不再请求
    if (questions.value.length > 0) return;

    const subjectId = sessionStorage.getItem('subjectid');
    const res = await service.post('/exam/getQuestions', subjectId);

    questions.value = res.data.result.map(item => ({
      ...item,
      options: JSON.parse(item.options.replace(/'/g, '"')),
      questionId: item.id,
      correctAnswer: item.correct_index
    }));

    selectedOptions.value = new Array(questions.value.length).fill(null);

    // 保存到sessionStorage
    sessionStorage.setItem('examQuestions', JSON.stringify(questions.value));
    sessionStorage.setItem('selectedOptions', JSON.stringify(selectedOptions.value));
  } catch (error) {
    console.error('获取题目失败', error);
    ElMessage.error('获取题目失败，请重试');
  }
};

// 修改：增加状态保存方法
const saveExamState = () => {
  sessionStorage.setItem('currentQuestion', currentQuestion.value.toString());
  sessionStorage.setItem('selectedOptions', JSON.stringify(selectedOptions.value));
};

const startTimer = () => {
  /* 计时器逻辑保持不变 */
};

const selectOption = (index) => {
  selectedOptions.value[currentQuestion.value] = index;
  saveExamState(); // 新增：每次选择答案后保存状态
};

const prevQuestion = () => {
  if (currentQuestion.value > 0) {
    currentQuestion.value--;
    saveExamState(); // 新增：保存状态
  }
};

const nextQuestion = () => {
  if (currentQuestion.value < questions.value.length - 1) {
    currentQuestion.value++;
    saveExamState(); // 新增：保存状态
  }
};

const submitExam = async () => {
  try {
    // 从sessionStorage获取考试记录ID
    const examRecordId = sessionStorage.getItem('examid');
    if (!examRecordId) {
      ElMessage.error('未找到考试记录，请重新开始考试');
      return;
    }

    // 构造答案数据
    const answers = questions.value.map((question, index) => ({
      record_id: examRecordId,
      question_id: question.questionId,
      selected_index: selectedOptions.value[index],
      correct_index: question.correct_index,
      question_content: question.questions,
      is_correct: selectedOptions.value[index] === question.correct_index
    }));

    // 提交到后端
    const res = await service.post('/exam/submitExam', answers);
    // 结束考试接口
    if (res.data.code === 200) {
      ElMessage.success('考试提交成功');
      // 清除存储状态
      sessionStorage.removeItem('examQuestions');
      sessionStorage.removeItem('selectedOptions');
      sessionStorage.removeItem('currentQuestion');
      // 跳转到结果页
      router.push('/ExamResult');
    } else {
      ElMessage.error('提交失败：' + res.data.message);
    }
  } catch (error) {
    console.error('提交考试失败', error);
    ElMessage.error('提交考试失败，请检查网络连接');
  }
};


onMounted(() => {
  subjectName.value = route.params.subject;

  // 修改：先加载本地状态再获取题目
  loadExamState();
  getQuestions();
  startTimer();
});

onUnmounted(() => {
  if (timerInterval.value) {
    clearInterval(timerInterval.value);
  }
  // 修改：不再清除subjectId，根据业务需求决定
});
</script>

<style scoped>
.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.timer {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.question-container {
  padding: 20px;
}

.question-header {
  margin-bottom: 15px;
  font-weight: bold;
}

.question-content {
  margin-bottom: 20px;
  font-size: 16px;
}

.options {
  margin-bottom: 20px;
}

.navigation {
  display: flex;
  justify-content: space-between;
}
</style>