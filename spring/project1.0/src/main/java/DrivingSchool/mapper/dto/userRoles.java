package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
//用户角色关联表
public class userRoles {
	private String user_id; //关联用户表
	private String role_id; //关联角色表
}
