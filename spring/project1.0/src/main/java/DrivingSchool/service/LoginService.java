package DrivingSchool.service;

import java.util.List;

import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.loginRequest;
import DrivingSchool.controller.vo.loginResponse;
import DrivingSchool.controller.vo.signupRequest;

public interface LoginService {

	loginResponse login(loginRequest request) throws Exception; // 登录验证

	List<String> readPermission(String userId); // 获取权限

	apiResult signup(signupRequest request); // 登录

}
