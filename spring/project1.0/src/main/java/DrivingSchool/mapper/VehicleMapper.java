package DrivingSchool.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import DrivingSchool.mapper.dto.vehicleMaintenance;
import DrivingSchool.mapper.dto.vehicleUsage;
import DrivingSchool.mapper.dto.vehicles;

@Mapper
public interface VehicleMapper {

	List<vehicles> getvehicleList(); // 获取车辆列表信息

	void deleteVehicle(String codeinfo); // 删除车辆信息

	void editVehicle(vehicles editinfo); // 编辑车辆信息

	void addVehicle(vehicles editinfo); // 添加车辆

	void appoitmentVehicle(vehicleUsage info); //添加预约记录

	void updataVehicleStatus(String status, String vehicle_id); // 更新车辆状态

	void maintenanceVehicle(vehicleMaintenance usercode); // 申请车辆维护

	List<vehicleUsage> getHistoryVehicle(); // 获取车辆使用记录

	String checkVehicleStatus(String vehicle_id); // 检查车辆状态

	List<vehicleMaintenance> getMaintenancelist(); // 获取车辆维修记录

	String getVehiclesid(String codeinfo); // 通过维修记录获取车辆id

	void deleteMaintenance(String codeinfo); // 删除维修单

	void updataVehicleUser( String vehicle_id,String userid); // 添加使用者id

	void deleteVehicleUser(String codeinfo); // 删除使用者

}
