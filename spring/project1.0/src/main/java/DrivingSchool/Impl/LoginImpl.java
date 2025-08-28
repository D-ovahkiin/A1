package DrivingSchool.Impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.AES;
import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.loginRequest;
import DrivingSchool.controller.vo.loginResponse;
import DrivingSchool.controller.vo.signupRequest;
import DrivingSchool.mapper.LoginMapper;
import DrivingSchool.mapper.dto.userRoles;
import DrivingSchool.mapper.dto.users;
import DrivingSchool.service.LoginService;
import DrivingSchool.service.UserService;

@Service
public class LoginImpl implements LoginService {
	@Autowired
	private LoginMapper mapper;

	@Autowired
	private UserService userService;

	private String key = "1234567890abcdef";

	@Override
	public loginResponse login(loginRequest request) throws Exception {
	    try {
	        users user = new users();
	        user = mapper.loginCheck(request.getCount());

	        if (user == null) {
	            // 如果用户不存在，直接抛出异常
	            throw new RuntimeException("该用户不存在");
	        }

	        String decryptedPassword = AES.decrypt(user.getPassword(), key);
	        if (!decryptedPassword.equals(request.getPassword())) {
	            // 如果密码错误，直接抛出异常
	            throw new RuntimeException("密码错误");
	        }

	        List<String> permissions = mapper.getPermissions(user.getRole());
	        loginResponse res = new loginResponse();
	        res.setPermissions(permissions);
	        res.setName(user.getUsername());
	        res.setRoles(user.getRole());
	        res.setUserId(user.getUser_id());
	        return res;

	    } catch (Exception e) {
	        // 在控制台上输出异常信息
	        e.printStackTrace();
	        // 将异常抛出，以便在控制器中捕获
	        throw e;
	    }
	}

	// 缓存权限表
	@Override
	@Cacheable(value = "cacheSpace", key = "#userId")
	public List<String> readPermission(String userId) {
		users user = userService.getUserInfo(userId);
		if (user == null) {
			throw new RuntimeException("未发现该用户");
		}
		String role = user.getRole();
		List<String> permissions = mapper.permissions(role);
		return permissions;
	}

	// 注册
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult signup(signupRequest request) {
		try {
			users user = new users();
			user.setUser_id(ObjectId.next());
			String password = AES.encrypt(request.getPassword(), key);
			user.setPassword(password);
			user.setCount(request.getCount());
			user.setPhone(request.getPhone());
			user.setCreated_at(LocalDateTime.now());
			user.setRole("5");
			boolean isDuplicate = mapper.avoidResignup(user);
			if (isDuplicate) {
				// 如果存在重复，返回错误信息
				apiResult res = new apiResult();
				res.setCode(400);
				res.setMsg("该用户已存在或手机号已注册");
				return res;
			}
			mapper.signup(user);
			// 更新用户角色信息
			userRoles userrole = new userRoles();
			userrole.setUser_id(user.getUser_id());
			userrole.setRole_id(user.getRole());
			mapper.updateUserroles(userrole);
			apiResult res = new apiResult();
			res.setCode(200);
			res.setMsg("注册成功");
			return res;
		} catch (Exception e) {
			e.printStackTrace(); // 在控制台上输出异常信息
			return null;
		}
	}
}
