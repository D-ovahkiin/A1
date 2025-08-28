package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class examQuestions {
	private String questions;
	private String options;
	private Integer correct_index;
	private Integer id;
}
