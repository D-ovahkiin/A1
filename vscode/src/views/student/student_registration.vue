<template>
    <div class="enrollment-container">
        <el-card class="box-card">
            <div class="clearfix">
                <h2>驾校报名缴费系统</h2>
            </div>

            <!-- 班型选择 -->
            <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
                <el-form-item label="班型类型" prop="classCategory">
                    <el-radio-group v-model="form.classCategory">
                        <el-radio label="C1">C1 手动挡</el-radio>
                        <el-radio label="C2">C2 自动挡</el-radio>
                    </el-radio-group>
                </el-form-item>

                <el-form-item label="班级类型" prop="classType">
                    <el-select v-model="form.classType" placeholder="请选择班级类型">
                        <el-option v-for="item in classOptions" :key="item.value" :label="item.label"
                            :value="item.value"></el-option>
                    </el-select>
                </el-form-item>

                <!-- 费用展示 -->
                <el-form-item label="费用明细">
                    <el-table :data="feeList" border style="width: 100%">
                        <el-table-column prop="name" label="费用项目"></el-table-column>
                        <el-table-column prop="amount" label="金额" width="120"></el-table-column>
                    </el-table>
                </el-form-item>

                <!-- 学员信息 -->
                <el-form-item label="学员姓名" prop="studentName">
                    <el-input v-model="form.studentName"></el-input>
                </el-form-item>

                <el-form-item label="身份证号" prop="idNumber">
                    <el-input v-model="form.idNumber"></el-input>
                </el-form-item>

                <!-- 支付方式 -->
                <el-form-item label="支付方式" prop="paymentMethod">
                    <el-radio-group v-model="form.paymentMethod">
                        <el-radio label="wechat">
                            <img :src="wechatIcon" class="payment-icon" />
                            微信支付
                        </el-radio>
                        <el-radio label="alipay">
                            <img :src="alipayIcon" class="payment-icon" />
                            支付宝
                        </el-radio>
                        <el-radio label="bank">
                            <img :src="bankIcon" class="payment-icon" />
                            银行卡
                        </el-radio>
                    </el-radio-group>
                </el-form-item>
                

                <el-form-item>
                    <el-button type="primary" @click="submitForm">立即支付</el-button>
                    <el-button @click="resetForm">重置</el-button>
                </el-form-item>
            </el-form>
        </el-card>
    </div>
</template>

<script>
import { ref, reactive, watch } from 'vue'
import wechatIcon from '@/assets/wechat-icon.png'
import alipayIcon from '@/assets/alipay-icon.png'
import bankIcon from '@/assets/bank-icon.png'
import service from '@/network/Request'

export default {
    setup() {
        const formRef = ref(null)
        const form = reactive({
            classCategory: '',
            classType: '',
            studentName: '',
            idNumber: '',
            paymentMethod: ''
        })

        const classOptions = ref([
            { value: 'normal', label: '普通班' },
            { value: 'vip', label: 'VIP班' }
        ])

        const feeList = ref([])

        const rules = reactive({
            classCategory: [
                { required: true, message: '请选择班型类型', trigger: 'change' }
            ],
            classType: [
                { required: true, message: '请选择班级类型', trigger: 'change' }
            ],
            studentName: [
                { required: true, message: '请输入学员姓名', trigger: 'blur' }
            ],
            idNumber: [
                { required: true, message: '请输入身份证号', trigger: 'blur' },
                { pattern: /^\d{17}[\dXx]$/, message: '身份证格式不正确' }
            ],
            paymentMethod: [
                { required: true, message: '请选择支付方式', trigger: 'change' }
            ]
        })

        watch(() => form.classType, (newVal) => {
            getFeeList(newVal)
        })

        const getFeeList = (classType) => {
            try {
                // 模拟数据
                feeList.value = classType === 'normal' ? [
                    { name: '学费', amount: '4000' },
                    { name: '补考费', amount: '200' },
                    { name: '模拟费', amount: '300' }
                ] : [
                    { name: '学费', amount: '6000' },
                    { name: '补考费', amount: '免费' },
                    { name: '模拟费', amount: '免费' }
                ]
            } catch (error) {
                console.error(error)
            }
        }

        const submitForm = async () => {
            // 获取 session 中的 userId
            const userId = sessionStorage.getItem('userId')
            if (!userId) {
                console.error('无法获取 userId');
                return;
            }

            // 将 userId 添加到表单数据中
            const formData = {
                ...form,
                userId: userId
            };

            try {
                let res = await service.post("/payments/pay", formData);
                console.log('支付成功', res);
            } catch (error) {
                console.error('支付失败', error);
            }
        }

        const resetForm = () => {
            formRef.value.resetFields()
            feeList.value = []
        }

        return {
            formRef,
            form,
            classOptions,
            feeList,
            rules,
            submitForm,
            resetForm,
            wechatIcon,
            alipayIcon,
            bankIcon
        }
    }
}
</script>

<style scoped>
.enrollment-container {
    max-width: 800px;
    margin: 20px auto;
    padding: 20px;
}

.payment-icon {
    width: 50px;
  height: 23px;
  object-fit: contain; /* 保持图片比例 */
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 5px;
  background: #fff;
}

.el-radio {
    margin-right: 20px;
}

.box-card {
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.payment-icon-container {
  display: block;
  margin: 10px 0;
}

/* 调整图片样式 */
.payment-image {
  width: 200px;
  height: 100px;
  object-fit: contain; /* 保持图片比例 */
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 5px;
  background: #fff;
}

/* 调整单选按钮布局 */
.custom-radio-group {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.el-radio {
  display: flex;
  align-items: center;
  margin-right: 0;
}
</style>