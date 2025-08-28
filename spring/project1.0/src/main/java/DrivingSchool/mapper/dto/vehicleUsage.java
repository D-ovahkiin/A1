package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//车辆使用记录表
public class vehicleUsage {
	private String usage_id; //使用记录ID
	private String vehicle_id; //关联车辆表
	private String user_id; //关联教练表
	private LocalDateTime start_time; //开始时间
	private LocalDateTime end_time; //结束时间
}
