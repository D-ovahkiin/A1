package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.Data;

@Data
//培训记录表
public class trainingRecords {
	private String record_id; //培训记录ID
	private String student_id; //关联学员表
	private String instructor_id; //关联教练表
	private String vehicle_id; //关联车辆表
	private LocalDateTime training_date; //培训日期
	private LocalTime hours_trained; //培训时长
	private String notes; //培训备注
}
