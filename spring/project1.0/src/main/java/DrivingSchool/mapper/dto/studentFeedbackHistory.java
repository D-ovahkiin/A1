package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//学员反馈历史表
public class studentFeedbackHistory {
	private String history_id; //历史ID
	private String student_id; //关联学员表
	private String feedback_id; //关联反馈表
	private LocalDateTime feedback_date; //反馈日期
	private Integer rating; //评分
	private String comment; //评论
}
