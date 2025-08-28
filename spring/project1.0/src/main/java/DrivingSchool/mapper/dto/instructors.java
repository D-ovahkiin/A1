package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
// 教练表
public class instructors {
	private String instructor_id; //教练ID
	private String user_id; //关联用户表
	private String full_name; //教练姓名
	private Integer experience; //教练经验
	private String specialization; //擅长领域
}
