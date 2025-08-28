package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class editUserinfo {
	private String userid; //获取请求userid判断权限
	private String edituserid;
	private String editusername;
	private String editcount;
	private String editrole;
	private String editID_number;
	private String editphonenumber;
	private String edit_emergency_contact;
	private String textarea;
}
