package DrivingSchool.service;

import java.util.List;

import DrivingSchool.controller.vo.appointmentlist;
import DrivingSchool.controller.vo.coachInfo;
import DrivingSchool.controller.vo.coachInformation;
import DrivingSchool.controller.vo.examQuestions;
import DrivingSchool.mapper.dto.instructors;

public interface CoachService {

	List<instructors> getCoachList(String usercode); // 获取教练列表信息

	void EditCoachInfo(coachInfo studentinfo); // 编辑教练信息

	void DeleteCoach(String codeinfo); // 删除教练

	void CoachInformation(coachInfo coachinfo); // 添加绑定教练学员信息

	coachInformation getCoachInformation(String userid); // 查询用户教练信息

	List<appointmentlist> coachconfirmlist(String userid); // 获取预约数据

	void coachconfirm(String codeinfo); // 通过预约

	void coachRefuse(String codeinfo); // 拒绝预约

	List<appointmentlist> coachRecord(String codeinfo); //获取教练授课记录



}
