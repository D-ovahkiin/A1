package DrivingSchool.Impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.AES;
import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.addUser;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.editRolePermission;
import DrivingSchool.controller.vo.editUserinfo;
import DrivingSchool.controller.vo.resetPassword;
import DrivingSchool.controller.vo.roleList;
import DrivingSchool.controller.vo.userInfo;
import DrivingSchool.mapper.CoachMapper;
import DrivingSchool.mapper.StudentMapper;
import DrivingSchool.mapper.SystemMapper;
import DrivingSchool.mapper.dto.instructors;
import DrivingSchool.mapper.dto.permission;
import DrivingSchool.mapper.dto.rolePermissions;
import DrivingSchool.mapper.dto.roles;
import DrivingSchool.mapper.dto.students;
import DrivingSchool.mapper.dto.updataUserPassword;
import DrivingSchool.mapper.dto.users;
import DrivingSchool.service.SystemService;

@Service
public class SystemImpl implements SystemService {

	@Autowired
	private SystemMapper mapper;
	
	@Autowired
	private StudentMapper studentmapper;
	
	@Autowired
	private CoachMapper coachmapper;

	private String key = "1234567890abcdef";

	// 获取角色列表
	@Override
	public List<roleList> getRolesInfo() {
		List<roles> rolelist = mapper.getRolesInfo();
		List<roleList> res = new ArrayList<>();

		for (roles role : rolelist) {
			roleList newRole = new roleList();
			newRole.setRoleId(role.getRole_id()); // 设置角色ID
			newRole.setRoleName(role.getRole_name()); // 设置角色名称
			newRole.setStatus(role.getRoleStatus()); // 设置角色状态
			newRole.setDesc(role.getRoleDesc()); // 设置角色描述

			// 获取权限列表
			List<String> permissions = mapper.getPermissionsByRoleId(role.getRole_id());

			// 将权限列表转换为字符串，并用逗号分隔
			String permissionsString = String.join(", ", permissions);

			// 设置权限名称（去掉两侧的括号）
			newRole.setPermissionsname(permissionsString);

			res.add(newRole); // 将新的 roleList 对象添加到结果列表
		}

		return res;
	}

	// 获取权限列表
	@Override
	public List<permission> GetPermissions() {
		List<permission> res = mapper.GetPermissions();
		return res;
	}

	// 获取角色已有权限
	@Override
	public List<rolePermissions> FindPermissions(String roleid) {
		List<rolePermissions> res = mapper.FindPermissions(roleid);
		return res;
	}

	// 编辑角色
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult EditPermissions(editRolePermission editpermission) {
		String editroleId = editpermission.getRoleCode(); // 获取要编辑的id
		List<String> permissionlist = editpermission.getPermissions(); // 获取新的权限项

		mapper.deleteRolePermission(editroleId); // 先所有权限删除后添加

		for (String permission : permissionlist) {
			rolePermissions rolepermission = new rolePermissions();
			rolepermission.setRole_id(editroleId);
			rolepermission.setPermission_id(permission);
			mapper.addRolePermission(rolepermission);
		}

		roles info = new roles();
		info.setRole_id(editpermission.getRoleCode());
		info.setRole_name(editpermission.getRoleName());
		info.setRoleDesc(editpermission.getDesc());
		info.setRoleStatus(editpermission.getRoleStatus());
		mapper.upDateRole(info); // 更新角色信息

		apiResult res = new apiResult();
		res.setCode(200);
		res.setMsg("编辑成功");
		return res;
	}

	// 添加新角色
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult AddRole(editRolePermission roleinfo) {
		List<String> permissionlist = roleinfo.getPermissions(); // 获取权限项

		String roleid = ObjectId.next(); // 创建角色id

		roles info = new roles();// 添加角色信息
		info.setRole_id(roleid);
		info.setRole_name(roleinfo.getRoleName());
		info.setRoleDesc(roleinfo.getDesc());
		info.setRoleStatus(roleinfo.getRoleStatus());
		mapper.addNewRole(info);

		// 添加角色权限
		for (String permission : permissionlist) {
			rolePermissions rolepermission = new rolePermissions();
			rolepermission.setRole_id(roleid);
			rolepermission.setPermission_id(permission);
			mapper.addRolePermission(rolepermission);
		}

		apiResult res = new apiResult();
		res.setCode(200);
		res.setMsg("添加成功");
		return res;

	}

	// 删除角色
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult DeleteRole(String role_id) {
		mapper.DeleteRole(role_id);
		
		
		
		apiResult res = new apiResult();
		res.setCode(200);
		res.setMsg("删除成功");
		return res;
		
		
	}

