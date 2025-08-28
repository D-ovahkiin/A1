package DrivingSchool.Impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.AES;
import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.paymentInfo;
import DrivingSchool.mapper.PaymentMapper;
import DrivingSchool.mapper.dto.payments;
import DrivingSchool.service.PaymentService;

@Service
public class PaymentImpl implements PaymentService {

	@Autowired
	private PaymentMapper mapper;

	private String key = "1234567890abcdef";

	// 获取支付记录列表
	@Override
	public List<payments> paymentsList(String userid) {
		List<payments> res = mapper.getPaymentsList(userid);
		return res;
	}


	// 报名与缴费
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult payment(paymentInfo paydetail) {
		try {
			payments info = new payments();

			String idnumber = AES.encrypt(paydetail.getIdNumber(), key); //加密身份证

			info.setDate(LocalDateTime.now()); // 获取当前时间，用于获取订单创建时间
			info.setPayment_id(ObjectId.next()); // 生成随机且唯一的订单号
			info.setIdNumber(idnumber); //设计身份证数据
			info.setClassCategory(paydetail.getClassCategory());
			info.setClassType(paydetail.getClassType());
			info.setPaymentMethod(paydetail.getPaymentMethod());
			info.setStudentName(paydetail.getStudentName());
			info.setUser_id(paydetail.getUserId());
			
			mapper.finishPay(info);

			
			apiResult res = new apiResult();
			res.setCode(200);
			res.setMsg("支付成功");
			return res;
			
		} catch (Exception e) {
			e.printStackTrace(); // 在控制台上输出异常信息
			return null;
		}

	}

}
