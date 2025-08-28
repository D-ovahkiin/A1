package DrivingSchool.mapper.dto;


import lombok.Data;

@Data
// 教练反馈历史表
public class instructorFeedbackHistory {
	private String history_id; //历史ID
	private String instructor_id; //关联教练表
	private String feedback_id; //关联反馈表
	private String feedback_date; //反馈日期
	private Integer rating; //评分
	private String comment; //评论
}
