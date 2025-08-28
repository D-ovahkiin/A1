package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class paymentInfo {
	private String classCategory; // 课程类型
	private String classType;// 班级类型
	private String idNumber;//身份证号
	private String paymentMethod;//支付方式
	private String studentName;//学生名字
	private String userId;//用户id
}
