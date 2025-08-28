package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class courseInfo {
	private String userid;
	private String course_name;
	private String description;
	private String duration;
	private Double price;
	private String remark;
}
