package DrivingSchool.controller.vo;


import java.sql.Date;

import lombok.Data;

@Data
public class courseAppointments {
	private String coachId;
	private String timeSlot;
	private String userid;
	private String item;
	private Date date;
}
