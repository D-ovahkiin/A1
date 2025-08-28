package DrivingSchool.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import DrivingSchool.controller.BaseController;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.loginRequest;
import DrivingSchool.controller.vo.loginResponse;
import DrivingSchool.controller.vo.signupRequest;
import DrivingSchool.service.LoginService;

@RestController
public class LoginController extends BaseController {

	@Autowired
	private LoginService loginService;

	// 登录
	@PostMapping("/login")
	@CrossOrigin(origins = "*")
	public apiResult postMethodName(@RequestBody loginRequest request) {
		try {
			loginResponse reply = loginService.login(request);
			return ObjectSuccess(reply);
		} catch (Exception e) {
			return ToResponse(e);
		}
	}

	// 注册
	@PostMapping("/signup")
	@CrossOrigin(origins = "*")
	public apiResult signup(@RequestBody signupRequest request) {
		try {
			apiResult reply = loginService.signup(request);
			return ObjectSuccess(reply);
		} catch (Exception e) {
			return ToResponse(e);
		}
	}
}
