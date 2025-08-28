package DrivingSchool.Impl;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.appointmentlist;
import DrivingSchool.controller.vo.courseAppointments;
import DrivingSchool.controller.vo.courseInfo;
import DrivingSchool.controller.vo.createExam;
import DrivingSchool.controller.vo.examQuestions;
import DrivingSchool.mapper.CourseMapper;
import DrivingSchool.mapper.dto.appointments;
import DrivingSchool.mapper.dto.courses;
import DrivingSchool.mapper.dto.exam_record;
import DrivingSchool.mapper.dto.question;
import DrivingSchool.mapper.dto.user_answer;
import DrivingSchool.service.CourseService;

@Service
public class CourseImpl implements CourseService {
	@Autowired
	private CourseMapper mapper;
	
	
	

	// 获取课程列表信息
	@Override
	public List<courses> getCoursesList(String usercode) {
		List<courses> res = mapper.getCoursesList();
		return res;
	}

	// 添加课程
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult AddCourses(courseInfo info) {
		apiResult res = new apiResult();
		boolean code = mapper.checkCourse(info.getCourse_name());

		if (code) {
			res.setCode(400);
			res.setMsg("课程名已存在");
			return res;
		}

		courses classinfo = new courses();
		classinfo.setCourse_id(info.getCourse_name());
		classinfo.setCourse_name(info.getCourse_name());
		classinfo.setDescription(info.getDescription());
		classinfo.setDuration(info.getDuration());
		classinfo.setPrice(info.getPrice());
		mapper.addCourses(classinfo);

		res.setCode(200);
		res.setMsg("添加成功");
		return res;
	}

	// 删除课程
	@Override
	public void DeleteCourses(String name) {
		mapper.DeleteCourses(name);
	}

	// 课程
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult EditCourses(courseInfo info) {
		apiResult res = new apiResult();

		courses classinfo = new courses();
		classinfo.setCourse_id(info.getCourse_name());
		classinfo.setCourse_name(info.getCourse_name());
		classinfo.setDescription(info.getDescription());
		classinfo.setDuration(info.getDuration());
		classinfo.setPrice(info.getPrice());
		mapper.editCourses(classinfo);

		res.setCode(200);
		res.setMsg("编辑成功");
		return res;
	}

	// 课程预约
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult appointmentsCourses(courseAppointments info) {
		apiResult res = new apiResult();
		appointments appointinfo = new appointments();

		List<appointments> check = mapper.getAppointmentsinfo(info.getUserid(),info.getItem());
		if(check!=null) {
			for(appointments item : check) {
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				String itemDateString = dateFormat.format(item.getDate());
				String infoDateString = dateFormat.format(info.getDate());

				if (item.getTimeSlot().equals(info.getTimeSlot()) && itemDateString.equals(infoDateString)) {
				    res.setCode(400);
				    res.setMsg("预约失败，该时段你已有预约");
				    return res;
				}
				// 打印调试信息
			}
		}
			appointinfo.setDate(info.getDate());
			appointinfo.setAppointment_id(ObjectId.next());
			appointinfo.setCourse_id(info.getItem());
			appointinfo.setInstructor_id(info.getCoachId());
			appointinfo.setTimeSlot(info.getTimeSlot());
			appointinfo.setStudent_id(info.getUserid());
			appointinfo.setStatus("待确认");
			appointinfo.setItem(info.getItem());
			mapper.appointmentsCourses(appointinfo);
			
			res.setCode(200);
			res.setMsg("预约成功");
		
		
		return res;
	}

	// 取消课程预约
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult cancelAppointment(Requestinfo info) {
		apiResult res = new apiResult();
		String status = "已取消";
		mapper.updataAppointmentStatus(status,info.getCodeinfo());
		
		res.setCode(200);
		res.setMsg("取消成功");
		return res;
	}

