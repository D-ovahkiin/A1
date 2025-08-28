package DrivingSchool.controller.vo;


import lombok.Data;

@Data
public class PaymentRequest {
	private String count;
	private String bank;
	private String amount;
	private String password;
}
