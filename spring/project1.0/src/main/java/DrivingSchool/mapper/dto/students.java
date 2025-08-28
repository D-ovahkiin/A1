package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
//学员表
public class students {
	private String student_id; //学员ID
	private String user_id; //关联用户表
	private String full_name; //学员姓名
	private String license_type; //驾照类型（如C1、C2等）
	private String status;
	private String progress;
}
