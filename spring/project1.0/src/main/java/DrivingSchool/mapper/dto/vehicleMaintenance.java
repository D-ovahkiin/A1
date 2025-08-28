package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//车辆维护表
public class vehicleMaintenance {
	private String maintenance_id; //维护ID
	private String vehicle_id; //关联车辆表
	private LocalDateTime maintenance_date; //维护日期
	private String description; //维护描述
	private String status; //维护状态
}
