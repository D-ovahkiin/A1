package DrivingSchool.service;

import java.util.List;

import DrivingSchool.controller.vo.addstudent;
import DrivingSchool.controller.vo.selectUser;
import DrivingSchool.controller.vo.studentInformation;
import DrivingSchool.mapper.dto.students;

public interface StudentService {

	List<students> getstudentlist(String usercode); // 获取学员列表

	List<selectUser> SearchUser(String usercode); // 获取用户列表用于选择

	studentInformation StudentInformation(String usercode); // 获取学员信息

	void StudentInformation(addstudent studentinfo); //添加学员信息

	void EditStudentInfo(addstudent studentinfo); // 修改学员信息

	void DeleteStudent(String codeinfo);// 删除学员


}
