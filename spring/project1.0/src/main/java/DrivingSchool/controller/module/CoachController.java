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
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.appointmentlist;
import DrivingSchool.controller.vo.coachInfo;
import DrivingSchool.controller.vo.coachInformation;
import DrivingSchool.controller.vo.examQuestions;
import DrivingSchool.mapper.dto.instructors;
import DrivingSchool.service.CoachService;

@RestController
public class CoachController extends BaseController {
	@Autowired
	CoachService service;

	// 获取教练列表信息
	@PostMapping("/coach/getlist")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:coachInfo")
	public apiResult CoachList(@RequestBody String usercode) {
		try {
			List<instructors> res = service.getCoachList(usercode);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 编辑教练信息
	@PostMapping("/coach/editinfo")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:coach")
	public apiResult EditCoachInfo(@RequestBody coachInfo coachinfo) {
		try {
			service.EditCoachInfo(coachinfo);
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 删除教练
	@PostMapping("/coach/delete")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "delete:coach")
	public apiResult DeleteCoach(@RequestBody Requestinfo role_id) {
		try {
			service.DeleteCoach(role_id.getCodeinfo());
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 添加绑定教练学员信息
	@PostMapping("/coach/add")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "add:coach")
	public apiResult CoachInformation(@RequestBody coachInfo coachinfo) {
		try {
			service.CoachInformation(coachinfo);
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 查询用户教练信息
	@PostMapping("/coach/Information")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:coachInfo")
	public apiResult CoachInformation(@RequestBody String usercode) {
		try {
			String userid = usercode.toString().replace("\"", "");
			coachInformation res = service.getCoachInformation(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取预约数据
	@PostMapping("/coach/confirmlist")
	@CrossOrigin(origins = "*")
	public apiResult Coachconfirmlist(@RequestBody String usercode) {
		try {
			String userid = usercode.toString().replace("\"", "");
			List<appointmentlist> res = service.coachconfirmlist(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 通过预约
	@PostMapping("/coach/confirm")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:course")
	public apiResult CoachConfirm(@RequestBody Requestinfo usercode) {
		try {
			service.coachconfirm(usercode.getCodeinfo());
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 拒绝预约
	@PostMapping("/coach/refuse")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:course")
	public apiResult CoachRefuse(@RequestBody Requestinfo usercode) {
		try {
			service.coachRefuse(usercode.getCodeinfo());
			apiResult res = new apiResult();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 教练授课记录
	@PostMapping("/appointments/completed")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:courseInfo")
	public apiResult CoachRecord(@RequestBody String usercode) {
		try {
			String userid = usercode.toString().replace("\"", "");
			List<appointmentlist> res = service.coachRecord(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	
	
	
	
	
}