	// 获取用户列表
	@Override
	public List<userInfo> GetAllusers() {
		List<users> userinfo = mapper.getUserinfo();
		List<userInfo> res = new ArrayList<>();

		for (users item : userinfo) {
			userInfo info = new userInfo();
			info.setCount(item.getCount());
			info.setEmergency_contact(item.getEmergency_contact());
			info.setID_number(item.getID_number());
			info.setPhone(item.getPhone());
			info.setRemark(null);
			info.setUsername(item.getUsername());
			String rolename = mapper.getRoleName(item.getRole());
			info.setRole(rolename);
			info.setUserid(item.getUser_id());
			res.add(info);
		}
		return res;
	}

	// 修改用户信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void EditUserInfo(editUserinfo userinfo) {
		users info = new users();
		info.setCount(userinfo.getEditcount());
		info.setEmergency_contact(userinfo.getEdit_emergency_contact());
		info.setID_number(userinfo.getEditID_number());
		info.setPhone(userinfo.getEditphonenumber());
		String roleid = mapper.getRoleid(userinfo.getEditrole()); // 将角色名转变为角色代码
		info.setRole(roleid);
		info.setUsername(userinfo.getEditusername());
		info.setUser_id(userinfo.getEdituserid());
		mapper.updataUserinfo(info);
		
		String userid= userinfo.getEdituserid(); //获取编辑的userid
		students studentinfo = studentmapper.getstudentinfo(userid);
		instructors coachinfo = coachmapper.getInstructorInfo(userid);
		
		
		if(studentinfo!=null) {
			mapper.updataStudentName(userinfo.getEditusername(), userid);
		}else if(coachinfo != null) {
			mapper.updataCoachName(userinfo.getEditusername(), userid);
		}
		
	}

	// 删除用户
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void DeleteUser(Requestinfo userinfo) {
		mapper.deleteUser(userinfo.getCodeinfo());
		
		mapper.DeleteCoach(userinfo.getCodeinfo());
		mapper.DeleteStudent(userinfo.getCodeinfo());
	}

	// 获取用户名称列表
	@Override
	public List<String> GetRolelist() {
		List<String> res = mapper.getRoleNameList();
		return res;
	}

	// 添加新用户
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void AddUser(addUser userinfo) throws Exception {
		try {
			users info = new users();
			info.setCreated_at(LocalDateTime.now());
			String password = AES.encrypt(userinfo.getUserpassword(), key);
			info.setPassword(password);
			info.setEmergency_contact(userinfo.getEmergencynumber());
			info.setID_number(userinfo.getID_number());
			info.setImage(userinfo.getImage());
			info.setPhone(userinfo.getPhonenumber());
			String roleid = mapper.getRoleid(userinfo.getRole());
			info.setRole(roleid);
			info.setUser_id(ObjectId.next());
			info.setUsername(userinfo.getAddusername());
			info.setCount(userinfo.getAddcount());

			mapper.addNewUser(info);

		} catch (Exception e) {
			e.printStackTrace(); // 在控制台上输出异常信息
			throw e;// 将异常抛出，以便在控制器中捕获
		}
	}

	// 修改用户密码
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult resetUserPassword(resetPassword info) throws Exception {
		try {
			apiResult res = new apiResult();
			String userpassword = mapper.getPasswordById(info.getUserid());
			String decryptedPassword = AES.decrypt(userpassword, key);

			if (decryptedPassword.equals(info.getOldpassword())) {
				String newpassword = AES.encrypt(info.getNewpassword(), key);
				updataUserPassword passwordinfo = new updataUserPassword();
				passwordinfo.setPassword(newpassword);
				passwordinfo.setUserid(info.getUserid());
				mapper.updataPassword(passwordinfo);
				res.setCode(200);
				res.setMsg("密码修改成功");
				return res;
			} else {
				res.setCode(400);
				res.setMsg("密码修改失败，旧密码错误");
				return res;
			}

		} catch (Exception e) {
			// 在控制台上输出异常信息
			e.printStackTrace();
			// 将异常抛出，以便在控制器中捕获
			throw e;
		}

	}

	// 判断登录用户
	@Override
	public apiResult judgeuser(String userid) {
		apiResult res = new apiResult();
		String role = mapper.getUserRole(userid);
		if(role.equals("4")) {
			res.setMsg("1");
		}else {
			res.setMsg("2");
		}
		return res;
	}
}
