package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
//车辆表
public class vehicles {
	private String vehicle_id; //车辆ID
	private String license_plate; //车牌号
	private String model; //车型
	private String year; //年份
	private String status; //车辆状态
	private String image;
	private String user;// 使用者
}
