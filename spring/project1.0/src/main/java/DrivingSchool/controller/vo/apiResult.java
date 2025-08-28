package DrivingSchool.controller.vo;

import lombok.Data;

@Data
public class apiResult {
	private int code;
	private String msg;
	private Object result;
}
