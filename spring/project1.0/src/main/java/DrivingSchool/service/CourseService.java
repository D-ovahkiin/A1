package DrivingSchool.service;

import java.util.List;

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

public interface CourseService {

	List<courses> getCoursesList(String usercode); // 获取课程列表信息

	apiResult AddCourses(courseInfo info); // 添加课程

	void DeleteCourses(String name); // 删除课程

	apiResult EditCourses(courseInfo info); // 编辑课程

	apiResult appointmentsCourses(courseAppointments info); // 课程预约

	apiResult cancelAppointment(Requestinfo info); // 取消课程预约

	List<appointmentlist> getAppointmentList(String info); // 获取预约列表

	apiResult finishAppointment(Requestinfo info); // 结束上课

	List<examQuestions> ExamQuestion(String subject_id); // 获取考试题目

	String CreateExam(createExam info); // 开始考试

	void submitExam(List<user_answer> info); //提交答案

	exam_record GetExamResult(String exam_id); // 获取考试结果

	List<user_answer> GetExamAnswers(String exam_id); // 获取详细答题记录

	List<exam_record> GetExamRecords(String user_id); //获取考试记录

	void DeleteExamRecord(String id); // 删除考试记录



}
