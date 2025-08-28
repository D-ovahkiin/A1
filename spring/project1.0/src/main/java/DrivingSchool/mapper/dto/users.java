package DrivingSchool.mapper.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class users {
	private String user_id;
	private String count;
	private String username;
	private String password;
	private String role;
	private String phone;
	private String ID_number;
	private LocalDateTime created_at;
	private String emergency_contact;
	private boolean admin;
	private String image;
}
