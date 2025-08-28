<style scoped>
.el-main-header {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
}
.el-main-header-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}
.el-dialog-header {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
}
.el-dialog-main {
  display: flex;
  flex-direction: column;
}
.el-dialog-main-header {
  display: flex;
  flex-direction: row;
  width: 100%;
  justify-content: space-around;
  align-items: center;
}
.el-dialog-main-header-item {
  display: flex;
  align-items: center;
  justify-content: center;
}
.el-dialog-main-body {
  display: flex;
  margin-top: 10px;
}
.operate-container {
  display: flex;
  width: 100%;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
}
</style>
<template>
  <el-header class="el-main-header">
    <div class="el-main-header-item">
      <div style="margin-left: 20px">
        <el-text class="mx-1" style="margin-right: 10px">考试类型:</el-text>
        <el-input
          v-model="searchRange"
          placeholder="输入单号或商品名称"
          style="width: 200px"
        ></el-input>
      </div>

      <div style="margin-left: 20px">
        <el-text class="mx-1" style="margin-right: 10px">考试日期:</el-text>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </div>
      <el-button
        style="margin-left: 20px; width: 70px"
        type="primary"
        @click="searchadjustbound"
        >搜索</el-button
      >
      <el-button style="margin-left: 20px; width: 90px" @click="clearSearch"
        >清除搜索条件</el-button
      >
    </div>
    <div>
      <el-button
        type="primary"
        @click="
          dialogVisible = true;
          formstatus = true;
        "
        >调整库存</el-button
      >
    </div>
  </el-header>
  <el-divider></el-divider>
  <el-container>
    <el-main>
      <el-text size="large">考试结果</el-text>
      <el-table
        :data="adjustData"
        style="width: 100%"
        v-loading="searchLoading"
      >
        <el-table-column label="考试日期" prop="date">
          <template #default="scope">
            <div style="display: flex; align-items: center">
              <el-icon><timer /></el-icon>
              <span style="margin-left: 10px">{{ scope.row.date }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="考试类型" prop="adjustId"></el-table-column>

        <el-table-column
          label="学员姓名"
          prop="inhouse"
          width="150"
        ></el-table-column>

        <el-table-column
          label="考试结果"
          prop="ouhouse"
          width="150"
        ></el-table-column>
        <el-table-column label="操作" align="right">
          <template #default="scope">
            <el-button size="small" @click="detail(scope.$index, scope.row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>

  <el-dialog v-model="detailVisible" title="考试详情">
    <el-main>
      <el-table :data="detailData" border style="width: 100%">
        <el-table-column label="学员头像" prop="stockId"></el-table-column>
        <el-table-column label="学员姓名" prop="productName"></el-table-column>
        <el-table-column label="驾照类型" prop="quantity"></el-table-column>
        <el-table-column label="考试类型" prop="weight"></el-table-column>
        <el-table-column
          label="考试日期"
          prop="specification"
        ></el-table-column>
        <el-table-column label="考试得分" prop="weight"></el-table-column>
        <el-table-column label="考试结果" prop="weight"></el-table-column>
      </el-table>
    </el-main>
    <el-footer style="display: flex; justify-content: end; align-items: center">
      <div>
        <el-button type="default" @click="detailVisible = false">
          关闭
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
const dialogVisible = ref(false);
const detailVisible = ref(false);

onMounted(() => {
  getadjustboundData();
});
// 搜索框
const searchRange = ref("");
const dateRange = ref([]);
const startDate = ref(""); // 开始日期
const endDate = ref(""); // 结束日期
const searchLoading = ref(true); // 搜索按钮 loading

// 清楚搜索条件
const clearSearch = () => {
  searchRange.value = "";
  dateRange.value = [];
};

// 加载调整单列表
const debouncedSearchadjustbound = debounce(() => {
  searchLoading.value = false; // 请求完成后将 loading 设置为 false
}, 300);

// 搜索按钮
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
const searchadjustbound = async () => {
  searchLoading.value = true; // 请求开始时将 loading 设置为 true
  if (searchRange.value === "" && dateRange.value === "") {
    getadjustboundData();
    return;
  }
  if (dateRange.value === "") {
    dateRange.value = [{ start: "", end: "" }];
  }
  let res = await service.post("/inventory/searchadjust", {
    searchRange: searchRange.value,
    startDate: startDate.value,
    endDate: endDate.value,
  });
  adjustData.value = res.data.result;
  debouncedSearchadjustbound();
};

// 显示调整单列表
const adjustData = ref([]);
const getadjustboundData = async () => {
  let res = await service.get("/inventory/adjustlist");
  adjustData.value = res.data.result;
  debouncedSearchadjustbound();
};

// 关闭弹窗时清空数据
const canceldialog = () => {
  search.value = "";
};

// 提交表单
const Datetime = ref("");
const textarea = ref("");
const inhouse = ref("");
const outhouse = ref("");
const warehouses = ref([]);

// 表单验证规则
const form = ref({
  inhouse: "",
  outhouse: "",
  Datetime: "",
  textarea: "",
  tableData: [],
});
const rules = {
  inhouse: [{ required: true, message: "请选择入库仓库", trigger: "change" }],
  outhouse: [{ required: true, message: "请选择出库仓库", trigger: "change" }],
  Datetime: [{ required: true, message: "请选调整日期", trigger: "change" }],
  textarea: [{ required: true, message: "请输入备注", trigger: "change" }],
  tableData: [
    {
      validator(rule, value, callback) {
        if (value.length > 0) {
          let flag = true;
          for (let i = 0; i < value.length; i++) {
            if (
              !value[i].name ||
              !value[i].specification ||
              !value[i].unit ||
              !value[i].count ||
              !value[i].price ||
              !value[i].totalPrice ||
              !value[i].weight
            ) {
              flag = false;
              break;
            }
          }

          if (flag) {
            callback();
          } else {
            callback(new Error("商品信息重复或缺少必填项，请检查输入信息"));
          }
        } else {
          callback(new Error("请至少添加一行商品信息"));
        }
      },
    },
  ],
};

// 添加新的一行
const tableData = ref([]);
const addnewrow = () => {
  tableData.value.push({
    index: tableData.value.length + 1,
    name: "",
    specification: "",
    unit: "",
    count: 0,
    price: 0,
    totalPrice: 0,
  });
};

// 删除行
const deleteRow = (index, row) => {
  tableData.value.splice(index, 1);
};

// 合并相同项
const mergeSameItem = () => {
  // 过滤掉空行
  tableData.value = tableData.value.filter((item) => item.name);
  let sameItem = null;
  for (let i = 0; i < tableData.value.length; i++) {
    let item = tableData.value[i];
    if (
      // 合并规则：商品名称、规格、单位相同
      item.name === sameItem?.name &&
      item.specification === sameItem?.specification &&
      item.unit === sameItem?.unit &&
      item.price === sameItem?.price &&
      item.weight === sameItem?.weight
    ) {
      // 确保count 是数值类型
      sameItem.count += Number(item.count);
      sameItem.totalPrice = sameItem.count * item.price;
      tableData.value.splice(i, 1);
      i--; // 调整索引以处理删除后的元素
    } else {
      sameItem = item;
    }
  }
};

//生成登记编号函数
function getCurrentFormattedTime() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  const hours = String(now.getHours()).padStart(2, "0");
  const minutes = String(now.getMinutes()).padStart(2, "0");
  const seconds = String(now.getSeconds()).padStart(2, "0");
  return `${year}${month}${day}${hours}${minutes}${seconds}`;
}

