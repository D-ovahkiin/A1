package DrivingSchool.mapper.dto;

import lombok.Data;

@Data
public class question {
	private Integer id;
	private Integer subject_id;
	private String content;
	private String options;
	private Integer correct_index;
}
