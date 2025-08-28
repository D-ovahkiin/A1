package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//学员支付历史表
public class studentPaymentHistory {
	private String history_id; //历史ID
	private String student_id; //关联学员表
	private String payment_id; //关联支付表
	private LocalDateTime payment_date; //支付日期
	private Double amount; //支付金额
	private String status; //支付状态
}
