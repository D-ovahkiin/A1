package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//教练通知历史表
public class instructorNotificationHistory {
	private String history_id; //历史ID
	private String instructor_id; //关联教练表
	private String notification_id; //关联通知表
	private String notification_date; //通知日期
	private LocalDateTime message; //通知内容
	private String is_read; //是否已读
}
