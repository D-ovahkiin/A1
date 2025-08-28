package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class Requestinfo {
	private String userid; //登录用户信息进行权限验证
	private String codeinfo; //传递的信息码用于接下来的操作
}
