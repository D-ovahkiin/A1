package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//支付表
public class payments {
	private String payment_id; //支付ID
	private String user_id; //关联学员表
	private String idNumber; //支付金额
	private LocalDateTime date; //支付日期
	private String paymentMethod; //支付方式（如支付宝、微信、银行卡等）
	private String studentName; //学生名字
	private String classCategory; //课程类型
	private String classType; //班级类型
} 
