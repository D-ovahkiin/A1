package DrivingSchool.controller.payment;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;



import DrivingSchool.annotation.CheckPower;
import DrivingSchool.controller.BaseController;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.paymentInfo;
import DrivingSchool.mapper.dto.payments;
import DrivingSchool.service.PaymentService;

@RestController
public class PaymentController extends BaseController {
    @Autowired
    private PaymentService paymentService;

    
  	// 报名与缴费
  	@PostMapping("/payments/pay")
  	@CrossOrigin(origins = "*")
  	public apiResult pay(@RequestBody paymentInfo paydetail) {
  		try {
  			apiResult res = paymentService.payment(paydetail);
  			return super.ObjectSuccess(res);
  		} catch (Exception e) {
  			return super.RequestFailed(e);
  		}
  	}
   
    
    
 // 获取支付列表
 	@PostMapping("/payments/getPaymentData")
 	@CrossOrigin(origins = "*")
 	@CheckPower(permisson = "user:paymentlist")
 	public apiResult paymentsList(@RequestBody String usercode) {
 		try {
 			String userid = usercode.toString().replace("\"", "");
 			List<payments> res = paymentService.paymentsList(userid);
 			return super.ObjectSuccess(res);
 		} catch (Exception e) {
 			return super.RequestFailed(e);
 		}
 	}
    
}
