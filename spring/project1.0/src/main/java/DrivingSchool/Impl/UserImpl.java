package DrivingSchool.Impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import DrivingSchool.mapper.UserMapper;
import DrivingSchool.mapper.dto.users;
import DrivingSchool.service.UserService;

@Service
public class UserImpl implements UserService {

	@Autowired
	private UserMapper usermapper;

	// 缓存获取用户信息
		@Override
		public List<String> getUserPerMission(String userid) {
			String roleid = usermapper.getUserRole(userid);
			List<String> result = usermapper.getPermissionsByRole(roleid);
			return result;
		}

	// 获取用户信息
		@Override
		public users getUserInfo(String userid) {
			users result = usermapper.getUserInfo(userid);
			return result;
		}
}
