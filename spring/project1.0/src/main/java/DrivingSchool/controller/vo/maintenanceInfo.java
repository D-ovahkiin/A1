package DrivingSchool.controller.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class maintenanceInfo {
	private String userid;
	private String vehicle_id;
	private String reason;
}
