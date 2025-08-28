package DrivingSchool.mapper.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Data;

@Data
//教练车辆使用历史表
public class instructorVehicleusageHistory {
	private String history_id; //历史ID
	private String instructor_id; //关联教练表
	private String vehicle_id; //关联车辆表
	private LocalDate usage_date; //使用日期
	private LocalTime hours_used; //使用时长
}
