package DrivingSchool.service;

import java.util.List;

import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.paymentInfo;
import DrivingSchool.mapper.dto.payments;

public interface PaymentService {


	List<payments> paymentsList(String userid); //获取支付记录列表

	apiResult payment(paymentInfo paydetail); // 报名与缴费

}
