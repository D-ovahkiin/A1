package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.userRoles;
import DrivingSchool.mapper.dto.users;

@Mapper
public interface LoginMapper {
	List<String> permissions(String userId); // 获取权限表

	void signup(users info); // 注册新用户

	boolean avoidResignup(users info);// 避免重复注册

	users loginCheck(String count);// 登录验证密码接口

	void updateUserroles(userRoles user); // 更新用户角色信息

	List<String> getPermissions(String role_id); // 获取权限表用于存储

}
