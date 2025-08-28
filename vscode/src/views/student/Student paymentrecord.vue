<style scoped>
.el-main-header {
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}
.el-main-header-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}
.dialog-header {
  display: flex;
  justify-content: end;
  align-items: center;
  margin-top: 10px;
}
</style>
<template>
  <el-container>
    <el-header class="el-main-header">
      <div class="el-main-header-item">
        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">关键词搜索:</el-text>
          <el-input
            v-model="searchRange"
            placeholder="输入订单编号或课程名称"
            style="width: 200px"
          ></el-input>
        </div>

        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px">登记日期:</el-text>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </div>

        <div style="margin-left: 20px">
          <el-text class="mx-1" style="margin-right: 10px"
            >支付单状态状态:</el-text
          >
          <el-select
            v-model="recordstatus"
            placeholder="请选择状态"
            size="large"
            style="width: 240px"
          >
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </div>
        <el-button
          style="margin-left: 20px; width: 70px"
          type="primary"
          @click="searchInbound"
          >搜索</el-button
        >
        <el-button style="margin-left: 20px; width: 90px" @click="clearSearch"
          >清除搜索条件</el-button
        >
      </div>
    </el-header>
    <el-divider></el-divider>
    <el-main>
      <el-text size="large">学习支付信息</el-text>
      <el-table
        :data="inboundData"
        style="width: 100%; height: 550px"
        v-loading="searchLoading"
      >
        <el-table-column label="支付单日期" prop="date">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <el-icon><timer /></el-icon>
              <span style="margin-left: 10px">{{ scope.row.date }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="支付单号" prop="payment_id"></el-table-column>

        <el-table-column
          label="支付方式"
          prop="payment_method"
        ></el-table-column>

        <el-table-column label="支付金额" prop="amount"></el-table-column>

        <el-table-column label="状态" prop="status">
          <template v-slot="scope">
            <el-tag
              type="info"
              v-if="scope.row.status === '待支付'"
              style="margin-right: 10px"
            >
              {{ scope.row.status }}
            </el-tag>
            <el-tag
              type="success"
              v-if="scope.row.status === '已支付'"
              style="margin-right: 10px"
            >
              {{ scope.row.status }}
            </el-tag>
            <el-tag type="danger" v-if="scope.row.status === '已取消'">
              {{ scope.row.status }}</el-tag
            >
          </template>
        </el-table-column>

        <el-table-column label="备注" prop="remark">
          <template #default="scope">
            <el-tooltip :content="scope.row.remark" placement="top">
              <span>{{
                scope.row.remark && scope.row.remark.length > 10
                  ? scope.row.remark.substring(0, 25) + "..."
                  : scope.row.remark || "暂无备注"
              }}</span>
            </el-tooltip>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="right">
          <template #default="scope">
            <el-button size="small" @click="detail(scope.$index, scope.row)">
              查看
            </el-button>

            <el-button
              size="small"
              type="danger"
              @click="refusepay(scope.$index, scope.row)"
              :disabled="scope.row.disabled"
            >
              取消订单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>

  <el-dialog v-model="detailVisible" title="支付单详情">
    <el-main>
      <el-table :data="detailData" border style="width: 100%">
        <el-table-column label="支付单编号" prop="payment_id"></el-table-column>
        <el-table-column label="商品名称" prop="stockName"></el-table-column>
        <el-table-column label="数量" prop="quantity"></el-table-column>
        <el-table-column label="单价" prop="price"></el-table-column>
        <el-table-column label="总价" prop="totalprice"></el-table-column>
        <el-table-column
          label="支付单状态"
          prop="paymentStatus"
        ></el-table-column>
      </el-table>
    </el-main>
    <el-footer
      style="display: flex; justify-content: space-between; align-items: center"
    >
      <el-text>共计：{{ itemtotalprice }}</el-text>
      <div>
        <el-button
          type="primary"
          @click="payVisible = true"
          :disabled="paymentStatus === '已支付' || paymentStatus === '未支付'"
        >
          去支付
        </el-button>
        <el-button type="default" @click="detailVisible = false">
          取消
        </el-button>
      </div>
    </el-footer>
  </el-dialog>

  <el-dialog v-model="payVisible" title="支付单">
    <el-main>
      <el-table :data="detailData" border style="width: 100%">
        <el-table-column label="支付单编号" prop="payment_id"></el-table-column>
        <el-table-column label="商品名称" prop="stockName"></el-table-column>
        <el-table-column label="数量" prop="quantity"></el-table-column>
        <el-table-column label="单价" prop="price"></el-table-column>
        <el-table-column label="总价" prop="totalprice"></el-table-column>
      </el-table>
    </el-main>
    <el-footer
      style="display: flex; justify-content: space-between; align-items: center"
    >
      <el-text>共计：{{ itemtotalprice }}</el-text>
      <div>
        <el-select
          v-model="payway"
          placeholder="请选择选择支付方式"
          style="width: 200px; margin-left: 5px"
        >
          <el-option
            v-for="item in payways"
            :key="item.value"
            :label="item.roleName"
            :value="item.roleName"
          />
        </el-select>
        <el-button type="default" @click="confirmPay"> 确认支付 </el-button>
        <el-button type="default" @click="detailVisible = false">
          取消
        </el-button>
      </div>
    </el-footer>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref, watch } from "vue";
