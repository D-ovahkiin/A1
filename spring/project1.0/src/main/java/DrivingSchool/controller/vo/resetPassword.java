package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class resetPassword {
	private String userid;
	private String oldpassword;
	private String newpassword;
}
