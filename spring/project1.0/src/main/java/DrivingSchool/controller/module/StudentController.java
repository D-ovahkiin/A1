package DrivingSchool.controller.module;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import DrivingSchool.annotation.CheckPower;
import DrivingSchool.controller.BaseController;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.addstudent;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.selectUser;
import DrivingSchool.controller.vo.studentInformation;
import DrivingSchool.mapper.dto.students;
import DrivingSchool.service.StudentService;

@RestController
public class StudentController extends BaseController {
	@Autowired
	private StudentService service;

	// 获取学生列表信息
	@PostMapping("/student/getstudentlist")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:studentInfo")
	public apiResult StudentList(@RequestBody String usercode) {
		try {
			List<students> res = service.getstudentlist(usercode);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 搜索用户信息
	@PostMapping("/student/searchuser")
	@CrossOrigin(origins = "*")
	public apiResult SearchUser(@RequestBody String usercode) {
		try {
			String userid = usercode.toString().replace("\"", "");
			List<selectUser> res = service.SearchUser(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取学员信息
	@PostMapping("/student/Information")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:studentInfo")
	public apiResult StudentInformation(@RequestBody String usercode) {
		try {
			String userid = usercode.toString().replace("\"", "");
			studentInformation res = service.StudentInformation(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 添加学员信息
	@PostMapping("/student/add")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "add:student")
	public apiResult StudentInformation(@RequestBody addstudent studentinfo) {
		try {
			service.StudentInformation(studentinfo);
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 编辑学员信息
	@PostMapping("/student/editinfo")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:student")
	public apiResult EditStudentInfo(@RequestBody addstudent studentinfo) {
		try {
			service.EditStudentInfo(studentinfo);
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 删除学员
	@PostMapping("/student/delete")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "delete:student")
	public apiResult DeleteStudent(@RequestBody Requestinfo role_id) {
		try {
			service.DeleteStudent(role_id.getCodeinfo());
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	

}
