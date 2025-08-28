package DrivingSchool.mapper.dto;


import lombok.Data;

@Data
//角色表
public class roles {
	private String role_id; //角色ID
	private String role_name; //角色名称
	private String RoleStatus; //角色状态
	private String roleDesc; //角色描述
}
