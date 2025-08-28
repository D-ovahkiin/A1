package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.appointments;
import DrivingSchool.mapper.dto.courses;
import DrivingSchool.mapper.dto.exam_record;
import DrivingSchool.mapper.dto.question;
import DrivingSchool.mapper.dto.user_answer;

@Mapper
public interface CourseMapper {

	List<courses> getCoursesList();// 获取课程列表信息

	void addCourses(courses classinfo); //添加课程

	void DeleteCourses(String name); //删除课程

	boolean checkCourse(String course_name); //检查课程是否已存在

	void editCourses(courses classinfo); // 编辑课程

	void appointmentsCourses(appointments appointinfo); //预约课程

	List<appointments> getAppointmentsinfo(String userid, String item); // 防止学员预约时间重复

	List<appointments> getAppointmentListForCoach(String info); // 获取预约列表信息教练
	
	List<appointments> getAppointmentListForStudent(String info);// 获取预约列表信息学员

	String getCourseNameByid(String course_id); // 获取课程名

	String getInstructorName(String instructor_id); // 获取教练名

	void updataAppointmentStatus(String status, String codeinfo); // 更新预约状态

	String getStudentName(String student_id); // 获取学员名

	boolean judgeUser(String userid); //判断是学员还是教练

	String getCoachName(String instructor_id);// 获取教练名

	appointments getAppointments(String appointment_id); // 获取预约详情

	courses getCoursesInfo(String course_id); // 获取课程信息用户设置支付信息

	List<question> getExamQuestion(String subject_id); // 获取考试题目

	void createExam(exam_record examinfo); // 开始考试

	void submitExam(List<user_answer> info); //提交用户答案表

	void updataExaminfo(exam_record res); // 结束考试

	exam_record getExamResult(String id); // 获取考试结果

	List<user_answer> getExamAnswers(String record_id); // 获取详细答题记录

	List<exam_record> getExamRecords(String user_id); //获取考试记录

	void deleteExamRecord(String id); // 删除考试记录

	void deleteuser_answer(String id); // 删除用户回答数据

	
}
