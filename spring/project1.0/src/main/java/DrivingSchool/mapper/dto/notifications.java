package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
//通知表
public class notifications {
	private String notification_id; //通知ID
	private String user_id; //关联用户表
	private String message; //通知内容
	private LocalDateTime created_at; //通知时间
	private String is_read; //是否已读
}
