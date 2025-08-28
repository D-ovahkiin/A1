package DrivingSchool.controller.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class appoitmentvehicle {
	private String userid;
	private String vehicle_id;
	private LocalDateTime appoitmentTimeStart; // 预约开始时间
    private LocalDateTime appoitmentTimeEnd;   // 预约结束时间
}
