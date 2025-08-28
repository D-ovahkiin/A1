package DrivingSchool.mapper.dto;


import lombok.Data;

@Data
//课程表
public class courses {
	private String course_id; //课程ID
	private String course_name; //课程名称
	private String description; //课程描述
	private String duration; //课程时长
	private Double price; //课程价格
	private String course_kind; //课程种类
}