// 登记编号
let adjuststocknumber = ref("WMS-R" + getCurrentFormattedTime());

// 登记人
const user = ref(sessionStorage.getItem("username"));

// 关闭弹窗并清除表单
const cleanform = async () => {
  (adjuststocknumber.value = "WMS-R" + getCurrentFormattedTime()),
    (Datetime.value = ""),
    (inhouse.value = null),
    (outhouse.value = null),
    (tableData.value = []),
    (selectedItems.value = []),
    (warehouses.value = []),
    (textarea.value = ""),
    sessionStorage.removeItem("timestamp");
};

// 总金额
const updateTotalPrice = (row) => {
  if (row.price && row.count) {
    row.totalPrice = row.price * row.count;
  } else {
    row.totalPrice = 0;
  }
};

// 选择仓库
const selectWarehouse = async () => {
  let res = await service.get("/warehouses/name");
  warehouses.value = res.data.result;
};

// enter键搜索商品
const search = ref("");
const debouncedGetCommodity = debounce(() => {
  loading.value = false; // 请求完成后将 loading 设置为 false
}, 500);
const searchCommodity = async (row, index) => {
  if (row.name.trim() == "") {
    addrow();
    return;
  } else {
    const params = row.name.trim();
    addTableData.value = true;
    loading.value = true;
    debouncedGetCommodity(); // 调用防抖函数
    let res = await service.post("/search/commodity", params);
    CommodityListTableData.value = res.data.result;
    loading.value = false; // 请求完成后将 loading 设置为 false
  }
};

