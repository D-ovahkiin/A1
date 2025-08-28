package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.payments;

@Mapper
public interface PaymentMapper {

	List<payments> getPaymentsList(String userid); //获取支付列表

	void addPaymentRecord(payments payinfo); //添加支付记录信息

	void updataPay(String status, String payment_id); //修改支付的状态

	void finishPay(payments info);

}
