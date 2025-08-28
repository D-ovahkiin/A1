package DrivingSchool.controller.vo;

import java.util.List;

import lombok.Data;

@Data
public class editRolePermission {
	private String userid;
	private String roleName;
	private String roleCode;
	private String roleStatus;
	private List<String> permissions;
	private String desc;

}
