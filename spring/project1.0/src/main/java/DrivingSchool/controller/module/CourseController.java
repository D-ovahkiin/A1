package DrivingSchool.controller.module;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import DrivingSchool.annotation.CheckPower;
import DrivingSchool.controller.BaseController;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.appointmentlist;
import DrivingSchool.controller.vo.courseAppointments;
import DrivingSchool.controller.vo.courseInfo;
import DrivingSchool.controller.vo.createExam;
import DrivingSchool.controller.vo.examQuestions;
import DrivingSchool.mapper.dto.courses;
import DrivingSchool.mapper.dto.exam_record;
import DrivingSchool.mapper.dto.user_answer;
import DrivingSchool.service.CourseService;

@RestController
public class CourseController extends BaseController {
	@Autowired
	private CourseService service;

	// 获取课程列表信息
	@PostMapping("/courses/list")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:courseInfo")
	public apiResult CoursesList(@RequestBody String info) {
		try {
			List<courses> res = service.getCoursesList(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 添加课程
	@PostMapping("/courses/add")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "add:course")
	public apiResult AddCourses(@RequestBody courseInfo info) {
		try {
			apiResult res = service.AddCourses(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 删除课程
	@PostMapping("/courses/delete")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "delete:course")
	public apiResult DeleteCourses(@RequestBody Requestinfo info) {
		try {
			String name = info.getCodeinfo().toString().replace("\"", "");
			service.DeleteCourses(name);
			apiResult res = new apiResult();
			res.setMsg("删除成功");
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 课程预约
	@PostMapping("/reservation/create")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "appointment:course")
	public apiResult AppointmentsCourses(@RequestBody courseAppointments info) {
		try {
			apiResult res = service.appointmentsCourses(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 取消课程预约
	@PostMapping("/appointments/cancel")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "appointment:cancel")
	public apiResult CancelAppointment(@RequestBody Requestinfo info) {
		try {
			apiResult res = service.cancelAppointment(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 结束上课
	@PostMapping("/appointments/finish")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "appointment:finish")
	public apiResult FinishAppointment(@RequestBody Requestinfo info) {
		try {
			apiResult res = service.finishAppointment(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取预约列表
	@PostMapping("/appointments/list")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "appointment:course")
	public apiResult GetAppointmentList(@RequestBody String info) {
		try {
			String name = info.toString().replace("\"", "");
			List<appointmentlist> res = service.getAppointmentList(name);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 开始考试
	@PostMapping("/exam/create")
	@CrossOrigin(origins = "*")
	public apiResult CreateExam(@RequestBody createExam info) {
		try {
			String res = service.CreateExam(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取考试题目
	@PostMapping("/exam/getQuestions")
	@CrossOrigin(origins = "*")
	public apiResult ExamQuestion(@RequestBody String kind) {
		try {
			String subject_id = kind.toString().replace("\"", "");
			List<examQuestions> res = service.ExamQuestion(subject_id);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 提交答案结
	@PostMapping("/exam/submitExam")
	@CrossOrigin(origins = "*")
	public apiResult SubmitExam(@RequestBody List<user_answer> info) {
		try {
			apiResult res = new apiResult();
			service.submitExam(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取考试结果
	@PostMapping("/exam/Result")
	@CrossOrigin(origins = "*")
	public apiResult GetExamResult(@RequestBody String id) {
		try {
			String exam_id = id.toString().replace("\"", "");
			exam_record res =service.GetExamResult(exam_id);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	// 获取详细答题记录
	@PostMapping("/exam/getAnswers")
	@CrossOrigin(origins = "*")
	public apiResult GetExamAnswers(@RequestBody String id) {
		try {
			String exam_id = id.toString().replace("\"", "");
			List<user_answer> res =service.GetExamAnswers(exam_id);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	//获取考试记录
	@PostMapping("/exam/records")
	@CrossOrigin(origins = "*")
	public apiResult GetExamRecords(@RequestBody String id) {
		try {
			String user_id = id.toString().replace("\"", "");
			List<exam_record> res =service.GetExamRecords(user_id);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	// 删除考试记录
	@DeleteMapping("/exam/records/{id}")
	@CrossOrigin(origins = "*")
	public apiResult DeleteExamRecord(@PathVariable String id) {
	    try {
	        // 调用服务层的删除方法
	        service.DeleteExamRecord(id);
	        return super.ObjectSuccess("删除成功");
	    } catch (Exception e) {
	        return super.RequestFailed(e);
	    }
	}
	
}
