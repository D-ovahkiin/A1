<template>
    <div class="exam-record-container">
      <el-card class="box-card">
        <template #header>
          <div class="card-header">
            <h3>考试记录</h3>
          </div>
        </template>
    
        <el-table 
          :data="records"
          v-loading="loading"
          style="width: 100%"
          stripe
          border
          @sort-change="handleSortChange"
        >
          <el-table-column 
            prop="subject_id" 
            label="考试科目" 
            width="320"
            :formatter="formatSubject"
            sortable="custom"
          />
          <el-table-column
            prop="start_time"
            label="开始时间"
            width="280"
            sortable="custom"
          >
            <template #default="{ row }">
              {{ formatDateTime(row.start_time) }}
            </template>
          </el-table-column>
          <el-table-column
            prop="end_time"
            label="结束时间"
            width="280"
            sortable="custom"
          >
            <template #default="{ row }">
              {{ formatDateTime(row.end_time) }}
            </template>
          </el-table-column>
          <el-table-column label="考试时长" width="220">
            <template #default="{ row }">
              {{ calculateDuration(row.start_time, row.end_time) }}
            </template>
          </el-table-column>
          <el-table-column
            prop="score"
            label="成绩"
            width="220"
            sortable="custom"
          >
            <template #default="{ row }">
              <el-tag :type="getScoreType(row.score)">
                {{ row.score }} 分
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="250" fixed="right">
            <template #default="{ row }">
              <el-button 
                type="primary" 
                size="small"
                @click="viewDetail(row.id)"
              >
                详情
              </el-button>
              <el-button 
                type="danger" 
                size="small"
                @click="deleteRecord(row.id)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
    
        <div class="pagination">
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="loadRecords"
            @size-change="handleSizeChange"
          />
        </div>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue';
  import { ElMessage, ElMessageBox } from 'element-plus';
  import dayjs from 'dayjs';
  import service from '@/network/Request';
  import { useRouter } from 'vue-router';
  
  const router = useRouter();
  
  const records = ref([]);
  const loading = ref(false);
  const pagination = ref({
    current: 1,
    size: 10,
    total: 0,
    sortField: 'start_time',
    sortOrder: 'desc'
  });
  
  // 科目映射字典
  const subjectMap = {
    1: '科目一',
    2: '科目二',
    3: '科目三',
    4: '科目四'
  };
  
  // 加载考试记录
  const loadRecords = async () => {
    try {
      loading.value = true;
      const params = {
        page: pagination.value.current,
        size: pagination.value.size,
        sort: `${pagination.value.sortField},${pagination.value.sortOrder}`
      };
  
      const userid = sessionStorage.getItem('userId');
      const res = await service.post('/exam/records', userid);
     
        records.value = res.data.result;
        pagination.value.total = res.data.result.length;
      
    } catch (error) {
     // ElMessage.error('加载考试记录失败');
    } finally {
      loading.value = false;
    }
  };
  
  // 时间格式化
  const formatDateTime = (time) => {
    return dayjs(time).format('YYYY-MM-DD HH:mm:ss');
  };
  
  // 计算考试时长
  const calculateDuration = (start, end) => {
    const startTime = dayjs(start);
    const endTime = dayjs(end);
    const duration = endTime.diff(startTime, 'second');
    
    const hours = Math.floor(duration / 3600).toString().padStart(2, '0');
    const minutes = Math.floor((duration % 3600) / 60).toString().padStart(2, '0');
    const seconds = (duration % 60).toString().padStart(2, '0');
    
    return `${hours}:${minutes}:${seconds}`;
  };
  
  // 分数标签类型
  const getScoreType = (score) => {
    if (score >= 90) return 'success';
    if (score >= 80) return 'primary';
    if (score >= 60) return 'warning';
    return 'danger';
  };
  
  // 科目格式化
  const formatSubject = (row) => {
    return subjectMap[row.subject_id] || '未知科目';
  };
  
  // 分页大小变化
  const handleSizeChange = (size) => {
    pagination.value.size = size;
    loadRecords();
  };
  
  // 排序变化
  const handleSortChange = ({ prop, order }) => {
    pagination.value.sortField = prop;
    pagination.value.sortOrder = order === 'ascending' ? 'asc' : 'desc';
    loadRecords();
  };
  
  // 查看详情
  const viewDetail = (recordId) => {
    sessionStorage.setItem('examRecordId', recordId);
    router.push('/ExamResult');
  };
  
  // 删除记录
  const deleteRecord = async (recordId) => {
    try {
      await ElMessageBox.confirm('确定删除该考试记录吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      });
      
      await service.delete(`/exam/records/${recordId}`);
      ElMessage.success('删除成功');
      loadRecords();
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error('删除失败');
      }
    }
  };
  
  onMounted(() => {
    loadRecords();
  });
  </script>
  
  <style scoped>
  .exam-record-container {
    padding: 20px;
  }
  
  .box-card {
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  }
  
  .card-header h3 {
    margin: 0;
    color: #303133;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
  
  .el-table {
    margin-top: 15px;
  }
  
  .el-table :deep(.el-table__cell) {
    padding: 12px 0;
  }
  
  .el-tag {
    font-size: 14px;
    padding: 0 8px;
    height: 28px;
    line-height: 28px;
  }
  </style>