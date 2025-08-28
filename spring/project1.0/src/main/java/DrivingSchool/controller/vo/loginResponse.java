package DrivingSchool.controller.vo;

import java.util.List;

import lombok.Data;

@Data
public class loginResponse {
	private String userId;
	private String name;
	private String roles;
	private List<String> permissions;
}
