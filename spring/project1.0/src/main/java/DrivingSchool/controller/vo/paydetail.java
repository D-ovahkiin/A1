package DrivingSchool.controller.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class paydetail {
	private String userid;
	private String payment_id;
	private String payment_method;
	private String count;
	private String course_id;
	private Double amount;
	private LocalDateTime payment_date;
}
