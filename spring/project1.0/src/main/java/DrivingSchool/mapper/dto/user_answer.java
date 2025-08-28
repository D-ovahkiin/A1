package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
public class user_answer {
	private String record_id;
	private Integer question_id;
	private Integer selected_index;
	private boolean is_correct;
	private Integer correct_index;
	private String question_content;
}
