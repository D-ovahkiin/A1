package DrivingSchool.controller.vo;


import lombok.Data;

@Data
public class roleList {
	private String roleId; //角色ID
	private String roleName; //角色名称
	private String status; //角色状态
	private String desc; //角色描述
	private String permissionsname; //权限
}
