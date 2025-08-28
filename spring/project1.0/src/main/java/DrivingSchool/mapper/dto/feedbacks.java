package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//反馈表
public class feedbacks {
	private String feedback_id; //反馈ID
	private String student_id; //关联学员表
	private String instructor_id; //关联教练表
	private Integer rating; //评分
	private String comment; //评论
	private LocalDateTime feedback_date; //反馈日期
}
