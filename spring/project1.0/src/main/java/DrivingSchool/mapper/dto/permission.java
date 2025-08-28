package DrivingSchool.mapper.dto;


import lombok.Data;

@Data
//权限表
public class permission {
	private String permission_id; //权限ID
	private String permission; //权限标签
	private String detail; //权限描述
	private String pid; // 父节点
}
