package DrivingSchool.service;

import java.util.List;

import DrivingSchool.mapper.dto.users;


public interface UserService {

	users getUserInfo(String userid); // 缓存获取用户信息

	List<String> getUserPerMission(String userid); //获得用户权限
}
