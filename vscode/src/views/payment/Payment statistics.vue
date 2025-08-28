<style scoped>
</style>
<template>
  <el-container>
    <el-header>
      <el-text>商品库存：</el-text>
      <el-input
        v-model="searchText"
        style="width: 200px; margin-left: 10px"
        clearable
        placeholder="请输入商品编码或名称"
      ></el-input>
      <el-button type="primary" style="margin-left: 10px" @click="search"
        >搜索</el-button
      >
      <el-button type="primary" style="margin-top: 10px" @click="topay"></el-button>
    </el-header>
    <el-divider></el-divider>
    <el-table
      :data="commoditystock"
      style="width: 100%"
      height="550"
      v-loading="loading"
    >
      <el-table-column
        label="商品编号"
        prop="commodity"
        fixed
        align="center"
        width="150"
      />
      <el-table-column
        label="商品名称"
        prop="name"
        align="center"
        width="150"
      />
      <el-table-column
        label="平均进价"
        prop="price"
        align="center"
        width="150"
      />
      <el-table-column
        label="库存数量"
        prop="quantity"
        align="center"
        width="150"
      />
      <el-table-column
        label="商品总价值"
        prop="totalprice"
        align="center"
        width="150"
      />
      <el-table-column label="商品库存状态" prop="status" align="center">
        <template v-slot="scope">
          <el-tag
            type="info"
            v-if="scope.row.status === '未使用'"
            style="margin-right: 10px"
          >
            {{ scope.row.status }}
          </el-tag>
          <el-tag
            type="success"
            v-if="scope.row.status === '正常'"
            style="margin-right: 10px"
          >
            {{ scope.row.status }}
          </el-tag>
          <el-tag type="danger" v-if="scope.row.status === '超出阈值上限'">
            {{ scope.row.status }}</el-tag
          >
          <el-tag type="danger" v-if="scope.row.status === '超出阈值下限'">
            {{ scope.row.status }}</el-tag
          >
        </template>
      </el-table-column>
      <el-table-column label="商品库存预警" prop="alert" align="center" />
      <el-table-column label="最后更新时间" prop="lastupdated" align="center" />
    </el-table>
  </el-container>
 
</template>
<script setup>
import { onMounted, ref } from "vue";
import service from "@/network/Request";
onMounted(() => {
 
});


import CryptoJS from 'crypto-js';

const count = ref("12345");
const bank = ref("67890");
const amount = ref("1000");
const password = ref("123456");
const secretKey = "1234567890abcdef"; // 16字节密钥

// 加密函数
const encryptAES = (data, key) => {
  const keyBytes = CryptoJS.enc.Utf8.parse(key); // 将密钥转换为WordArray
  const encrypted = CryptoJS.AES.encrypt(data, keyBytes, {
    mode: CryptoJS.mode.ECB, // 使用ECB模式
    padding: CryptoJS.pad.Pkcs7 // 使用PKCS7填充
  });
  return encrypted.toString(); // 返回Base64编码的密文
};

// 发送加密数据到后端
const topay = async () => {
  try {
    let res = await service.post("/pay", {
      count: encryptAES(count.value, secretKey), // 加密银行卡号
      bank: bank.value, // 银行
      amount: encryptAES(amount.value, secretKey), // 加密金额
      password: encryptAES(password.value, secretKey), // 加密密码
    });
    console.log("支付成功:", res.data);
  } catch (error) {
    console.error("支付失败:", error);
  }
};


// 搜索
const searchText = ref("");
const search = async () => {
  if (searchText.value === "") {
    getCommodityStock();
    return;
  }
  const params = searchText.value.trim();
  let res = await service.post("/inventory/commoditystocklist/search", params);
  commoditystock.value = res.data.result;
};
</script>


