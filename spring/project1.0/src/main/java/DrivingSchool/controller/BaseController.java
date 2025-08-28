package DrivingSchool.controller;

import java.util.List;

import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.userInfo;

// 返回视图层
public class BaseController {

public static final List<userInfo> GetInfoFail = null;


	// system操作失败代码
	public apiResult ToResponse(Exception e) {
		apiResult result = new apiResult();
		result.setCode(400);
		result.setMsg(e.getMessage());
		e.printStackTrace();
		return result;
	}

	// 操作成功代码
	public apiResult RequestSuccess(apiResult result) {
		apiResult res = new apiResult();
		res.setCode(result.getCode());
		res.setMsg(result.getMsg());
		return res;
	}

	// 通用响应
	public apiResult ObjectSuccess(Object result) {
		apiResult res = new apiResult();
		res.setCode(200);
		res.setMsg("操作成功");
		res.setResult(result);
		return res;
	}

	// 操作失败代码
	public apiResult RequestFailed(Exception e) {
		apiResult result = new apiResult();
		result.setCode(100);
		result.setMsg(e.getMessage());
		e.printStackTrace();
		return result;
	}


}