	// 获取预约列表
	@Override
	public List<appointmentlist> getAppointmentList(String info) {
		List<appointments> list = mapper.getAppointmentListForStudent(info);
		List<appointmentlist> res = new ArrayList<>();
		
		for(appointments item : list) {
			appointmentlist listitem = new appointmentlist();
			listitem.setAppointment_id(item.getAppointment_id());
			String coursename = mapper.getCourseNameByid(item.getCourse_id());
			listitem.setCourse_name(coursename);
			listitem.setDate(item.getDate());
			String Instructorname = mapper.getInstructorName(item.getInstructor_id());
			listitem.setInstructor_name(Instructorname);
			listitem.setStatus(item.getStatus());
			listitem.setTimeSlot(item.getTimeSlot());
			res.add(listitem);
		}
		
		return res;
	}

	// 结束上课
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult finishAppointment(Requestinfo info) {
		apiResult res = new apiResult();
		String status = "已完成";
		mapper.updataAppointmentStatus(status,info.getCodeinfo());
		
		
		
		
		
		
		
		res.setCode(200);
		res.setMsg("取消成功");
		return res;
	}

	
	// 获取随机100道考试题目
	@Override
	public List<examQuestions> ExamQuestion(String subject_id) {
	    // 1. 从数据库获取原始题目列表
	    List<question> list = mapper.getExamQuestion(subject_id);
	    List<examQuestions> res = new ArrayList<>();

	    // 2. 安全校验（确保有足够题目）
	    if (list == null || list.size() < 100) {
	        throw new RuntimeException("题库题目数量不足100道");
	    }

	    // 3. 使用洗牌算法随机打乱题目顺序
	    Collections.shuffle(list);

	    // 4. 截取前100道题目（已随机）
	    List<question> randomList = list.subList(0, 100);

	    // 5. 转换数据格式
	    for(question item : randomList) {
	        examQuestions info = new examQuestions();
	        info.setQuestions(item.getContent());
	        info.setCorrect_index(item.getCorrect_index());
	        info.setOptions(item.getOptions());
	        info.setId(item.getId());
	        res.add(info);
	    }
	    
	    return res;
	}
	
	// 开始考试
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public String CreateExam(createExam info) {
		exam_record examinfo = new exam_record();
		examinfo.setUser_id(info.getUserid());
		examinfo.setSubject_id(info.getSubjectid());
		examinfo.setStart_time(LocalDateTime.now());
		examinfo.setId(ObjectId.next());
		mapper.createExam(examinfo);
		String res = examinfo.getId();
		return res;
	}

	
	// 提交答案
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void submitExam(List<user_answer> info) {
		if (info == null || info.isEmpty()) {
	        throw new IllegalArgumentException("考试数据不能为空");
	    }

	    // 存储考试记录ID（从第一个答案项获取）
	    String recordId = info.get(0).getRecord_id();
	    
	    // 初始化分数
	    int totalScore = 0;

	    // 遍历所有答案计算得分
	    for (user_answer item : info) {
	        // 验证record_id一致性
	        if (!recordId.equals(item.getRecord_id())) {
	            throw new IllegalArgumentException("存在不一致的考试记录ID");
	        }
	        
	        // 根据是否正确计分（假设每题2分）
	        if (item.is_correct()) {
	            totalScore += 1; // 可根据需求改为从数据库读取题目分值
	        }
	    }

	    exam_record res = new exam_record();
	    res.setScore(totalScore);
	    res.setId(recordId);
	    res.setEnd_time(LocalDateTime.now());

	    // 保存详细答案到数据库
	    mapper.submitExam(info);
	    
	    mapper.updataExaminfo(res);
		

	}

	// 获取考试结果
	@Override
	public exam_record GetExamResult(String exam_id) {
		exam_record res = mapper.getExamResult(exam_id);
		return res;
	}

	
	// 获取详细答题记录
	@Override
	public List<user_answer> GetExamAnswers(String exam_id) {
		List<user_answer> res = mapper.getExamAnswers(exam_id);
		return res;
	}

	//获取考试记录
	@Override
	public List<exam_record> GetExamRecords(String user_id) {
		List<exam_record> res = mapper.getExamRecords(user_id);
		return res;
	}

	// 删除考试记录
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void DeleteExamRecord(String id) {
		mapper.deleteExamRecord(id); // 删除考试记录
		mapper.deleteuser_answer(id); // 删除用户回答数据
		
	}
	
	
	

}
