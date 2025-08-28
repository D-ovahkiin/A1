package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
//角色权限关联表
public class rolePermissions {
	private String role_id; //关联角色表
	private String permission_id; //关联权限表
}
