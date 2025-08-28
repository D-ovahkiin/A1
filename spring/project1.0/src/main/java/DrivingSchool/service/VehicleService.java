package DrivingSchool.service;

import java.util.List;

import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.appoitmentvehicle;
import DrivingSchool.controller.vo.maintenanceInfo;
import DrivingSchool.controller.vo.vehicleinfo;
import DrivingSchool.mapper.dto.vehicleMaintenance;
import DrivingSchool.mapper.dto.vehicleUsage;
import DrivingSchool.mapper.dto.vehicles;

public interface VehicleService {

	List<vehicles> getvehicleList(String usercode); // 获取车辆列表信息

	void deleteVehicle(String codeinfo); // 删除车辆信息

	apiResult editVehicle(vehicleinfo info); // 编辑车辆信息

	apiResult addVehicle(vehicleinfo info); // 添加车辆

	void appoitmentVehicle(appoitmentvehicle usercode); // 预约车辆

	void maintenanceVehicle(maintenanceInfo usercode); // 申请维护

	void backAppoitmentVehicle(Requestinfo usercode); // 归还车辆

	List<vehicleUsage> getHistoryVehicle(String userid); // 获取车辆使用记录

	List<vehicleMaintenance> getMaintenancelist(); // 获取车辆维修记录

	void completeMaintenance(Requestinfo info); // 完成维修

	void scrapMaintenance(Requestinfo info); // 报废车辆


}
