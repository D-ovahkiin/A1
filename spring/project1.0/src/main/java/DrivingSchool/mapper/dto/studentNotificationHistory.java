package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//学员通知历史表
public class studentNotificationHistory {
	private String history_id; //历史ID
	private String student_id; //关联学员表
	private String notification_id; //关联通知表
	private LocalDateTime notification_date; //通知日期
	private String message; //通知内容
	private String is_read; //是否已读

}
