package DrivingSchool.controller.module;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import DrivingSchool.annotation.CheckPower;
import DrivingSchool.controller.BaseController;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.appoitmentvehicle;
import DrivingSchool.controller.vo.maintenanceInfo;
import DrivingSchool.controller.vo.vehicleinfo;
import DrivingSchool.mapper.dto.vehicleMaintenance;
import DrivingSchool.mapper.dto.vehicleUsage;
import DrivingSchool.mapper.dto.vehicles;
import DrivingSchool.service.VehicleService;

@RestController
public class VehicleController extends BaseController {
	@Autowired
	private VehicleService service;

	// 获取车辆列表信息
	@PostMapping("/vehicle/list")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:vehiclelist")
	public apiResult VehicleList(@RequestBody String usercode) {
		try {
			String userid = usercode.toString().replace("\"", "");
			List<vehicles> res = service.getvehicleList(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 添加车辆
	@PostMapping("/vehicle/add")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "add:vehicle")
	public apiResult addVehicle(@RequestBody vehicleinfo info) {
		try {
			apiResult res = service.addVehicle(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 编辑车辆信息
	@PostMapping("/vehicle/edit")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:vehicle")
	public apiResult editVehicle(@RequestBody vehicleinfo info) {
		try {
			apiResult res = service.editVehicle(info);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}

	}

	// 删除车辆信息
	@PostMapping("/vehicle/delete")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "delete:vehicle")
	public apiResult deleteVehicle(@RequestBody Requestinfo usercode) {
		try {
			apiResult res = new apiResult();
			service.deleteVehicle(usercode.getCodeinfo());
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 申请维护
	@PostMapping("/vehicle/maintenance")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "edit:vehicle")
	public apiResult maintenanceVehicle(@RequestBody maintenanceInfo usercode) {
		try {
			apiResult res = new apiResult();
			service.maintenanceVehicle(usercode);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 预约车辆
	@PostMapping("/vehicle/appoitment")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "appointment:vehicle")
	public apiResult appoitmentVehicle(@RequestBody appoitmentvehicle usercode) {
		try {
			apiResult res = new apiResult();
			service.appoitmentVehicle(usercode);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 归还车辆
	@PostMapping("/vehicle/back")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "appointment:vehicle")
	public apiResult backAppoitmentVehicle(@RequestBody Requestinfo usercode) {
		try {
			apiResult res = new apiResult();
			service.backAppoitmentVehicle(usercode);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取车辆使用记录
	@PostMapping("/vehicle/getHistory")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:vehiclelist")
	public apiResult getHistoryVehicle(@RequestBody String userid) {
		try {
			List<vehicleUsage> res = service.getHistoryVehicle(userid);
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}

	// 获取车辆维修记录
	@PostMapping("/vehicle/maintenance/list")
	@CrossOrigin(origins = "*")
	@CheckPower(permisson = "user:vehiclelist")
	public apiResult getMaintenancelist(@RequestBody String userid) {
		try {
			List<vehicleMaintenance> res = service.getMaintenancelist();
			return super.ObjectSuccess(res);
		} catch (Exception e) {
			return super.RequestFailed(e);
		}
	}
	
	// 完成维修
		@PostMapping("/vehicle/maintenance/complete")
		@CrossOrigin(origins = "*")
		@CheckPower(permisson = "edit:vehicle")
		public apiResult completeMaintenance(@RequestBody Requestinfo info) {
			try {
				apiResult res = new apiResult();
				service.completeMaintenance(info);
				return super.ObjectSuccess(res);
			} catch (Exception e) {
				return super.RequestFailed(e);
			}
		}
		
		
		// 报废车辆
		@PostMapping("/vehicle/maintenance/scrap")
		@CrossOrigin(origins = "*")
		@CheckPower(permisson = "edit:vehicle")
		public apiResult scrapMaintenance(@RequestBody Requestinfo info) {
			try {
				apiResult res = new apiResult();
				 service.scrapMaintenance(info);
				return super.ObjectSuccess(res);
			} catch (Exception e) {
				return super.RequestFailed(e);
			}
		}
}
