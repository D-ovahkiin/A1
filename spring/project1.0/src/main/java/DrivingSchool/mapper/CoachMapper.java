package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.appointments;
import DrivingSchool.mapper.dto.instructors;


@Mapper
public interface CoachMapper {

	List<instructors> getCoachList(); // 获取教练列表信息

	void editCoachInfo(instructors info); // 编辑教练信息

	void DeleteCoach(String codeinfo); // 删除教练

	boolean checkuserInStudent(String userid); // 判断该用户是否绑定学员表

	boolean checkuserInCoach(String userid); // 判断该用户是否绑定教练表

	void addCoach(instructors info); // 添加绑定教练学员信息

	instructors getInstructorInfo(String userid); //通过userid获取教练信息

	void updataCoachAppointmentStatus(String status, String codeinfo);// 确认预约状态

	List<appointments> getCoachRecords(String codeinfo,String status); // 获取授课记录

	String getcoachid(String userid); //获取教练id
	

}
