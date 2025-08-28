package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.users;


@Mapper
public interface UserMapper {

	String getUserRole(String userId);

    List<String> getPermissionsByRole( String roleId);

	users getUserInfo(String userid); // 获得用户信息

}
