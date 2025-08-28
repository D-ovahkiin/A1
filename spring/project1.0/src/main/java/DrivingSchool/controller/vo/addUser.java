package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class addUser {
	private String userid;
	private String addusername;//用户名
	private String addcount;//用户账号
	private String phonenumber;//联系电话
	private String role;//用户角色
	private String userpassword;//密码（需加密存储）
	private String iD_number;//身份证
	private String emergencynumber;//紧急联系人电话
	private String image;//图片存储位置

}
