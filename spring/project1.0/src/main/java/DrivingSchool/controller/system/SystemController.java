package DrivingSchool.controller.system;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import DrivingSchool.annotation.CheckPower;
import DrivingSchool.controller.BaseController;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.addUser;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.editRolePermission;
import DrivingSchool.controller.vo.editUserinfo;
import DrivingSchool.controller.vo.roleList;
import DrivingSchool.controller.vo.userInfo;
import DrivingSchool.controller.vo.resetPassword;
import DrivingSchool.mapper.dto.permission;
import DrivingSchool.mapper.dto.rolePermissions;
import DrivingSchool.service.SystemService;

@RestController
public class SystemController extends BaseController {
	@Autowired
	private SystemService systemservice;

	// 获取角色列表
	@GetMapping("/check/roles")
	@CrossOrigin(origins = "*")
	public apiResult GetRolesInfo() {
		try {
			List<roleList> Info = systemservice.getRolesInfo();
			return super.ObjectSuccess(Info);
		} catch (Exception e) {
			return ToResponse(e);
		}
	}

	// 获得权限列表
	@GetMapping("/role/getPermissions")
	@CrossOrigin(origins = "*")
	public apiResult GetPermissions() {
		try {
			List<permission> result = systemservice.GetPermissions();
			return super.ObjectSuccess(result);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 查看已有权限
	@PostMapping("/role/findPermission")
	@CrossOrigin(origins = "*")
	public apiResult FindPermissions(@RequestBody String roleid) {
		try {
			String role = roleid.toString().replace("\"", "");
			List<rolePermissions> result = systemservice.FindPermissions(role);
			return super.ObjectSuccess(result);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 编辑权限
	@PostMapping("/role/editPermissions")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:role")
	public apiResult EditPermissions(@RequestBody editRolePermission roleinfo) {
		try {
			apiResult res = systemservice.EditPermissions(roleinfo);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 添加新角色
	@PostMapping("/role/addRole")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "add:role")
	public apiResult AddRole(@RequestBody editRolePermission roleinfo) {
		try {
			apiResult res = systemservice.AddRole(roleinfo);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 删除角色
	@PostMapping("/role/deleteRole")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "delete:role")
	public apiResult DeleteRole(@RequestBody Requestinfo role_id) {
		try {
			apiResult res = systemservice.DeleteRole(role_id.getCodeinfo());
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 消息控制
	@PostMapping("/alert/getMessagelength")
	@CrossOrigin(origins = "*")
	public apiResult MessageControl() {
		try {
			String res = "1";
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取用户列表
	@PostMapping("/getusers")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:getuserlist")
	public apiResult GetAllusers(@RequestBody String userid) {
		try {
			List<userInfo> userinfo = systemservice.GetAllusers();
			apiResult res = new apiResult();
			res.setResult(userinfo);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 修改用户信息
	@PostMapping("/edituserinfo")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:userinfo")
	public apiResult EditUserInfo(@RequestBody editUserinfo userinfo) {
		try {
			systemservice.EditUserInfo(userinfo);
			apiResult res = new apiResult();
			res.setMsg("修改成功");
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 删除用户
	@PostMapping("/deleteuser")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "delete:user")
	public apiResult DeleteUser(@RequestBody Requestinfo userinfo) {
		try {
			systemservice.DeleteUser(userinfo);
			apiResult res = new apiResult();
			res.setMsg("删除成功");
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取用户名称列表
	@PostMapping("/getroles")
	@CrossOrigin(origins = "*")
	public apiResult GetRolelist() {
		try {
			List<String> info = systemservice.GetRolelist();
			apiResult res = new apiResult();
			res.setResult(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 添加新用户
	@PostMapping("/adduser")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "add:adduser")
	public apiResult AddUser(@RequestBody addUser userinfo) {
		try {
			systemservice.AddUser(userinfo);
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 修改用户密码
	@PostMapping("/system/resetPassword")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:password")
	public apiResult resetPassword(@RequestBody resetPassword info) {
		try {
			apiResult res = systemservice.resetUserPassword(info);
			
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	// 判断登录用户
		@PostMapping("/getUserInfo")
		@CrossOrigin(origins = "*")
		public apiResult judgeuser(@RequestBody String userid) {
			try {
				String user = userid.toString().replace("\"", "");
				apiResult res = systemservice.judgeuser(user);
				return super.ObjectSuccess(res);
			} catch (Exception e) {
				return super.RequestFailed(e);
			}
		}
}
