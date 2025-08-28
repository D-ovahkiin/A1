package DrivingSchool.mapper.dto;


import java.sql.Date;

import lombok.Data;

@Data
//预约表
public class appointments {
	private String appointment_id; //预约ID
	private String student_id; //关联学员表
	private String instructor_id; //关联教练表
	private String course_id; //关联课程表
	private Date date; //预约日期
	private String timeSlot; //开始时间
	private String status; //预约状态
	private String item; // 课程名称
}
