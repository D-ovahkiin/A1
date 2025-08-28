package DrivingSchool.mapper.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
//考试表
public class exams {
	private String exam_id; //考试ID
	private String student_id; //关联学员表
	private String exam_type; //考试类型
	private LocalDate exam_date; //考试日期
	private String result; //考试结果
}
