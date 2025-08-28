package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.students;
import DrivingSchool.mapper.dto.users;

@Mapper
public interface StudentMapper {

	List<students> getstudentlist(); //获取学生列表

	students getstudentinfo(String userId); //获取学员信息

	List<users> getUserInfo(String userId); // 根据用户编号模糊搜索用户编号和用户名

	void addStudent(students info); //添加绑定学员数据

	boolean checkuserIncoach(String userid); // 判断该用户是否绑定教练表

	boolean checkuserInstudent(String userid);// 判断该用户是否绑定学员表

	void EditStudent(students info); // 修改学员信息

	void DeleteStudent(String codeinfo); //删除学员信息

}
