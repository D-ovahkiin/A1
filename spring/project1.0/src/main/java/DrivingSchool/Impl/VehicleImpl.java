package DrivingSchool.Impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import DrivingSchool.components.ObjectId;
import DrivingSchool.controller.vo.Requestinfo;
import DrivingSchool.controller.vo.apiResult;
import DrivingSchool.controller.vo.appoitmentvehicle;
import DrivingSchool.controller.vo.maintenanceInfo;
import DrivingSchool.controller.vo.vehicleinfo;
import DrivingSchool.mapper.VehicleMapper;
import DrivingSchool.mapper.dto.vehicleMaintenance;
import DrivingSchool.mapper.dto.vehicleUsage;
import DrivingSchool.mapper.dto.vehicles;
import DrivingSchool.service.VehicleService;

@Service
public class VehicleImpl implements VehicleService {
	@Autowired
	private VehicleMapper mapper;

	// 获取车辆列表信息
	@Override
	public List<vehicles> getvehicleList(String usercode) {
		List<vehicles> info = mapper.getvehicleList();

		List<vehicles> res = new ArrayList<>();

		for (vehicles item : info) {
			String userid = item.getUser();
			if (userid != null && !userid.isEmpty()) {
				if (userid.equals(usercode)) {
					res.add(item);
					continue;
				} else {
					vehicles modifiedVehicle = new vehicles();
					modifiedVehicle.setVehicle_id(item.getVehicle_id());
					modifiedVehicle.setLicense_plate(item.getLicense_plate());
					modifiedVehicle.setModel(item.getModel());
					modifiedVehicle.setYear(item.getYear());
					modifiedVehicle.setStatus("被其他人预约"); // 修改状态
					modifiedVehicle.setImage(item.getImage());
					modifiedVehicle.setUser(item.getUser());
					res.add(modifiedVehicle); // 将修改后的车辆信息添加到结果列表
				}
			} else {
				res.add(item); // 如果使用者为空，直接添加到结果列表
			}

		}
		return res;
	}

	// 删除车辆信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void deleteVehicle(String codeinfo) {
		mapper.deleteVehicle(codeinfo);

	}

	// 编辑车辆信息
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult editVehicle(vehicleinfo info) {
		vehicles editinfo = new vehicles();
		editinfo.setLicense_plate(info.getLicense_plate());
		editinfo.setModel(info.getModel());
		editinfo.setVehicle_id(info.getVehicle_id());
		editinfo.setYear(info.getYear());
		editinfo.setStatus(info.getStatus());
		editinfo.setImage(info.getImage());
		mapper.editVehicle(editinfo);

		apiResult res = new apiResult();
		res.setCode(200);
		res.setMsg("编辑成功");
		return res;
	}

	// 添加车辆
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public apiResult addVehicle(vehicleinfo info) {
		vehicles editinfo = new vehicles();
		editinfo.setLicense_plate(info.getLicense_plate());
		editinfo.setModel(info.getModel());
		editinfo.setVehicle_id(ObjectId.next());
		editinfo.setYear(info.getYear());
		editinfo.setStatus(info.getStatus());
		editinfo.setImage(info.getImage());
		mapper.addVehicle(editinfo);

		apiResult res = new apiResult();
		res.setCode(200);
		res.setMsg("添加成功");
		return res;
	}

	// 预约车辆
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void appoitmentVehicle(appoitmentvehicle usercode) {
		String item = "报废";
		String code = mapper.checkVehicleStatus(usercode.getVehicle_id());

		// 检查车辆状态是否为报废
		if (code.equals("车辆已报废")) {
			throw new RuntimeException("车辆已报废，无法预约");
		}

		if (code.equals("使用中")) {
			throw new RuntimeException("车辆使用中，无法预约");
		}

		vehicleUsage info = new vehicleUsage();
		info.setUsage_id(ObjectId.next());
		info.setEnd_time(usercode.getAppoitmentTimeEnd());
		info.setUser_id(usercode.getUserid());
		info.setStart_time(usercode.getAppoitmentTimeStart());
		info.setVehicle_id(usercode.getVehicle_id());

		mapper.appoitmentVehicle(info);

		String status = "使用中";
		mapper.updataVehicleStatus(status, usercode.getVehicle_id());
		
		mapper.updataVehicleUser(usercode.getVehicle_id(),usercode.getUserid());
	}

	// 申请维护
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void maintenanceVehicle(maintenanceInfo usercode) {
		vehicleMaintenance info = new vehicleMaintenance();
		info.setDescription(usercode.getReason());
		info.setMaintenance_date(LocalDateTime.now());
		info.setMaintenance_id(ObjectId.next());
		String status = "维护中";
		info.setStatus(status);
		info.setVehicle_id(usercode.getVehicle_id());

		mapper.maintenanceVehicle(info);

		mapper.updataVehicleStatus(status, usercode.getVehicle_id());

	}

	// 归还车辆
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void backAppoitmentVehicle(Requestinfo usercode) {
		String status = "正常";

		mapper.updataVehicleStatus(status, usercode.getCodeinfo());

		mapper.deleteVehicleUser(usercode.getCodeinfo());
		
	}

	// 获取车辆使用记录
	@Override
	public List<vehicleUsage> getHistoryVehicle(String userid) {
		List<vehicleUsage> res = mapper.getHistoryVehicle();
		return res;
	}

	// 获取车辆维修记录
	@Override
	public List<vehicleMaintenance> getMaintenancelist() {
		List<vehicleMaintenance> res = mapper.getMaintenancelist();
		return res;
	}

	// 完成维修
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void completeMaintenance(Requestinfo info) {

		String vm = mapper.getVehiclesid(info.getCodeinfo());
		String status = "正常";
		mapper.updataVehicleStatus(status, vm);

		mapper.deleteMaintenance(info.getCodeinfo());
	}

	// 报废车辆
	@Override
	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void scrapMaintenance(Requestinfo info) {
		String vm = mapper.getVehiclesid(info.getCodeinfo());
		String status = "报废";
		mapper.updataVehicleStatus(status, vm);

		mapper.deleteMaintenance(info.getCodeinfo());
	}
}
