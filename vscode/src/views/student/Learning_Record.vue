<template>
    <div class="learning-container">
        <!-- 理论学习进度 -->
        <el-row :gutter="20" class="mb-20">
            <el-col :span="8">
                <el-card class="progress-card">
                    <template #header>
                        <div class="card-header">
                            <span>科目一学习进度</span>
                        </div>
                    </template>
                    <el-progress type="dashboard" :percentage="studyProgress.rate" :color="colors" />
                    <div class="progress-stats">
                        <el-statistic title="已学习天数" :value="studyProgress.days" />
                        <el-statistic title="累计刷题量" :value="studyProgress.total" />
                        <el-statistic title="正确率" :value="studyProgress.correctRate" />
                    </div>
                </el-card>
            </el-col>

            <!-- 详细刷题记录 -->
            <el-col :span="16">
                <el-card>
                    <template #header>
                        <div class="card-header">
                            <span>近期刷题记录</span>
                            <el-button type="primary" size="small" @click="refreshRecords">刷新</el-button>
                        </div>
                    </template>
                    <el-table :data="questionRecords" height="400" stripe>
                        <el-table-column prop="date" label="日期" width="120" />
                        <el-table-column prop="total" label="题目数量" width="100" />
                        <el-table-column prop="correct" label="正确数" width="100" />
                        <el-table-column label="正确率">
                            <template #default="{ row }">
                                <el-tag :type="row.correctRate >= 90 ? 'success' : 'warning'">
                                    {{ row.correctRate }}%
                                </el-tag>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-card>
            </el-col>
        </el-row>

        <!-- 实操训练记录 -->
        <el-card class="mb-20">
            <template #header>
                <div class="card-header">
                    <span>实操训练记录</span>
                </div>
            </template>
            <el-table :data="trainingRecords" row-key="id" @row-click="expandRow">
                <el-table-column type="expand">
                    <template #default="{ row }">
                        <div class="feedback-form">
                            <el-form :model="row.feedback">
                                <el-form-item label="教练评价">
                                    <el-rate v-model="row.feedback.rating" disabled />
                                    <div class="comment">{{ row.feedback.comment }}</div>
                                </el-form-item>
                                <el-form-item label="我的反馈">
                                    <el-input v-model="row.feedback.myFeedback" type="textarea" placeholder="请输入训练反馈" />
                                    <el-button type="primary" size="small" @click="submitFeedback(row)">
                                        提交反馈
                                    </el-button>
                                </el-form-item>
                            </el-form>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="date" label="训练日期" width="120" />
                <el-table-column prop="duration" label="训练时长" width="100" />
                <el-table-column prop="coach" label="教练" width="120" />
                <el-table-column prop="content" label="训练内容" />
            </el-table>
        </el-card>

        <!-- 通知提醒 -->
        <el-card>
            <template #header>
                <div class="card-header">
                    <span>系统通知</span>
                    <el-badge :value="unreadCount" class="badge">
                        <el-button size="small" @click="markAllRead">标记已读</el-button>
                    </el-badge>
                </div>
            </template>
            <el-timeline>
                <el-timeline-item v-for="(notice, index) in notifications" :key="index" :type="notice.type"
                    :timestamp="notice.time">
                    <el-alert :title="notice.title" :type="notice.level" :closable="!notice.read"
                        @close="markRead(notice)">
                        <template #default>
                            <div class="notice-content">{{ notice.content }}</div>
                            <div v-if="notice.action" class="notice-actions">
                                <el-button v-if="notice.action.type === 'exam'" type="primary" size="small"
                                    @click="handleExamAction(notice)">
                                    立即预约
                                </el-button>
                            </div>
                        </template>
                    </el-alert>
                </el-timeline-item>
            </el-timeline>
        </el-card>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// 理论学习数据
const studyProgress = reactive({
    rate: 65,
    days: 15,
    total: 1320,
    correctRate: 88.5
})

// 刷题记录
const questionRecords = ref([
    { date: '2025-04-01', total: 100, correct: 85 },
    { date: '2025-04-02', total: 120, correct: 110 },
])

// 训练记录
const trainingRecords = ref([
    {
        id: 1,
        date: '2025-04-01',
        duration: '2小时',
        coach: '王教练',
        content: '倒车入库专项训练',
        feedback: {
            rating: 4,
            comment: '操作熟练度有待提高',
            myFeedback: ''
        }
    }
])

// 通知数据
const notifications = ref([
    {
        type: 'primary',
        time: '2025-04-01 09:00',
        title: '科目二考试预约',
        content: '您有即将到期的科目二考试资格，请及时预约',
        level: 'warning',
        read: false,
        action: { type: 'exam' }
    }
])

const unreadCount = ref(1)

// 接口预留
const fetchData = async () => {
    try {
        // 实际使用时替换为真实接口
        // const res = await axios.get('/api/learning-data')
        // studyProgress.value = res.data.progress
    } catch (error) {
        ElMessage.error('数据加载失败')
    }
}

// 计算正确率
const calculateCorrectRate = () => {
    questionRecords.value.forEach(record => {
        const rate = (record.correct / record.total) * 100
        record.correctRate = rate.toFixed(1)
    })
}

// 提交反馈
const submitFeedback = (row) => {
    // await axios.post('/api/feedback', row.feedback)
    ElMessage.success('反馈提交成功')
}

// 标记已读
const markRead = (notice) => {
    notice.read = true
    unreadCount.value--
}

// 标记全部已读
const markAllRead = () => {
    notifications.value.forEach(n => n.read = true)
    unreadCount.value = 0
}

// 处理考试预约
const handleExamAction = (notice) => {
    // 打开考试预约对话框
    console.log('处理考试预约', notice)
}

// 刷新记录
const refreshRecords = () => {
    // 模拟刷新数据
    // 实际使用时替换为真实接口
    // const res = await axios.get('/api/question-records')
    // questionRecords.value = res.data
    calculateCorrectRate()
}

// 初始化
onMounted(() => {
    fetchData()
    calculateCorrectRate()
})
</script>

<style scoped>
.learning-container {
    padding: 20px;
}

.mb-20 {
    margin-bottom: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.progress-stats {
    margin-top: 20px;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
}

.feedback-form {
    padding: 15px;
    background: #f8f9fa;
    border-radius: 4px;
}

.notice-content {
    margin: 10px 0;
}

.notice-actions {
    margin-top: 10px;
}

.badge {
    margin-left: 10px;
}
</style>