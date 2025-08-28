package DrivingSchool.controller.vo;

import java.sql.Date;

import lombok.Data;

@Data
public class appointmentlist {
	private String appointment_id;
	private String course_name;
	private Date date;
	private String timeSlot;
	private String status;
	private String instructor_name;
	private String student_name;
}
