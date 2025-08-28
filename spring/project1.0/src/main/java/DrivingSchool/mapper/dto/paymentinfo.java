package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class paymentinfo {
	private String infoid; //详情id
	private String paymentid; //支付记录id（用于关联）
	private String userid; //支付用户id
	private String name; //支付项目
	private String channel; //支付渠道
	private String count; //支付账号
	private LocalDateTime date; //支付时间
	private Double amout; //支付金额
	private String remark; //支付备注
}
