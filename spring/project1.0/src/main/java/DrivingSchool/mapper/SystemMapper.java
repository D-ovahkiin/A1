package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.permission;
import DrivingSchool.mapper.dto.rolePermissions;
import DrivingSchool.mapper.dto.roles;
import DrivingSchool.mapper.dto.updataUserPassword;
import DrivingSchool.mapper.dto.users;

@Mapper
public interface SystemMapper {

	List<roles> getRolesInfo(); // 获取所有角色信息

	List<String> getPermissionsByRoleId(String role_id);

	List<permission> GetPermissions(); // 获取权限列表

	List<rolePermissions> FindPermissions(String roleid);

	void deleteRolePermission(String editroleId); // 删除权限

	void addRolePermission(rolePermissions rolepermission); // 添加权限

	void addNewRole(roles info); // 添加角色信息

	void DeleteRole(String role_id); // 删除角色

	void upDateRole(roles info); // 更新角色信息

	List<users> getUserinfo(); // 获取用户列表

	String getRoleName(String role); //通过角色代码获取角色名

	void updataUserinfo(users info); //修改用户信息
	
	String getRoleid(String role_name); //通过角色名获取角色代码

	void deleteUser(String codeinfo); // 删除用户

	List<String> getRoleNameList(); // 获取用户名称列表

	void addNewUser(users info); // 添加新用户

	String getPasswordById(String user_id); // 通过用户id获得改用户密码

	void updataPassword(updataUserPassword info); //更新用户密码

	void updataStudentName(String editusername, String userid); // 更新学生表中的名字

	void updataCoachName(String editusername, String userid); // 更新教练表中的名字

	void DeleteCoach(String user_id); //删除教练
	
	void DeleteStudent(String user_id);//删除学员

	String getUserRole(String userid); // 获取用户角色

}