// 点击时获取对应项的索引
let rowDblClickIndex = ref(null); // 定义双击行索引
const addindex = (index, row) => {
  rowDblClickIndex.value = index;
};

// 添加商品
const loading = ref(false);
const addTableData = ref(false);
const CommodityListTableData = ref([]);
const addrow = async () => {
  let res = await service.get("/commodities/name");
  CommodityListTableData.value = res.data.result;
  addTableData.value = true;
};

// 双击点击行添加商品
const handleRowDblClick = (row) => {
  deleteRow(rowDblClickIndex.value, tableData.value[rowDblClickIndex.value]);
  tableData.value.push({
    index: tableData.value.length + 1,
    name: row.name,
    specification: row.specification,
    weight: row.weight,
    unit: "kg",
    count: 1,
    price: row.price,
    productId: row.code,
  });
  addTableData.value = false;
  updateTotalPrice(tableData.value[tableData.value.length - 1]);
};

// 快速添加商品
const selectedItems = ref([]);
const addCommodity = () => {
  deleteRow(rowDblClickIndex.value, tableData.value[rowDblClickIndex.value]);
  selectedItems.value.forEach((item) => {
    tableData.value.push({
      index: tableData.value.length + 1,
      name: item.name,
      specification: item.specification,
      weight: item.weight,
      unit: "kg",
      count: 1,
      price: item.price,
      totalPrice: item.price,
      productId: item.code,
    });
  });
  addTableData.value = false;
  updateTotalPrice(tableData.value[tableData.value.length - 1]);
};
// 关闭弹窗
const cancel = () => {
  addTableData.value = false;
};

// 多选框选择商品
const SelectionChange = (val) => {
  selectedItems.value = val;
};

// 提交表单
function formatDate(date) {
  const d = new Date(date);
  let month = "" + (d.getMonth() + 1),
    day = "" + d.getDate(),
    year = d.getFullYear();

  if (month.length < 2) month = "0" + month;
  if (day.length < 2) day = "0" + day;

  return [year, month, day].join("-");
}
const timestampInMilliseconds = Date.now();

const adjust = async () => {
  if (
    Datetime &&
    inhouse &&
    outhouse &&
    tableData.value.length > 0 &&
    tableData.value.every(
      (item) =>
        item.name &&
        item.specification &&
        item.unit &&
        item.count &&
        item.price &&
        item.totalPrice &&
        item.weight
    )
  ) {
    // 初始化 processedTableData
    let processedTableData;
    processedTableData = tableData.value.map((item) => {
      return {
        ...item,
        productName: item.name,
        adjustId: adjuststocknumber.value,
        quantity: item.count,
        weight: item.weight,
        price: item.price,
      };
    });
    mergeSameItem();
    let res = await service.post("/inventory/adjust", {
      inhouse: inhouse.value,
      outhouse: outhouse.value,
      date: formatDate(Datetime.value),
      tableData: processedTableData,
      remark: textarea.value,
      operator: user.value,
      adjustId: adjuststocknumber.value,
      timestamp: new Date(timestampInMilliseconds).toISOString(),
    });
    if (res.data.code === 200) {
      ElNotification({
        type: "success",
        message: res.data.result,
      });
      cleanform();
      dialogVisible.value = false;
      getadjustboundData();
    }
  } else {
    ElMessage.error("商品信息重复或缺少必填项，请检查输入信息");
  }
};

// 查询调整单详情
const detailData = ref([]);
const detail = async (index, row) => {
  const id = row.adjustId;
  let res = await service.post("/inventory/adjustdetail", id);
  detailData.value = res.data.result;
  detailVisible.value = true;
};
</script>