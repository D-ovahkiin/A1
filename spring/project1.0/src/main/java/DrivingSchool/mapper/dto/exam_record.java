package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;
@Data
public class exam_record {
	private String id;
	private String user_id;
	private Integer subject_id;
	private LocalDateTime start_time;
	private LocalDateTime end_time;
	private Integer score;
}	
