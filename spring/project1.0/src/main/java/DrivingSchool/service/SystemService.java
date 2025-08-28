package DrivingSchool.service;

import java.util.List;

import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.addUser;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.editRolePermission;
import DrivingSchool.controller.vo.editUserinfo;
import DrivingSchool.controller.vo.resetPassword;
import DrivingSchool.controller.vo.roleList;
import DrivingSchool.controller.vo.userInfo;
import DrivingSchool.mapper.dto.permission;
import DrivingSchool.mapper.dto.rolePermissions;

public interface SystemService {

	List<roleList> getRolesInfo(); //获取角色列表

	List<permission> GetPermissions(); //获取权限列表

	List<rolePermissions> FindPermissions(String roleid); // 获取角色已有权限

	apiResult EditPermissions(editRolePermission roleinfo); // 编辑角色权限

	apiResult AddRole(editRolePermission roleinfo); // 添加新角色

	apiResult DeleteRole(String role_id); // 删除角色

	List<userInfo> GetAllusers(); // 获取用户列表

	void EditUserInfo(editUserinfo userinfo); // 修改用户信息

	void DeleteUser(Requestinfo userinfo); // 删除用户

	List<String> GetRolelist(); //获取用户名称列表

	void AddUser(addUser userinfo) throws Exception; // 添加新用户

	apiResult resetUserPassword(resetPassword info)throws Exception;// 修改用户密码

	apiResult judgeuser(String userid); // 判断登录用户

}