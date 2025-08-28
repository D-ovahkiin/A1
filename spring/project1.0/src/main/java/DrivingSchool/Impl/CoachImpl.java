package DrivingSchool.Impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.appointmentlist;
import DrivingSchool.controller.vo.coachInfo;
import DrivingSchool.controller.vo.coachInformation;
import DrivingSchool.mapper.CoachMapper;
import DrivingSchool.mapper.CourseMapper;
import DrivingSchool.mapper.StudentMapper;
import DrivingSchool.mapper.UserMapper;
import DrivingSchool.mapper.dto.appointments;
import DrivingSchool.mapper.dto.instructors;
import DrivingSchool.mapper.dto.students;
import DrivingSchool.mapper.dto.users;
import DrivingSchool.service.CoachService;

@Service
public class CoachImpl implements CoachService {
	@Autowired
	private CoachMapper mapper;

	@Autowired
	private UserMapper usermapper;

	@Autowired
	private CourseMapper coursemapper;
	
	@Autowired
	private StudentMapper studentmapper;
	

	// 获取教练列表信息
	@Override
	public List<instructors> getCoachList(String usercode) {
		List<instructors> res = mapper.getCoachList();
		return res;
	}

	// 编辑教练信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void EditCoachInfo(coachInfo studentinfo) {
		instructors info = new instructors();
		info.setExperience(studentinfo.getExperience());
		info.setFull_name(studentinfo.getFull_name());
		info.setInstructor_id(studentinfo.getInstructor_id());
		info.setSpecialization(studentinfo.getSpecialization());
		info.setUser_id(studentinfo.getUser_id());
		mapper.editCoachInfo(info);

	}

	// 删除教练
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void DeleteCoach(String codeinfo) {
		mapper.DeleteCoach(codeinfo);
	}

	// 添加绑定教练学员信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void CoachInformation(coachInfo coachinfo) {
		instructors info = new instructors();

		String userid = coachinfo.getUser_id();
		boolean code = mapper.checkuserInStudent(userid);
		boolean code2 = mapper.checkuserInCoach(userid);

		if (code || code2) {
			throw new RuntimeException("用户已绑定");
		}

		info.setExperience(null);
		info.setFull_name(userid);
		info.setInstructor_id(ObjectId.next());
		info.setSpecialization(userid);
		info.setUser_id(userid);
		mapper.addCoach(info);

	}

	// 查询用户教练信息
	@Override
	public coachInformation getCoachInformation(String userid) {
		coachInformation res = new coachInformation();
		users userinfo = usermapper.getUserInfo(userid);
		instructors coachinfo = mapper.getInstructorInfo(userid);

		if (coachinfo != null) {
			res.setCircleUrl(userinfo.getImage());
			res.setCount(userinfo.getCount());
			res.setEmergency_contact(userinfo.getEmergency_contact());
			res.setExperience(coachinfo.getExperience());
			res.setId_number(userinfo.getID_number());
			res.setInstructor_id(coachinfo.getInstructor_id());
			res.setPhone(userinfo.getPhone());
			res.setSpecialization(coachinfo.getSpecialization());
			res.setUsername(userinfo.getUsername());
			return res;
		} else {
			return null;
		}

	}

	// 获取预约数据
	@Override
	public List<appointmentlist> coachconfirmlist(String userid) {
		List<appointmentlist> res = new ArrayList<>();
		
		boolean code = coursemapper.judgeUser(userid); //判断是教练还是学员
		
		
		if(code) {
			String coachid = mapper.getcoachid(userid);
			List<appointments> appointmentlist =coursemapper.getAppointmentListForCoach(coachid); //教练数据
			
			for(appointments item : appointmentlist) {
				appointmentlist info = new appointmentlist();
				info.setAppointment_id(item.getAppointment_id());
				info.setDate(item.getDate());
				info.setStatus(item.getStatus());
				info.setTimeSlot(item.getTimeSlot());
				
				
				String coursename = coursemapper.getCourseNameByid(item.getCourse_id());
				info.setCourse_name(coursename);
				
				students studentinfo = studentmapper.getstudentinfo(item.getStudent_id());
				
				String studentname = studentinfo.getFull_name();
				info.setStudent_name(studentname);
				
				res.add(info);
				
			}
		}else {
			List<appointments> appointmentlist =coursemapper.getAppointmentListForStudent(userid);
			
			for(appointments item : appointmentlist) {
				appointmentlist info = new appointmentlist();
				info.setAppointment_id(item.getAppointment_id());
				info.setDate(item.getDate());
				info.setStatus(item.getStatus());
				info.setTimeSlot(item.getTimeSlot());
				
				
				String coursename = coursemapper.getCourseNameByid(item.getCourse_id());
				info.setCourse_name(coursename);
				String coach_name = coursemapper.getCoachName(item.getInstructor_id());
				info.setInstructor_name(coach_name);
				
				res.add(info);
				
			}
			
		}
		return res;
	}

	// 通过预约
	@Override
	public void coachconfirm(String codeinfo) {
		String status = "已确认";
		mapper.updataCoachAppointmentStatus(status,codeinfo);
		
	}

	// 拒绝预约
	@Override
	public void coachRefuse(String codeinfo) {
		String status = "已驳回";
		mapper.updataCoachAppointmentStatus(status,codeinfo);
		
	}

	// 获取授课记录
	@Override
	public List<appointmentlist> coachRecord(String codeinfo) {
			List<appointmentlist> res = new ArrayList<>();
		
		String status = "已完成";
		String coachid = mapper.getcoachid(codeinfo);
		
		List<appointments> records = mapper.getCoachRecords(coachid,status);
		
		for(appointments item : records) {
			appointmentlist info = new appointmentlist();
			info.setAppointment_id(item.getAppointment_id());
			info.setCourse_name(item.getCourse_id());
			info.setDate(item.getDate());
			
			String student_name = coursemapper.getStudentName(item.getStudent_id());
			info.setStudent_name(student_name);
			
			info.setStatus(item.getStatus());
			info.setTimeSlot(item.getTimeSlot());
			
			res.add(info);
		}
		
		return res;
	}

}
