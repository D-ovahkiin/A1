package DrivingSchool.Impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.addstudent;
import DrivingSchool.controller.vo.selectUser;
import DrivingSchool.controller.vo.studentInformation;
import DrivingSchool.mapper.StudentMapper;
import DrivingSchool.mapper.UserMapper;
import DrivingSchool.mapper.dto.students;
import DrivingSchool.mapper.dto.users;
import DrivingSchool.service.StudentService;

@Service
public class StudentImpl implements StudentService {
	@Autowired
	private StudentMapper mapper;

	@Autowired
	private UserMapper usermapper;

	// 获取学员列表
	@Override
	public List<students> getstudentlist(String usercode) {
		List<students> res = mapper.getstudentlist();

		return res;
	}

	// 获取用户列表
	@Override
	public List<selectUser> SearchUser(String userId) {
		List<selectUser> result = new ArrayList<>();
		List<users> userinfo = mapper.getUserInfo(userId);

		for (users item : userinfo) {
			selectUser res = new selectUser();
			res.setUserid(item.getUser_id());
			res.setUsername(item.getUsername());
			result.add(res);
		}

		return result;
	}

	// 获取学员信息
	@Override
	public studentInformation StudentInformation(String userId) {
		studentInformation res = new studentInformation();
		users userinfo = usermapper.getUserInfo(userId);
		students studentinfo = mapper.getstudentinfo(userId);

		if (studentinfo != null) {
			res.setCircleUrl(userinfo.getImage());
			res.setCount(userinfo.getCount());
			res.setEmergency_contact(userinfo.getEmergency_contact());
			res.setId_number(userinfo.getID_number());
			res.setLicense_type(studentinfo.getLicense_type());
			res.setName(userinfo.getUsername());
			res.setPhone(userinfo.getPhone());
			res.setProgress(studentinfo.getProgress());
			res.setStudent_id(studentinfo.getStudent_id());
			return res;
		} else {
			return null;
		}

	}

	// 添加学员信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void StudentInformation(addstudent studentinfo) {
		students info = new students();

		String userid = studentinfo.getUser_id();
		boolean code = mapper.checkuserIncoach(userid);
		boolean code2 = mapper.checkuserInstudent(userid);

		if (code || code2) {
			throw new RuntimeException("用户已绑定");
		}

		info.setFull_name(studentinfo.getFull_name());
		info.setLicense_type(studentinfo.getLicense_type());
		info.setProgress(studentinfo.getProgress());
		info.setStatus(studentinfo.getStatus());
		info.setStudent_id(ObjectId.next());
		info.setUser_id(studentinfo.getUser_id());
		mapper.addStudent(info);
	}

	// 修改学员信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void EditStudentInfo(addstudent studentinfo) {
		students info = new students();
		info.setFull_name(studentinfo.getFull_name());
		info.setLicense_type(studentinfo.getLicense_type());
		info.setProgress(studentinfo.getProgress());
		info.setStatus(studentinfo.getStatus());
		info.setStudent_id(studentinfo.getStudent_id());
		info.setUser_id(studentinfo.getUser_id());
		mapper.EditStudent(info);

	}

	// 删除学员
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void DeleteStudent(String codeinfo) {
		mapper.DeleteStudent(codeinfo);
	}

}