import { service } from "../../network/Request.js";
import { debounce } from "lodash-es";
import { ElNotification, ElMessage } from "element-plus";

onMounted(() => {
  getPaymentRecord();
});
// 支付方式
const paymentStatus = ref("");
const payVisible = ref(false);
const payway = ref("");
const payways = ref([
  { roleName: "支付宝" },
  { roleName: "微信" },
  { roleName: "银行卡" },
]);
const confirmPay = async () => {
  let res = await service.post("/confirmpay", {
    history_id: number.value,
    payment_method: payway.value,
  });
  if (res.data.code != 200) {
    ElNotification({
      message: res.data.result,
      type: "success",
    });
  } else {
    ElNotification({
      message: "操作成功",
      type: "error",
    });
    payVisible.value = false;
  }
};

// 自动刷新列表
const token = sessionStorage.getItem("token");
const socket = new WebSocket("ws://localhost:8080/WMS/imserver/" + token);
socket.onmessage = function (event) {
  const message = event.data; // 将 JSON 字符串解析为对象
  console.log(message);
  if (message === "refreshAlert" || message === "cancelinbound") {
    getPaymentRecord();
  }
};

// 显示入库记录
const inboundData = ref([]);
const getPaymentRecord = async () => {
  const username = sessionStorage.getItem("username");
  let res = await service.post("/inbound/confirmlist", username);
  inboundData.value = res.data.result.map((item) => ({
    ...item,
    disabled: item.status === "已入库" || item.status === "已驳回",
  }));

  debouncedSearchInbound();
};

// 加载入库单列表
const debouncedSearchInbound = debounce(() => {
  searchLoading.value = false; // 请求完成后将 loading 设置为 false
}, 300);

// 搜索入库单1
const searchRange = ref(""); // 搜索范围
const dateRange = ref(""); // 日期范围
const startDate = ref(""); // 开始日期
const endDate = ref(""); // 结束日期
const recordstatus = ref(""); // 入库单状态
const searchLoading = ref(true); // 搜索按钮 loading
const statusOptions = ref([
  { label: "已入库", value: "已入库" },
  { label: "已驳回", value: "已驳回" },
  { label: "待审核", value: "待审核" },
]);
watch(dateRange, (newVal) => {
  if (newVal?.length == 2) {
    const [start, end] = newVal;
    startDate.value = start.toISOString().split("T")[0]; // 'YYYY-MM-DD'
    endDate.value = end.toISOString().split("T")[0]; // 'YYYY-MM-DD'
  } else {
    startDate.value = "";
    endDate.value = "";
  }
});
// 搜索入库单2
const searchInbound = async () => {
  searchLoading.value = true; // 请求开始时将 loading 设置为 true
  if (
    searchRange.value === "" &&
    dateRange.value === "" &&
    recordstatus.value === ""
  ) {
    getPaymentRecord();
    return;
  }
  if (dateRange.value === "") {
    dateRange.value = [{ start: "", end: "" }];
  }
  let res = await service.post("/inbound/search", {
    searchRange: searchRange.value,
    startDate: startDate.value,
    endDate: endDate.value,
    recordstatus: recordstatus.value,
  });
  inboundData.value = res.data.result;
  debouncedSearchInbound();
};

// 清除搜索条件
const clearSearch = () => {
  searchRange.value = "";
  dateRange.value = "";
  recordstatus.value = "";
};

// 查看入库单详情
const detailVisible = ref(false);
const detailData = ref([]);
const itemtotalprice = ref("");
let number = ref("");
const detail = async (index, row) => {
  number = row.payment_id;
  passbtnstatus = row.status;
  let res = await service.post("/inbound/detail", number);
  detailData.value = res.data.result;
  detailVisible.value = true;
};

// 驳回入库单
const refuseVisible = ref(false);
const refuseInboundId = ref("");

const refusepay = async (index, row) => {
  refuseVisible.value = true;
  refuseInboundId.value = row.payment_id;
  let back = await service.post("/inbound/gettimestamp", row.payment_id);
  inboundtimestamp = back.data.result.replace(" ", "T");
};
</script>
