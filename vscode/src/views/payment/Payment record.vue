<style scoped>
.el-main-history-header {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

/* 浮动统计容器 */
.float-stats-container {
  position: absolute;
  right: 20px;
  bottom: 20px;
  display: flex;
  gap: 20px;
  z-index: 100;
}

.statistic-card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: all 0.3s;
}

.statistic-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.statistic-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.statistic-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.total-payment .statistic-value {
  color: #67C23A;
}

.course-count .statistic-value {
  color: #409EFF;
}

.el-table .danger-row {
  --el-table-tr-bg-color: var(--el-color-danger-light-1);
}

/* 确保表格区域不会被浮动元素遮挡 */
.el-main {
  position: relative;
  padding-bottom: 100px;
  /* 为浮动统计组件留出空间 */
}

.payment-detail-form {
  padding: 0 20px;
}

.el-divider--horizontal {
  margin: 20px 0;
}

.el-form-item {
  margin-bottom: 18px;
}
</style>

<template>
  <el-container>
    <el-header class="el-main-history-header">
      <span style="font-size: 24px;">支付记录</span>
    </el-header>
    <el-divider></el-divider>
    <el-main>
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="payment_id" label="支付ID" width="220" align="center" />
        <el-table-column prop="user_id" label="用户ID" width="220" align="center" />
        <el-table-column prop="course_id" label="费用类型" width="220" align="center" />
        <el-table-column prop="amount" label="金额" width="150" align="center">
          <template #default="scope">
            ¥{{ scope.row.amount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="payment_date" label="支付日期" width="220" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.payment_date) }}
          </template>
        </el-table-column>
        <el-table-column prop="payment_method" label="支付方式" width="180" align="center">
          <template #default="scope">
            <el-tag :type="getMethodType(scope.row.payment_method)">
              {{ formatPaymentMethod(scope.row.payment_method) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="scope">
            <el-tag :type="statusTypeMap[scope.row.status]">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleDialogVisible(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>

  <!-- 支付详情弹窗（保持原有结构，调整字段绑定） -->
  <el-dialog v-model="dialogVisible" title="支付详情" width="600px">
    <el-form :model="formData" label-width="100px">
      <el-form-item label="支付ID">
        <el-input v-model="formData.payment_id" disabled />
      </el-form-item>
      <el-form-item label="用户ID">
        <el-input v-model="formData.user_id" disabled />
      </el-form-item>
      <el-form-item label="课程类型">
        <el-input v-model="formData.course_id" disabled />
      </el-form-item>
      <el-form-item label="支付金额">
        <el-input-number v-model="formData.amount" :precision="2" :min="0" disabled controls-position="right"
          style="width: 200px">
          <template #prefix>¥</template>
        </el-input-number>
      </el-form-item>
      <el-form-item label="支付时间">
        <el-date-picker v-model="formData.payment_date" type="datetime" disabled format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DDTHH:mm:ss" />
      </el-form-item>
      <el-form-item label="支付方式">
        <el-select v-model="formData.payment_method">
          <el-option label="未选择" value="未选择" />
          <el-option label="支付宝" value="支付宝" />
          <el-option label="微信支付" value="微信支付" />
          <el-option label="银行转账" value="银行转账" />
        </el-select>
      </el-form-item>
      <el-form-item label="支付账户">
        <el-input v-model="formData.count" />
      </el-form-item>

      <el-form-item label="支付状态">
        <el-tag :type="statusTypeMap[formData.status]">
          {{ formData.status }}
        </el-tag>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePay" :disabled="formData.status !== '待支付'">支付</el-button>
      </div>
    </template>

  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { service } from "../../network/Request.js";
import CryptoJS from 'crypto-js';
import { ElNotification, ElMessage } from "element-plus";

const dialogVisible = ref(false);

onMounted(() => {
  fetchData();
});

// 状态类型映射
const statusTypeMap = {
  '待支付': 'danger',
  '已支付': 'success',
  '已取消': 'info'
}

// 表格数据
const tableData = ref([]);

// 支付详情数据
const formData = ref({
  payment_id: '',
  user_id: '',
  course_id: '',
  amount: 0,
  payment_date: '',
  payment_method: '',
  status: '',
  count: ''

});

// 获取支付数据
const fetchData = async () => {
  try {
    let res = await service.post("/payments/getPaymentData",
      sessionStorage.getItem("userId"));

    tableData.value = res.data.result.map(item => ({
      ...item,
      payment_date: formatDateTime(item.payment_date),
      payment_method: formatPaymentMethod(item.payment_method)
    }));
  } catch (error) {
    console.error("获取数据失败:", error);
  }
};

// 格式化日期
const formatDateTime = (datetime) => {
  return datetime.replace('T', ' ').substring(0, 19);
};

// 格式化支付方式
const formatPaymentMethod = (method) => {
  const methodsMap = {
    'alipay': '支付宝',
    'wechat': '微信支付',
    'bank': '银行转账',
    '未选择': '未选择'
  };
  return methodsMap[method] || method;
};

// 获取支付方式标签类型
const getMethodType = (method) => {
  const typeMap = {
    '支付宝': 'success',
    '微信支付': 'primary',
    '银行转账': 'warning',
    '未选择': 'info'
  };
  return typeMap[method] || 'info';
};


const handleDialogVisible = (row) => {
  dialogVisible.value = true;
  // 将payment_date转换为ISO格式
  const paymentDate = new Date(row.payment_date).toISOString();
  formData.value = {
    payment_id: row.payment_id,
    user_id: row.user_id,
    course_id: row.course_id,
    amount: row.amount,
    payment_date: paymentDate,
    payment_method: row.payment_method,
    status: row.status,
    count: row.count
  };
};

const handlePay = async () => {
  if (formData.value.payment_method === '未选择') {
    alert('请选择支付方式');
    return;
  }

  // 将payment_date转换为ISO格式
  const paymentDate = new Date(formData.value.payment_date).toISOString();

  let res = await service.post("/payments/pay", {
    userid: formData.value.user_id,
    payment_id: formData.value.payment_id,
    payment_method: formData.value.payment_method,
    count: formData.value.count,
    course_id: formData.value.course_id,
    amount: formData.value.amount,
    payment_date: paymentDate
  });
  // 处理响应
  if (res.data.code === 200) {
    ElMessage.success('支付成功');
    dialogVisible.value = false;
    fetchData();
  } else {
    ElMessage.error('支付失败');
  }
};




</script>