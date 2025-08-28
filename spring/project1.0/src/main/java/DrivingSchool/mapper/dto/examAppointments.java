package DrivingSchool.mapper.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
//考试预约表
public class examAppointments {
	private String exam_appointment_id; //考试预约ID
	private String student_id; //关联学员表
	private String exam_id; //关联考试表
	private LocalDate appointment_date; //预约日期
	private String status; //预约状态
}
